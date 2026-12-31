package com.hydrotrack.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hydrotrack.app.data.repository.HydroTrackRepository
import com.hydrotrack.app.domain.logic.GrowthStageCalculator
import com.hydrotrack.app.domain.model.BatchDashboardItem
import com.hydrotrack.app.util.DateTimeUtil
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class DashboardUiState(
    val activeBatchesCount: Int = 0,
    val tasksDueTodayCount: Int = 0,
    val overdueTasksCount: Int = 0,
    val readyToHarvestCount: Int = 0,
    val batches: List<BatchDashboardItem> = emptyList(),
    val isLoading: Boolean = true
)

class DashboardViewModel(
    repository: HydroTrackRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.batchesFlow,
        repository.allTasksFlow,
        repository.allNutrientLogsFlow
    ) { batches, tasks, logs ->
        val today = DateTimeUtil.todayManila()
        val tasksByBatch = tasks.groupBy { it.batchId }
        val latestLogByBatch = logs.groupBy { it.batchId }
            .mapValues { (_, batchLogs) -> batchLogs.maxByOrNull { it.loggedAtEpochMillis } }

        val items = batches.map { batch ->
            val sowingDate = LocalDate.ofEpochDay(batch.sowingDateEpochDay)
            val progress = GrowthStageCalculator.calculateProgress(
                sowingDate = sowingDate,
                targetHarvestDays = batch.targetHarvestDays,
                today = today,
                config = batch.stageConfig()
            )
            val batchTasks = tasksByBatch[batch.id].orEmpty()
            val pending = batchTasks.count { !it.isCompleted }
            val overdue = batchTasks.count {
                !it.isCompleted && LocalDate.ofEpochDay(it.dueDateEpochDay).isBefore(today)
            }
            val germinationSummary = com.hydrotrack.app.domain.logic.GerminationRateCalculator.calculate(
                germinatedCount = batch.germinatedCount,
                totalSeedsSown = batch.effectiveSeedsSown()
            )
            val survivalSummary = com.hydrotrack.app.domain.logic.GerminationRateCalculator.calculateSurvival(
                healthySeedlingsCount = batch.healthySeedlingsCount,
                germinatedCount = batch.germinatedCount,
                totalSeedsSown = batch.effectiveSeedsSown()
            )
            BatchDashboardItem(
                batch = batch,
                sowingDate = sowingDate,
                progress = progress,
                pendingTaskCount = pending,
                overdueTaskCount = overdue,
                latestPh = latestLogByBatch[batch.id]?.ph,
                germinationSummary = germinationSummary,
                survivalSummary = survivalSummary
            )
        }

        val dueTodayCount = tasks.count {
            !it.isCompleted && LocalDate.ofEpochDay(it.dueDateEpochDay).isEqual(today)
        }
        val overdueCount = tasks.count {
            !it.isCompleted && LocalDate.ofEpochDay(it.dueDateEpochDay).isBefore(today)
        }
        val readyCount = items.count { it.progress.isReadyToHarvest }

        DashboardUiState(
            activeBatchesCount = items.size,
            tasksDueTodayCount = dueTodayCount,
            overdueTasksCount = overdueCount,
            readyToHarvestCount = readyCount,
            batches = items,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    companion object {
        fun factory(repository: HydroTrackRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DashboardViewModel(repository) as T
                }
            }
    }
}
