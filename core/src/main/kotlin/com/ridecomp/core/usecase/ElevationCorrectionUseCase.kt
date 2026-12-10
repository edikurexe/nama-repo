package com.ridecomp.core.usecase

import com.ridecomp.core.config.ActivityConfig
import com.ridecomp.core.config.DemConfig
import com.ridecomp.core.engine.metrics.DemAnchor
import com.ridecomp.core.engine.metrics.DemElevationCorrector
import com.ridecomp.core.engine.metrics.ResolvedDemPoint
import com.ridecomp.core.engine.track.RideTrackConfig
import com.ridecomp.core.model.Lap
import com.ridecomp.core.model.RideSample
import com.ridecomp.core.repository.ActivityRepository
import com.ridecomp.core.repository.SettingsRepository
import com.ridecomp.core.source.DemLookupError
import com.ridecomp.core.source.DispatcherProvider
import com.ridecomp.core.source.ElevationDemSource
import com.ridecomp.core.source.ElevationQueryPoint
import com.ridecomp.core.util.Outcome
import com.ridecomp.core.util.asFailure
import com.ridecomp.core.util.asSuccess
import kotlin.math.abs
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Why post-ride DEM elevation correction could not complete. */
public enum class ElevationCorrectionError {
    ACTIVITY_NOT_FOUND,
    NO_GPS_TRACK,
    OFFLINE,
    NETWORK,
    NO_DEM_DATA,
}

/** Corrected elevation totals stored on the activity. */
public data class ElevationCorrectionResult(val ascentM: Double, val descentM: Double)

/**
 * Replaces a saved ride's GPS/barometer elevation profile with ground elevation from a DEM service,
 * recomputes ascent/descent (and lap ascents), and persists the result so detail charts, FIT/GPX
 * exports, share cards and Strava uploads all reflect the corrected elevation.
 */
