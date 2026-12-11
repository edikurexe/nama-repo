package com.ridecomp.core.engine.recording

import com.ridecomp.core.config.NotificationProgressConfig
import com.ridecomp.core.model.RideStatus
import kotlin.test.Test
import kotlin.test.assertEquals

class NotificationProgressTest {
    @Test
    fun `zero moving time is zero progress`() {
        assertEquals(0, NotificationProgress.segmentProgress(0L, RideStatus.RECORDING))
    }

    @Test
    fun `half a segment is half progress`() {
        val half = NotificationProgressConfig.SEGMENT_DURATION_MS / 2
        assertEquals(50, NotificationProgress.segmentProgress(half, RideStatus.RECORDING))
    }

    @Test
    fun `exactly one segment wraps back to zero`() {
        val full = NotificationProgressConfig.SEGMENT_DURATION_MS
        assertEquals(0, NotificationProgress.segmentProgress(full, RideStatus.RECORDING))
    }

    @Test
    fun `past several segments still wraps correctly`() {
        val segment = NotificationProgressConfig.SEGMENT_DURATION_MS
        val threeAndAQuarter = segment * 3 + segment / 4
        assertEquals(25, NotificationProgress.segmentProgress(threeAndAQuarter, RideStatus.RECORDING))
    }

    @Test
    fun `paused and auto-paused follow the same moving-time fraction`() {
        val half = NotificationProgressConfig.SEGMENT_DURATION_MS / 2
        assertEquals(50, NotificationProgress.segmentProgress(half, RideStatus.PAUSED))
        assertEquals(50, NotificationProgress.segmentProgress(half, RideStatus.AUTO_PAUSED))
    }

    @Test
    fun `finished is always full regardless of moving time`() {
        assertEquals(100, NotificationProgress.segmentProgress(0L, RideStatus.FINISHED))
        assertEquals(100, NotificationProgress.segmentProgress(12_345L, RideStatus.FINISHED))
    }

    @Test
    fun `idle is always zero regardless of moving time`() {
        assertEquals(0, NotificationProgress.segmentProgress(999L, RideStatus.IDLE))
    }
}
