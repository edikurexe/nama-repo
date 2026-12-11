package com.ridecomp.core.engine.recording

import com.ridecomp.core.config.NotificationProgressConfig
import com.ridecomp.core.model.RideStatus

/** Generic recording progress for the "Live Update" notification bar (Fase 17, D-172). */
public object NotificationProgress {
    /**
     * Fraction of [NotificationProgressConfig.PROGRESS_MAX] of the current moving-time segment: the bar
     * fills once per [NotificationProgressConfig.SEGMENT_DURATION_MS] and wraps, so it stays meaningful on
     * a long ride. Not tied to a planned route or training target (works with neither active).
     */
    public fun segmentProgress(movingMs: Long, status: RideStatus): Int = when (status) {
        RideStatus.FINISHED -> NotificationProgressConfig.PROGRESS_MAX
        RideStatus.IDLE -> 0
        else -> {
            val segmentMs = NotificationProgressConfig.SEGMENT_DURATION_MS
            val intoSegmentMs = movingMs % segmentMs
            (intoSegmentMs * NotificationProgressConfig.PROGRESS_MAX / segmentMs).toInt()
        }
    }
}
