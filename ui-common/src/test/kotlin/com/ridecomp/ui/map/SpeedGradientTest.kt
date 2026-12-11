package com.ridecomp.ui.map

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SpeedGradientTest {
    private val line = (0..9).map { MapPoint(-7.0 + it * 0.001, 110.0) }

    @Test
    fun `no line or mismatched speeds gives no gradient`() {
        assertNull(SpeedGradient.stops(line.take(1), listOf(5.0)))
        assertNull(SpeedGradient.stops(line, listOf(5.0, 6.0)))
        assertNull(SpeedGradient.stops(List(3) { line.first() }, listOf(1.0, 2.0, 3.0)))
    }

    @Test
    fun `slow part is low and fast part is high with ascending fractions`() {
        val speeds = line.indices.map { if (it < 5) 2.0 else 10.0 }
        val stops = assertNotNull(SpeedGradient.stops(line, speeds, maxStops = 10))
        assertTrue(stops.zipWithNext().all { (a, b) -> a.fraction < b.fraction })
        assertEquals(0f, stops.first().level)
        assertEquals(1f, stops.last().level)
    }

    @Test
    fun `constant speed is one flat level`() {
        val stops = assertNotNull(SpeedGradient.stops(line, List(line.size) { 7.0 }, maxStops = 5))
        assertTrue(stops.all { it.level == 0.5f })
    }

    @Test
    fun `stops never exceed the maximum`() {
        val stops = assertNotNull(SpeedGradient.stops(line, line.indices.map { it.toDouble() }, maxStops = 4))
        assertTrue(stops.size <= 4)
    }
}
