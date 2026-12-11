package com.ridecomp.core.engine.recording

import com.ridecomp.core.engine.sensors.SensorSnapshot
import com.ridecomp.core.model.RiderProfile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SensorRideMetricsTest {
    private val profile = RiderProfile()
    private val snapshotNoPowerMeter = SensorSnapshot()

    @Test
    fun `onMovingSecond with null altitude falls back to the fixed air density`() {
        val withNull = SensorRideMetrics(profile, ageYears = 30)
            .onMovingSecond(snapshotNoPowerMeter, speedMps = 10.0, gradePercent = 0.0, altitudeM = null)
        val withSeaLevel = SensorRideMetrics(profile, ageYears = 30)
            .onMovingSecond(snapshotNoPowerMeter, speedMps = 10.0, gradePercent = 0.0, altitudeM = 0.0)
        assertEquals(withSeaLevel, withNull)
    }

    @Test
    fun `onMovingSecond with high altitude yields lower estimated power than sea level`() {
        val lowAlt = SensorRideMetrics(profile, ageYears = 30)
            .onMovingSecond(snapshotNoPowerMeter, speedMps = 10.0, gradePercent = 0.0, altitudeM = 0.0)
        val highAlt = SensorRideMetrics(profile, ageYears = 30)
            .onMovingSecond(snapshotNoPowerMeter, speedMps = 10.0, gradePercent = 0.0, altitudeM = 2000.0)
        assertTrue(requireNotNull(highAlt) < requireNotNull(lowAlt))
    }
}
