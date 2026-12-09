package com.ridecomp.core.engine.metrics

import com.ridecomp.core.config.DemConfig
import com.ridecomp.core.engine.geo.GeoMath
import com.ridecomp.core.model.RideSample
import kotlin.math.abs

/** One sampled coordinate along a ride track to query in a DEM service. */
public data class DemAnchor(val distanceM: Double, val latDeg: Double, val lonDeg: Double)

/** Ascent and descent computed from a DEM elevation profile. */
public data class DemTotals(val ascentM: Double, val descentM: Double)

/** Distance-ordered resolved DEM elevation point. */
public data class ResolvedDemPoint(val distanceM: Double, val elevationM: Double)

/**
 * Pure domain math for post-ride DEM elevation correction: downsamples a GPS track to bounded query
 * anchors, interpolates ground elevation back onto every 1 Hz sample by distance, and computes clean
 * ascent/descent with hysteresis.
 */
public object DemElevationCorrector {
    /**
     * Picks up to [DemConfig.MAX_QUERY_POINTS] positioned anchors spaced by at least [spacingM]
     * (automatically widened for very long rides), always keeping the first and last valid point.
     */
    public fun selectAnchors(
        positioned: List<DemAnchor>,
        spacingM: Double = DemConfig.SAMPLE_SPACING_M,
        maxPoints: Int = DemConfig.MAX_QUERY_POINTS,
    ): List<DemAnchor> {
        if (positioned.size <= 2) return positioned
        val totalDistance = (positioned.last().distanceM - positioned.first().distanceM).coerceAtLeast(0.0)
        val effectiveSpacing = if (maxPoints > 1) maxOf(spacingM, totalDistance / (maxPoints - 1)) else spacingM
        val selected = mutableListOf(positioned.first())
        var lastDist = positioned.first().distanceM
        for (index in 1 until positioned.lastIndex) {
            val point = positioned[index]
            if (point.distanceM - lastDist >= effectiveSpacing && selected.size < maxPoints - 1) {
                selected += point
                lastDist = point.distanceM
            }
        }
        val last = positioned.last()
        if (selected.last() != last) selected += last
        return selected
    }

    /** Extracts a [DemAnchor] when [sample] carries a valid coordinate. */
    public fun anchorOrNull(sample: RideSample): DemAnchor? {
        val lat = sample.latDeg ?: return null
        val lon = sample.lonDeg ?: return null
        if (!GeoMath.isValidCoordinate(lat, lon)) return null
        return DemAnchor(sample.distanceM, lat, lon)
    }

    /** Linearly interpolates elevation at [distanceM] from sorted [resolved] DEM points. */
    public fun interpolate(distanceM: Double, resolved: List<ResolvedDemPoint>): Double? {
        if (resolved.isEmpty()) return null
        if (distanceM <= resolved.first().distanceM) return resolved.first().elevationM
        if (distanceM >= resolved.last().distanceM) return resolved.last().elevationM
        val hi = findUpperIndex(resolved, distanceM)
        val before = resolved[hi - 1]
        val after = resolved[hi]
        val span = after.distanceM - before.distanceM
        if (span <= 0.0) return after.elevationM
        val fraction = ((distanceM - before.distanceM) / span).coerceIn(0.0, 1.0)
        return before.elevationM + (after.elevationM - before.elevationM) * fraction
    }

    /** Computes total ascent and descent over [elevationsM] using a symmetric hysteresis threshold. */
    public fun computeTotals(
        elevationsM: List<Double>,
        hysteresisM: Double = DemConfig.HYSTERESIS_M,
    ): DemTotals {
        var anchor = elevationsM.firstOrNull() ?: return DemTotals(0.0, 0.0)
        var ascent = 0.0
        var descent = 0.0
        elevationsM.forEach { elevation ->
            val delta = elevation - anchor
            if (abs(delta) >= hysteresisM) {
                if (delta > 0.0) ascent += delta else descent += -delta
                anchor = elevation
            }
        }
        return DemTotals(ascentM = ascent, descentM = descent)
    }

    private fun findUpperIndex(resolved: List<ResolvedDemPoint>, distanceM: Double): Int {
        var low = 1
        var high = resolved.lastIndex
        while (low < high) {
            val mid = (low + high) ushr 1
            if (resolved[mid].distanceM < distanceM) low = mid + 1 else high = mid
        }
        return low
    }
}
