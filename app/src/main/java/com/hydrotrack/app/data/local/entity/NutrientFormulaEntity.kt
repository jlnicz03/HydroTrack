package com.hydrotrack.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.hydrotrack.app.domain.logic.DosageUnit
import com.hydrotrack.app.domain.logic.NutrientIngredientSpec

@Entity(tableName = "nutrient_formulas")
data class NutrientFormulaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val presetKey: String? = null,
    val name: String,
    val shortLabel: String,
    val dosageUnit: String = DosageUnit.MILLILITERS.name,
    val part1Name: String,
    val part1PerLiter: Double,
    val part1Note: String = "Add to water first and stir thoroughly",
    val part2Name: String = "",
    val part2PerLiter: Double = 0.0,
    val part2Note: String = "Add second and stir thoroughly",
    val part3Name: String = "",
    val part3PerLiter: Double = 0.0,
    val part3Note: String = "Add last and stir thoroughly",
    val targetPhRange: String = "5.5 – 6.5",
    val targetEcRange: String = "1.0 – 1.4 mS/cm",
    val mixingWarning: String = "Always dissolve or dilute each part into water separately, stirring well between additions.",
    val sortOrder: Int = 0
) {
    fun resolvedDosageUnit(): DosageUnit =
        DosageUnit.entries.firstOrNull { it.name.equals(dosageUnit, ignoreCase = true) }
            ?: DosageUnit.MILLILITERS

    fun toIngredientSpecs(): List<NutrientIngredientSpec> {
        val unit = resolvedDosageUnit()
        return buildList {
            if (part1Name.isNotBlank() && part1PerLiter > 0.0) {
                add(
                    NutrientIngredientSpec(
                        name = part1Name.trim(),
                        perLiterAtFullStrength = part1PerLiter,
                        unit = unit,
                        stepOrder = 1,
                        note = part1Note.ifBlank { "Add first and stir thoroughly" }
                    )
                )
            }
            if (part2Name.isNotBlank() && part2PerLiter > 0.0) {
                add(
                    NutrientIngredientSpec(
                        name = part2Name.trim(),
                        perLiterAtFullStrength = part2PerLiter,
                        unit = unit,
                        stepOrder = 2,
                        note = part2Note.ifBlank { "Add second and stir thoroughly" }
                    )
                )
            }
            if (part3Name.isNotBlank() && part3PerLiter > 0.0) {
                add(
                    NutrientIngredientSpec(
                        name = part3Name.trim(),
                        perLiterAtFullStrength = part3PerLiter,
                        unit = unit,
                        stepOrder = 3,
                        note = part3Note.ifBlank { "Add last and stir thoroughly" }
                    )
                )
            }
        }
    }
}
