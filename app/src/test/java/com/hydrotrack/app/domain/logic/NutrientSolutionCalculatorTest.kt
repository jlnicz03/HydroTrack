package com.hydrotrack.app.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Test

class NutrientSolutionCalculatorTest {

    @Test
    fun calculatePreset_masterblend10L_fullLettuceStrength() {
        val result = NutrientSolutionCalculator.calculatePreset(
            formula = NutrientFormulaPreset.MASTERBLEND_LETTUCE,
            volume = 10.0,
            volumeUnit = VolumeUnit.LITERS,
            strength = FeedingStrength.FULL_LETTUCE
        )

        assertEquals(10.0, result.volumeLiters, 0.001)
        assertEquals(3, result.ingredients.size)
        // Step 1: MasterBlend 4-18-38 (2.0g / 3.78541L * 10L = 5.2834g)
        assertEquals("MasterBlend 4-18-38", result.ingredients[0].name)
        assertEquals(5.28, result.ingredients[0].amount, 0.01)
        assertEquals(DosageUnit.GRAMS, result.ingredients[0].unit)

        // Step 2: Epsom Salt (1.0g / 3.78541L * 10L = 2.6417g)
        assertEquals("Epsom Salt (Magnesium Sulfate)", result.ingredients[1].name)
        assertEquals(2.64, result.ingredients[1].amount, 0.01)

        // Step 3: Calcium Nitrate (2.0g / 3.78541L * 10L = 5.2834g)
        assertEquals("Calcium Nitrate (15.5-0-0)", result.ingredients[2].name)
        assertEquals(5.28, result.ingredients[2].amount, 0.01)
    }

    @Test
    fun calculatePreset_masterblend1USGallon_matches2_1_2Grams() {
        val result = NutrientSolutionCalculator.calculatePreset(
            formula = NutrientFormulaPreset.MASTERBLEND_LETTUCE,
            volume = 1.0,
            volumeUnit = VolumeUnit.US_GALLONS,
            strength = FeedingStrength.FULL_LETTUCE
        )

        assertEquals(2.0, result.ingredients[0].amount, 0.001)
        assertEquals(1.0, result.ingredients[1].amount, 0.001)
        assertEquals(2.0, result.ingredients[2].amount, 0.001)
    }

    @Test
    fun calculatePreset_nutrihydroSuper10L_fullAndHalfStrength() {
        val full = NutrientSolutionCalculator.calculatePreset(
            formula = NutrientFormulaPreset.NUTRIHYDRO_SUPER,
            volume = 10.0,
            volumeUnit = VolumeUnit.LITERS,
            strength = FeedingStrength.FULL_LETTUCE
        )
        assertEquals(2, full.ingredients.size)
        assertEquals(10.0, full.ingredients[0].amount, 0.001)
        assertEquals(10.0, full.ingredients[1].amount, 0.001)
        assertEquals(DosageUnit.MILLILITERS, full.ingredients[0].unit)

        val seedling = NutrientSolutionCalculator.calculatePreset(
            formula = NutrientFormulaPreset.NUTRIHYDRO_SUPER,
            volume = 10.0,
            volumeUnit = VolumeUnit.LITERS,
            strength = FeedingStrength.SEEDLING
        )
        assertEquals(5.0, seedling.ingredients[0].amount, 0.001)
        assertEquals(5.0, seedling.ingredients[1].amount, 0.001)
    }

    @Test
    fun calculatePreset_nutrihydroClassic10L_matches16mLEach() {
        val result = NutrientSolutionCalculator.calculatePreset(
            formula = NutrientFormulaPreset.NUTRIHYDRO_CLASSIC,
            volume = 10.0,
            volumeUnit = VolumeUnit.LITERS,
            strength = FeedingStrength.FULL_LETTUCE
        )
        assertEquals(16.0, result.ingredients[0].amount, 0.001)
        assertEquals(16.0, result.ingredients[1].amount, 0.001)
    }

    @Test
    fun calculatePreset_snap10L_matches25mLEach() {
        val result = NutrientSolutionCalculator.calculatePreset(
            formula = NutrientFormulaPreset.SNAP_HYDROPONICS,
            volume = 10.0,
            volumeUnit = VolumeUnit.LITERS,
            strength = FeedingStrength.FULL_LETTUCE
        )
        assertEquals(25.0, result.ingredients[0].amount, 0.001)
        assertEquals(25.0, result.ingredients[1].amount, 0.001)
    }

    @Test
    fun calculateCustom_scalesRatesByVolumeAndStrength() {
        val result = NutrientSolutionCalculator.calculateCustom(
            volume = 15.0,
            volumeUnit = VolumeUnit.LITERS,
            strength = FeedingStrength.EARLY_VEG,
            parts = listOf(
                CustomIngredientInput("Stock A", 2.0, DosageUnit.MILLILITERS),
                CustomIngredientInput("Stock B", 1.5, DosageUnit.MILLILITERS)
            )
        )
        assertEquals(2, result.ingredients.size)
        // 15 * 2.0 * 0.75 = 22.5
        assertEquals(22.5, result.ingredients[0].amount, 0.001)
        // 15 * 1.5 * 0.75 = 16.875
        assertEquals(16.875, result.ingredients[1].amount, 0.001)
    }
}
