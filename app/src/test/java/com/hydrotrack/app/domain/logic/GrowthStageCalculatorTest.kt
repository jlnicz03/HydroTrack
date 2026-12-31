package com.hydrotrack.app.domain.logic

import com.hydrotrack.app.domain.model.GrowthStage
import com.hydrotrack.app.domain.model.PhStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GrowthStageCalculatorTest {

    @Test
    fun determineStage_defaultBoundaries_matchesSpec() {
        assertEquals(GrowthStage.GERMINATION, GrowthStageCalculator.determineStage(0))
        assertEquals(GrowthStage.GERMINATION, GrowthStageCalculator.determineStage(5))

        assertEquals(GrowthStage.SEEDLING, GrowthStageCalculator.determineStage(6))
        assertEquals(GrowthStage.SEEDLING, GrowthStageCalculator.determineStage(10))
        assertEquals(GrowthStage.SEEDLING, GrowthStageCalculator.determineStage(14))

        assertEquals(GrowthStage.VEGETATIVE, GrowthStageCalculator.determineStage(15))
        assertEquals(GrowthStage.VEGETATIVE, GrowthStageCalculator.determineStage(25))
        assertEquals(GrowthStage.VEGETATIVE, GrowthStageCalculator.determineStage(35))

        assertEquals(GrowthStage.HARVEST_READY, GrowthStageCalculator.determineStage(36))
        assertEquals(GrowthStage.HARVEST_READY, GrowthStageCalculator.determineStage(45))
    }

    @Test
    fun determineStage_customPerBatchBoundaries_isRespected() {
        val customConfig = StageConfig(
            germinationEndDay = 4,
            seedlingEndDay = 12,
            vegetativeEndDay = 30
        )
        assertEquals(GrowthStage.GERMINATION, GrowthStageCalculator.determineStage(4, customConfig))
        assertEquals(GrowthStage.SEEDLING, GrowthStageCalculator.determineStage(5, customConfig))
        assertEquals(GrowthStage.VEGETATIVE, GrowthStageCalculator.determineStage(13, customConfig))
        assertEquals(GrowthStage.HARVEST_READY, GrowthStageCalculator.determineStage(31, customConfig))
    }

    @Test
    fun calculateProgress_staggeredBatches_computesAccurateDaysAndReadiness() {
        val today = LocalDate.of(2026, 6, 20)

        // Batch A: sown 3 days ago (Germination)
        val batchA = GrowthStageCalculator.calculateProgress(
            sowingDate = today.minusDays(3),
            targetHarvestDays = 36,
            today = today
        )
        assertEquals(3, batchA.daysElapsed)
        assertEquals(33, batchA.daysRemaining)
        assertEquals(GrowthStage.GERMINATION, batchA.stage)
        assertFalse(batchA.isReadyToHarvest)

        // Batch B: sown 10 days ago (Seedling / Plug - mirrors seeded sample batch)
        val batchB = GrowthStageCalculator.calculateProgress(
            sowingDate = today.minusDays(10),
            targetHarvestDays = 36,
            today = today
        )
        assertEquals(10, batchB.daysElapsed)
        assertEquals(26, batchB.daysRemaining)
        assertEquals(GrowthStage.SEEDLING, batchB.stage)
        assertFalse(batchB.isReadyToHarvest)

        // Batch C: sown 22 days ago (Transplant / Vegetative)
        val batchC = GrowthStageCalculator.calculateProgress(
            sowingDate = today.minusDays(22),
            targetHarvestDays = 36,
            today = today
        )
        assertEquals(22, batchC.daysElapsed)
        assertEquals(14, batchC.daysRemaining)
        assertEquals(GrowthStage.VEGETATIVE, batchC.stage)
        assertFalse(batchC.isReadyToHarvest)

        // Batch D: sown 38 days ago (Harvest Ready, days remaining clamped to 0)
        val batchD = GrowthStageCalculator.calculateProgress(
            sowingDate = today.minusDays(38),
            targetHarvestDays = 36,
            today = today
        )
        assertEquals(38, batchD.daysElapsed)
        assertEquals(0, batchD.daysRemaining)
        assertEquals(GrowthStage.HARVEST_READY, batchD.stage)
        assertEquals(1.0f, batchD.progressFraction, 0.0001f)
        assertTrue(batchD.isReadyToHarvest)
    }

    @Test
    fun calculateProgress_futureSowingDate_clampsElapsedToZero() {
        val today = LocalDate.of(2026, 6, 20)
        val futureSow = today.plusDays(3)

        val progress = GrowthStageCalculator.calculateProgress(
            sowingDate = futureSow,
            targetHarvestDays = 36,
            today = today
        )
        assertEquals(0, progress.daysElapsed)
        assertEquals(39, progress.daysRemaining)
        assertEquals(GrowthStage.GERMINATION, progress.stage)
        assertFalse(progress.isReadyToHarvest)
    }

    @Test
    fun evaluatePh_classifiesOptimalWarningAndCriticalRanges() {
        assertEquals(PhStatus.OPTIMAL, GrowthStageCalculator.evaluatePh(5.5))
        assertEquals(PhStatus.OPTIMAL, GrowthStageCalculator.evaluatePh(6.0))
        assertEquals(PhStatus.OPTIMAL, GrowthStageCalculator.evaluatePh(6.5))

        assertEquals(PhStatus.WARNING, GrowthStageCalculator.evaluatePh(5.2))
        assertEquals(PhStatus.WARNING, GrowthStageCalculator.evaluatePh(6.8))

        assertEquals(PhStatus.CRITICAL, GrowthStageCalculator.evaluatePh(4.8))
        assertEquals(PhStatus.CRITICAL, GrowthStageCalculator.evaluatePh(7.4))
    }
}
