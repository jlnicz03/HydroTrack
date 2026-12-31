package com.hydrotrack.app.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.hydrotrack.app.util.DateTimeUtil
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val DAILY_REMINDER_WORK_NAME = "hydrotrack_daily_reminder_work"

    fun scheduleDailyReminder(
        context: Context,
        hour: Int,
        minute: Int
    ) {
        val initialDelayMs = DateTimeUtil.millisUntilNextReminder(hour = hour, minute = minute)

        val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            DAILY_REMINDER_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancelDailyReminder(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(DAILY_REMINDER_WORK_NAME)
    }
}
