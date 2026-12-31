package com.hydrotrack.app.domain.logic

enum class VolumeUnit(
    val displayName: String,
    val shortLabel: String,
    val litersPerUnit: Double
) {
    LITERS("Liters", "L", 1.0),
    US_GALLONS("US Gallons", "gal", 3.78541)
}

enum class DosageUnit(val symbol: String) {
    GRAMS("g"),
    MILLILITERS("mL")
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
    STRONG("Strong / Mature (120%)", "120%", 1.20, "Mature / Heavy • EC ~1.5–1.6")
}

data class NutrientIngredientSpec(
    val name: String,
    val perLiterAtFullStrength: Double,
    val unit: DosageUnit,
    val stepOrder: Int,
    val note: String
)

enum class NutrientFormulaPreset(
    val displayName: String,
    val shortLabel: String,
    val subtitle: String,
    val targetPhRange: String,
    val targetEcRange: String,
    val mixingWarning: String,
    val ingredients: List<NutrientIngredientSpec>
) {
    MASTERBLEND_LETTUCE(
        displayName = "MasterBlend 4-18-38 (Lettuce 2:2:1)",
        shortLabel = "MasterBlend",
        subtitle = "Dry 3-part kit • 2.0g : 2.0g : 1.0g per US gal",
        targetPhRange = "5.5 – 6.5",
        targetEcRange = "1.0 – 1.4 mS/cm",
        mixingWarning = "Dissolve each dry salt completely in water one at a time. Always add Calcium Nitrate LAST to prevent calcium precipitation.",
        ingredients = listOf(
            NutrientIngredientSpec(
                name = "MasterBlend 4-18-38",
                perLiterAtFullStrength = 2.0 / 3.78541,
                unit = DosageUnit.GRAMS,
                stepOrder = 1,
                note = "Dissolve completely in water first"
            ),
            NutrientIngredientSpec(
                name = "Epsom Salt (Magnesium Sulfate)",
                perLiterAtFullStrength = 1.0 / 3.78541,
                unit = DosageUnit.GRAMS,
                stepOrder = 2,
                note = "Add second and stir until dissolved"
            ),
            NutrientIngredientSpec(
                name = "Calcium Nitrate (15.5-0-0)",
                perLiterAtFullStrength = 2.0 / 3.78541,
                unit = DosageUnit.GRAMS,
                stepOrder = 3,
                note = "Add last and stir thoroughly"
            )
        )
    ),
    NUTRIHYDRO_SUPER(
        displayName = "NutriHydro Lettuce (Super Conc. 1 mL/L)",
        shortLabel = "NutriHydro 1mL",
        subtitle = "Liquid A+B • 1.0 mL Part A + 1.0 mL Part B per Liter",
        targetPhRange = "5.5 – 6.0",
        targetEcRange = "1.2 – 1.4 mS/cm",
        mixingWarning = "Never mix undiluted Part A and Part B directly together. Dilute Part A into water first, stir well, then add Part B.",
        ingredients = listOf(
            NutrientIngredientSpec(
                name = "NutriHydro Part A (Grow)",
                perLiterAtFullStrength = 1.0,
                unit = DosageUnit.MILLILITERS,
                stepOrder = 1,
                note = "Measure into water first and stir"
            ),
            NutrientIngredientSpec(
                name = "NutriHydro Part B (Bloom)",
                perLiterAtFullStrength = 1.0,
                unit = DosageUnit.MILLILITERS,
                stepOrder = 2,
                note = "Add second, stir well, then check EC & pH"
            )
        )
    ),
    NUTRIHYDRO_CLASSIC(
        displayName = "NutriHydro Lettuce (Classic / Shake Pack 1.6 mL/L)",
        shortLabel = "NutriHydro 1.6mL",
        subtitle = "Liquid A+B • 1.6 mL Grow + 1.6 mL Bloom per Liter (~850 PPM)",
        targetPhRange = "5.5 – 6.5",
        targetEcRange = "1.2 – 1.5 mS/cm",
        mixingWarning = "Use separate syringes or rinse between parts. Stir Grow solution completely into water before adding Bloom solution.",
        ingredients = listOf(
            NutrientIngredientSpec(
                name = "NutriHydro Grow Solution (Part A)",
                perLiterAtFullStrength = 1.6,
                unit = DosageUnit.MILLILITERS,
                stepOrder = 1,
                note = "Pour into water first and stir thoroughly"
            ),
            NutrientIngredientSpec(
                name = "NutriHydro Bloom Solution (Part B)",
                perLiterAtFullStrength = 1.6,
                unit = DosageUnit.MILLILITERS,
                stepOrder = 2,
                note = "Add second and verify TDS / pH"
            )
        )
    ),
    SNAP_HYDROPONICS(
        displayName = "SNAP Hydroponics (UPLB A+B)",
        shortLabel = "SNAP (UPLB)",
        subtitle = "Liquid A+B • 2.5 mL SNAP A + 2.5 mL SNAP B per Liter (25 mL / 10 L)",
        targetPhRange = "5.5 – 6.5",
        targetEcRange = "1.0 – 1.4 mS/cm",
        mixingWarning = "Add SNAP A to water and stir well before adding SNAP B. Keep Kratky water level ~1–2 cm touching the bottom of the plug cup.",
        ingredients = listOf(
            NutrientIngredientSpec(
                name = "SNAP A Solution",
                perLiterAtFullStrength = 2.5,
                unit = DosageUnit.MILLILITERS,
                stepOrder = 1,
                note = "Add to water first and stir well"
            ),
            NutrientIngredientSpec(
                name = "SNAP B Solution",
                perLiterAtFullStrength = 2.5,
                unit = DosageUnit.MILLILITERS,
                stepOrder = 2,
                note = "Add second and stir thoroughly"
            )
        )
    ),
    GH_FLORA_SERIES(
        displayName = "GH FloraSeries (Lettuce / Mild Veg)",
        shortLabel = "GH FloraSeries",
        subtitle = "Liquid 3-part • Micro 1.25 : Gro 1.25 : Bloom 0.65 mL/L",
        targetPhRange = "5.5 – 6.5",
        targetEcRange = "1.0 – 1.4 mS/cm",
        mixingWarning = "Always add FloraMicro to fresh water FIRST before FloraGro and FloraBloom to avoid nutrient lockout.",
        ingredients = listOf(
            NutrientIngredientSpec(
                name = "FloraMicro",
                perLiterAtFullStrength = 1.25,
                unit = DosageUnit.MILLILITERS,
                stepOrder = 1,
                note = "Always add to water first and stir"
            ),
            NutrientIngredientSpec(
                name = "FloraGro",
                perLiterAtFullStrength = 1.25,
                unit = DosageUnit.MILLILITERS,
                stepOrder = 2,
                note = "Add second and stir"
            ),
            NutrientIngredientSpec(
                name = "FloraBloom",
                perLiterAtFullStrength = 0.65,
                unit = DosageUnit.MILLILITERS,
                stepOrder = 3,
                note = "Add last, stir, and balance pH"
            )
        )
    ),
    CUSTOM(
        displayName = "Custom Nutrient Recipe",
        shortLabel = "Custom",
        subtitle = "Enter your own per-liter dose for Part A, Part B, and optional Part C",
        targetPhRange = "5.5 – 6.5",
        targetEcRange = "Check brand label",
        mixingWarning = "Dissolve or dilute each part into water separately, stirring well between additions before measuring pH and EC.",
        ingredients = emptyList()
    )
}

