package com.hydrotrack.app.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class MilestoneGeneratorTest {

    @Test
    fun generateMilestones_default36Days_producesAllEightExpectedMilestones() {
        val sowingDate = LocalDate.of(2026, 5, 1)
        val milestones = MilestoneGenerator.generateMilestones(sowingDate)

        assertEquals(8, milestones.size)
        assertEquals(listOf(0, 3, 6, 10, 15, 22, 29, 36), milestones.map { it.dayOffset })
        assertEquals(
            listOf(
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 4),
                LocalDate.of(2026, 5, 7),
                LocalDate.of(2026, 5, 11),
                LocalDate.of(2026, 5, 16),
                LocalDate.of(2026, 5, 23),
                LocalDate.of(2026, 5, 30),
                LocalDate.of(2026, 6, 6)
            ),
            milestones.map { it.dueDate }
        )
        assertEquals("Sow seeds & keep covered/moist", milestones[0].title)
        assertEquals("Move seedlings to light-blocked 7x6 rack / introduce light", milestones[2].title)
        assertEquals("Transplant to main hydroponic system & mix vegetative nutrient solution", milestones[4].title)
        assertEquals("Harvest ready!", milestones.last().title)
    }

    @Test
    fun generateMilestones_staggeredBatches_maintainsIndependentAnchoredDates() {
        val batch1Sow = LocalDate.of(2026, 1, 1)
        val batch2Sow = LocalDate.of(2026, 1, 15)
        val batch3Sow = LocalDate.of(2026, 2, 1)

        val m1 = MilestoneGenerator.generateMilestones(batch1Sow)
        val m2 = MilestoneGenerator.generateMilestones(batch2Sow)
        val m3 = MilestoneGenerator.generateMilestones(batch3Sow)

        // Check Day 15 transplant date across all 3 staggered batches
        assertEquals(LocalDate.of(2026, 1, 16), m1.first { it.dayOffset == 15 }.dueDate)
        assertEquals(LocalDate.of(2026, 1, 30), m2.first { it.dayOffset == 15 }.dueDate)
        assertEquals(LocalDate.of(2026, 2, 16), m3.first { it.dayOffset == 15 }.dueDate)

        // Check Day 36 harvest date across staggered batches including February boundary
        assertEquals(LocalDate.of(2026, 2, 6), m1.last().dueDate)
        assertEquals(LocalDate.of(2026, 2, 20), m2.last().dueDate)
        assertEquals(LocalDate.of(2026, 3, 9), m3.last().dueDate)
    }

    @Test
    fun generateMilestones_customHarvestTarget_adjustsFinalHarvestMilestone() {
        val sowingDate = LocalDate.of(2026, 4, 10)
        val milestones = MilestoneGenerator.generateMilestones(sowingDate, targetHarvestDays = 42)

        assertEquals(8, milestones.size)
        assertEquals(42, milestones.last().dayOffset)
        assertEquals(LocalDate.of(2026, 5, 22), milestones.last().dueDate)
        assertEquals("Harvest ready!", milestones.last().title)
    }
}
