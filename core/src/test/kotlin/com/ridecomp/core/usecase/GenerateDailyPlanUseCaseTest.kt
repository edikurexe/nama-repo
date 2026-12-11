package com.ridecomp.core.usecase

import com.ridecomp.core.engine.training.DailyTraining
import com.ridecomp.core.engine.training.PlanReason
import com.ridecomp.core.engine.training.TrainingDayType
import com.ridecomp.core.model.ActivityKind
import com.ridecomp.core.model.ActivityProfile
import com.ridecomp.core.model.TrainingGoal
import com.ridecomp.core.model.TrainingGoalType
import com.ridecomp.core.testing.FakeActivityProfileRepository
import com.ridecomp.core.testing.FakeActivityRepository
import com.ridecomp.core.testing.FakeClock
import com.ridecomp.core.testing.FakeDailyPlanRepository
import com.ridecomp.core.testing.FakeTrainingGoalRepository
import com.ridecomp.core.testing.FakeTrainingRepository
import com.ridecomp.core.testing.TestDispatcherProvider
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest

class GenerateDailyPlanUseCaseTest {
    private val dispatcher = StandardTestDispatcher()

    /** A Wednesday, not the scheduled rest day. */
    private val clock =
        FakeClock(nowMs = LocalDate.of(2026, 12, 9).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
    private val calendar = TrainingCalendar(clock) { ZoneOffset.UTC }
    private val activities = FakeActivityRepository()
    private val training = FakeTrainingRepository(activities)
    private val profiles =
        FakeActivityProfileRepository(seed = listOf(ActivityProfile(id = 1, kind = ActivityKind.ROAD)))
    private val goals = FakeTrainingGoalRepository()
    private val dailyPlans = FakeDailyPlanRepository()
    private val useCase = GenerateDailyPlanUseCase(
        profiles,
        goals,
        training,
        dailyPlans,
        calendar,
        TestDispatcherProvider(dispatcher),
    )

    @Test
    fun `profiles without a goal are skipped`() = runTest(dispatcher) {
        useCase()

        assertNull(dailyPlans.get(1, calendar.today()))
    }

    @Test
    fun `a goal set profile gets today and tomorrow's plan`() = runTest(dispatcher) {
        goals.set(TrainingGoal(activityProfileId = 1, goal = TrainingGoalType.WEIGHT_LOSS))

        useCase()

        val today = dailyPlans.get(1, calendar.today())
        val tomorrow = dailyPlans.get(1, calendar.today().plusDays(1))
        assertEquals(TrainingDayType.EASY, today?.dayType)
        assertEquals(PlanReason.EASY_LOW_FORM, today?.reason)
        assertEquals(TrainingDayType.EASY, tomorrow?.dayType)
    }

    @Test
    fun `regenerating replaces the previous plan for the same day`() = runTest(dispatcher) {
        // Fresh form so WEIGHT_LOSS picks its own reason instead of the low-form branch.
        training.days.value = mapOf(calendar.today() to DailyTraining(calendar.today(), 0.0, 10.0, 0.0, 10.0))
        goals.set(TrainingGoal(activityProfileId = 1, goal = TrainingGoalType.ENDURANCE))

        useCase()
        goals.set(TrainingGoal(activityProfileId = 1, goal = TrainingGoalType.WEIGHT_LOSS))
        useCase()

        assertEquals(PlanReason.EASY_WEIGHT_LOSS, dailyPlans.get(1, calendar.today())?.reason)
    }
}
