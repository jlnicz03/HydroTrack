package com.hydrotrack.app.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GerminationRateCalculatorTest {

    @Test
    fun calculate_validCounts_returnsAccuratePercentAndQuality() {
        val excellent = GerminationRateCalculator.calculate(germinatedCount = 39, totalSeedsSown = 42)
        assertNotNull(excellent)
        assertEquals(92.857, excellent!!.ratePercent, 0.01)
        assertEquals(GerminationQuality.EXCELLENT, excellent.quality)

        val fair = GerminationRateCalculator.calculate(germinatedCount = 32, totalSeedsSown = 42)
        assertNotNull(fair)
        assertEquals(76.19, fair!!.ratePercent, 0.01)
        assertEquals(GerminationQuality.FAIR, fair.quality)

        val low = GerminationRateCalculator.calculate(germinatedCount = 25, totalSeedsSown = 42)
        assertNotNull(low)
        assertEquals(59.52, low!!.ratePercent, 0.01)
        assertEquals(GerminationQuality.LOW, low.quality)
    }

    @Test
    fun calculate_nullOrInvalidInputs_returnsNull() {
        assertNull(GerminationRateCalculator.calculate(null, 42))
        assertNull(GerminationRateCalculator.calculate(30, null))
        assertNull(GerminationRateCalculator.calculate(30, 0))
        assertNull(GerminationRateCalculator.calculate(-1, 42))
    }

    @Test
    fun calculateSurvival_withGerminatedCount_usesGerminatedAsBaseAndComputesOverallYield() {
        val survival = GerminationRateCalculator.calculateSurvival(
            healthySeedlingsCount = 37,
            germinatedCount = 39,
            totalSeedsSown = 42
        )
        assertNotNull(survival)
        assertTrue(survival!!.basedOnGerminated)
        assertEquals(39, survival.baseCount)
        assertEquals(94.87, survival.survivalRatePercent, 0.01)
        assertEquals(88.10, survival.overallYieldPercent, 0.01)
        assertEquals(GerminationQuality.EXCELLENT, survival.quality)
    }

    @Test
    fun calculateSurvival_withoutGerminatedCount_fallsBackToTotalSown() {
        val survival = GerminationRateCalculator.calculateSurvival(
            healthySeedlingsCount = 34,
            germinatedCount = null,
            totalSeedsSown = 42
        )
        assertNotNull(survival)
        assertFalse(survival!!.basedOnGerminated)
        assertEquals(42, survival.baseCount)
        assertEquals(80.95, survival.survivalRatePercent, 0.01)
        assertEquals(80.95, survival.overallYieldPercent, 0.01)
        assertEquals(GerminationQuality.FAIR, survival.quality)
    }

    @Test
    fun calculateSurvival_lowRate_classifiesAsLow() {
        val survival = GerminationRateCalculator.calculateSurvival(
            healthySeedlingsCount = 24,
            germinatedCount = 38,
            totalSeedsSown = 42
        )
        assertNotNull(survival)
        assertEquals(63.16, survival!!.survivalRatePercent, 0.01)
        assertEquals(GerminationQuality.LOW, survival.quality)
    }
}
