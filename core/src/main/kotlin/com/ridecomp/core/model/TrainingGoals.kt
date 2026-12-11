package com.ridecomp.core.model

/** The rider's training objective (Fase 16 §2); one active per activity profile. */
public enum class TrainingGoalType { ENDURANCE, PERFORMANCE, WEIGHT_LOSS, EVENT_PREP }

/**
 * Active training objective of an activity profile (`training_goals`, T16.1). [eventDate] is set only
 * for [TrainingGoalType.EVENT_PREP].
 */
public data class TrainingGoal(
    val activityProfileId: Long,
    val goal: TrainingGoalType,
    val eventDateEpochMs: Long? = null,
    val updatedAtMs: Long = 0,
) {
    init {
        require((goal == TrainingGoalType.EVENT_PREP) == (eventDateEpochMs != null)) {
            "eventDateEpochMs is required for EVENT_PREP and must be null otherwise"
        }
    }
}
