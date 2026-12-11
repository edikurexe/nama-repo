# Fase 14 — Akurasi Fisik (T14.1, T14.2) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make estimated power's air-density term vary with altitude (ISA model) instead of a fixed constant, and make GPS speed smoothing respond faster to accurate fixes and heavier to marginal ones, without adding dependencies or new sensors.

**Architecture:** Both changes extend existing pure-Kotlin `:core` classes with new parameters that default to today's fixed behavior, so every untouched call site keeps compiling and behaving exactly as before. `EstimatedPowerConfig` gains an ISA density function; `PowerModelInput` gains a field fed from `ElevationSnapshot.altitudeM`, already computed per second by `RideRecorder`. `ExponentialSmoother.add` gains a per-call alpha override; `GpsConfig` gains the function that derives it from a fix's `accuracyM`, already read by `GpsFilter`.

**Tech Stack:** Kotlin, JUnit5/kotlin.test (match existing `SensorMetricsTest`), no new dependencies (DEP-02).

**Spec:** `docs/phase/phase14-physics-accuracy/PHASE-PLAN.md` (design doc, §4 Prinsip teknis)

## Global Constraints

- No new Gradle dependency (DEP-02).
- No magic numbers outside `com.ridecomp.core.config` (CLAUDE.md prinsip 7).
- `val`/immutable data classes only; no `!!`; `when` on sealed/enum stays exhaustive without `else` (08-CODING-RULES).
- Internal units stay SI (altitude in m, speed in m/s) — no display-layer conversion leaks into `:core` (CLAUDE.md "Batasan performa").
- Existing public signatures that have other call sites outside this plan's two tasks must keep compiling — add new parameters with defaults, don't break them (no task here touches FIT export or DB schema).
- Each task ends with `./gradlew :core:test` green before commit (project verification command subset relevant to `:core`-only changes).

## Review Focus

- No barometer on device → `altitudeM` is null for some/all of the ride: estimated power must fall back to the current fixed air density, not crash or silently use 0.
- Negative or very large altitude (GPS noise spike, or a device below sea level) fed into the ISA formula: the `(1 - L·h/T0)` term must not go negative (which `pow()` on a fractional exponent would turn into `NaN`); clamp so `watts()` never returns `NaN`/negative-infinity.
- GPS fix with `accuracyM == null` (some providers omit it): speed smoothing must fall back to today's fixed `SPEED_EMA_ALPHA`, not throw or treat it as perfect/worst accuracy.
- `accuracyM` exactly at or beyond `GpsConfig.MAX_ACCURACY_M` (30 m): `GpsFilter` already rejects fixes worse than this, but `speedAlphaFor` is a pure function that must still return a valid, clamped alpha for a hypothetical boundary value (defensive — it's called only with already-accepted fixes, but the function itself must not produce an alpha outside `(0, 1]` or `ExponentialSmoother`'s `require` will throw).
- `ExponentialSmoother.add` called with a caller-supplied alpha of 0.0 or negative (future misuse): must still trip the existing `init` guard rather than silently corrupting `value`.

---

## File Structure

