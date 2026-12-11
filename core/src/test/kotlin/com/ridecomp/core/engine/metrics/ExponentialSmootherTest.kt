package com.ridecomp.core.engine.metrics

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ExponentialSmootherTest {
    @Test
    fun `default alpha is used when no override is given`() {
        val smoother = ExponentialSmoother(alpha = 0.3)
        smoother.add(10.0)
        assertEquals(0.3 * 20.0 + 0.7 * 10.0, smoother.add(20.0), 1e-9)
    }

    @Test
    fun `per-call alpha overrides the constructor alpha`() {
        val smoother = ExponentialSmoother(alpha = 0.3)
        smoother.add(10.0)
        assertEquals(0.9 * 20.0 + 0.1 * 10.0, smoother.add(20.0, alpha = 0.9), 1e-9)
    }

    @Test
    fun `an out-of-range override alpha still throws`() {
        val smoother = ExponentialSmoother(alpha = 0.3)
        assertFailsWith<IllegalArgumentException> { smoother.add(10.0, alpha = 0.0) }
    }
}
