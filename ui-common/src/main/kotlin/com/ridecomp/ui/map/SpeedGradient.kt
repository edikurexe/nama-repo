package com.ridecomp.ui.map

import androidx.compose.runtime.Immutable
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot

/** One color stop of the speed line: [fraction] of the line's length (0..1) and the speed [level] (0 slow..1 fast). */
@Immutable
data class SpeedStop(val fraction: Float, val level: Float)

/**
 * Speed along a ride as stops for MapLibre's `line-gradient` (Fase 19, T19.3). Pure math, so it is tested
 * without a map: the line is cut into at most [maxStops] equal slices of length, each slice takes the average
 * speed of its points, and the levels are scaled between the slow and the fast end of the ride's own speeds
 * (percentiles, so one sprint or one stop does not flatten the rest).
 */
object SpeedGradient {
    const val MAX_STOPS = 100
    private const val SLOW_PERCENTILE = 0.1
    private const val FAST_PERCENTILE = 0.9
    private const val MIN_SPREAD_MPS = 0.5
    private const val FLAT_LEVEL = 0.5f
    private const val METERS_PER_DEG = 111_320.0
    private const val DEG_TO_RAD = PI / 180.0

    /** Null when there is no line (under two points, mismatched sizes) or it has no length. */
    fun stops(points: List<MapPoint>, speedsMps: List<Double>, maxStops: Int = MAX_STOPS): List<SpeedStop>? {
        val isLine = points.size >= 2 && points.size == speedsMps.size && maxStops >= 1
        val cumulative = if (isLine) cumulativeMeters(points) else null
        val total = cumulative?.last() ?: 0.0
        return if (cumulative == null || total <= 0.0) null else slices(cumulative, total, speedsMps, maxStops)
    }

    private fun slices(
        cumulative: DoubleArray,
        total: Double,
        speedsMps: List<Double>,
        maxStops: Int,
    ): List<SpeedStop> {
        val sums = DoubleArray(maxStops)
        val counts = IntArray(maxStops)
        speedsMps.indices.forEach { i ->
            val slice = ((cumulative[i] / total) * maxStops).toInt().coerceIn(0, maxStops - 1)
            sums[slice] += speedsMps[i]
            counts[slice]++
        }
        val sorted = speedsMps.sorted()
        val slow = sorted.percentile(SLOW_PERCENTILE)
        val fast = sorted.percentile(FAST_PERCENTILE)
        return (0 until maxStops).filter { counts[it] > 0 }.map { slice ->
            val average = sums[slice] / counts[slice]
            val level = if (fast - slow < MIN_SPREAD_MPS) {
                FLAT_LEVEL
            } else {
                ((average - slow) / (fast - slow)).toFloat().coerceIn(0f, 1f)
            }
            SpeedStop(fraction = (slice + 0.5f) / maxStops, level = level)
        }
    }

    private fun cumulativeMeters(points: List<MapPoint>): DoubleArray {
        val out = DoubleArray(points.size)
        for (i in 1 until points.size) {
            val a = points[i - 1]
            val b = points[i]
            val dy = (b.latDeg - a.latDeg) * METERS_PER_DEG
            val dx = (b.lonDeg - a.lonDeg) * METERS_PER_DEG * cos(a.latDeg * DEG_TO_RAD)
            out[i] = out[i - 1] + hypot(dx, dy)
        }
        return out
    }

    private fun List<Double>.percentile(p: Double): Double = this[((size - 1) * p).toInt()]
}