- Modify `core/src/main/kotlin/com/ridecomp/core/config/MetricsConfig.kt` — add ISA constants + `EstimatedPowerConfig.airDensityKgM3(altitudeM: Double): Double`.
- Modify `core/src/main/kotlin/com/ridecomp/core/engine/metrics/SensorMetrics.kt` — `PowerModelInput` gains `airDensityKgM3`, `EstimatedPowerModel.watts` uses it instead of the config constant directly.
- Modify `core/src/main/kotlin/com/ridecomp/core/engine/recording/SensorRideMetrics.kt` — `onMovingSecond`/`estimate` take `altitudeM: Double?`, compute density via `EstimatedPowerConfig.airDensityKgM3`, fall back to the constant when null.
- Modify `core/src/main/kotlin/com/ridecomp/core/engine/recording/RideRecorder.kt:279` — pass `elevationSnapshot.altitudeM` into `onMovingSecond`.
- Modify `core/src/test/kotlin/com/ridecomp/core/engine/metrics/SensorMetricsTest.kt` — new `EstimatedPowerConfig.airDensityKgM3` tests + updated/added `EstimatedPowerModelTest` cases.
- Modify `core/src/main/kotlin/com/ridecomp/core/config/RideConfig.kt` — add `SPEED_EMA_ALPHA_MIN`, `SPEED_EMA_ALPHA_MAX`, `SPEED_EMA_GOOD_ACCURACY_M` to `GpsConfig`, add `GpsConfig.speedAlphaFor(accuracyM: Double?): Double`.
- Modify `core/src/main/kotlin/com/ridecomp/core/engine/metrics/ExponentialSmoother.kt` — `add(sample: Double, alpha: Double = this.alpha): Double`.
- Modify `core/src/main/kotlin/com/ridecomp/core/engine/recording/RideMetricsAccumulator.kt:89` — pass `GpsConfig.speedAlphaFor(fix.accuracyM)` into `speedSmoother.add`.
- Modify/create test files: `core/src/test/kotlin/com/ridecomp/core/engine/metrics/ExponentialSmootherTest.kt` (create if absent, else extend), `core/src/test/kotlin/com/ridecomp/core/config/RideConfigTest.kt` or existing GPS config test (check first; extend in place), `core/src/test/kotlin/com/ridecomp/core/engine/recording/RideMetricsAccumulatorTest.kt` (extend existing if present).

## Interfaces Summary (for both tasks)

- `EstimatedPowerConfig.airDensityKgM3(altitudeM: Double): Double` — produced by T14.1, consumed by `SensorRideMetrics.estimate`.
- `PowerModelInput.airDensityKgM3: Double = EstimatedPowerConfig.AIR_DENSITY_KG_M3` — produced by T14.1, consumed by `EstimatedPowerModel.watts` and any test constructing `PowerModelInput`.
- `GpsConfig.speedAlphaFor(accuracyM: Double?): Double` — produced by T14.2, consumed by `RideMetricsAccumulator.onFix`.
- `ExponentialSmoother.add(sample: Double, alpha: Double = this.alpha): Double` — produced by T14.2, consumed by `RideMetricsAccumulator.onFix`.

---

### Task 1: ISA air density for estimated power

**Files:**
- Modify: `core/src/main/kotlin/com/ridecomp/core/config/MetricsConfig.kt:21-34` (`EstimatedPowerConfig`)
- Modify: `core/src/main/kotlin/com/ridecomp/core/engine/metrics/SensorMetrics.kt:107-144` (`PowerModelInput`, `EstimatedPowerModel`)
- Modify: `core/src/main/kotlin/com/ridecomp/core/engine/recording/SensorRideMetrics.kt:70-160` (`onMovingSecond`, `estimate`)
- Modify: `core/src/main/kotlin/com/ridecomp/core/engine/recording/RideRecorder.kt:279`
- Test: `core/src/test/kotlin/com/ridecomp/core/engine/metrics/SensorMetricsTest.kt`

**Interfaces:**
- Consumes: nothing new from outside `:core`; reads existing `ElevationSnapshot.altitudeM` (already computed per second in `RideRecorder`).
- Produces: `EstimatedPowerConfig.airDensityKgM3(altitudeM: Double): Double`; `PowerModelInput.airDensityKgM3: Double` (defaulted field); `SensorRideMetrics.onMovingSecond(snapshot: SensorSnapshot, speedMps: Double?, gradePercent: Double?, altitudeM: Double?): Int?`.

- [ ] **Step 1: Write the failing test for `EstimatedPowerConfig.airDensityKgM3`**

