package com.ridecomp.core.usecase

import com.ridecomp.core.model.TrainingReminderSettings
import com.ridecomp.core.testing.FakeSettingsRepository
import com.ridecomp.core.testing.FakeTrainingReminderScheduler
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class TrainingReminderUseCasesTest {
    private val repository = FakeSettingsRepository()
    private val scheduler = FakeTrainingReminderScheduler()
    private val setReminder = SetTrainingReminderUseCase(repository, scheduler)

    @Test
    fun `enabling saves settings and schedules the alarm`() = runTest {
        setReminder(isEnabled = true, hour = 6, minute = 30)

        assertEquals(
            TrainingReminderSettings(isEnabled = true, hour = 6, minute = 30),
            repository.getTrainingReminder(),
        )
        assertEquals(6 to 30, scheduler.scheduledAt)
    }

    @Test
    fun `disabling cancels the alarm`() = runTest {
        setReminder(isEnabled = true, hour = 6, minute = 30)

        setReminder(isEnabled = false, hour = 6, minute = 30)

        assertNull(scheduler.scheduledAt)
        assertEquals(false, repository.getTrainingReminder().isEnabled)
    }

    @Test
    fun `rearm reschedules only when still enabled`() = runTest {
        val rearm = RearmTrainingReminderUseCase(repository, scheduler)
        rearm()
        assertNull(scheduler.scheduledAt)

        setReminder(isEnabled = true, hour = 7, minute = 0)
        scheduler.cancel()

        rearm()

        assertEquals(7 to 0, scheduler.scheduledAt)
    }
}
