package com.hydrotrack.app.domain.logic

import com.hydrotrack.app.domain.model.CultivarPreset
import com.hydrotrack.app.domain.model.GrowthStage
import com.hydrotrack.app.domain.model.PhStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GrowthStageCalculatorTest {

    @Test
    fun sowingDay_isDay1_andNextDayIsDay2() {
        val sowDate = LocalDate.of(2026, 6, 20)

        val day1 = GrowthStageCalculator.calculateProgress(
            sowingDate = sowDate,
            targetHarvestDays = 36,
            today = sowDate
        )
        assertEquals(1, day1.daysElapsed)
        assertEquals(35, day1.daysRemaining)
        assertEquals(GrowthStage.GERMINATION, day1.stage)
        assertFalse(day1.isReadyToHarvest)

        val day2 = GrowthStageCalculator.calculateProgress(
            sowingDate = sowDate,
            targetHarvestDays = 36,
            today = sowDate.plusDays(1)
        )
        assertEquals(2, day2.daysElapsed)
        assertEquals(34, day2.daysRemaining)
        assertEquals(GrowthStage.GERMINATION, day2.stage)
    }

    @Test
    fun determineStage_defaultBoundaries_germEndsDay3_seedlingEndsDay15() {
        // Germination: Days 1–3
        assertEquals(GrowthStage.GERMINATION, GrowthStageCalculator.determineStage(1))
        assertEquals(GrowthStage.GERMINATION, GrowthStageCalculator.determineStage(3))

        // Seedling / Plug: Days 4–15 (transfer to growing area at end of Day 15)
        assertEquals(GrowthStage.SEEDLING, GrowthStageCalculator.determineStage(4))
        assertEquals(GrowthStage.SEEDLING, GrowthStageCalculator.determineStage(10))
        assertEquals(GrowthStage.SEEDLING, GrowthStageCalculator.determineStage(15))

        // Transplant / Vegetative: Days 16–35
        assertEquals(GrowthStage.VEGETATIVE, GrowthStageCalculator.determineStage(16))
        assertEquals(GrowthStage.VEGETATIVE, GrowthStageCalculator.determineStage(25))
        assertEquals(GrowthStage.VEGETATIVE, GrowthStageCalculator.determineStage(35))

        // Harvest Ready: Day 36+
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
    fun calculateProgress_staggeredBatches_computesAccurate1BasedDaysAndReadiness() {
        val today = LocalDate.of(2026, 6, 20)

        // Batch A: sown 2 days ago -> Day 3 (end of Germination), 33 days left to Day 36
        val batchA = GrowthStageCalculator.calculateProgress(
            sowingDate = today.minusDays(2),
            targetHarvestDays = 36,
            today = today
        )
        assertEquals(3, batchA.daysElapsed)
        assertEquals(33, batchA.daysRemaining)
        assertEquals(GrowthStage.GERMINATION, batchA.stage)
        assertFalse(batchA.isReadyToHarvest)

        // Batch B: sown 14 days ago -> Day 15 (end of Seedling / transfer day), 21 days left
        val batchB = GrowthStageCalculator.calculateProgress(
            sowingDate = today.minusDays(14),
            targetHarvestDays = 36,
            today = today
        )
        assertEquals(15, batchB.daysElapsed)
        assertEquals(21, batchB.daysRemaining)
        assertEquals(GrowthStage.SEEDLING, batchB.stage)
        assertFalse(batchB.isReadyToHarvest)

        // Batch C: sown 21 days ago -> Day 22 (Vegetative), 14 days left
        val batchC = GrowthStageCalculator.calculateProgress(
            sowingDate = today.minusDays(21),
            targetHarvestDays = 36,
            today = today
        )
        assertEquals(22, batchC.daysElapsed)
        assertEquals(14, batchC.daysRemaining)
        assertEquals(GrowthStage.VEGETATIVE, batchC.stage)
        assertFalse(batchC.isReadyToHarvest)

        // Batch D: sown 35 days ago -> Day 36 (Harvest Ready, 0 days remaining)
        val batchD = GrowthStageCalculator.calculateProgress(
            sowingDate = today.minusDays(35),
            targetHarvestDays = 36,
            today = today
        )
        assertEquals(36, batchD.daysElapsed)
        assertEquals(0, batchD.daysRemaining)
        assertEquals(GrowthStage.HARVEST_READY, batchD.stage)
        assertEquals(1.0f, batchD.progressFraction, 0.0001f)
        assertTrue(batchD.isReadyToHarvest)
    }

    @Test
    fun calculateProgress_futureSowingDate_returnsDay0AndCountsToHarvestDate() {
        val today = LocalDate.of(2026, 6, 20)
        val futureSow = today.plusDays(3)

        val progress = GrowthStageCalculator.calculateProgress(
            sowingDate = futureSow,
            targetHarvestDays = 36,
            today = today
        )
        assertEquals(0, progress.daysElapsed)
        assertEquals(38, progress.daysRemaining)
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

    @Test
    fun cultivarPreset_includesOlmetie() {
        assertEquals(CultivarPreset.OLMETIE, CultivarPreset.fromCultivar("Olmetie"))
        assertEquals(CultivarPreset.OLMETIE, CultivarPreset.fromCultivar("olmetie"))
    }
}
