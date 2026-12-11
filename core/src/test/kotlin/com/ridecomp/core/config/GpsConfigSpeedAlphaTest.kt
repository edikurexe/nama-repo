package com.ridecomp.core.config

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GpsConfigSpeedAlphaTest {
    @Test
    fun `null accuracy falls back to the fixed alpha`() {
        assertEquals(GpsConfig.SPEED_EMA_ALPHA, GpsConfig.speedAlphaFor(null), 1e-9)
    }

    @Test
    fun `accuracy at or better than the good threshold gives the max alpha`() {
        assertEquals(GpsConfig.SPEED_EMA_ALPHA_MAX, GpsConfig.speedAlphaFor(1.0), 1e-9)
        assertEquals(GpsConfig.SPEED_EMA_ALPHA_MAX, GpsConfig.speedAlphaFor(GpsConfig.SPEED_EMA_GOOD_ACCURACY_M), 1e-9)
    }

    @Test
    fun `accuracy at the rejection threshold gives the min alpha`() {
        assertEquals(GpsConfig.SPEED_EMA_ALPHA_MIN, GpsConfig.speedAlphaFor(GpsConfig.MAX_ACCURACY_M), 1e-9)
    }

    @Test
    fun `accuracy worse than the rejection threshold is clamped to the min alpha`() {
        assertEquals(GpsConfig.SPEED_EMA_ALPHA_MIN, GpsConfig.speedAlphaFor(GpsConfig.MAX_ACCURACY_M * 2), 1e-9)
    }

    @Test
    fun `mid accuracy is strictly between min and max`() {
        val mid = GpsConfig.speedAlphaFor((GpsConfig.SPEED_EMA_GOOD_ACCURACY_M + GpsConfig.MAX_ACCURACY_M) / 2)
        assertTrue(mid in GpsConfig.SPEED_EMA_ALPHA_MIN..GpsConfig.SPEED_EMA_ALPHA_MAX)
    }
}