```kotlin
class EstimatedPowerConfigTest {
    @Test
    fun `density at zero altitude equals the sea-level constant`() {
        assertEquals(EstimatedPowerConfig.AIR_DENSITY_KG_M3, EstimatedPowerConfig.airDensityKgM3(0.0), 1e-6)
    }

    @Test
    fun `density decreases as altitude increases`() {
        val low = EstimatedPowerConfig.airDensityKgM3(500.0)
        val high = EstimatedPowerConfig.airDensityKgM3(2000.0)
        assertTrue(low < EstimatedPowerConfig.AIR_DENSITY_KG_M3)
        assertTrue(high < low)
    }

    @Test
    fun `never returns NaN or negative for an unrealistic altitude`() {
        val result = EstimatedPowerConfig.airDensityKgM3(50_000.0)
        assertFalse(result.isNaN())
        assertTrue(result >= 0.0)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :core:test --tests "*EstimatedPowerConfigTest*"`
Expected: FAIL (compile error — `airDensityKgM3` does not exist yet)

- [ ] **Step 3: Implement `EstimatedPowerConfig.airDensityKgM3(altitudeM: Double): Double` in `MetricsConfig.kt`**

Add constants `SEA_LEVEL_TEMPERATURE_K = 288.15`, `TEMPERATURE_LAPSE_RATE_K_PER_M = 0.0065`, `DENSITY_EXPONENT = 4.2559` (ISA troposphere model: `ρ(h) = ρ0 · (1 − L·h / T0)^DENSITY_EXPONENT`, using the existing `AIR_DENSITY_KG_M3` constant as `ρ0`). Clamp the base `(1 − L·h/T0)` term to `coerceAtLeast(0.0)` before `.pow(...)` so an unrealistic/garbage altitude can't yield `NaN`.

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :core:test --tests "*EstimatedPowerConfigTest*"`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add core/src/main/kotlin/com/ridecomp/core/config/MetricsConfig.kt core/src/test/kotlin/com/ridecomp/core/engine/metrics/SensorMetricsTest.kt
git commit -m "feat(core): add ISA air density function (T14.1)"
```

- [ ] **Step 6: Write the failing test for `PowerModelInput`/`EstimatedPowerModel.watts` using a non-default air density**

```kotlin
@Test
fun `lower air density reduces estimated power at the same speed`() {
    val base = PowerModelInput(
        totalMassKg = 80.0, speedMps = 10.0, accelerationMps2 = 0.0,
        gradePercent = 0.0, surface = Surface.ROAD, position = RidingPosition.HOODS,
    )
    val seaLevel = EstimatedPowerModel.watts(base)
    val altitude = EstimatedPowerModel.watts(base.copy(airDensityKgM3 = EstimatedPowerConfig.airDensityKgM3(2000.0)))
    assertTrue(altitude < seaLevel)
}
```

- [ ] **Step 7: Run test to verify it fails**

Run: `./gradlew :core:test --tests "*EstimatedPowerModelTest*"`
Expected: FAIL (compile error — `PowerModelInput` has no `airDensityKgM3` parameter yet)

- [ ] **Step 8: Add `airDensityKgM3: Double = EstimatedPowerConfig.AIR_DENSITY_KG_M3` to `PowerModelInput` and use `input.airDensityKgM3` instead of `EstimatedPowerConfig.AIR_DENSITY_KG_M3` in `EstimatedPowerModel.watts`'s `aero` calculation**

Default keeps every existing call/test (including the pre-existing `EstimatedPowerModelTest` cases) compiling and behaving identically.

- [ ] **Step 9: Run test to verify it passes, and run the full existing `EstimatedPowerModelTest` suite to confirm no regressions**

Run: `./gradlew :core:test --tests "*EstimatedPowerModelTest*"`
Expected: PASS, all cases green

- [ ] **Step 10: Commit**

```bash
git add core/src/main/kotlin/com/ridecomp/core/engine/metrics/SensorMetrics.kt core/src/test/kotlin/com/ridecomp/core/engine/metrics/SensorMetricsTest.kt
git commit -m "feat(core): thread air density into the power model (T14.1)"
```

