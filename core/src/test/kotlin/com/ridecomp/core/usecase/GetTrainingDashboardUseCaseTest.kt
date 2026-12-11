package com.ridecomp.core.usecase

import com.ridecomp.core.engine.training.DailyPlan
import com.ridecomp.core.engine.training.PlanReason
import com.ridecomp.core.engine.training.TrainingDayType
import com.ridecomp.core.model.Activity
import com.ridecomp.core.model.ActivityStatus
import com.ridecomp.core.model.RideTotals
import com.ridecomp.core.testing.FakeActivityRepository
import com.ridecomp.core.testing.FakeClock
import com.ridecomp.core.testing.FakeDailyPlanRepository
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class GetTrainingDashboardUseCaseTest {
    private val today = LocalDate.of(2026, 12, 9)
    private val clock = FakeClock(nowMs = today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
    private val calendar = TrainingCalendar(clock) { ZoneOffset.UTC }
    private val activities = FakeActivityRepository()
    private val dailyPlans = FakeDailyPlanRepository()
    private val useCase = GetTrainingDashboardUseCase(
        dailyPlans,
        ReviewTrainingDayUseCase(activities, dailyPlans, calendar),
        calendar,
    )

    @Test
    fun `no plans means an empty dashboard`() = runTest {
        val dashboard = useCase(activityProfileId = 1)

        assertNull(dashboard.todayPlan)
        assertNull(dashboard.tomorrowPlan)
        assertNull(dashboard.review)
    }

    @Test
    fun `today and tomorrow plans are returned, review hidden without a settled day`() = runTest {
        dailyPlans.save(plan(today, TrainingDayType.TEMPO))
        dailyPlans.save(plan(today.plusDays(1), TrainingDayType.EASY))

        val dashboard = useCase(activityProfileId = 1)

        assertEquals(TrainingDayType.TEMPO, dashboard.todayPlan?.dayType)
        assertEquals(TrainingDayType.EASY, dashboard.tomorrowPlan?.dayType)
        assertNull(dashboard.review)
    }

    @Test
    fun `review appears once today's ride is recorded`() = runTest {
        dailyPlans.save(plan(today, TrainingDayType.TEMPO))
        activities.put(
            Activity(
                id = 1,
                uuid = "ride-1",
                name = "Ride",
                status = ActivityStatus.FINISHED,
                startedAtMs = calendar.startOfDayMs(today) + 3_600_000,
                endedAtMs = calendar.startOfDayMs(today) + 3_600_000 + 1_800_000,
                totals = RideTotals(movingS = 1_800),
                lastCheckpointAtMs = calendar.startOfDayMs(today),
                profileId = 1,
            ),
        )

        val dashboard = useCase(activityProfileId = 1)

        assertEquals(1_800L, dashboard.review?.actualDurationS)
    }

    private fun plan(date: LocalDate, dayType: TrainingDayType) = DailyPlan(
        activityProfileId = 1,
        date = date,
        dayType = dayType,
        targetDurationS = 1_800,
        reason = PlanReason.TEMPO_BUILD,
        generatedAtMs = clock.nowMs(),
    )
}
