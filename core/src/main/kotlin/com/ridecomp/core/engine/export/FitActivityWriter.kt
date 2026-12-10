package com.ridecomp.core.engine.export

import com.ridecomp.core.config.Units
import com.ridecomp.core.model.FitSportValues
import com.ridecomp.core.model.Lap
import com.ridecomp.core.model.LapTrigger
import com.ridecomp.core.model.RideSample
import com.ridecomp.core.model.RideTotals
import com.ridecomp.core.model.SpoofDeviceInfo
import kotlin.math.roundToLong

/**
 * Builds a FIT Activity file (04-INTEGRATIONS §B.1):
 * `file_id → [file_creator → device_info] → event(timer start) → record ×N with timer events in between → lap ×M → session → activity`.
 *
 * Only real power-meter data goes to `power`; estimated power is never written (§B.3, CLAUDE.md).
 * Feed samples and timer events in time order, then call [finish].
 */
/** FIT session `sport` / `sub_sport` (from the activity profile, 12-FEATURE-SPECS §4). */
public data class FitSport(
    val sport: Int = FitSportValues.SPORT_CYCLING,
    val subSport: Int = FitSportValues.SUB_SPORT_GENERIC,
)

public class FitActivityWriter(
    private val startTimeMs: Long,
    serialNumber: Long,
    private val sport: FitSport = FitSport(),
    device: SpoofDeviceInfo? = null,
    hasHeartRate: Boolean = false,
    hasCadence: Boolean = false,
) {
    private val encoder = FitEncoder()
    private var lapCount = 0

    init {
        FitActivityDefinitions.BASE_DEFINITIONS.forEach(encoder::define)
        val spoofDevice = device?.takeIf { it.isSpoofed }
        val effectiveSerial = if (spoofDevice != null) {
            FitProfile.DeviceInfo.SPOOF_SERIAL_BASE +
                ((startTimeMs / Units.MS_PER_SECOND) % FitProfile.DeviceInfo.SPOOF_SERIAL_MODULO)
        } else {
            serialNumber.coerceAtLeast(1)
        }
        val manufacturerId = spoofDevice?.manufacturerId?.toLong() ?: FitProfile.FileId.MANUFACTURER_DEVELOPMENT
        val productId = spoofDevice?.productId?.toLong() ?: FitProfile.FileId.PRODUCT_RIDECOMP
        encoder.write(
            FitActivityDefinitions.FILE_ID,
            listOf(
                FitProfile.FileId.TYPE_ACTIVITY,
                manufacturerId,
                productId,
                effectiveSerial,
                fitTime(startTimeMs),
            ),
        )
        if (spoofDevice != null) {
            writeSpoofDeviceMetadata(effectiveSerial, manufacturerId, productId, hasHeartRate, hasCadence)
        }
    }

    private fun writeSpoofDeviceMetadata(
        serialNumber: Long,
        manufacturerId: Long,
        productId: Long,
        hasHeartRate: Boolean,
        hasCadence: Boolean,
    ) {
        val startFitSec = fitTime(startTimeMs)
        FitActivityDefinitions.SPOOF_DEFINITIONS.forEach(encoder::define)
        encoder.write(
            FitActivityDefinitions.FILE_CREATOR,
            listOf(
                FitProfile.FileCreator.DEFAULT_SOFTWARE_VERSION,
                FitProfile.FileCreator.HARDWARE_UNSPECIFIED,
            ),
        )
        encoder.write(
            FitActivityDefinitions.DEVICE_INFO,
            listOf(
                startFitSec,
                serialNumber,
                manufacturerId,
                productId,
                FitProfile.DeviceInfo.SOFTWARE_VERSION_CREATOR,
                FitProfile.DeviceInfo.INDEX_CREATOR,
                FitProfile.DeviceInfo.TYPE_CREATOR,
                FitProfile.DeviceInfo.SOURCE_LOCAL,
            ),
        )
        if (hasHeartRate) {
            encoder.write(
                FitActivityDefinitions.DEVICE_INFO,
                listOf(
                    startFitSec,
                    serialNumber + 1L,
                    FitProfile.DeviceInfo.MANUFACTURER_GARMIN,
                    FitProfile.DeviceInfo.PRODUCT_HRM_PRO,
                    FitProfile.DeviceInfo.SOFTWARE_VERSION_HRM,
                    FitProfile.DeviceInfo.INDEX_HRM,
                    FitProfile.DeviceInfo.TYPE_ANTPLUS_HR,
                    FitProfile.DeviceInfo.SOURCE_ANTPLUS,
                ),
            )
        }
        if (hasCadence && sport.sport == FitSportValues.SPORT_CYCLING) {
            encoder.write(
                FitActivityDefinitions.DEVICE_INFO,
                listOf(
                    startFitSec,
                    serialNumber + 2L,
                    FitProfile.DeviceInfo.MANUFACTURER_GARMIN,
                    FitProfile.DeviceInfo.PRODUCT_CADENCE_2,
                    FitProfile.DeviceInfo.SOFTWARE_VERSION_CADENCE,
                    FitProfile.DeviceInfo.INDEX_CADENCE,
                    FitProfile.DeviceInfo.TYPE_ANTPLUS_BIKE_CADENCE,
                    FitProfile.DeviceInfo.SOURCE_ANTPLUS,
                ),
            )
        }
    }

    /** Timer start (start/resume) or stop_all (pause/auto pause/finish). */
    public fun addTimerEvent(timeMs: Long, isStart: Boolean) {
        val type = if (isStart) FitProfile.Event.TYPE_START else FitProfile.Event.TYPE_STOP_ALL
        encoder.write(FitActivityDefinitions.EVENT, listOf(fitTime(timeMs), FitProfile.Event.TIMER, type))
    }

    public fun addRecord(sample: RideSample) {
        encoder.write(
            FitActivityDefinitions.RECORD,
            listOf(
                fitTime(sample.timeMs),
                sample.latDeg?.let(::semicircles),
                sample.lonDeg?.let(::semicircles),
                sample.heartRateBpm?.toLong(),
                sample.cadenceRpm?.toLong(),
                scaled(sample.distanceM, FitProfile.DISTANCE_SCALE),
                sample.powerW?.toLong(),
                sample.temperatureC?.roundToLong(),
                sample.speedMps?.let { scaled(it, FitProfile.SPEED_SCALE) },
                sample.altitudeM?.let { scaled(it + FitProfile.ALTITUDE_OFFSET_M, FitProfile.ALTITUDE_SCALE) },
            ),
        )
    }

    public fun addLap(lap: Lap) {
        encoder.write(
            FitActivityDefinitions.LAP,
            listOf(
                fitTime(lap.endTimeMs),
                lap.index.toLong(),
                FitProfile.Event.LAP,
                FitProfile.Event.TYPE_STOP,
                fitTime(lap.startTimeMs),
                scaled((lap.endTimeMs - lap.startTimeMs).toDouble() / Units.MS_PER_SECOND, FitProfile.TIME_SCALE),
                scaled(lap.movingS.toDouble(), FitProfile.TIME_SCALE),
                scaled(lap.distanceM, FitProfile.DISTANCE_SCALE),
                lap.avgHeartRateBpm?.toLong(),
                lap.maxHeartRateBpm?.toLong(),
                lap.avgCadenceRpm?.toLong(),
                lap.avgPowerW?.toLong(),
                lap.maxPowerW?.toLong(),
                lap.ascentM.roundToLong(),
                if (lap.trigger ==
                    LapTrigger.DISTANCE
                ) {
                    FitProfile.Lap.TRIGGER_DISTANCE
                } else {
                    FitProfile.Lap.TRIGGER_MANUAL
                },
                scaled(lap.avgSpeedMps, FitProfile.SPEED_SCALE),
                scaled(lap.maxSpeedMps, FitProfile.SPEED_SCALE),
            ),
        )
        lapCount++
    }

    /** Writes session and activity and returns the complete file. [utcOffsetS] = local time − UTC. */
    public fun finish(totals: RideTotals, endTimeMs: Long, utcOffsetS: Long): ByteArray {
        writeSession(totals, endTimeMs)
        encoder.write(
            FitActivityDefinitions.ACTIVITY,
            listOf(
                fitTime(endTimeMs),
                scaled(totals.movingS.toDouble(), FitProfile.TIME_SCALE),
                1L,
                FitProfile.Activity.TYPE_MANUAL,
                FitProfile.Event.ACTIVITY,
                FitProfile.Event.TYPE_STOP,
                fitTime(endTimeMs) + utcOffsetS,
            ),
        )
        return encoder.toFile()
    }

    private fun writeSession(totals: RideTotals, endTimeMs: Long) {
        encoder.write(
            FitActivityDefinitions.SESSION,
            listOf(
                fitTime(endTimeMs),
                0L,
                FitProfile.Event.SESSION,
                FitProfile.Event.TYPE_STOP,
                fitTime(startTimeMs),
                sport.sport.toLong(),
                sport.subSport.toLong(),
                scaled(totals.elapsedS.toDouble(), FitProfile.TIME_SCALE),
                scaled(totals.movingS.toDouble(), FitProfile.TIME_SCALE),
                scaled(totals.distanceM, FitProfile.DISTANCE_SCALE),
                totals.calories?.toLong(),
                totals.avgHeartRateBpm?.toLong(),
                totals.maxHeartRateBpm?.toLong(),
                totals.avgCadenceRpm?.toLong(),
                totals.avgPowerW?.toLong(),
                totals.maxPowerW?.toLong(),
                totals.ascentM.roundToLong(),
                totals.descentM.roundToLong(),
                0L,
                lapCount.toLong(),
                totals.normalizedPowerW?.toLong(),
                scaled(totals.avgSpeedMps, FitProfile.SPEED_SCALE),
                scaled(totals.maxSpeedMps, FitProfile.SPEED_SCALE),
            ),
        )
    }

    public companion object {
        /** Unix ms → FIT timestamp (seconds since 1989-12-31). */
        public fun fitTime(unixMs: Long): Long = unixMs / Units.MS_PER_SECOND - FitProfile.FIT_EPOCH_OFFSET_S

        /** Degrees → FIT semicircles. */
        public fun semicircles(degrees: Double): Long = (degrees * FitProfile.SEMICIRCLES_PER_DEGREE).roundToLong()
            .coerceIn(Int.MIN_VALUE.toLong(), Int.MAX_VALUE.toLong())

        private fun scaled(value: Double, scale: Double): Long = (value * scale).roundToLong().coerceAtLeast(0)
    }
}
