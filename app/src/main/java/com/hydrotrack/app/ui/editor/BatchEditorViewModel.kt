package com.hydrotrack.app.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hydrotrack.app.data.local.entity.BatchEntity
import com.hydrotrack.app.data.repository.HydroTrackRepository
import com.hydrotrack.app.domain.logic.MilestoneGenerator
import com.hydrotrack.app.domain.logic.StageConfig
import com.hydrotrack.app.domain.model.CultivarPreset
import com.hydrotrack.app.domain.model.SystemType
import com.hydrotrack.app.util.DateTimeUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class BatchEditorUiState(
    val isEditing: Boolean = false,
    val existingBatch: BatchEntity? = null,
    val name: String = "",
    val cultivarPreset: CultivarPreset = CultivarPreset.ROMAINE,
    val customCultivar: String = "",
    val cellCountInput: String = "42",
    val seedsSownInput: String = "42",
    val germinatedCountInput: String = "",
    val healthySeedlingsInput: String = "",
    val seedsSownEditedManually: Boolean = false,
    val systemType: SystemType = SystemType.KRATKY,
    val sowingDate: LocalDate = DateTimeUtil.todayManila(),
    val targetHarvestDaysInput: String = MilestoneGenerator.DEFAULT_TARGET_HARVEST_DAYS.toString(),
    val germinationEndDayInput: String = StageConfig.DEFAULT_GERMINATION_END_DAY.toString(),
    val seedlingEndDayInput: String = StageConfig.DEFAULT_SEEDLING_END_DAY.toString(),
    val vegetativeEndDayInput: String = StageConfig.DEFAULT_VEGETATIVE_END_DAY.toString(),
    val notes: String = "",
    val errorMessage: String? = null,
    val isSaving: Boolean = false
)

