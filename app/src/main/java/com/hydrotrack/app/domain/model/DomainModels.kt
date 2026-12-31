package com.hydrotrack.app.domain.model

import com.hydrotrack.app.data.local.entity.BatchEntity
import com.hydrotrack.app.data.local.entity.TaskEntity
import com.hydrotrack.app.domain.logic.GrowthProgress
import java.time.LocalDate

data class BatchDashboardItem(
    val batch: BatchEntity,
    val sowingDate: LocalDate,
    val progress: GrowthProgress,
    val pendingTaskCount: Int,
    val overdueTaskCount: Int,
    val latestPh: Double?
)

data class TaskWithBatchInfo(
    val task: TaskEntity,
    val batchName: String,
    val cultivar: String,
    val dueDate: LocalDate
)

data class UserSettings(
    val remindersEnabled: Boolean = true,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)
