package com.ridecomp.core.usecase

import com.ridecomp.core.engine.training.DailyPlan
import com.ridecomp.core.engine.training.DailyPlanConfig
import com.ridecomp.core.engine.training.DailyPlanEngine
import com.ridecomp.core.repository.ActivityProfileRepository
import com.ridecomp.core.repository.DailyPlanRepository
import com.ridecomp.core.repository.TrainingGoalRepository
import com.ridecomp.core.repository.TrainingRepository
import com.ridecomp.core.source.DispatcherProvider
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * Regenerates today's and tomorrow's plan for every activity profile with an active [TrainingGoal]
 * (Fase 16 §6); tomorrow is a preview from today's TSB, so it can still change once today's ride is in.
 * Called from the same trigger as [RecomputeTrainingUseCase] (ride saved or deleted), not on a schedule
 * (BAT-05).
 */
public class GenerateDailyPlanUseCase(
    private val activityProfiles: ActivityProfileRepository,
    private val goals: TrainingGoalRepository,
    private val training: TrainingRepository,
    private val dailyPlans: DailyPlanRepository,
    private val calendar: TrainingCalendar,
    private val dispatchers: DispatcherProvider,
) {
    public suspend operator fun invoke() {
        val today = calendar.today()
        val tomorrow = today.plusDays(1)
        val sinceMs = calendar.startOfDayMs(today.minusWeeks(DailyPlanConfig.HISTORY_WEEKS))
        val totals = training.observeTotalsSince(sinceMs).first()
        val avgDurationS = if (totals.rides > 0) (totals.movingS / totals.rides).toInt() else null
        val tsbYesterday = training.latestDayBefore(tomorrow)?.tsb ?: 0.0

        activityProfiles.observeAll().first().forEach { profile ->
            val goal = goals.get(profile.id) ?: return@forEach
            val eventDate = goal.eventDateEpochMs?.let { calendar.dateOf(it) }
            withContext(dispatchers.default) {
                listOf(today, tomorrow).map { date ->
                    val daysUntilEvent = eventDate?.let { ChronoUnit.DAYS.between(date, it) }
                    date to DailyPlanEngine.decide(date, goal.goal, tsbYesterday, avgDurationS, daysUntilEvent)
                }
            }.forEach { (date, decision) ->
                dailyPlans.save(
                    DailyPlan(
                        activityProfileId = profile.id,
                        date = date,
                        dayType = decision.dayType,
                        targetDurationS = decision.targetDurationS,
                        reason = decision.reason,
                        generatedAtMs = calendar.nowMs(),
                    ),
                )
            }
        }
    }
}
