package com.hydrotrack.app.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

class DateTimeAndCsvUtilTest {

    @Test
    fun millisUntilNextReminder_before8amManila_schedulesSameDay() {
        val now = ZonedDateTime.of(2026, 6, 15, 6, 30, 0, 0, DateTimeUtil.MANILA_ZONE)
        val delayMs = DateTimeUtil.millisUntilNextReminder(hour = 8, minute = 0, now = now)
        assertEquals(TimeUnit.MINUTES.toMillis(90), delayMs)
    }

    @Test
    fun millisUntilNextReminder_after8amManila_schedulesNextDay() {
        val now = ZonedDateTime.of(2026, 6, 15, 9, 0, 0, 0, DateTimeUtil.MANILA_ZONE)
        val delayMs = DateTimeUtil.millisUntilNextReminder(hour = 8, minute = 0, now = now)
        assertEquals(TimeUnit.HOURS.toMillis(23), delayMs)
    }

    @Test
    fun escapeCsv_quotesCommasAndQuotesProperly() {
        assertEquals("Romaine", CsvExporter.escapeCsv("Romaine"))
        assertEquals("\"Batch #01, Tray A\"", CsvExporter.escapeCsv("Batch #01, Tray A"))
        assertEquals("\"Notes with \"\"quotes\"\"\"", CsvExporter.escapeCsv("Notes with \"quotes\""))
    }
}