- [ ] **Step 11: Write the failing test for `SensorRideMetrics` wiring (null-altitude fallback + altitude-fed path)**

Add to a new or existing `SensorRideMetricsTest` (create if none exists, following the pattern of `SensorMetricsTest`):

```kotlin
@Test
fun `onMovingSecond with null altitude falls back to the fixed air density`() {
    val metrics = SensorRideMetrics(profile, ageYears = 30)
    val estimate = metrics.onMovingSecond(snapshotNoPowerMeter, speedMps = 10.0, gradePercent = 0.0, altitudeM = null)
    // same result as before this task: compare against EstimatedPowerModel.watts with the default density
    assertEquals(expectedAtSeaLevelDensity, estimate)
}

@Test
fun `onMovingSecond with high altitude yields lower estimated power than sea level`() {
    val lowAlt = SensorRideMetrics(profile, ageYears = 30)
        .onMovingSecond(snapshotNoPowerMeter, speedMps = 10.0, gradePercent = 0.0, altitudeM = 0.0)
    val highAlt = SensorRideMetrics(profile, ageYears = 30)
        .onMovingSecond(snapshotNoPowerMeter, speedMps = 10.0, gradePercent = 0.0, altitudeM = 2000.0)
    assertTrue(highAlt!! < lowAlt!!)
}
```

- [ ] **Step 12: Run test to verify it fails**

Run: `./gradlew :core:test --tests "*SensorRideMetricsTest*"`
Expected: FAIL (compile error — `onMovingSecond` has no `altitudeM` parameter yet)

- [ ] **Step 13: Add `altitudeM: Double?` parameter to `SensorRideMetrics.onMovingSecond` and `estimate`, threading it into `PowerModelInput(airDensityKgM3 = altitudeM?.let(EstimatedPowerConfig::airDensityKgM3) ?: EstimatedPowerConfig.AIR_DENSITY_KG_M3, ...)`**

Update `RideRecorder.kt:279` call site to pass `elevationSnapshot.altitudeM`.

- [ ] **Step 14: Run test to verify it passes**

Run: `./gradlew :core:test --tests "*SensorRideMetricsTest*"`
Expected: PASS

- [ ] **Step 15: Run the full `:core` test suite to confirm no regressions in `RideRecorder` or elsewhere**

Run: `./gradlew :core:test`
Expected: all green

- [ ] **Step 16: Commit**

```bash
git add core/src/main/kotlin/com/ridecomp/core/engine/recording/SensorRideMetrics.kt core/src/main/kotlin/com/ridecomp/core/engine/recording/RideRecorder.kt core/src/test/kotlin/com/ridecomp/core/engine/recording/SensorRideMetricsTest.kt
git commit -m "feat(core): feed ride altitude into estimated power (T14.1)"
```

---

### Task 2: Accuracy-adaptive GPS speed smoothing

**Files:**
- Modify: `core/src/main/kotlin/com/ridecomp/core/engine/metrics/ExponentialSmoother.kt`
- Modify: `core/src/main/kotlin/com/ridecomp/core/config/RideConfig.kt:27-48` (`GpsConfig`)
- Modify: `core/src/main/kotlin/com/ridecomp/core/engine/recording/RideMetricsAccumulator.kt:87-91`
- Test: `core/src/test/kotlin/com/ridecomp/core/engine/metrics/ExponentialSmootherTest.kt` (create if absent)
- Test: `core/src/test/kotlin/com/ridecomp/core/config/RideConfigTest.kt` (create if absent, else extend existing GPS config test file — check first)
- Test: existing `RideMetricsAccumulator` test file (extend; locate via `find core/src/test -iname "*RideMetricsAccumulator*"`)

