package com.ridecomp.core.model

/** Daily training reminder (Fase 16 §7), off until the rider opts in. One per app, not per profile. */
public data class TrainingReminderSettings(
    val isEnabled: Boolean = false,
    val hour: Int = DEFAULT_HOUR,
    val minute: Int = DEFAULT_MINUTE,
) {
    init {
        require(hour in 0..MAX_HOUR) { "hour must be 0..$MAX_HOUR" }
        require(minute in 0..MAX_MINUTE) { "minute must be 0..$MAX_MINUTE" }
    }

    public companion object {
        public const val DEFAULT_HOUR: Int = 7
        public const val DEFAULT_MINUTE: Int = 0
        private const val MAX_HOUR: Int = 23
        private const val MAX_MINUTE: Int = 59
    }
}
