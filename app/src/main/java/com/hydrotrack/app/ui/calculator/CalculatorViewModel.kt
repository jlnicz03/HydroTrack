package com.hydrotrack.app.ui.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hydrotrack.app.data.local.entity.NutrientFormulaEntity
import com.hydrotrack.app.data.repository.HydroTrackRepository
import com.hydrotrack.app.domain.logic.FeedingStrength
import com.hydrotrack.app.domain.logic.NutrientMixResult
import com.hydrotrack.app.domain.logic.NutrientSolutionCalculator
import com.hydrotrack.app.domain.logic.VolumeUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val formulas: List<NutrientFormulaEntity> = emptyList(),
    val selectedFormula: NutrientFormulaEntity? = null,
    val volumeInput: String = "10",
    val volumeUnit: VolumeUnit = VolumeUnit.LITERS,
    val strength: FeedingStrength = FeedingStrength.FULL_LETTUCE,
    val mixResult: NutrientMixResult? = null
)

class CalculatorViewModel(
    private val repository: HydroTrackRepository
) : ViewModel() {

    private val selectedFormulaIdFlow = MutableStateFlow<Long?>(null)
    private val volumeInputFlow = MutableStateFlow("10")
    private val volumeUnitFlow = MutableStateFlow(VolumeUnit.LITERS)
    private val strengthFlow = MutableStateFlow(FeedingStrength.FULL_LETTUCE)

    init {
        viewModelScope.launch {
            repository.ensureDefaultNutrientFormulas()
        }
    }

    val uiState: StateFlow<CalculatorUiState> = combine(
        repository.nutrientFormulasFlow,
        selectedFormulaIdFlow,
        volumeInputFlow,
        volumeUnitFlow,
        strengthFlow
    ) { formulas, selectedId, volumeInput, volumeUnit, strength ->
        val selected = formulas.firstOrNull { it.id == selectedId } ?: formulas.firstOrNull()
        val parsedVolume = volumeInput.toDoubleOrNull() ?: 0.0
        val result = selected?.let { formula ->
            NutrientSolutionCalculator.calculateForFormula(
                formula = formula,
                volume = parsedVolume,
                volumeUnit = volumeUnit,
                strength = strength
            )
        }

        CalculatorUiState(
            formulas = formulas,
            selectedFormula = selected,
            volumeInput = volumeInput,
            volumeUnit = volumeUnit,
            strength = strength,
            mixResult = result
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalculatorUiState()
    )

    fun selectFormula(formulaId: Long) {
        selectedFormulaIdFlow.value = formulaId
    }

    fun updateVolumeInput(raw: String) {
        volumeInputFlow.value = filterDecimal(raw)
    }

    fun updateVolumeUnit(unit: VolumeUnit) {
        volumeUnitFlow.value = unit
    }

    fun updateStrength(strength: FeedingStrength) {
        strengthFlow.value = strength
    }

    fun saveFormula(formula: NutrientFormulaEntity) {
        viewModelScope.launch {
            val savedId = repository.saveNutrientFormula(formula)
            selectedFormulaIdFlow.value = savedId
        }
    }

    fun deleteFormula(formulaId: Long) {
        viewModelScope.launch {
            repository.deleteNutrientFormula(formulaId)
            if (selectedFormulaIdFlow.value == formulaId) {
                selectedFormulaIdFlow.value = null
            }
        }
    }

    fun resetFormulaToDefault(formula: NutrientFormulaEntity) {
        viewModelScope.launch {
            repository.resetNutrientFormulaToDefault(formula)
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
        fun factory(repository: HydroTrackRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CalculatorViewModel(repository) as T
                }
            }
    }
}