**Interfaces:**
- Consumes: `LocationFix.accuracyM: Double?` (existing field, already read by `GpsFilter`).
- Produces: `ExponentialSmoother.add(sample: Double, alpha: Double = this.alpha): Double`; `GpsConfig.speedAlphaFor(accuracyM: Double?): Double`.

- [ ] **Step 1: Write the failing test for `ExponentialSmoother.add` per-call alpha override**

```kotlin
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
        assertThrows<IllegalArgumentException> { smoother.add(10.0, alpha = 0.0) }
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :core:test --tests "*ExponentialSmootherTest*"`
Expected: FAIL (compile error — `add` takes one argument today)

- [ ] **Step 3: Implement the override in `ExponentialSmoother.kt`**

Change `add(sample: Double): Double` to `add(sample: Double, alpha: Double = this.alpha): Double`, validate the passed-in `alpha` with the same `require(alpha > 0.0 && alpha <= 1.0)` check used in `init` (factor it into a private `validate(alpha: Double)` reused by both `init` and `add`).

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :core:test --tests "*ExponentialSmootherTest*"`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add core/src/main/kotlin/com/ridecomp/core/engine/metrics/ExponentialSmoother.kt core/src/test/kotlin/com/ridecomp/core/engine/metrics/ExponentialSmootherTest.kt
git commit -m "feat(core): allow ExponentialSmoother per-call alpha override (T14.2)"
```

- [ ] **Step 6: Write the failing test for `GpsConfig.speedAlphaFor`**

```kotlin
class GpsConfigSpeedAlphaTest {
    @Test
    fun `null accuracy falls back to the fixed alpha`() {
        assertEquals(GpsConfig.SPEED_EMA_ALPHA, GpsConfig.speedAlphaFor(null), 1e-9)
    }

    @Test
    fun `accuracy at or better than the good threshold gives the max alpha`() {
        assertEquals(GpsConfig.SPEED_EMA_ALPHA_MAX, GpsConfig.speedAlphaFor(1.0), 1e-9)
        assertEquals(GpsConfig.SPEED_EMA_ALPHA_MAX, GpsConfig.speedAlphaFor(GpsConfig.SPEED_EMA_GOOD_ACCURACY_M), 1e-9)
    }

    @Test
    fun `accuracy at the rejection threshold gives the min alpha`() {
        assertEquals(GpsConfig.SPEED_EMA_ALPHA_MIN, GpsConfig.speedAlphaFor(GpsConfig.MAX_ACCURACY_M), 1e-9)
    }

    @Test
    fun `accuracy worse than the rejection threshold is clamped to the min alpha`() {
        assertEquals(GpsConfig.SPEED_EMA_ALPHA_MIN, GpsConfig.speedAlphaFor(GpsConfig.MAX_ACCURACY_M * 2), 1e-9)
    }

    @Test
    fun `mid accuracy is strictly between min and max`() {
        val mid = GpsConfig.speedAlphaFor((GpsConfig.SPEED_EMA_GOOD_ACCURACY_M + GpsConfig.MAX_ACCURACY_M) / 2)
        assertTrue(mid in GpsConfig.SPEED_EMA_ALPHA_MIN..GpsConfig.SPEED_EMA_ALPHA_MAX)
    }
}
```

- [ ] **Step 7: Run test to verify it fails**