class BatchEditorViewModel(
    private val repository: HydroTrackRepository,
    private val batchId: Long?
) : ViewModel() {

    private val _uiState = MutableStateFlow(BatchEditorUiState(isEditing = batchId != null))
    val uiState: StateFlow<BatchEditorUiState> = _uiState.asStateFlow()

    init {
        if (batchId != null) {
            viewModelScope.launch {
                val batch = repository.getBatchById(batchId) ?: return@launch
                val preset = CultivarPreset.fromCultivar(batch.cultivar)
                _uiState.update {
                    it.copy(
                        isEditing = true,
                        existingBatch = batch,
                        name = batch.name,
                        cultivarPreset = preset,
                        customCultivar = if (preset == CultivarPreset.CUSTOM) batch.cultivar else "",
                        cellCountInput = batch.cellCount.toString(),
                        seedsSownInput = batch.effectiveSeedsSown().toString(),
                        germinatedCountInput = batch.germinatedCount?.toString().orEmpty(),
                        healthySeedlingsInput = batch.healthySeedlingsCount?.toString().orEmpty(),
                        seedsSownEditedManually = batch.seedsSown != null && batch.seedsSown != batch.cellCount,
                        systemType = SystemType.fromName(batch.systemType),
                        sowingDate = LocalDate.ofEpochDay(batch.sowingDateEpochDay),
                        targetHarvestDaysInput = batch.targetHarvestDays.toString(),
                        germinationEndDayInput = batch.germinationEndDay.toString(),
                        seedlingEndDayInput = batch.seedlingEndDay.toString(),
                        vegetativeEndDayInput = batch.vegetativeEndDay.toString(),
                        notes = batch.notes
                    )
                }
            }
        }
    }

    fun updateName(value: String) = _uiState.update { it.copy(name = value, errorMessage = null) }
    fun updateCultivarPreset(preset: CultivarPreset) = _uiState.update { it.copy(cultivarPreset = preset, errorMessage = null) }
    fun updateCustomCultivar(value: String) = _uiState.update { it.copy(customCultivar = value, errorMessage = null) }
    fun updateCellCount(value: String) = _uiState.update { state ->
        val digits = value.filter(Char::isDigit)
        state.copy(
            cellCountInput = digits,
            seedsSownInput = if (state.seedsSownEditedManually) state.seedsSownInput else digits,
            errorMessage = null
        )
    }
    fun updateSeedsSown(value: String) = _uiState.update {
        it.copy(
            seedsSownInput = value.filter(Char::isDigit),
            seedsSownEditedManually = true,
            errorMessage = null
        )
    }
    fun updateGerminatedCount(value: String) = _uiState.update {
        it.copy(germinatedCountInput = value.filter(Char::isDigit), errorMessage = null)
    }
    fun updateHealthySeedlingsCount(value: String) = _uiState.update {
        it.copy(healthySeedlingsInput = value.filter(Char::isDigit), errorMessage = null)
    }
    fun updateSystemType(type: SystemType) = _uiState.update { it.copy(systemType = type) }
    fun updateSowingDate(date: LocalDate) = _uiState.update { it.copy(sowingDate = date) }
    fun updateTargetHarvestDays(value: String) = _uiState.update {
        val digits = value.filter(Char::isDigit)
        val parsed = digits.toIntOrNull()
        val updatedVeg = if (parsed != null && parsed > 15) (parsed - 1).toString() else it.vegetativeEndDayInput
        it.copy(targetHarvestDaysInput = digits, vegetativeEndDayInput = updatedVeg, errorMessage = null)
    }
    fun updateGerminationEndDay(value: String) = _uiState.update { it.copy(germinationEndDayInput = value.filter(Char::isDigit), errorMessage = null) }
    fun updateSeedlingEndDay(value: String) = _uiState.update { it.copy(seedlingEndDayInput = value.filter(Char::isDigit), errorMessage = null) }
    fun updateVegetativeEndDay(value: String) = _uiState.update { it.copy(vegetativeEndDayInput = value.filter(Char::isDigit), errorMessage = null) }
    fun updateNotes(value: String) = _uiState.update { it.copy(notes = value) }

    fun saveBatch(onSaved: (Long) -> Unit) {
        val state = _uiState.value
        val batchName = state.name.trim()
        if (batchName.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please enter a batch name.") }
            return
        }

        val cultivar = if (state.cultivarPreset == CultivarPreset.CUSTOM) {
            state.customCultivar.trim().ifEmpty { "Custom Lettuce" }
        } else {
            state.cultivarPreset.displayName
        }

        val cellCount = state.cellCountInput.toIntOrNull()
        if (cellCount == null || cellCount <= 0) {
            _uiState.update { it.copy(errorMessage = "Cell count must be a positive number.") }
            return
        }

        val seedsSown = state.seedsSownInput.toIntOrNull() ?: cellCount
        if (seedsSown <= 0) {
            _uiState.update { it.copy(errorMessage = "Total seeds sown must be a positive number.") }
            return
        }

        val germinatedCount = state.germinatedCountInput.takeIf { it.isNotBlank() }?.toIntOrNull()
        if (germinatedCount != null && germinatedCount > seedsSown) {
            _uiState.update {
                it.copy(errorMessage = "Actual germinated ($germinatedCount) cannot exceed total seeds sown ($seedsSown).")
            }
            return
        }

        val healthySeedlings = state.healthySeedlingsInput.takeIf { it.isNotBlank() }?.toIntOrNull()
        val maxHealthy = germinatedCount ?: seedsSown
        if (healthySeedlings != null && healthySeedlings > maxHealthy) {
            val baseLabel = if (germinatedCount != null) "actual germinated ($germinatedCount)" else "total seeds sown ($seedsSown)"
            _uiState.update {
                it.copy(errorMessage = "Healthy seedlings ($healthySeedlings) cannot exceed $baseLabel.")
            }
            return
        }

        val targetHarvestDays = state.targetHarvestDaysInput.toIntOrNull()
        if (targetHarvestDays == null || targetHarvestDays < 7) {
            _uiState.update { it.copy(errorMessage = "Target harvest days should be at least 7.") }
            return
        }

        val germEnd = state.germinationEndDayInput.toIntOrNull() ?: StageConfig.DEFAULT_GERMINATION_END_DAY
        val seedEnd = state.seedlingEndDayInput.toIntOrNull() ?: StageConfig.DEFAULT_SEEDLING_END_DAY
        val vegEnd = state.vegetativeEndDayInput.toIntOrNull() ?: (targetHarvestDays - 1).coerceAtLeast(seedEnd + 1)

        if (!(germEnd in 1 until seedEnd && seedEnd < vegEnd)) {
            _uiState.update {
                it.copy(errorMessage = "Stage days must increase: Germination < Seedling < Vegetative.")
            }
            return
        }

        val stageConfig = StageConfig(
            germinationEndDay = germEnd,
            seedlingEndDay = seedEnd,
            vegetativeEndDay = vegEnd
        )

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }

        viewModelScope.launch {
            val existing = state.existingBatch
            val savedId = if (existing == null) {
                repository.createBatch(
                    name = batchName,
                    cultivar = cultivar,
                    cellCount = cellCount,
                    systemType = state.systemType,
                    sowingDate = state.sowingDate,
                    targetHarvestDays = targetHarvestDays,
                    stageConfig = stageConfig,
                    notes = state.notes,
                    seedsSown = seedsSown,
                    germinatedCount = germinatedCount,
                    healthySeedlingsCount = healthySeedlings
                )
            } else {
                repository.updateBatch(
                    existingBatch = existing,
                    name = batchName,
                    cultivar = cultivar,
                    cellCount = cellCount,
                    systemType = state.systemType,
                    sowingDate = state.sowingDate,
                    targetHarvestDays = targetHarvestDays,
                    stageConfig = stageConfig,
                    notes = state.notes,
                    seedsSown = seedsSown,
                    germinatedCount = germinatedCount,
                    healthySeedlingsCount = healthySeedlings
                )
                existing.id
            }
            _uiState.update { it.copy(isSaving = false) }
            onSaved(savedId)
        }
    }

    fun deleteBatch(onDeleted: () -> Unit) {
        val id = _uiState.value.existingBatch?.id ?: return
        viewModelScope.launch {
            repository.deleteBatch(id)
            onDeleted()
        }
    }

    companion object {
        fun factory(repository: HydroTrackRepository, batchId: Long?): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BatchEditorViewModel(repository, batchId) as T
                }
            }
    }
}
