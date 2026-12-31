package com.hydrotrack.app.domain.logic

import com.hydrotrack.app.domain.model.GrowthStage
import com.hydrotrack.app.domain.model.PhStatus
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class StageConfig(
    val germinationEndDay: Int = DEFAULT_GERMINATION_END_DAY,
    val seedlingEndDay: Int = DEFAULT_SEEDLING_END_DAY,
    val vegetativeEndDay: Int = DEFAULT_VEGETATIVE_END_DAY
) {
    companion object {
        const val DEFAULT_GERMINATION_END_DAY = 3
        const val DEFAULT_SEEDLING_END_DAY = 15
        const val DEFAULT_VEGETATIVE_END_DAY = 35
    }
}

data class GrowthProgress(
    val stage: GrowthStage,
    val daysElapsed: Int,
    val daysRemaining: Int,
    val progressFraction: Float,
    val isReadyToHarvest: Boolean
)

object GrowthStageCalculator {
    const val OPTIMAL_PH_MIN = 5.5
    const val OPTIMAL_PH_MAX = 6.5
    const val WARNING_PH_MIN = 5.0
    const val WARNING_PH_MAX = 7.0

    /**
     * 1-based day counter: the sowing date itself is Day 1, the next day is Day 2, etc.
     * Returns 0 if the sowing date is still in the future.
     */
    fun calculateDaysElapsed(sowingDate: LocalDate, today: LocalDate): Int {
        if (today.isBefore(sowingDate)) return 0
        return ChronoUnit.DAYS.between(sowingDate, today).toInt() + 1
    }

    /**
     * Harvest date corresponding to [targetHarvestDays] when sowing date is Day 1.
     * E.g. Day 36 is sowingDate + 35 days.
     */
    fun calculateHarvestDate(sowingDate: LocalDate, targetHarvestDays: Int): LocalDate {
        val safeTarget = targetHarvestDays.coerceAtLeast(1)
        return sowingDate.plusDays((safeTarget - 1).toLong())
    }

    fun calculateDaysRemaining(
        sowingDate: LocalDate,
        targetHarvestDays: Int,
        today: LocalDate
    ): Int {
        val harvestDate = calculateHarvestDate(sowingDate, targetHarvestDays)
        return ChronoUnit.DAYS.between(today, harvestDate).toInt().coerceAtLeast(0)
    }

    fun determineStage(
        daysElapsed: Int,
        config: StageConfig = StageConfig()
    ): GrowthStage {
        val safeDays = daysElapsed.coerceAtLeast(0)
        return when {
            safeDays <= config.germinationEndDay -> GrowthStage.GERMINATION
            safeDays <= config.seedlingEndDay -> GrowthStage.SEEDLING
            safeDays <= config.vegetativeEndDay -> GrowthStage.VEGETATIVE
            else -> GrowthStage.HARVEST_READY
        }
    }

    fun calculateProgressFraction(
        daysElapsed: Int,
        targetHarvestDays: Int
    ): Float {
        val safeTarget = targetHarvestDays.coerceAtLeast(1)
        return (daysElapsed.coerceAtLeast(0).toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
    }

    fun calculateProgress(
        sowingDate: LocalDate,
        targetHarvestDays: Int,
        today: LocalDate,
        config: StageConfig = StageConfig()
    ): GrowthProgress {
        val daysElapsed = calculateDaysElapsed(sowingDate, today)
        val daysRemaining = calculateDaysRemaining(sowingDate, targetHarvestDays, today)
        val stage = determineStage(daysElapsed, config)
        val fraction = calculateProgressFraction(daysElapsed, targetHarvestDays)
        val readyToHarvest = stage == GrowthStage.HARVEST_READY || daysRemaining == 0

        return GrowthProgress(
            stage = stage,
            daysElapsed = daysElapsed,
            daysRemaining = daysRemaining,
            progressFraction = fraction,
            isReadyToHarvest = readyToHarvest
        )
    }

    fun evaluatePh(ph: Double): PhStatus = when {
        ph in OPTIMAL_PH_MIN..OPTIMAL_PH_MAX -> PhStatus.OPTIMAL
        ph in WARNING_PH_MIN..WARNING_PH_MAX -> PhStatus.WARNING
        else -> PhStatus.CRITICAL
    }
}
