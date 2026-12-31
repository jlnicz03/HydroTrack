package com.hydrotrack.app.domain.logic

import java.time.LocalDate

data class MilestoneTemplate(
    val dayNumber: Int,
    val title: String
)

data class GeneratedMilestoneTask(
    val title: String,
    val dueDate: LocalDate,
    val dayOffset: Int
)

object MilestoneGenerator {
    const val DEFAULT_TARGET_HARVEST_DAYS = 36

    // 1-based milestone day numbers where Day 1 is the sowing date itself
    val preHarvestMilestones: List<MilestoneTemplate> = listOf(
        MilestoneTemplate(1, "Sow seeds & keep covered/moist"),
        MilestoneTemplate(3, "Check germination & moisture"),
        MilestoneTemplate(6, "Move seedlings to light-blocked 7x6 rack / introduce light"),
        MilestoneTemplate(10, "Check roots & light-leak / algae prevention"),
        MilestoneTemplate(15, "Transplant to main hydroponic system & mix vegetative nutrient solution"),
        MilestoneTemplate(22, "Check pH/EC & top up nutrient solution"),
        MilestoneTemplate(29, "Final nutrient top-up & inspect leaves/roots")
    )

    const val HARVEST_TASK_TITLE = "Harvest ready!"

    fun dateForDay(sowingDate: LocalDate, dayNumber: Int): LocalDate {
        val daysToAdd = (dayNumber - 1).coerceAtLeast(0)
        return sowingDate.plusDays(daysToAdd.toLong())
    }

    fun generateMilestones(
        sowingDate: LocalDate,
        targetHarvestDays: Int = DEFAULT_TARGET_HARVEST_DAYS
    ): List<GeneratedMilestoneTask> {
        val safeHarvestDay = targetHarvestDays.coerceAtLeast(1)
        val milestones = preHarvestMilestones
            .filter { it.dayNumber < safeHarvestDay }
            .map { template ->
                GeneratedMilestoneTask(
                    title = template.title,
                    dueDate = dateForDay(sowingDate, template.dayNumber),
                    dayOffset = template.dayNumber
                )
            }

        return milestones + GeneratedMilestoneTask(
            title = HARVEST_TASK_TITLE,
            dueDate = dateForDay(sowingDate, safeHarvestDay),
            dayOffset = safeHarvestDay
        )
    }
}
