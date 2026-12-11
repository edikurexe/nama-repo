package com.ridecomp.core.engine.training

import kotlin.test.Test
import kotlin.test.assertEquals

class TrainingDayReviewEngineTest {
    @Test
    fun `rest day with no ride is on target`() {
        val decision = TrainingDayReviewEngine.decide(TrainingDayType.REST, targetDurationS = 0, actualDurationS = 0)
        assertEquals(ComplianceStatus.ON_TARGET, decision.status)
        assertEquals(ReviewInsight.REST_TAKEN, decision.insight)
    }

    @Test
    fun `riding on a rest day is heavier than plan`() {
        val decision =
            TrainingDayReviewEngine.decide(TrainingDayType.REST, targetDurationS = 0, actualDurationS = 1_800)
        assertEquals(ComplianceStatus.HEAVIER, decision.status)
        assertEquals(ReviewInsight.RODE_ON_REST_DAY, decision.insight)
    }

    @Test
    fun `no ride on a planned training day is lighter than plan`() {
        val decision =
            TrainingDayReviewEngine.decide(TrainingDayType.EASY, targetDurationS = 1_800, actualDurationS = 0)
        assertEquals(ComplianceStatus.LIGHTER, decision.status)
        assertEquals(ReviewInsight.NO_RIDE_RECORDED, decision.insight)
    }

    @Test
    fun `a ride well under target duration is lighter than plan`() {
        val decision =
            TrainingDayReviewEngine.decide(TrainingDayType.TEMPO, targetDurationS = 2_000, actualDurationS = 1_000)
        assertEquals(ComplianceStatus.LIGHTER, decision.status)
        assertEquals(ReviewInsight.LIGHTER_THAN_PLAN, decision.insight)
    }

    @Test
    fun `a ride well over target duration is heavier than plan`() {
        val decision =
            TrainingDayReviewEngine.decide(TrainingDayType.TEMPO, targetDurationS = 2_000, actualDurationS = 3_000)
        assertEquals(ComplianceStatus.HEAVIER, decision.status)
        assertEquals(ReviewInsight.HEAVIER_THAN_PLAN, decision.insight)
    }

    @Test
    fun `a ride within tolerance of the target is on target`() {
        val decision =
            TrainingDayReviewEngine.decide(TrainingDayType.INTERVAL, targetDurationS = 2_000, actualDurationS = 2_000)
        assertEquals(ComplianceStatus.ON_TARGET, decision.status)
        assertEquals(ReviewInsight.ON_TARGET, decision.insight)
    }
}
