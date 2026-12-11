package com.ridecomp.feature.training

import com.ridecomp.core.engine.training.LoadMethod
import com.ridecomp.core.engine.training.RideLoad
import com.ridecomp.core.model.Activity
import com.ridecomp.core.model.ActivityStatus
import com.ridecomp.core.model.RideSample
import com.ridecomp.core.model.RideTotals
import com.ridecomp.core.model.RiderProfile
import com.ridecomp.core.model.TrainingGoalType
import com.ridecomp.core.testing.FakeActivityProfileRepository
import com.ridecomp.core.testing.FakeActivityRepository
import com.ridecomp.core.testing.FakeClock
import com.ridecomp.core.testing.FakeDailyPlanRepository
import com.ridecomp.core.testing.FakeProfileRepository
import com.ridecomp.core.testing.FakeSettingsRepository
import com.ridecomp.core.testing.FakeTrainingGoalRepository
import com.ridecomp.core.testing.FakeTrainingPlanRepository
import com.ridecomp.core.testing.FakeTrainingReminderScheduler
import com.ridecomp.core.testing.FakeTrainingRepository
import com.ridecomp.core.testing.TestDispatcherProvider
import com.ridecomp.core.usecase.ExtendTrainingToTodayUseCase
import com.ridecomp.core.usecase.GenerateDailyPlanUseCase
import com.ridecomp.core.usecase.GetTrainingDashboardUseCase
import com.ridecomp.core.usecase.LoadWeekZonesUseCase
import com.ridecomp.core.usecase.ObserveActivePlanUseCase
import com.ridecomp.core.usecase.ObserveProfileChoiceUseCase
import com.ridecomp.core.usecase.ObserveRideSettingsUseCase
import com.ridecomp.core.usecase.ObserveTrainingGoalUseCase
import com.ridecomp.core.usecase.ObserveTrainingReminderUseCase
import com.ridecomp.core.usecase.ObserveTrainingUseCase
import com.ridecomp.core.usecase.ReadRideTrackUseCase
import com.ridecomp.core.usecase.RecomputeTrainingUseCase
import com.ridecomp.core.usecase.ReviewTrainingDayUseCase
import com.ridecomp.core.usecase.SetTrainingGoalUseCase
import com.ridecomp.core.usecase.SetTrainingReminderUseCase
import com.ridecomp.core.usecase.TrainingCalendar
import com.ridecomp.feature.training.viewmodel.TrainingCoachUseCases
import com.ridecomp.feature.training.viewmodel.TrainingUiEvent
import com.ridecomp.feature.training.viewmodel.TrainingViewModel
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class TrainingViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val dispatchers = TestDispatcherProvider(dispatcher)
    private val activities = FakeActivityRepository()
    private val training = FakeTrainingRepository(activities)
    private val today = LocalDate.of(2026, 11, 12)
    private val clock = FakeClock(nowMs = today.atTime(18, 0).toInstant(ZoneOffset.UTC).toEpochMilli())
    private val calendar = TrainingCalendar(clock) { ZoneOffset.UTC }
    private val profiles = FakeProfileRepository(RiderProfile(hrMaxBpm = 200))
    private val activityProfiles = FakeActivityProfileRepository()
    private val goals = FakeTrainingGoalRepository()
    private val dailyPlans = FakeDailyPlanRepository()
    private val settings = FakeSettingsRepository()
    private val scheduler = FakeTrainingReminderScheduler()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = TrainingViewModel(
        ObserveTrainingUseCase(training, calendar),
        LoadWeekZonesUseCase(
            training,
            ReadRideTrackUseCase(activities, dispatchers),
            profiles,
            calendar,
            clock,
            dispatchers,
        ),
        ObserveRideSettingsUseCase(settings),
        ExtendTrainingToTodayUseCase(RecomputeTrainingUseCase(training, calendar, dispatchers), calendar),
        ObserveActivePlanUseCase(FakeTrainingPlanRepository(), calendar),
        TrainingCoachUseCases(
            ObserveProfileChoiceUseCase(activityProfiles),
            ObserveTrainingGoalUseCase(goals),
            GetTrainingDashboardUseCase(
                dailyPlans,
                ReviewTrainingDayUseCase(activities, dailyPlans, calendar),
                calendar,
            ),
            SetTrainingGoalUseCase(goals, clock),
            GenerateDailyPlanUseCase(activityProfiles, goals, training, dailyPlans, calendar, dispatchers),
            ObserveTrainingReminderUseCase(settings),
            SetTrainingReminderUseCase(settings, scheduler),
        ),
    )

    @Test
    fun `without any load the tab shows how to get one`() {
        assertFalse(viewModel().uiState.value.hasLoad)
    }

    @Test
    fun `without a goal the state has none`() {
        assertEquals(null, viewModel().uiState.value.goal)
    }

    @Test
    fun `setting a goal through the event updates the state`() = runTest(dispatcher) {
        val vm = viewModel()
        val profileId = requireNotNull(vm.uiState.value.activeProfileId)

        vm.onEvent(TrainingUiEvent.SetGoal(TrainingGoalType.ENDURANCE, null))

        assertEquals(TrainingGoalType.ENDURANCE, vm.uiState.value.goal?.goal)
        assertEquals(profileId, vm.uiState.value.goal?.activityProfileId)
    }

    @Test
    fun `setting a goal generates today's plan right away, not only after the next ride`() = runTest(dispatcher) {
        val vm = viewModel()

        vm.onEvent(TrainingUiEvent.SetGoal(TrainingGoalType.ENDURANCE, null))

        assertEquals(today, vm.uiState.value.todayPlan?.date)
    }

    @Test
    fun `setting the reminder through the event saves it and schedules the alarm`() = runTest(dispatcher) {
        val vm = viewModel()

        vm.onEvent(TrainingUiEvent.SetReminder(isEnabled = true, hour = 6, minute = 30))

        assertEquals(true, vm.uiState.value.reminder.isEnabled)
        assertEquals(6 to 30, scheduler.scheduledAt)
    }

    @Test
    fun `a ride with heart rate this week fills the cards and the zones`() = runTest(dispatcher) {
        val startedAtMs = today.atTime(7, 0).toInstant(ZoneOffset.UTC).toEpochMilli()
        activities.put(
            Activity(
                1,
                "u1",
                "Pagi",
                ActivityStatus.FINISHED,
                startedAtMs,
                null,
                RideTotals(distanceM = 20_000.0),
                startedAtMs,
            ),
        )
        activities.samples[1] = (0 until 600).map { RideSample(timeMs = startedAtMs + it * 1_000L, heartRateBpm = 150) }
            .toMutableList()
        training.setRideLoad(1, RideLoad(40.0, LoadMethod.HEART_RATE, null))
        RecomputeTrainingUseCase(training, calendar, dispatchers)(startedAtMs)

        val state = viewModel().uiState.value

        assertTrue(state.hasLoad)
        assertEquals(1, state.overview?.week?.rides)
        assertEquals(listOf(0L, 0L, 600L, 0L, 0L), state.zonesS)
    }
}