public class CorrectActivityElevationUseCase(
    private val activities: ActivityRepository,
    private val demSource: ElevationDemSource,
    private val dispatchers: DispatcherProvider,
) {
    public suspend operator fun invoke(
        activityId: Long,
    ): Outcome<ElevationCorrectionResult, ElevationCorrectionError> = withContext(dispatchers.default) {
        if (activities.get(activityId) == null) {
            return@withContext ElevationCorrectionError.ACTIVITY_NOT_FOUND.asFailure()
        }
        val anchors = collectAnchors(activityId)
        if (anchors.size < MIN_ANCHORS) return@withContext ElevationCorrectionError.NO_GPS_TRACK.asFailure()
        val resolved = when (val fetched = fetchResolvedPoints(anchors)) {
            is Outcome.Failure -> return@withContext fetched
            is Outcome.Success -> fetched.value
        }
        if (resolved.size < MIN_ANCHORS) return@withContext ElevationCorrectionError.NO_DEM_DATA.asFailure()
        val totals = DemElevationCorrector.computeTotals(resolved.map { it.elevationM })
        applyToStoredRide(activityId, resolved, totals.ascentM, totals.descentM)
        ElevationCorrectionResult(totals.ascentM, totals.descentM).asSuccess()
    }

    /** Streams samples in bounded pages and collects downsampled GPS anchors (MEM-01). */
    private suspend fun collectAnchors(activityId: Long): List<DemAnchor> {
        val rawAnchors = mutableListOf<DemAnchor>()
        var lastAddedDist = Double.NEGATIVE_INFINITY
        var lastValid: DemAnchor? = null
        var afterMs = Long.MIN_VALUE
        var seen = 0
        while (seen < RideTrackConfig.MAX_SAMPLES) {
            val page = activities.getSamples(activityId, afterMs, ActivityConfig.TRACK_CHUNK_SIZE)
            if (page.isEmpty()) break
            for (sample in page) {
                val anchor = DemElevationCorrector.anchorOrNull(sample) ?: continue
                lastValid = anchor
                if (anchor.distanceM - lastAddedDist >= PRE_FILTER_SPACING_M) {
                    rawAnchors += anchor
                    lastAddedDist = anchor.distanceM
                }
            }
            seen += page.size
            afterMs = page.last().timeMs
            if (page.size < ActivityConfig.TRACK_CHUNK_SIZE) break
        }
        val finalValid = lastValid
        if (finalValid != null && rawAnchors.lastOrNull() != finalValid) rawAnchors += finalValid
        return DemElevationCorrector.selectAnchors(rawAnchors)
    }

    private suspend fun fetchResolvedPoints(
        anchors: List<DemAnchor>,
    ): Outcome<List<ResolvedDemPoint>, ElevationCorrectionError> {
        val resolved = ArrayList<ResolvedDemPoint>(anchors.size)
        for (batch in anchors.chunked(DemConfig.MAX_BATCH_SIZE)) {
            val query = batch.map { ElevationQueryPoint(it.latDeg, it.lonDeg) }
            when (val reply = demSource.elevationsM(query)) {
                is Outcome.Failure -> return reply.error.toCorrectionError().asFailure()
                is Outcome.Success -> appendValidBatch(batch, reply.value, resolved)
            }
        }
        return resolved.asSuccess()
    }

    private fun appendValidBatch(
        batch: List<DemAnchor>,
        elevations: List<Double?>,
        out: MutableList<ResolvedDemPoint>,
    ) {
        for (index in batch.indices) {
            val elevation = elevations.getOrNull(index) ?: continue
            val isValid = elevation.isFinite() &&
                elevation in DemConfig.MIN_VALID_ELEVATION_M..DemConfig.MAX_VALID_ELEVATION_M
            if (isValid) out += ResolvedDemPoint(batch[index].distanceM, elevation)
        }
    }

    /** Writes interpolated DEM altitudes back to track points, updates laps and activity totals. */
    private suspend fun applyToStoredRide(
        activityId: Long,
        resolved: List<ResolvedDemPoint>,
        ascentM: Double,
        descentM: Double,
    ) {
        val laps = activities.getLaps(activityId)
        val lapTrackers = laps.map { LapAscentAccumulator() }
        var afterMs = Long.MIN_VALUE
        var seen = 0
        while (seen < RideTrackConfig.MAX_SAMPLES) {
            val page = activities.getSamples(activityId, afterMs, ActivityConfig.TRACK_CHUNK_SIZE)
            if (page.isEmpty()) break
            val updated = page.map { sample ->
                val demAlt = DemElevationCorrector.interpolate(sample.distanceM, resolved)
                if (demAlt != null) updateLapTrackers(sample, demAlt, laps, lapTrackers)
                sample.copy(altitudeM = demAlt)
            }
            activities.appendSamples(activityId, updated)
            seen += page.size
            afterMs = page.last().timeMs
            if (page.size < ActivityConfig.TRACK_CHUNK_SIZE) break
        }
        laps.forEachIndexed { index, lap ->
            activities.saveLap(activityId, lap.copy(ascentM = lapTrackers[index].ascentM))
        }
        activities.updateElevation(activityId, ascentM, descentM)
    }

    private fun updateLapTrackers(
        sample: RideSample,
        altitudeM: Double,
        laps: List<Lap>,
        trackers: List<LapAscentAccumulator>,
    ) {
        for (index in laps.indices) {
            val lap = laps[index]
            if (sample.timeMs in lap.startTimeMs..lap.endTimeMs) {
                trackers[index].add(altitudeM)
            }
        }
    }

    private fun DemLookupError.toCorrectionError(): ElevationCorrectionError = when (this) {
        DemLookupError.OFFLINE -> ElevationCorrectionError.OFFLINE
        DemLookupError.NETWORK, DemLookupError.INVALID_RESPONSE -> ElevationCorrectionError.NETWORK
    }

    private class LapAscentAccumulator {
        private var anchorM: Double? = null
        var ascentM: Double = 0.0
            private set

        fun add(elevationM: Double) {
            val anchor = anchorM
            if (anchor == null) {
                anchorM = elevationM
                return
            }
            val delta = elevationM - anchor
            if (abs(delta) >= DemConfig.HYSTERESIS_M) {
                if (delta > 0.0) ascentM += delta
                anchorM = elevationM
            }
        }
    }

    private companion object {
        const val MIN_ANCHORS = 2
        const val PRE_FILTER_SPACING_M = 25.0
    }
}

/**
 * Runs DEM elevation correction automatically on phones without a hardware barometer,
 * at most once per activity, failing safely when offline or if the DEM service is unavailable.
 */
public class AutoCorrectElevationUseCase(
    private val hasBarometer: HasBarometerUseCase,
    private val correctElevation: CorrectActivityElevationUseCase,
    private val settings: SettingsRepository,
) {
    private val mutex = Mutex()

    public suspend fun isCorrected(activityId: Long): Boolean = settings.isElevationDemCorrected(activityId)

    public suspend fun markCorrected(activityId: Long) {
        settings.markElevationDemCorrected(activityId)
    }

    /** Returns true when DEM correction ran and updated the stored ride. */
    public suspend operator fun invoke(activityId: Long): Boolean = mutex.withLock {
        if (hasBarometer() || settings.isElevationDemCorrected(activityId)) return@withLock false
        when (correctElevation(activityId)) {
            is Outcome.Success -> {
                settings.markElevationDemCorrected(activityId)
                true
            }
            is Outcome.Failure -> false
        }
    }
}
