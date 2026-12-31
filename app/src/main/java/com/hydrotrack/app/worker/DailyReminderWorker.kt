package com.hydrotrack.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.hydrotrack.app.HydroTrackApplication
import com.hydrotrack.app.domain.logic.GrowthStageCalculator
import com.hydrotrack.app.util.DateTimeUtil
import com.hydrotrack.app.util.NotificationHelper
import java.time.LocalDate

class DailyReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? HydroTrackApplication ?: return Result.success()
        val repository = app.container.repository

        val settings = repository.getSettings()
        if (!settings.remindersEnabled) {
            return Result.success()
        }

        val today = DateTimeUtil.todayManila()
        val dueOrOverdueTasks = repository.getPendingTasksDueOnOrBefore(today)
        val batches = repository.getAllBatchesSync()

        val overdueCount = dueOrOverdueTasks.count {
            LocalDate.ofEpochDay(it.dueDateEpochDay).isBefore(today)
        }
        val dueTodayCount = dueOrOverdueTasks.count {
            LocalDate.ofEpochDay(it.dueDateEpochDay).isEqual(today)
        }
        val readyToHarvestCount = batches.count { batch ->
            val progress = GrowthStageCalculator.calculateProgress(
                sowingDate = LocalDate.ofEpochDay(batch.sowingDateEpochDay),
                targetHarvestDays = batch.targetHarvestDays,
                today = today,
                config = batch.stageConfig()
            )
            progress.isReadyToHarvest
        }

        if (overdueCount > 0 || dueTodayCount > 0 || readyToHarvestCount > 0) {
            val parts = buildList {
                if (overdueCount > 0) add("$overdueCount overdue")
                if (dueTodayCount > 0) add("$dueTodayCount due today")
                if (readyToHarvestCount > 0) add("$readyToHarvestCount ready to harvest")
            }
            val title = "BangLago by JLC Projects — Daily Check"
            val body = "Your lettuce trays need attention: ${parts.joinToString(" • ")}."
            NotificationHelper.showDailyReminderNotification(applicationContext, title, body)
        }

        return Result.success()
    }
}
