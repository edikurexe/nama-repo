package com.ridecomp.core.usecase

import com.ridecomp.core.engine.training.ComplianceStatus
import com.ridecomp.core.engine.training.DailyPlan
import com.ridecomp.core.engine.training.PlanReason
import com.ridecomp.core.engine.training.ReviewInsight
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

class ReviewTrainingDayUseCaseTest {
    private val date = LocalDate.of(2026, 12, 9)
    private val clock = FakeClock(nowMs = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
    private val calendar = TrainingCalendar(clock) { ZoneOffset.UTC }
    private val activities = FakeActivityRepository()
    private val dailyPlans = FakeDailyPlanRepository()
    private val useCase = ReviewTrainingDayUseCase(activities, dailyPlans, calendar)

    @Test
    fun `no plan for the day means no review`() = runTest {
        assertNull(useCase(activityProfileId = 1, date))
    }

    @Test
    fun `a ride matching the target is on target`() = runTest {
        dailyPlans.save(
            DailyPlan(
                activityProfileId = 1,
                date = date,
                dayType = TrainingDayType.TEMPO,
                targetDurationS = 1_800,
                reason = PlanReason.TEMPO_BUILD,
                generatedAtMs = clock.nowMs(),
            ),
        )
        activities.put(finishedRide(profileId = 1, movingS = 1_800))

        val review = useCase(activityProfileId = 1, date)

        assertEquals(ComplianceStatus.ON_TARGET, review?.status)
        assertEquals(ReviewInsight.ON_TARGET, review?.insight)
        assertEquals(1_800L, review?.actualDurationS)
    }

    @Test
    fun `rides from another profile on the same day are ignored`() = runTest {
        dailyPlans.save(
            DailyPlan(
                activityProfileId = 1,
                date = date,
                dayType = TrainingDayType.EASY,
                targetDurationS = 1_800,
                reason = PlanReason.EASY_LOW_FORM,
                generatedAtMs = clock.nowMs(),
            ),
        )
        activities.put(finishedRide(profileId = 2, movingS = 1_800))

        val review = useCase(activityProfileId = 1, date)

        assertEquals(ComplianceStatus.LIGHTER, review?.status)
        assertEquals(ReviewInsight.NO_RIDE_RECORDED, review?.insight)
    }

    private fun finishedRide(profileId: Long, movingS: Long) = Activity(
        id = activities.all().size + 1L,
        uuid = "ride-$profileId",
        name = "Ride",
        status = ActivityStatus.FINISHED,
        startedAtMs = calendar.startOfDayMs(date) + 3_600_000,
        endedAtMs = calendar.startOfDayMs(date) + 3_600_000 + movingS * 1_000,
        totals = RideTotals(movingS = movingS),
        lastCheckpointAtMs = calendar.startOfDayMs(date),
        profileId = profileId,
    )
}
