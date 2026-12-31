package com.hydrotrack.app.domain.logic

enum class GerminationQuality(val label: String) {
    EXCELLENT("Excellent"),
    FAIR("Fair"),
    LOW("Low")
}

data class GerminationSummary(
    val germinatedCount: Int,
    val totalSeedsSown: Int,
    val ratePercent: Double,
    val quality: GerminationQuality
)

data class SurvivalSummary(
    val healthySeedlingsCount: Int,
    val baseCount: Int,
    val totalSeedsSown: Int,
    val survivalRatePercent: Double,
    val overallYieldPercent: Double,
    val quality: GerminationQuality,
    val basedOnGerminated: Boolean
)

object GerminationRateCalculator {
    const val EXCELLENT_GERM_THRESHOLD = 85.0
    const val FAIR_GERM_THRESHOLD = 70.0

    const val EXCELLENT_SURVIVAL_THRESHOLD = 90.0
    const val FAIR_SURVIVAL_THRESHOLD = 75.0

    fun calculate(
        germinatedCount: Int?,
        totalSeedsSown: Int?
    ): GerminationSummary? {
        if (germinatedCount == null || totalSeedsSown == null) return null
        if (totalSeedsSown <= 0 || germinatedCount < 0) return null

        val clampedGerminated = germinatedCount.coerceAtMost(totalSeedsSown)
        val ratePercent = ((clampedGerminated.toDouble() / totalSeedsSown.toDouble()) * 100.0)
            .coerceIn(0.0, 100.0)
        val quality = when {
            ratePercent >= EXCELLENT_GERM_THRESHOLD -> GerminationQuality.EXCELLENT
            ratePercent >= FAIR_GERM_THRESHOLD -> GerminationQuality.FAIR
            else -> GerminationQuality.LOW
        }

        return GerminationSummary(
            germinatedCount = clampedGerminated,
            totalSeedsSown = totalSeedsSown,
            ratePercent = ratePercent,
            quality = quality
        )
    }

    fun calculateSurvival(
        healthySeedlingsCount: Int?,
        germinatedCount: Int?,
        totalSeedsSown: Int?
    ): SurvivalSummary? {
        if (healthySeedlingsCount == null || healthySeedlingsCount < 0) return null
        val safeSown = totalSeedsSown?.takeIf { it > 0 } ?: return null
        val validGerminated = germinatedCount?.takeIf { it > 0 }
        val baseCount = validGerminated ?: safeSown
        val clampedHealthy = healthySeedlingsCount.coerceAtMost(baseCount)

        val survivalPercent = ((clampedHealthy.toDouble() / baseCount.toDouble()) * 100.0)
            .coerceIn(0.0, 100.0)
        val overallYieldPercent = ((clampedHealthy.toDouble() / safeSown.toDouble()) * 100.0)
            .coerceIn(0.0, 100.0)

        val quality = when {
            survivalPercent >= EXCELLENT_SURVIVAL_THRESHOLD -> GerminationQuality.EXCELLENT
            survivalPercent >= FAIR_SURVIVAL_THRESHOLD -> GerminationQuality.FAIR
            else -> GerminationQuality.LOW
        }

        return SurvivalSummary(
            healthySeedlingsCount = clampedHealthy,
            baseCount = baseCount,
            totalSeedsSown = safeSown,
            survivalRatePercent = survivalPercent,
            overallYieldPercent = overallYieldPercent,
            quality = quality,
            basedOnGerminated = validGerminated != null
        )
    }
}
