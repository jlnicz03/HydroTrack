package com.hydrotrack.app.domain.logic

import com.hydrotrack.app.data.local.entity.NutrientFormulaEntity

enum class VolumeUnit(
    val displayName: String,
    val shortLabel: String,
    val litersPerUnit: Double
) {
    LITERS("Liters", "L", 1.0),
    US_GALLONS("US Gallons", "gal", 3.78541)
}

enum class DosageUnit(val symbol: String, val perLiterLabel: String) {
    GRAMS("g", "g/L"),
    MILLILITERS("mL", "mL/L")
}

enum class FeedingStrength(
    val label: String,
    val shortLabel: String,
    val multiplier: Double,
    val stageHint: String
) {
    SEEDLING("Seedling (50%)", "50%", 0.50, "Days 6–14 • EC ~0.6–0.7"),
    EARLY_VEG("Early Veg (75%)", "75%", 0.75, "Transplant • EC ~0.9–1.0"),
    FULL_LETTUCE("Lettuce Full (100%)", "100%", 1.00, "Vegetative • EC ~1.2–1.4"),
    STRONG("Mature / Strong (120%)", "120%", 1.20, "Final stretch • EC ~1.4–1.6")
}

data class NutrientIngredientSpec(
    val name: String,
    val perLiterAtFullStrength: Double,
    val unit: DosageUnit,
    val stepOrder: Int,
    val note: String
)

data class CalculatedIngredient(
    val name: String,
    val amount: Double,
    val unit: DosageUnit,
    val stepOrder: Int,
    val note: String
)

data class NutrientMixResult(
    val volumeLiters: Double,
    val formulaName: String,
    val strength: FeedingStrength,
    val ingredients: List<CalculatedIngredient>,
    val targetPhRange: String,
    val targetEcRange: String,
    val mixingWarning: String
)

object DefaultLettuceFormulas {
    const val KEY_MASTERBLEND_8_15_36 = "masterblend_8_15_36_lettuce"
    const val KEY_NUTRIHYDRO_SUPER = "nutrihydro_lettuce_1ml"
    const val KEY_NUTRIHYDRO_CLASSIC = "nutrihydro_lettuce_1_6ml"
    const val KEY_SNAP_LETTUCE = "snap_lettuce_ab"
    const val KEY_GH_FLORA_LETTUCE = "gh_flora_lettuce"