Run: `./gradlew :core:test --tests "*GpsConfigSpeedAlphaTest*"`
Expected: FAIL (compile error — new symbols don't exist yet)

- [ ] **Step 8: Add `SPEED_EMA_ALPHA_MIN`, `SPEED_EMA_ALPHA_MAX`, `SPEED_EMA_GOOD_ACCURACY_M` and `speedAlphaFor(accuracyM: Double?): Double` to `GpsConfig` in `RideConfig.kt`**

Values: `SPEED_EMA_GOOD_ACCURACY_M = 5.0`, `SPEED_EMA_ALPHA_MIN = 0.15`, `SPEED_EMA_ALPHA_MAX = 0.5` (today's fixed `SPEED_EMA_ALPHA = 0.3` stays as the null-accuracy fallback, sitting between the two). Linear interpolation: fraction of the way from good accuracy to `MAX_ACCURACY_M`, clamped to `0.0..1.0`, then `ALPHA_MAX − fraction × (ALPHA_MAX − ALPHA_MIN)`.

- [ ] **Step 9: Run test to verify it passes**

Run: `./gradlew :core:test --tests "*GpsConfigSpeedAlphaTest*"`
Expected: PASS

- [ ] **Step 10: Commit**

```bash
git add core/src/main/kotlin/com/ridecomp/core/config/RideConfig.kt core/src/test/kotlin/com/ridecomp/core/config/RideConfigTest.kt
git commit -m "feat(core): add accuracy-based speed EMA alpha (T14.2)"
```

- [ ] **Step 11: Write the failing test for `RideMetricsAccumulator` wiring**

Locate the existing test file for `RideMetricsAccumulator` (`find core/src/test -iname "*RideMetricsAccumulator*"`) and add:

```kotlin
@Test
fun `an accurate fix smooths speed faster than a marginal one`() {
    val accurate = RideMetricsAccumulator()
    val marginal = RideMetricsAccumulator()
    // feed both the same two fixes, differing only in accuracyM: one near SPEED_EMA_GOOD_ACCURACY_M,
    // one near GpsConfig.MAX_ACCURACY_M, same implied speed jump 0 -> 10 m/s
    // assert the accurate one's currentSpeedMps(nowMs) after the second fix is closer to 10.0
}
```

(Build the two `LocationFix` sequences using whatever fixture helper the existing test file already uses for fixes — follow that file's pattern rather than introducing a new one.)

- [ ] **Step 12: Run test to verify it fails**

Run: `./gradlew :core:test --tests "*RideMetricsAccumulatorTest*"`
Expected: FAIL (both fixes currently smooth identically — fixed alpha)

- [ ] **Step 13: In `RideMetricsAccumulator.onFix`, replace `speedSmoother.add(speed)` with `speedSmoother.add(speed, GpsConfig.speedAlphaFor(fix.accuracyM))`**

- [ ] **Step 14: Run test to verify it passes**

Run: `./gradlew :core:test --tests "*RideMetricsAccumulatorTest*"`
Expected: PASS

- [ ] **Step 15: Run the full `:core` test suite**

Run: `./gradlew :core:test`
Expected: all green

- [ ] **Step 16: Commit**

```bash
git add core/src/main/kotlin/com/ridecomp/core/engine/recording/RideMetricsAccumulator.kt core/src/test/kotlin/com/ridecomp/core/engine/recording/RideMetricsAccumulatorTest.kt
git commit -m "feat(core): use accuracy-adaptive alpha for GPS speed smoothing (T14.2)"
```

---

## Phase Closeout (not a code task — do after both tasks are merged)

- [ ] Update `docs/core/05-DATA-MODEL.md` §3.1–3.2 and §3.7 to describe the dynamic air density and adaptive alpha, noting the null/no-barometer fallback to current fixed values.
- [ ] Device verification: record a short real ride, compare estimated power and speed trace before/after (per CLAUDE.md "Jujur soal status" — show the actual before/after numbers, not just "looks fine").
- [ ] `T14.1`/`T14.2` Feature Reports via `docs/templates/FEATURE_REPORT.md`, saved under `docs/phase/phase14-physics-accuracy/T14.1-...../REPORT.md` and `T14.2-...../REPORT.md`.
- [ ] Update `docs/phase/phase14-physics-accuracy/PHASE-PLAN.md` checklist (§6), `docs/core/06-ROADMAP.md`, `docs/MEMORY.md`.
- [ ] `scripts/check-docs-links.sh` and `scripts/check-status-sync.py` both exit 0.
