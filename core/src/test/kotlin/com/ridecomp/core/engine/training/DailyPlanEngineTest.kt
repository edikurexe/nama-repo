package com.ridecomp.core.engine.training

import com.ridecomp.core.model.TrainingGoalType
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class DailyPlanEngineTest {
    /** A Wednesday, not the scheduled rest day. */
    private val wednesday = LocalDate.of(2026, 12, 9)
    private val monday = LocalDate.of(2026, 12, 7)

    @Test
    fun `the scheduled rest day always rests, even when fresh`() {
        val decision = DailyPlanEngine.decide(monday, TrainingGoalType.PERFORMANCE, tsbYesterday = 20.0, null, null)
        assertEquals(TrainingDayType.REST, decision.dayType)
        assertEquals(PlanReason.REST_SCHEDULED, decision.reason)
        assertEquals(0, decision.targetDurationS)
    }

    @Test
    fun `very low form forces a rest day regardless of goal`() {
        val decision = DailyPlanEngine.decide(wednesday, TrainingGoalType.ENDURANCE, tsbYesterday = -11.0, null, null)
        assertEquals(TrainingDayType.REST, decision.dayType)
        assertEquals(PlanReason.REST_LOW_FORM, decision.reason)
    }

    @Test
    fun `moderate form gives an easy day`() {
        val decision = DailyPlanEngine.decide(wednesday, TrainingGoalType.ENDURANCE, tsbYesterday = 0.0, 1_800, null)
        assertEquals(TrainingDayType.EASY, decision.dayType)
        assertEquals(PlanReason.EASY_LOW_FORM, decision.reason)
    }

    @Test
    fun `fresh form picks the day type by goal`() {
        val fresh = 10.0
        assertEquals(
            TrainingDayType.INTERVAL,
            DailyPlanEngine.decide(wednesday, TrainingGoalType.PERFORMANCE, fresh, 1_800, null).dayType,
        )
        assertEquals(
            TrainingDayType.EASY,
            DailyPlanEngine.decide(wednesday, TrainingGoalType.WEIGHT_LOSS, fresh, 1_800, null).dayType,
        )
        assertEquals(
            TrainingDayType.TEMPO,
            DailyPlanEngine.decide(wednesday, TrainingGoalType.ENDURANCE, fresh, 1_800, null).dayType,
        )
    }

    @Test
    fun `endurance and event-prep grow the session beyond the history average`() {
        val decision = DailyPlanEngine.decide(wednesday, TrainingGoalType.ENDURANCE, 10.0, 1_800, null)
        assertEquals((1_800 * DailyPlanConfig.GROWTH_FACTOR).toInt(), decision.targetDurationS)
    }

    @Test
    fun `no history yet falls back to a default duration`() {
        val decision = DailyPlanEngine.decide(wednesday, TrainingGoalType.WEIGHT_LOSS, 10.0, null, null)
        assertEquals(DailyPlanConfig.DEFAULT_EASY_DURATION_S, decision.targetDurationS)
    }

    @Test
    fun `event prep tapers inside the taper window, even when fresh`() {
        val decision =
            DailyPlanEngine.decide(
                wednesday,
                TrainingGoalType.EVENT_PREP,
                tsbYesterday = 10.0,
                1_800,
                daysUntilEvent = 5,
            )
        assertEquals(TrainingDayType.EASY, decision.dayType)
        assertEquals(PlanReason.EVENT_TAPER, decision.reason)
        assertEquals((1_800 * DailyPlanConfig.TAPER_FACTOR).toInt(), decision.targetDurationS)
    }

    @Test
    fun `event prep builds outside the taper window`() {
        val decision =
            DailyPlanEngine.decide(
                wednesday,
                TrainingGoalType.EVENT_PREP,
                tsbYesterday = 10.0,
                1_800,
                daysUntilEvent = 60,
            )
        assertEquals(TrainingDayType.TEMPO, decision.dayType)
        assertEquals(PlanReason.EVENT_BUILD, decision.reason)
    }

    @Test
    fun `duration is clamped between the min and max bounds`() {
        val tooShort = DailyPlanEngine.decide(wednesday, TrainingGoalType.WEIGHT_LOSS, 10.0, 1, null)
        assertEquals(DailyPlanConfig.MIN_DURATION_S, tooShort.targetDurationS)

        val tooLong = DailyPlanEngine.decide(wednesday, TrainingGoalType.ENDURANCE, 10.0, 20_000, null)
        assertEquals(DailyPlanConfig.MAX_DURATION_S, tooLong.targetDurationS)
    }
}
