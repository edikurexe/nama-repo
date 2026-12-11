package com.ridecomp.core.usecase

import com.ridecomp.core.engine.training.DailyPlan
import com.ridecomp.core.model.TrainingReminderSettings
import com.ridecomp.core.repository.ActivityProfileRepository
import com.ridecomp.core.repository.DailyPlanRepository
import com.ridecomp.core.repository.SettingsRepository
import com.ridecomp.core.source.TrainingReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

/** Reads the current reminder toggle+time (Fase 16 §7), for the Training screen. */
public class ObserveTrainingReminderUseCase(private val repository: SettingsRepository) {
    public operator fun invoke(): Flow<TrainingReminderSettings> = repository.observeTrainingReminder()
}

/** Turns the reminder on/off and/or changes its time; (re)schedules or cancels the alarm to match. */
public class SetTrainingReminderUseCase(
    private val repository: SettingsRepository,
    private val scheduler: TrainingReminderScheduler,
) {
    public suspend operator fun invoke(isEnabled: Boolean, hour: Int, minute: Int) {
        val settings = TrainingReminderSettings(isEnabled, hour, minute)
        repository.saveTrainingReminder(settings)
        if (isEnabled) scheduler.schedule(hour, minute) else scheduler.cancel()
    }
}

/** Today's plan for the active profile, to re-arm the alarm on app start if the reminder is still on. */
public class RearmTrainingReminderUseCase(
    private val repository: SettingsRepository,
    private val scheduler: TrainingReminderScheduler,
) {
    public suspend operator fun invoke() {
        val settings = repository.getTrainingReminder()
        if (settings.isEnabled) scheduler.schedule(settings.hour, settings.minute)
    }
}

/**
 * What the reminder notification should say (Fase 16 §7): today's day type/duration for the rider's
 * active activity profile; null when there is no active profile or no plan for today yet.
 */
public class GetTrainingReminderContentUseCase(
    private val activityProfiles: ActivityProfileRepository,
    private val dailyPlans: DailyPlanRepository,
    private val calendar: TrainingCalendar,
) {
    public suspend operator fun invoke(): DailyPlan? {
        val profileId = activityProfiles.observeLastUsedId().firstOrNull() ?: return null
        return dailyPlans.get(profileId, calendar.today())
    }
}
