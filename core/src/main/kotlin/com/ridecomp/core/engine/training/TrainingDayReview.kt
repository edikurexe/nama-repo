package com.ridecomp.core.engine.training

import java.time.LocalDate

/** How the actual ride compares to the day's plan (Fase 16 §5 "kartu review"). Not persisted. */
public enum class ComplianceStatus { ON_TARGET, LIGHTER, HEAVIER }

/** One-sentence takeaway; UI maps it to localized text, never built as a raw string here. */
public enum class ReviewInsight {
    REST_TAKEN,
    RODE_ON_REST_DAY,
    ON_TARGET,
    LIGHTER_THAN_PLAN,
    HEAVIER_THAN_PLAN,
    NO_RIDE_RECORDED,
}

/** Tunable tolerance for [TrainingDayReviewEngine] (Fase 16 §5). */
public object ReviewConfig {
    /** Below this fraction of the target duration counts as "lebih ringan dari rencana". */
    public const val LIGHTER_RATIO: Double = 0.8

    /** Above this fraction of the target duration counts as "lebih berat dari rencana". */
    public const val HEAVIER_RATIO: Double = 1.2
}

/** Plan vs actual for one activity profile's day (T16.4, computed on demand, not stored). */
public data class TrainingDayReview(
    val activityProfileId: Long,
    val date: LocalDate,
    val dayType: TrainingDayType,
    val targetDurationS: Int,
    val actualDurationS: Long,
    val status: ComplianceStatus,
    val insight: ReviewInsight,
)

/** Compares [DailyPlan] against the ride(s) actually recorded that day (Fase 16 §5). */
public object TrainingDayReviewEngine {
    public fun decide(dayType: TrainingDayType, targetDurationS: Int, actualDurationS: Long): ReviewDecision = when {
        dayType == TrainingDayType.REST && actualDurationS <= 0 ->
            ReviewDecision(ComplianceStatus.ON_TARGET, ReviewInsight.REST_TAKEN)
        dayType == TrainingDayType.REST ->
            ReviewDecision(ComplianceStatus.HEAVIER, ReviewInsight.RODE_ON_REST_DAY)
        actualDurationS <= 0 ->
            ReviewDecision(ComplianceStatus.LIGHTER, ReviewInsight.NO_RIDE_RECORDED)
        actualDurationS.toDouble() / targetDurationS < ReviewConfig.LIGHTER_RATIO ->
            ReviewDecision(ComplianceStatus.LIGHTER, ReviewInsight.LIGHTER_THAN_PLAN)
        actualDurationS.toDouble() / targetDurationS > ReviewConfig.HEAVIER_RATIO ->
            ReviewDecision(ComplianceStatus.HEAVIER, ReviewInsight.HEAVIER_THAN_PLAN)
        else ->
            ReviewDecision(ComplianceStatus.ON_TARGET, ReviewInsight.ON_TARGET)
    }
}

public data class ReviewDecision(val status: ComplianceStatus, val insight: ReviewInsight)
