package com.ridecomp.core.usecase

import com.ridecomp.core.engine.training.DailyPlan
import com.ridecomp.core.engine.training.ReviewInsight
import com.ridecomp.core.engine.training.TrainingDayReview
import com.ridecomp.core.repository.DailyPlanRepository

/** Today's plan, tomorrow's preview and today's plan-vs-actual review for the Training screen (Fase 16 §5). */
public data class TrainingDashboard(
    val todayPlan: DailyPlan?,
    val tomorrowPlan: DailyPlan?,
    val review: TrainingDayReview?,
)

/**
 * Loads the data behind the Training screen's "Hari ini"/"Besok"/review cards for one activity profile.
 * [review] is shown only when the day is effectively settled (a ride was recorded, or it was a rest day
 * taken as planned) — not simply because the target duration was not reached yet.
 */
public class GetTrainingDashboardUseCase(
    private val dailyPlans: DailyPlanRepository,
    private val reviewTrainingDay: ReviewTrainingDayUseCase,
    private val calendar: TrainingCalendar,
) {
    public suspend operator fun invoke(activityProfileId: Long): TrainingDashboard {
        val today = calendar.today()
        val todayPlan = dailyPlans.get(activityProfileId, today)
        val tomorrowPlan = dailyPlans.get(activityProfileId, today.plusDays(1))
        val review = reviewTrainingDay(activityProfileId, today)
            ?.takeIf { it.insight != ReviewInsight.NO_RIDE_RECORDED }
        return TrainingDashboard(todayPlan, tomorrowPlan, review)
    }
}
