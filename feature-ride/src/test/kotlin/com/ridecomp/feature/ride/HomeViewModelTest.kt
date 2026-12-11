package com.ridecomp.feature.ride

import app.cash.turbine.test
import com.ridecomp.core.engine.recording.LiveRide
import com.ridecomp.core.engine.training.DailyPlan
import com.ridecomp.core.engine.training.PlanReason
import com.ridecomp.core.engine.training.TrainingDayType
import com.ridecomp.core.engine.update.AppRelease
import com.ridecomp.core.model.RideStatus
import com.ridecomp.core.model.TrainingGoal
import com.ridecomp.core.model.TrainingGoalType
import com.ridecomp.core.repository.NewActivity
import com.ridecomp.core.testing.FakeActivityProfileRepository
import com.ridecomp.core.testing.FakeActivityRepository
import com.ridecomp.core.testing.FakeAppInfoSource
import com.ridecomp.core.testing.FakeBackupStateRepository
import com.ridecomp.core.testing.FakeBatteryLevelSource
import com.ridecomp.core.testing.FakeClock
import com.ridecomp.core.testing.FakeDailyPlanRepository
import com.ridecomp.core.testing.FakeLocationSource
import com.ridecomp.core.testing.FakeReleaseSource
import com.ridecomp.core.testing.FakeRideController
import com.ridecomp.core.testing.FakeSensorRepository
import com.ridecomp.core.testing.FakeSettingsRepository
import com.ridecomp.core.testing.FakeTrainingGoalRepository
import com.ridecomp.core.testing.FakeUpdateRepository
import com.ridecomp.core.usecase.CheckForUpdateUseCase
import com.ridecomp.core.usecase.CheckGpsAvailabilityUseCase
import com.ridecomp.core.usecase.DismissUpdateUseCase
import com.ridecomp.core.usecase.GetRecoverableRideUseCase
import com.ridecomp.core.usecase.GetTrainingDashboardUseCase
import com.ridecomp.core.usecase.HandleRecoveredRideUseCase
import com.ridecomp.core.usecase.ObserveAvailableUpdateUseCase
import com.ridecomp.core.usecase.ObserveBackupReminderUseCase
import com.ridecomp.core.usecase.ObserveHistoryPageUseCase
import com.ridecomp.core.usecase.ObserveLiveRideUseCase
import com.ridecomp.core.usecase.ObserveProfileChoiceUseCase
import com.ridecomp.core.usecase.ObserveRideSettingsUseCase
import com.ridecomp.core.usecase.ObserveSavedSensorsUseCase
import com.ridecomp.core.usecase.ObserveTrainingGoalUseCase
import com.ridecomp.core.usecase.ReadBatteryUseCase
import com.ridecomp.core.usecase.RecoveryChoice
import com.ridecomp.core.usecase.ReviewTrainingDayUseCase
import com.ridecomp.core.usecase.SnoozeBackupReminderUseCase
import com.ridecomp.core.usecase.TrainingCalendar
import com.ridecomp.feature.ride.viewmodel.HomeDeviceUseCases
import com.ridecomp.feature.ride.viewmodel.HomeEffect
import com.ridecomp.feature.ride.viewmodel.HomeTrainingUseCases
import com.ridecomp.feature.ride.viewmodel.HomeUiEvent
import com.ridecomp.feature.ride.viewmodel.HomeUpdateUseCases
import com.ridecomp.feature.ride.viewmodel.HomeUseCases
import com.ridecomp.feature.ride.viewmodel.HomeViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val controller = FakeRideController()
    private val repository = FakeActivityRepository()
    private val settings = FakeSettingsRepository()
    private val profiles = FakeActivityProfileRepository()
    private val backupState = FakeBackupStateRepository()
    private val updates = FakeUpdateRepository()
    private val releases = FakeReleaseSource()
    private val goals = FakeTrainingGoalRepository()
    private val dailyPlans = FakeDailyPlanRepository()
    private val trainingCalendar = TrainingCalendar(FakeClock())

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun homeViewModel() = HomeViewModel(
        HomeUseCases(
            GetRecoverableRideUseCase(repository),
            HandleRecoveredRideUseCase(controller, repository),
            ObserveHistoryPageUseCase(repository),
            ObserveLiveRideUseCase(controller),
            ObserveRideSettingsUseCase(settings),
            ObserveBackupReminderUseCase(backupState, repository, FakeClock()),
            SnoozeBackupReminderUseCase(backupState, FakeClock()),
            HomeDeviceUseCases(
                ReadBatteryUseCase(FakeBatteryLevelSource()),
                ObserveSavedSensorsUseCase(FakeSensorRepository()),
                CheckGpsAvailabilityUseCase(FakeLocationSource()),
            ),
            HomeTrainingUseCases(
                ObserveProfileChoiceUseCase(profiles),
                ObserveTrainingGoalUseCase(goals),
                GetTrainingDashboardUseCase(
                    dailyPlans,
                    ReviewTrainingDayUseCase(repository, dailyPlans, trainingCalendar),
                    trainingCalendar,
                ),
            ),
            HomeUpdateUseCases(
                CheckForUpdateUseCase(updates, releases, FakeAppInfoSource("0.9.1"), FakeClock()),
                ObserveAvailableUpdateUseCase(updates, FakeAppInfoSource("0.9.1")),
                DismissUpdateUseCase(updates),
            ),
            emptyHomeMapUseCases(controller),
        ),
    )

    @Test
    fun `home checks for a new version once, opens its page and can put it off`() = runTest {
        releases.release = AppRelease("0.9.2", UPDATE_PAGE)
        val viewModel = homeViewModel()
        assertEquals("0.9.2", viewModel.uiState.value.update?.version)
        assertEquals(1, releases.requests)

        viewModel.effects.test {
            viewModel.onEvent(HomeUiEvent.OpenUpdate)
            assertEquals(HomeEffect.OpenUrl(UPDATE_PAGE), awaitItem())
        }
        viewModel.onEvent(HomeUiEvent.DismissUpdate)
        assertEquals(null, viewModel.uiState.value.update)
        homeViewModel()
        assertEquals(1, releases.requests)
    }

    @Test
    fun `home offers recovery for an unfinished ride and resumes it`() = runTest {
        val id = repository.create(NewActivity("u", "Ride", 0))
        val viewModel = homeViewModel()
        assertEquals(id, viewModel.uiState.value.recoverable?.id)

        viewModel.effects.test {
            viewModel.onEvent(HomeUiEvent.Recover(RecoveryChoice.RESUME))
            assertEquals(HomeEffect.OpenRide, awaitItem())
        }
        assertEquals(listOf("RESUME:$id"), controller.commands)
        assertNull(viewModel.uiState.value.recoverable)
    }

    @Test
    fun `the ride currently recorded is never offered for recovery`() = runTest {
        repository.create(NewActivity("u", "Ride", 0))
        controller.live.value = LiveRide(status = RideStatus.RECORDING)

        val viewModel = homeViewModel()

        assertNull(viewModel.uiState.value.recoverable)
        assertTrue(viewModel.uiState.value.isRideInProgress)
    }

    @Test
    fun `home has no training goal until one is set for the active profile`() = runTest {
        val viewModel = homeViewModel()
        assertNull(viewModel.uiState.value.trainingGoal)
        assertNull(viewModel.uiState.value.trainingDashboard)
    }

    @Test
    fun `home shows today's recommendation once a goal and plan exist`() = runTest {
        val profileId = profiles.get(1)?.id ?: error("seed profile missing")
        goals.set(TrainingGoal(profileId, TrainingGoalType.ENDURANCE))
        val today = trainingCalendar.today()
        dailyPlans.save(
            DailyPlan(
                activityProfileId = profileId,
                date = today,
                dayType = TrainingDayType.EASY,
                targetDurationS = 1_800,
                reason = PlanReason.EASY_LOW_FORM,
                generatedAtMs = 0,
            ),
        )

        val viewModel = homeViewModel()

        assertEquals(TrainingGoalType.ENDURANCE, viewModel.uiState.value.trainingGoal?.goal)
        assertEquals(TrainingDayType.EASY, viewModel.uiState.value.trainingDashboard?.todayPlan?.dayType)
    }

    private companion object {
        const val UPDATE_PAGE = "https://github.com/edikurexe/nama-repo/releases/tag/v0.9.2"
    }
}
