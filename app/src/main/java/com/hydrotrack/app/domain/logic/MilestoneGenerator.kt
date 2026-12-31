package com.hydrotrack.app.domain.logic

import java.time.LocalDate

data class MilestoneTemplate(
    val dayOffset: Int,
    val title: String
)

data class GeneratedMilestoneTask(
    val title: String,
    val dueDate: LocalDate,
    val dayOffset: Int
)

object MilestoneGenerator {
    const val DEFAULT_TARGET_HARVEST_DAYS = 36

    val preHarvestMilestones: List<MilestoneTemplate> = listOf(
        MilestoneTemplate(0, "Sow seeds & keep covered/moist"),
        MilestoneTemplate(3, "Check germination & moisture"),
        MilestoneTemplate(6, "Move seedlings to light-blocked 7x6 rack / introduce light"),
        MilestoneTemplate(10, "Check roots & light-leak / algae prevention"),
        MilestoneTemplate(15, "Transplant to main hydroponic system & mix vegetative nutrient solution"),
        MilestoneTemplate(22, "Check pH/EC & top up nutrient solution"),
        MilestoneTemplate(29, "Final nutrient top-up & inspect leaves/roots")
    )

    const val HARVEST_TASK_TITLE = "Harvest ready!"

    fun generateMilestones(
        sowingDate: LocalDate,
        targetHarvestDays: Int = DEFAULT_TARGET_HARVEST_DAYS
    ): List<GeneratedMilestoneTask> {
        val safeHarvestDay = targetHarvestDays.coerceAtLeast(1)
        val milestones = preHarvestMilestones
            .filter { it.dayOffset < safeHarvestDay }
            .map { template ->
                GeneratedMilestoneTask(
                    title = template.title,
                    dueDate = sowingDate.plusDays(template.dayOffset.toLong()),
                    dayOffset = template.dayOffset
                )
            }

        return milestones + GeneratedMilestoneTask(
            title = HARVEST_TASK_TITLE,
            dueDate = sowingDate.plusDays(safeHarvestDay.toLong()),
            dayOffset = safeHarvestDay
        )
    }
}
