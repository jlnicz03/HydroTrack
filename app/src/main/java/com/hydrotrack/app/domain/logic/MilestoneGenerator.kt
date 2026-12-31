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

    // 1-based milestone day numbers (Day 1 = sowing day, Day 3 = end of germination, Day 15 = end of seedling & transfer)
    val preHarvestMilestones: List<MilestoneTemplate> = listOf(
        MilestoneTemplate(1, "Sow seeds & keep covered/moist"),
        MilestoneTemplate(3, "End of germination: uncover sprouts & move to light-blocked 7x6 rack / introduce light"),
        MilestoneTemplate(7, "Check seedling roots, moisture & light-leak / algae prevention"),
        MilestoneTemplate(11, "Inspect seedling plugs & top up half-strength nutrient solution"),
        MilestoneTemplate(15, "End of seedling stage: transfer to growing area & mix vegetative nutrient solution"),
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