    fun allDefaults(): List<NutrientFormulaEntity> = listOf(
        NutrientFormulaEntity(
            presetKey = KEY_MASTERBLEND_8_15_36,
            name = "MasterBlend 8-15-36 (Lettuce Formula)",
            shortLabel = "MasterBlend 8-15-36",
            dosageUnit = DosageUnit.GRAMS.name,
            part1Name = "MasterBlend 8-15-36 Lettuce",
            part1PerLiter = 0.60,
            part1Note = "Dissolve completely in water first",
            part2Name = "Epsom Salt (Magnesium Sulfate)",
            part2PerLiter = 0.37,
            part2Note = "Add second and stir until fully dissolved",
            part3Name = "Calcium Nitrate (15.5-0-0)",
            part3PerLiter = 0.65,
            part3Note = "Add LAST — never mix dry with MasterBlend or Epsom",
            targetPhRange = "5.5 – 6.5",
            targetEcRange = "1.2 – 1.4 mS/cm",
            mixingWarning = "MasterBlend 8-15-36 Lettuce (~150 ppm N): Dissolve 8-15-36 first, Epsom Salt second, and Calcium Nitrate LAST to prevent calcium lockout.",
            sortOrder = 0
        ),
        NutrientFormulaEntity(
            presetKey = KEY_NUTRIHYDRO_SUPER,
            name = "NutriHydro Lettuce (Super Conc. 1 mL/L)",
            shortLabel = "NutriHydro 1mL",
            dosageUnit = DosageUnit.MILLILITERS.name,
            part1Name = "NutriHydro Part A (Lettuce Grow)",
            part1PerLiter = 1.00,
            part1Note = "Add to water first and stir thoroughly",
            part2Name = "NutriHydro Part B (Lettuce Bloom)",
            part2PerLiter = 1.00,
            part2Note = "Add second, stir well, then check EC & pH",
            part3Name = "",
            part3PerLiter = 0.0,
            part3Note = "",
            targetPhRange = "5.5 – 6.0",
            targetEcRange = "1.2 – 1.4 mS/cm",
            mixingWarning = "Never mix undiluted NutriHydro Part A and Part B together. Dilute Part A in water first, stir well, then add Part B.",
            sortOrder = 1
        ),
        NutrientFormulaEntity(
            presetKey = KEY_NUTRIHYDRO_CLASSIC,
            name = "NutriHydro Lettuce (Shake Pack 1.6 mL/L)",
            shortLabel = "NutriHydro 1.6mL",
            dosageUnit = DosageUnit.MILLILITERS.name,
            part1Name = "NutriHydro Grow Solution (Part A)",
            part1PerLiter = 1.60,
            part1Note = "Pour into water first and stir thoroughly",
            part2Name = "NutriHydro Bloom Solution (Part B)",
            part2PerLiter = 1.60,
            part2Note = "Add second and verify TDS (~850 ppm) & pH",
            part3Name = "",
            part3PerLiter = 0.0,
            part3Note = "",
            targetPhRange = "5.5 – 6.5",
            targetEcRange = "1.2 – 1.5 mS/cm",
            mixingWarning = "Use separate syringes or rinse between parts. Stir Grow solution completely into water before adding Bloom solution.",
            sortOrder = 2
        ),
        NutrientFormulaEntity(
            presetKey = KEY_SNAP_LETTUCE,
            name = "SNAP Hydroponics (Lettuce Formula)",
            shortLabel = "SNAP Lettuce",
            dosageUnit = DosageUnit.MILLILITERS.name,
            part1Name = "SNAP A (Lettuce)",
            part1PerLiter = 2.50,
            part1Note = "Mix into water first and stir well (25 mL / 10 L)",
            part2Name = "SNAP B (Lettuce)",
            part2PerLiter = 2.50,
            part2Note = "Add SNAP B second and stir thoroughly",
            part3Name = "",
            part3PerLiter = 0.0,
            part3Note = "",
            targetPhRange = "5.5 – 6.5",
            targetEcRange = "1.0 – 1.4 mS/cm",
            mixingWarning = "Add SNAP A to water and stir well before adding SNAP B. Keep Kratky solution ~1–2 cm touching the bottom of the plug cup.",
            sortOrder = 3
        ),
        NutrientFormulaEntity(
            presetKey = KEY_GH_FLORA_LETTUCE,
            name = "GH FloraSeries (Lettuce Formula)",
            shortLabel = "GH Flora Lettuce",
            dosageUnit = DosageUnit.MILLILITERS.name,
            part1Name = "FloraMicro",
            part1PerLiter = 1.25,
            part1Note = "Always add FloraMicro to fresh water FIRST",
            part2Name = "FloraGro",
            part2PerLiter = 1.25,
            part2Note = "Add second and stir well",
            part3Name = "FloraBloom",
            part3PerLiter = 0.65,
            part3Note = "Add last, stir, and balance pH",
            targetPhRange = "5.5 – 6.5",
            targetEcRange = "1.0 – 1.4 mS/cm",
            mixingWarning = "Always add FloraMicro to fresh water FIRST before FloraGro and FloraBloom to prevent nutrient lockout.",
            sortOrder = 4
        )
    )

    fun defaultByKey(presetKey: String?): NutrientFormulaEntity? =
        presetKey?.let { key -> allDefaults().firstOrNull { it.presetKey == key } }
}

object NutrientSolutionCalculator {

    fun toLiters(volume: Double, unit: VolumeUnit): Double {
        if (volume <= 0.0) return 0.0
        return volume * unit.litersPerUnit
    }

    fun calculateForFormula(
        formula: NutrientFormulaEntity,
        volume: Double,
        volumeUnit: VolumeUnit = VolumeUnit.LITERS,
        strength: FeedingStrength = FeedingStrength.FULL_LETTUCE
    ): NutrientMixResult {
        val liters = toLiters(volume, volumeUnit)
        val calculated = formula.toIngredientSpecs()
            .sortedBy { it.stepOrder }
            .map { spec ->
                CalculatedIngredient(
                    name = spec.name,
                    amount = liters * spec.perLiterAtFullStrength * strength.multiplier,
                    unit = spec.unit,
                    stepOrder = spec.stepOrder,
                    note = spec.note
                )
            }

        return NutrientMixResult(
            volumeLiters = liters,
            formulaName = formula.name,
            strength = strength,
            ingredients = calculated,
            targetPhRange = formula.targetPhRange,
            targetEcRange = formula.targetEcRange,
            mixingWarning = formula.mixingWarning
        )
    }
}
