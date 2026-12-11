package com.ridecomp.core.engine.training

import com.ridecomp.core.model.TrainingGoalType
import java.time.DayOfWeek
import java.time.LocalDate

/** The recommended training day type (Fase 16 §5/§6). */
public enum class TrainingDayType { REST, EASY, TEMPO, INTERVAL }

/** Why [DailyPlanEngine] picked a day type (storage value, never rename); UI maps it to localized text. */
public enum class PlanReason(public val storageValue: String) {
    REST_SCHEDULED("rest_scheduled"),
    REST_LOW_FORM("rest_low_form"),
    EASY_LOW_FORM("easy_low_form"),
    EASY_WEIGHT_LOSS("easy_weight_loss"),
    TEMPO_BUILD("tempo_build"),
    INTERVAL_FRESH("interval_fresh"),
    EVENT_TAPER("event_taper"),
    EVENT_BUILD("event_build"),
    ;

    public companion object {
        public fun fromStorage(value: String?): PlanReason? = entries.firstOrNull { it.storageValue == value }
    }
}

/** One day's recommendation for an activity profile (`daily_plans`, T16.1/T16.3). */
public data class DailyPlan(
    val activityProfileId: Long,
    val date: LocalDate,
    val dayType: TrainingDayType,
    val targetDurationS: Int,
    /** Null for a reason stored by a newer app version this one does not know (never dropped). */
    val reason: PlanReason?,
    val generatedAtMs: Long,
)

/** Tunable thresholds for [DailyPlanEngine] (Fase 16 §6, §10 "keputusan terbuka"). */
public object DailyPlanConfig {
    /** One mandatory rest day per week so the plan never schedules back-to-back hard weeks. */
    public val SCHEDULED_REST_DAY: DayOfWeek = DayOfWeek.MONDAY

    /** Window before an event-prep target date that tapers instead of building. */
    public const val TAPER_WEEKS: Long = 2
    public const val HISTORY_WEEKS: Long = 4

    /** Scales the session up for endurance/event-prep goals (progressive overload). */
    public const val GROWTH_FACTOR: Double = 1.1
    public const val TAPER_FACTOR: Double = 0.6

    /** Fallbacks when the rider has no ride history yet (first week of a new goal). */
    public const val DEFAULT_EASY_DURATION_S: Int = 30 * 60
    public const val DEFAULT_TEMPO_DURATION_S: Int = 45 * 60
    public const val DEFAULT_INTERVAL_DURATION_S: Int = 40 * 60

    public const val MIN_DURATION_S: Int = 10 * 60
    public const val MAX_DURATION_S: Int = 4 * 60 * 60
}

/**
 * Decides the training day type and target duration (12-FEATURE-SPECS §10.2 TSB + the active [TrainingGoal]),
 * reusing the existing CTL/ATL/TSB trend rather than a new load formula (Fase 16 §6). [tsbYesterday] is the
 * trend's last stored value (today's, when deciding tomorrow's preview too — it can change once today's
 * ride is in). [avgHistoryDurationS]: average ride duration of the last [DailyPlanConfig.HISTORY_WEEKS]
 * weeks, null with no history yet. [daysUntilEvent]: for `EVENT_PREP`, days from [date] to the target date.
 */
public object DailyPlanEngine {
    public fun decide(
        date: LocalDate,
        goal: TrainingGoalType,
        tsbYesterday: Double,
        avgHistoryDurationS: Int?,
        daysUntilEvent: Long?,
    ): DailyPlanDecision {
        val isTaper = goal == TrainingGoalType.EVENT_PREP &&
            daysUntilEvent != null &&
            daysUntilEvent in 0..(DailyPlanConfig.TAPER_WEEKS * TrainingConfig.DAYS_PER_WEEK)
        val (dayType, reason) = when {
            date.dayOfWeek == DailyPlanConfig.SCHEDULED_REST_DAY -> TrainingDayType.REST to PlanReason.REST_SCHEDULED
            tsbYesterday <= TrainingConfig.FORM_TIRED -> TrainingDayType.REST to PlanReason.REST_LOW_FORM
            isTaper -> TrainingDayType.EASY to PlanReason.EVENT_TAPER
            tsbYesterday < TrainingConfig.FORM_FRESH -> TrainingDayType.EASY to PlanReason.EASY_LOW_FORM
            goal == TrainingGoalType.PERFORMANCE -> TrainingDayType.INTERVAL to PlanReason.INTERVAL_FRESH
            goal == TrainingGoalType.WEIGHT_LOSS -> TrainingDayType.EASY to PlanReason.EASY_WEIGHT_LOSS
            goal == TrainingGoalType.EVENT_PREP -> TrainingDayType.TEMPO to PlanReason.EVENT_BUILD
            else -> TrainingDayType.TEMPO to PlanReason.TEMPO_BUILD
        }
        val durationS = if (dayType == TrainingDayType.REST) {
            0
        } else {
            targetDurationS(dayType, goal, avgHistoryDurationS, isTaper)
        }
        return DailyPlanDecision(dayType, reason, durationS)
    }

    private fun targetDurationS(
        dayType: TrainingDayType,
        goal: TrainingGoalType,
        avgHistoryDurationS: Int?,
        isTaper: Boolean,
    ): Int {
        val base = avgHistoryDurationS?.takeIf { it > 0 } ?: defaultDurationS(dayType)
        val scaled = when {
            isTaper -> base * DailyPlanConfig.TAPER_FACTOR
            goal == TrainingGoalType.ENDURANCE || goal == TrainingGoalType.EVENT_PREP ->
                base * DailyPlanConfig.GROWTH_FACTOR
            else -> base.toDouble()
        }
        return scaled.toInt().coerceIn(DailyPlanConfig.MIN_DURATION_S, DailyPlanConfig.MAX_DURATION_S)
    }

    private fun defaultDurationS(dayType: TrainingDayType): Int = when (dayType) {
        TrainingDayType.EASY -> DailyPlanConfig.DEFAULT_EASY_DURATION_S
        TrainingDayType.TEMPO -> DailyPlanConfig.DEFAULT_TEMPO_DURATION_S
        TrainingDayType.INTERVAL -> DailyPlanConfig.DEFAULT_INTERVAL_DURATION_S
        TrainingDayType.REST -> 0
    }
}

public data class DailyPlanDecision(val dayType: TrainingDayType, val reason: PlanReason, val targetDurationS: Int)