data class CustomIngredientInput(
    val name: String,
    val perLiterRate: Double,
    val unit: DosageUnit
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
    val formula: NutrientFormulaPreset,
    val strength: FeedingStrength,
    val ingredients: List<CalculatedIngredient>
)

object NutrientSolutionCalculator {

    fun toLiters(volume: Double, unit: VolumeUnit): Double {
        if (volume <= 0.0) return 0.0
        return volume * unit.litersPerUnit
    }

    fun calculatePreset(
        formula: NutrientFormulaPreset,
        volume: Double,
        volumeUnit: VolumeUnit = VolumeUnit.LITERS,
        strength: FeedingStrength = FeedingStrength.FULL_LETTUCE
    ): NutrientMixResult {
        val liters = toLiters(volume, volumeUnit)
        val calculated = formula.ingredients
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
            formula = formula,
            strength = strength,
            ingredients = calculated
        )
    }

    fun calculateCustom(
        volume: Double,
        volumeUnit: VolumeUnit = VolumeUnit.LITERS,
        strength: FeedingStrength = FeedingStrength.FULL_LETTUCE,
        parts: List<CustomIngredientInput>
    ): NutrientMixResult {
        val liters = toLiters(volume, volumeUnit)
        val calculated = parts
            .filter { it.name.isNotBlank() && it.perLiterRate > 0.0 }
            .mapIndexed { index, part ->
                CalculatedIngredient(
                    name = part.name.trim(),
                    amount = liters * part.perLiterRate * strength.multiplier,
                    unit = part.unit,
                    stepOrder = index + 1,
                    note = "Add step ${index + 1} to water and stir thoroughly"
                )
            }

        return NutrientMixResult(
            volumeLiters = liters,
            formula = NutrientFormulaPreset.CUSTOM,
            strength = strength,
            ingredients = calculated
        )
    }
}
