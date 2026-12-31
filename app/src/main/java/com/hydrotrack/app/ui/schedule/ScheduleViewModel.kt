package com.hydrotrack.app.ui.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hydrotrack.app.data.local.entity.BatchEntity
import com.hydrotrack.app.data.repository.HydroTrackRepository
import com.hydrotrack.app.domain.model.TaskWithBatchInfo
import com.hydrotrack.app.util.DateTimeUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class TaskStatusFilter(val label: String) {
    PENDING("Pending"),
    ALL("All"),
    COMPLETED("Completed")
}

data class ScheduleUiState(
    val batches: List<BatchEntity> = emptyList(),
    val selectedBatchId: Long? = null,
    val statusFilter: TaskStatusFilter = TaskStatusFilter.PENDING,
    val overdueTasks: List<TaskWithBatchInfo> = emptyList(),
    val dueTodayTasks: List<TaskWithBatchInfo> = emptyList(),
    val upcomingNext7DaysTasks: List<TaskWithBatchInfo> = emptyList(),
    val laterTasks: List<TaskWithBatchInfo> = emptyList(),
    val completedTasks: List<TaskWithBatchInfo> = emptyList()
)

class ScheduleViewModel(
    private val repository: HydroTrackRepository
) : ViewModel() {

    private val selectedBatchIdFlow = MutableStateFlow<Long?>(null)
    private val statusFilterFlow = MutableStateFlow(TaskStatusFilter.PENDING)

    val uiState: StateFlow<ScheduleUiState> = combine(
        repository.batchesFlow,
        repository.allTasksFlow,
        selectedBatchIdFlow,
        statusFilterFlow
    ) { batches, tasks, selectedBatchId, statusFilter ->
        val today = DateTimeUtil.todayManila()
        val weekEnd = today.plusDays(7)
        val batchMap = batches.associateBy { it.id }

        val enriched = tasks
            .filter { selectedBatchId == null || it.batchId == selectedBatchId }
            .mapNotNull { task ->
                val batch = batchMap[task.batchId] ?: return@mapNotNull null
                TaskWithBatchInfo(
                    task = task,
                    batchName = batch.name,
                    cultivar = batch.cultivar,
                    dueDate = LocalDate.ofEpochDay(task.dueDateEpochDay)
                )
            }

        val pending = enriched.filter { !it.task.isCompleted }
        val completed = enriched.filter { it.task.isCompleted }
            .sortedByDescending { it.task.completedAtEpochMillis ?: it.task.dueDateEpochDay }

        val overdue = pending.filter { it.dueDate.isBefore(today) }
        val dueToday = pending.filter { it.dueDate.isEqual(today) }
        val upcoming7 = pending.filter { it.dueDate.isAfter(today) && !it.dueDate.isAfter(weekEnd) }
        val later = pending.filter { it.dueDate.isAfter(weekEnd) }

        ScheduleUiState(
            batches = batches,
            selectedBatchId = selectedBatchId,
            statusFilter = statusFilter,
            overdueTasks = if (statusFilter == TaskStatusFilter.COMPLETED) emptyList() else overdue,
            dueTodayTasks = if (statusFilter == TaskStatusFilter.COMPLETED) emptyList() else dueToday,
            upcomingNext7DaysTasks = if (statusFilter == TaskStatusFilter.COMPLETED) emptyList() else upcoming7,
            laterTasks = if (statusFilter == TaskStatusFilter.COMPLETED) emptyList() else later,
            completedTasks = if (statusFilter == TaskStatusFilter.PENDING) emptyList() else completed
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ScheduleUiState()
    )

    fun selectBatchFilter(batchId: Long?) {
        selectedBatchIdFlow.value = batchId
    }

    fun selectStatusFilter(filter: TaskStatusFilter) {
        statusFilterFlow.value = filter
    }

    fun toggleTask(taskId: Long, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(taskId, completed)
        }
    }

    fun addCustomTask(batchId: Long, title: String, dueDate: LocalDate) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addCustomTask(batchId, title, dueDate)
        }
    }

    fun updateTaskDate(taskId: Long, newDate: LocalDate) {
        viewModelScope.launch {
            repository.updateTaskDueDate(taskId, newDate)
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    companion object {
        fun factory(repository: HydroTrackRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ScheduleViewModel(repository) as T
                }
            }
    }
}
