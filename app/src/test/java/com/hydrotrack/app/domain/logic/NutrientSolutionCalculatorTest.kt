package com.hydrotrack.app.domain.logic

import com.hydrotrack.app.data.local.entity.NutrientFormulaEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NutrientSolutionCalculatorTest {

    @Test
    fun masterblend81536_10L_fullLettuceStrength() {
        val masterblend = DefaultLettuceFormulas.defaultByKey(DefaultLettuceFormulas.KEY_MASTERBLEND_8_15_36)
        assertNotNull(masterblend)

        val result = NutrientSolutionCalculator.calculateForFormula(
            formula = masterblend!!,
            volume = 10.0,
            volumeUnit = VolumeUnit.LITERS,
            strength = FeedingStrength.FULL_LETTUCE
        )

        assertEquals(10.0, result.volumeLiters, 0.001)
        assertEquals(3, result.ingredients.size)
        // 0.60 g/L * 10L = 6.00 g MasterBlend 8-15-36
        assertEquals("MasterBlend 8-15-36 Lettuce", result.ingredients[0].name)
        assertEquals(6.00, result.ingredients[0].amount, 0.001)
        assertEquals(DosageUnit.GRAMS, result.ingredients[0].unit)

        // 0.37 g/L * 10L = 3.70 g Epsom Salt
        assertEquals("Epsom Salt (Magnesium Sulfate)", result.ingredients[1].name)
        assertEquals(3.70, result.ingredients[1].amount, 0.001)

        // 0.65 g/L * 10L = 6.50 g Calcium Nitrate
        assertEquals("Calcium Nitrate (15.5-0-0)", result.ingredients[2].name)
        assertEquals(6.50, result.ingredients[2].amount, 0.001)
    }

    @Test
    fun masterblend81536_5USGallons_matches150ppmLettucePackSpec() {
        val masterblend = DefaultLettuceFormulas.defaultByKey(DefaultLettuceFormulas.KEY_MASTERBLEND_8_15_36)!!
        val result = NutrientSolutionCalculator.calculateForFormula(
            formula = masterblend,
            volume = 5.0,
            volumeUnit = VolumeUnit.US_GALLONS,
            strength = FeedingStrength.FULL_LETTUCE
        )

        // 5 US gal = 18.927 L -> ~11.36g MB 8-15-36, ~7.00g Epsom, ~12.30g CalNit
        assertEquals(11.36, result.ingredients[0].amount, 0.05)
        assertEquals(7.00, result.ingredients[1].amount, 0.05)
        assertEquals(12.30, result.ingredients[2].amount, 0.05)
    }

    @Test
    fun nutrihydroSuper10L_fullAndSeedlingStrength() {
        val nutrihydro = DefaultLettuceFormulas.defaultByKey(DefaultLettuceFormulas.KEY_NUTRIHYDRO_SUPER)!!
        val full = NutrientSolutionCalculator.calculateForFormula(
            formula = nutrihydro,
            volume = 10.0,
            volumeUnit = VolumeUnit.LITERS,
            strength = FeedingStrength.FULL_LETTUCE
        )
        assertEquals(2, full.ingredients.size)
        assertEquals(10.0, full.ingredients[0].amount, 0.001)
        assertEquals(10.0, full.ingredients[1].amount, 0.001)
        assertEquals(DosageUnit.MILLILITERS, full.ingredients[0].unit)

        val seedling = NutrientSolutionCalculator.calculateForFormula(
            formula = nutrihydro,
            volume = 10.0,
            volumeUnit = VolumeUnit.LITERS,
            strength = FeedingStrength.SEEDLING
        )
        assertEquals(5.0, seedling.ingredients[0].amount, 0.001)
        assertEquals(5.0, seedling.ingredients[1].amount, 0.001)
    }

    @Test
    fun nutrihydroClassicAndSnap_10L_matchesLettuceRates() {
        val nhClassic = DefaultLettuceFormulas.defaultByKey(DefaultLettuceFormulas.KEY_NUTRIHYDRO_CLASSIC)!!
        val nhResult = NutrientSolutionCalculator.calculateForFormula(nhClassic, 10.0)
        assertEquals(16.0, nhResult.ingredients[0].amount, 0.001)
        assertEquals(16.0, nhResult.ingredients[1].amount, 0.001)

        val snap = DefaultLettuceFormulas.defaultByKey(DefaultLettuceFormulas.KEY_SNAP_LETTUCE)!!
        val snapResult = NutrientSolutionCalculator.calculateForFormula(snap, 10.0)
        assertEquals(25.0, snapResult.ingredients[0].amount, 0.001)
        assertEquals(25.0, snapResult.ingredients[1].amount, 0.001)
    }

    @Test
    fun editedFormula_scalesCustomUserRatesAccurately() {
        val edited = NutrientFormulaEntity(
            name = "My Custom Lettuce Blend",
            shortLabel = "My Lettuce",
            dosageUnit = DosageUnit.GRAMS.name,
            part1Name = "MasterBlend 8-15-36",
            part1PerLiter = 0.64,
            part2Name = "Epsom Salt",
            part2PerLiter = 0.32,
            part3Name = "Calcium Nitrate",
            part3PerLiter = 0.64
        )

        val result = NutrientSolutionCalculator.calculateForFormula(
            formula = edited,
            volume = 15.0,
            volumeUnit = VolumeUnit.LITERS,
            strength = FeedingStrength.EARLY_VEG
        )
        assertEquals(3, result.ingredients.size)
        // 15 * 0.64 * 0.75 = 7.20g
        assertEquals(7.20, result.ingredients[0].amount, 0.001)
        // 15 * 0.32 * 0.75 = 3.60g
        assertEquals(3.60, result.ingredients[1].amount, 0.001)
        assertEquals(7.20, result.ingredients[2].amount, 0.001)
    }

    @Test
    fun allDefaultFormulas_areLettuceFormulas() {
        val defaults = DefaultLettuceFormulas.allDefaults()
        assertEquals(5, defaults.size)
        assertTrue(defaults.all { it.name.contains("Lettuce", ignoreCase = true) })
    }
}
