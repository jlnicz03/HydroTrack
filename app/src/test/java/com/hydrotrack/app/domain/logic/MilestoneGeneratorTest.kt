package com.hydrotrack.app.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MilestoneGeneratorTest {

    @Test
    fun generateMilestones_default36Days_alignsWithDay3GermEndAndDay15Transfer() {
        val sowingDate = LocalDate.of(2026, 5, 1)
        val milestones = MilestoneGenerator.generateMilestones(sowingDate)

        assertEquals(8, milestones.size)
        assertEquals(listOf(1, 3, 7, 11, 15, 22, 29, 36), milestones.map { it.dayOffset })
        assertEquals(
            listOf(
                LocalDate.of(2026, 5, 1),  // Day 1 (sowing day)
                LocalDate.of(2026, 5, 3),  // Day 3 (end of germination -> move to rack)
                LocalDate.of(2026, 5, 7),  // Day 7
                LocalDate.of(2026, 5, 11), // Day 11
                LocalDate.of(2026, 5, 15), // Day 15 (end of seedling -> transfer to growing area)
                LocalDate.of(2026, 5, 22), // Day 22
                LocalDate.of(2026, 5, 29), // Day 29
                LocalDate.of(2026, 6, 5)   // Day 36 (May 1 + 35 days)
            ),
            milestones.map { it.dueDate }
        )
        assertEquals("Sow seeds & keep covered/moist", milestones[0].title)
        assertTrue(milestones[1].title.contains("End of germination", ignoreCase = true))
        assertTrue(milestones[4].title.contains("transfer to growing area", ignoreCase = true))
        assertEquals("Harvest ready!", milestones.last().title)
    }

    @Test
    fun generateMilestones_staggeredBatches_maintainsIndependent1BasedDates() {
        val batch1Sow = LocalDate.of(2026, 1, 1)
        val batch2Sow = LocalDate.of(2026, 1, 15)
        val batch3Sow = LocalDate.of(2026, 2, 1)

        val m1 = MilestoneGenerator.generateMilestones(batch1Sow)
        val m2 = MilestoneGenerator.generateMilestones(batch2Sow)
        val m3 = MilestoneGenerator.generateMilestones(batch3Sow)

        // Day 15 transfer date (sowingDate + 14 days) across staggered batches
        assertEquals(LocalDate.of(2026, 1, 15), m1.first { it.dayOffset == 15 }.dueDate)
        assertEquals(LocalDate.of(2026, 1, 29), m2.first { it.dayOffset == 15 }.dueDate)
        assertEquals(LocalDate.of(2026, 2, 15), m3.first { it.dayOffset == 15 }.dueDate)

        // Day 36 harvest date (sowingDate + 35 days)
        assertEquals(LocalDate.of(2026, 2, 5), m1.last().dueDate)
        assertEquals(LocalDate.of(2026, 2, 19), m2.last().dueDate)
        assertEquals(LocalDate.of(2026, 3, 8), m3.last().dueDate)
    }

    @Test
    fun generateMilestones_customHarvestTarget_adjustsFinalHarvestMilestone() {
        val sowingDate = LocalDate.of(2026, 4, 10)
        val milestones = MilestoneGenerator.generateMilestones(sowingDate, targetHarvestDays = 42)

        assertEquals(8, milestones.size)
        assertEquals(42, milestones.last().dayOffset)
        // Day 42 = April 10 + 41 days = May 21
        assertEquals(LocalDate.of(2026, 5, 21), milestones.last().dueDate)
        assertEquals("Harvest ready!", milestones.last().title)
    }
}
