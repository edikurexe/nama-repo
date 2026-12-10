package com.ridecomp.core.engine.metrics

import com.ridecomp.core.model.Lap
import com.ridecomp.core.model.LapTrigger
import com.ridecomp.core.model.RideSample
import com.ridecomp.core.model.RideTotals
import com.ridecomp.core.repository.NewActivity
import com.ridecomp.core.source.DemLookupError
import com.ridecomp.core.testing.FakeActivityRepository
import com.ridecomp.core.testing.FakeClock
import com.ridecomp.core.testing.FakeElevationDemSource
import com.ridecomp.core.testing.FakePressureSource
import com.ridecomp.core.testing.FakeSettingsRepository
import com.ridecomp.core.testing.TestDispatcherProvider
import com.ridecomp.core.usecase.AutoCorrectElevationUseCase
import com.ridecomp.core.usecase.CorrectActivityElevationUseCase
import com.ridecomp.core.usecase.ElevationCorrectionError
import com.ridecomp.core.usecase.HasBarometerUseCase
import com.ridecomp.core.util.Outcome
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class DemElevationCorrectorTest {
    @Test
    fun `selectAnchors spaces points and keeps endpoints within maxPoints`() {
        val raw = (0..500).map { i -> DemAnchor(distanceM = i * 10.0, latDeg = -7.0 + i * 0.0001, lonDeg = 110.0) }

        val anchors = DemElevationCorrector.selectAnchors(raw, spacingM = 50.0, maxPoints = 50)

        assertEquals(raw.first(), anchors.first())
        assertEquals(raw.last(), anchors.last())
        assertTrue(anchors.size <= 50, "anchors size was ${anchors.size}")
    }

    @Test
    fun `interpolate linearly maps elevation by distance`() {
        val resolved = listOf(
            ResolvedDemPoint(0.0, 100.0),
            ResolvedDemPoint(100.0, 110.0),
            ResolvedDemPoint(300.0, 90.0),
        )

        assertEquals(100.0, DemElevationCorrector.interpolate(-10.0, resolved))
        assertEquals(105.0, DemElevationCorrector.interpolate(50.0, resolved))
        assertEquals(100.0, DemElevationCorrector.interpolate(200.0, resolved))
        assertEquals(90.0, DemElevationCorrector.interpolate(500.0, resolved))
    }

    @Test
    fun `computeTotals ignores jitter below hysteresis and counts climbs and descents`() {
        val profile = listOf(100.0, 101.5, 99.0, 102.0, 120.0, 121.0, 105.0)

        val totals = DemElevationCorrector.computeTotals(profile, hysteresisM = 3.0)

        assertEquals(20.0, totals.ascentM, absoluteTolerance = 1e-6)
        assertEquals(15.0, totals.descentM, absoluteTolerance = 1e-6)
    }

    @Test
    fun `use case replaces noisy gps altitudes with dem data and updates totals and laps`() = runTest {
        val repo = FakeActivityRepository()
        val dem = FakeElevationDemSource(
            elevationOf = { point ->
                // Climb 0 -> 40 m over the ride latitude span.
                val progress = ((point.latDeg - (-7.0)) / 0.01).coerceIn(0.0, 1.0)
                100.0 + progress * 40.0
            },
        )
        val useCase = CorrectActivityElevationUseCase(repo, dem, TestDispatcherProvider(UnconfinedTestDispatcher()))
        val id = repo.create(NewActivity("u1", "Morning ride", FakeClock.DEFAULT_START_MS))
        repo.finish(
            id,
            "Morning ride",
            RideTotals(distanceM = 1_000.0, movingS = 100, ascentM = 698.0, descentM = 640.0),
            FakeClock.DEFAULT_START_MS + 100_000L,
        )
        repo.appendSamples(
            id,
            (0..100).map { s ->
                RideSample(
                    timeMs = FakeClock.DEFAULT_START_MS + s * 1_000L,
                    latDeg = -7.0 + s * 0.0001,
                    lonDeg = 110.0,
                    altitudeM = 50.0 + (s % 5) * 40.0,
                    distanceM = s * 10.0,
                )
            },
        )
        repo.saveLap(
            id,
            Lap(
                index = 0,
                startTimeMs = FakeClock.DEFAULT_START_MS,
                endTimeMs = FakeClock.DEFAULT_START_MS + 100_000L,
                distanceM = 1_000.0,
                movingS = 100,
                avgSpeedMps = 10.0,
                maxSpeedMps = 12.0,
                ascentM = 698.0,
                trigger = LapTrigger.MANUAL,
            ),
        )

        val result = assertIs<Outcome.Success<*>>(useCase(id))
        val updated = requireNotNull(repo.get(id))
        assertEquals(40.0, updated.totals.ascentM, absoluteTolerance = 2.0)
        assertEquals(0.0, updated.totals.descentM, absoluteTolerance = 0.1)
        assertEquals(40.0, repo.getLaps(id).single().ascentM, absoluteTolerance = 3.0)
        val samples = repo.getSamples(id, Long.MIN_VALUE, 200)
        assertEquals(100.0, requireNotNull(samples.first().altitudeM), absoluteTolerance = 0.5)
        assertEquals(140.0, requireNotNull(samples.last().altitudeM), absoluteTolerance = 0.5)
        assertTrue(result.value != null)
    }

    @Test
    fun `use case returns error without modifying ride when dem lookup fails`() = runTest {
        val repo = FakeActivityRepository()
        val dem = FakeElevationDemSource(error = DemLookupError.OFFLINE)
        val useCase = CorrectActivityElevationUseCase(repo, dem, TestDispatcherProvider(UnconfinedTestDispatcher()))
        val id = repo.create(NewActivity("u2", "Ride", FakeClock.DEFAULT_START_MS))
        repo.finish(
            id,
            "Ride",
            RideTotals(distanceM = 500.0, movingS = 50, ascentM = 123.0),
            FakeClock.DEFAULT_START_MS + 50_000L,
        )
        repo.appendSamples(
            id,
            (0..10).map { i ->
                RideSample(
                    timeMs = i * 5_000L,
                    latDeg = -7.0 + i * 0.0005,
                    lonDeg = 110.0,
                    altitudeM = 100.0,
                    distanceM = i * 50.0,
                )
            },
        )

        val result = useCase(id)

        assertEquals(Outcome.Failure(ElevationCorrectionError.OFFLINE), result)
        assertEquals(123.0, repo.get(id)?.totals?.ascentM)
    }

    @Test
    fun `use case reports missing gps track for indoor rides`() = runTest {
        val repo = FakeActivityRepository()
        val useCase = CorrectActivityElevationUseCase(
            repo,
            FakeElevationDemSource(),
            TestDispatcherProvider(UnconfinedTestDispatcher()),
        )
        val id = repo.create(NewActivity("u3", "Indoor", FakeClock.DEFAULT_START_MS))
        repo.finish(id, "Indoor", RideTotals(distanceM = 5_000.0, movingS = 600), FakeClock.DEFAULT_START_MS + 600_000L)
        repo.appendSamples(id, listOf(RideSample(timeMs = 1_000L, distanceM = 10.0)))

        assertEquals(Outcome.Failure(ElevationCorrectionError.NO_GPS_TRACK), useCase(id))
    }

    @Test
    fun `auto dem correction runs once on phones without barometer and skips phones with barometer`() = runTest {
        val repo = FakeActivityRepository()
        val dem = FakeElevationDemSource().apply { elevationOf = { 50.0 } }
        val settings = FakeSettingsRepository()
        val correct = CorrectActivityElevationUseCase(repo, dem, TestDispatcherProvider(UnconfinedTestDispatcher()))
        val id = repo.create(NewActivity("u4", "Old Phone Ride", FakeClock.DEFAULT_START_MS))
        repo.finish(
            id,
            "Old Phone Ride",
            RideTotals(distanceM = 1_000.0, movingS = 200, ascentM = 400.0),
            FakeClock.DEFAULT_START_MS + 200_000L,
        )
        repo.appendSamples(
            id,
            (0..10).map { i ->
                RideSample(
                    timeMs = i * 5_000L,
                    latDeg = -7.0 + i * 0.0005,
                    lonDeg = 110.0,
                    altitudeM = 100.0,
                    distanceM = i * 50.0,
                )
            },
        )

        val withBaro = AutoCorrectElevationUseCase(
            HasBarometerUseCase(FakePressureSource(hasBarometer = true)),
            correct,
            settings,
        )
        assertEquals(false, withBaro(id))
        assertEquals(400.0, repo.get(id)?.totals?.ascentM)

        val noBaro = AutoCorrectElevationUseCase(
            HasBarometerUseCase(FakePressureSource(hasBarometer = false)),
            correct,
            settings,
        )
        assertEquals(true, noBaro(id))
        assertEquals(0.0, repo.get(id)?.totals?.ascentM)
        // Second call is skipped because the ride is already marked corrected.
        assertEquals(false, noBaro(id))
    }
}
