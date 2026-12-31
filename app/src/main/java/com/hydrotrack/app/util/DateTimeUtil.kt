package com.hydrotrack.app.util

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateTimeUtil {
    val MANILA_ZONE: ZoneId = ZoneId.of("Asia/Manila")

    private val fullDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US)

    private val shortDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMM d", Locale.US)

    private val dateTimeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMM d, yyyy • h:mm a", Locale.US)

    private val timeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("h:mm a", Locale.US)

    private val isoDateTimeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.US)

    fun todayManila(): LocalDate = LocalDate.now(MANILA_ZONE)

    fun formatDate(date: LocalDate): String = date.format(fullDateFormatter)

    fun formatShortDate(date: LocalDate): String = date.format(shortDateFormatter)

    fun formatDateTime(epochMillis: Long): String {
        val zdt = Instant.ofEpochMilli(epochMillis).atZone(MANILA_ZONE)
        return zdt.format(dateTimeFormatter)
    }

    fun formatIsoDateTime(epochMillis: Long): String {
        val zdt = Instant.ofEpochMilli(epochMillis).atZone(MANILA_ZONE)
        return zdt.format(isoDateTimeFormatter)
    }

    fun formatTime(hour: Int, minute: Int): String {
        val time = LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        return time.format(timeFormatter)
    }

    fun epochMillisToLocalDate(epochMillis: Long): LocalDate {
        return Instant.ofEpochMilli(epochMillis).atZone(ZoneId.of("UTC")).toLocalDate()
    }

    fun localDateToUtcEpochMillis(date: LocalDate): Long {
        return date.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
    }

    fun millisUntilNextReminder(
        hour: Int,
        minute: Int,
        now: ZonedDateTime = ZonedDateTime.now(MANILA_ZONE)
    ): Long {
        val targetToday = now
            .withHour(hour.coerceIn(0, 23))
            .withMinute(minute.coerceIn(0, 59))
            .withSecond(0)
            .withNano(0)

        val nextTarget = if (targetToday.isAfter(now)) {
            targetToday
        } else {
            targetToday.plusDays(1)
        }
        return Duration.between(now, nextTarget).toMillis().coerceAtLeast(1_000L)
    }
}
