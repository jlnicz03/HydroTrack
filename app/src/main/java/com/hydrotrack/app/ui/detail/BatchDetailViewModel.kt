package com.hydrotrack.app.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hydrotrack.app.data.local.entity.BatchEntity
import com.hydrotrack.app.data.local.entity.NutrientLogEntity
import com.hydrotrack.app.data.local.entity.TaskEntity
import com.hydrotrack.app.data.repository.HydroTrackRepository
import com.hydrotrack.app.domain.logic.GrowthProgress
import com.hydrotrack.app.domain.logic.GrowthStageCalculator
import com.hydrotrack.app.domain.model.NutrientActionType
import com.hydrotrack.app.util.DateTimeUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class NutrientFormState(
    val phInput: String = "6.0",
    val ecInput: String = "",
    val ppmInput: String = "",
    val waterTempInput: String = "",
    val actionType: NutrientActionType = NutrientActionType.READING_ONLY,
    val notes: String = "",
    val errorMessage: String? = null
)

data class BatchDetailUiState(
    val batch: BatchEntity? = null,
    val sowingDate: LocalDate? = null,
    val progress: GrowthProgress? = null,
    val germinationSummary: com.hydrotrack.app.domain.logic.GerminationSummary? = null,
    val survivalSummary: com.hydrotrack.app.domain.logic.SurvivalSummary? = null,
    val tasks: List<TaskEntity> = emptyList(),
    val nutrientLogs: List<NutrientLogEntity> = emptyList(),
    val form: NutrientFormState = NutrientFormState(),
    val isLoading: Boolean = true
)

class BatchDetailViewModel(
    private val repository: HydroTrackRepository,
    private val batchId: Long
) : ViewModel() {

    private val formFlow = MutableStateFlow(NutrientFormState())

    val uiState: StateFlow<BatchDetailUiState> = combine(
        repository.observeBatch(batchId),
        repository.observeTasksForBatch(batchId),
        repository.observeLogsForBatch(batchId),
        formFlow
    ) { batch, tasks, logs, form ->
        val today = DateTimeUtil.todayManila()
        val sowingDate = batch?.let { LocalDate.ofEpochDay(it.sowingDateEpochDay) }
        val progress = if (batch != null && sowingDate != null) {
            GrowthStageCalculator.calculateProgress(
                sowingDate = sowingDate,
                targetHarvestDays = batch.targetHarvestDays,
                today = today,
                config = batch.stageConfig()
            )
        } else {
            null
        }
        val germinationSummary = batch?.let {
            com.hydrotrack.app.domain.logic.GerminationRateCalculator.calculate(
                germinatedCount = it.germinatedCount,
                totalSeedsSown = it.effectiveSeedsSown()
            )
        }
        val survivalSummary = batch?.let {
            com.hydrotrack.app.domain.logic.GerminationRateCalculator.calculateSurvival(
                healthySeedlingsCount = it.healthySeedlingsCount,
                germinatedCount = it.germinatedCount,
                totalSeedsSown = it.effectiveSeedsSown()
            )
        }

        BatchDetailUiState(
            batch = batch,
            sowingDate = sowingDate,
            progress = progress,
            germinationSummary = germinationSummary,
            survivalSummary = survivalSummary,
            tasks = tasks,
            nutrientLogs = logs,
            form = form,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BatchDetailUiState()
    )

    fun updatePh(value: String) = formFlow.update {
        it.copy(phInput = filterDecimal(value), errorMessage = null)
    }

    fun updateEc(value: String) = formFlow.update {
        it.copy(ecInput = filterDecimal(value), errorMessage = null)
    }

    fun updatePpm(value: String) = formFlow.update {
        it.copy(ppmInput = value.filter(Char::isDigit), errorMessage = null)
    }

    fun updateWaterTemp(value: String) = formFlow.update {
        it.copy(waterTempInput = filterDecimal(value), errorMessage = null)
    }

    fun updateActionType(type: NutrientActionType) = formFlow.update {
        it.copy(actionType = type)
    }

    fun updateNotes(value: String) = formFlow.update {
        it.copy(notes = value)
    }

    fun saveNutrientLog() {
        val current = formFlow.value
        val ph = current.phInput.toDoubleOrNull()
        if (ph == null || ph < 0.0 || ph > 14.0) {
            formFlow.update { it.copy(errorMessage = "Enter a valid pH between 0.0 and 14.0.") }
            return
        }
        val ec = current.ecInput.takeIf { it.isNotBlank() }?.toDoubleOrNull()
        if (current.ecInput.isNotBlank() && ec == null) {
            formFlow.update { it.copy(errorMessage = "Enter a valid numeric EC (mS/cm).") }
            return
        }
        val ppm = current.ppmInput.takeIf { it.isNotBlank() }?.toIntOrNull()
        val temp = current.waterTempInput.takeIf { it.isNotBlank() }?.toDoubleOrNull()
        if (current.waterTempInput.isNotBlank() && temp == null) {
            formFlow.update { it.copy(errorMessage = "Enter a valid water temperature (°C).") }
            return
        }

        viewModelScope.launch {
            repository.addNutrientLog(
                batchId = batchId,
                ph = ph,
                ecMsCm = ec,
                ppm = ppm,
                waterTempC = temp,
                actionType = current.actionType,
                notes = current.notes
            )
            formFlow.update {
                NutrientFormState(
                    phInput = current.phInput,
                    actionType = current.actionType
                )
            }
        }
    }

    fun deleteNutrientLog(logId: Long) {
        viewModelScope.launch {
            repository.deleteNutrientLog(logId)
        }
    }

    fun toggleTask(taskId: Long, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(taskId, completed)
        }
    }

    fun addCustomTask(title: String, dueDate: LocalDate) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addCustomTask(batchId, title, dueDate)
        }
    }

    fun updateTaskDueDate(taskId: Long, newDate: LocalDate) {
        viewModelScope.launch {
            repository.updateTaskDueDate(taskId, newDate)
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    fun updateSeedlingCounts(
        seedsSown: Int,
        germinatedCount: Int?,
        healthySeedlingsCount: Int?
    ) {
        viewModelScope.launch {
            repository.updateBatchSeedlingCounts(
                batchId = batchId,
                seedsSown = seedsSown,
                germinatedCount = germinatedCount,
                healthySeedlingsCount = healthySeedlingsCount
            )
        }
    }

    fun deleteBatch(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteBatch(batchId)
            onDeleted()
        }
    }

    private fun filterDecimal(input: String): String {
        var dotSeen = false
        return buildString {
            input.forEach { c ->
                when {
                    c.isDigit() -> append(c)
                    c == '.' && !dotSeen -> {
                        dotSeen = true
                        append(c)
                    }
                }
            }
        }
    }

    companion object {
        fun factory(repository: HydroTrackRepository, batchId: Long): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BatchDetailViewModel(repository, batchId) as T
                }
            }
    }
}
