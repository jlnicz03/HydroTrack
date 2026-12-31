package com.hydrotrack.app.ui.calculator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hydrotrack.app.data.local.entity.NutrientFormulaEntity
import com.hydrotrack.app.domain.logic.CalculatedIngredient
import com.hydrotrack.app.domain.logic.DefaultLettuceFormulas
import com.hydrotrack.app.domain.logic.DosageUnit
import com.hydrotrack.app.domain.logic.FeedingStrength
import com.hydrotrack.app.domain.logic.VolumeUnit
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var editingFormula by remember { mutableStateOf<NutrientFormulaEntity?>(null) }
    var isCreatingNewFormula by remember { mutableStateOf(false) }

    val activeDialogFormula = editingFormula
    if (isCreatingNewFormula || activeDialogFormula != null) {
        FormulaEditorDialog(
            initialFormula = activeDialogFormula,
            canDelete = activeDialogFormula != null && state.formulas.size > 1,
            onDismiss = {
                editingFormula = null
                isCreatingNewFormula = false
            },
            onSave = { updated ->
                viewModel.saveFormula(updated)
                editingFormula = null
                isCreatingNewFormula = false
            },
            onDelete = { id ->
                viewModel.deleteFormula(id)
                editingFormula = null
                isCreatingNewFormula = false
            },
            onResetDefault = { formula ->
                viewModel.resetFormulaToDefault(formula)
                editingFormula = null
                isCreatingNewFormula = false
            }
        )
    }

    val quickVolumes = if (state.volumeUnit == VolumeUnit.LITERS) {
        listOf("2", "5", "10", "20", "50", "100")
    } else {
        listOf("1", "2", "5", "10", "20")
    }

    val selectedFormula = state.selectedFormula
    val parsedVolume = state.volumeInput.toDoubleOrNull() ?: 0.0
    val mixResult = state.mixResult

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Calculate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Lettuce Mix Calculator", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "Editable lettuce nutrient formulas",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Formula Selector Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("1. Lettuce Nutrient Solution", style = MaterialTheme.typography.titleSmall)
                        TextButton(onClick = { isCreatingNewFormula = true }) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Formula")
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.formulas.forEach { formula ->
                            FilterChip(
                                selected = selectedFormula?.id == formula.id,
                                onClick = { viewModel.selectFormula(formula.id) },
                                label = { Text(formula.shortLabel) }
                            )
                        }
                    }

                    if (selectedFormula != null) {
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedFormula.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val unitLabel = selectedFormula.resolvedDosageUnit().perLiterLabel
                                val rateSummary = selectedFormula.toIngredientSpecs().joinToString(" • ") { spec ->
                                    String.format(
                                        Locale.US,
                                        "%s: %.2f %s",
                                        spec.name,
                                        spec.perLiterAtFullStrength,
                                        unitLabel
                                    )
                                }
                                Text(
                                    text = rateSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { editingFormula = selectedFormula },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Formula Rates & Ingredients")
                        }
                    }
                }
            }

            // Water Volume & Strength Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("2. Water Volume & Feeding Strength", style = MaterialTheme.typography.titleSmall)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = state.volumeInput,
                            onValueChange = viewModel::updateVolumeInput,
                            label = { Text("Water Volume (${state.volumeUnit.shortLabel})") },
                            placeholder = { Text("10") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            VolumeUnit.entries.forEach { unit ->
                                FilterChip(
                                    selected = state.volumeUnit == unit,
                                    onClick = { viewModel.updateVolumeUnit(unit) },
                                    label = { Text(unit.shortLabel) }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickVolumes.forEach { presetVol ->
                            FilterChip(
                                selected = state.volumeInput == presetVol,
                                onClick = { viewModel.updateVolumeInput(presetVol) },
                                label = { Text("$presetVol ${state.volumeUnit.shortLabel}") }
                            )
                        }
                    }

                    HorizontalDivider()

                    Text("Growth Stage Strength", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FeedingStrength.entries.forEach { level ->
                            FilterChip(
                                selected = state.strength == level,
                                onClick = { viewModel.updateStrength(level) },
                                label = { Text(level.label) }
                            )
                        }
                    }
                    Text(
                        text = state.strength.stageHint,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Results Card
            if (mixResult != null) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    ),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Science,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Exact Mix Recipe",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                val volumeDesc = if (parsedVolume > 0.0) {
                                    if (state.volumeUnit == VolumeUnit.LITERS) {
                                        val gal = mixResult.volumeLiters / VolumeUnit.US_GALLONS.litersPerUnit
                                        String.format(
                                            Locale.US,
                                            "For %.2f L (%.2f US gal) • %s",
                                            mixResult.volumeLiters,
                                            gal,
                                            state.strength.shortLabel
                                        )
                                    } else {
                                        String.format(
                                            Locale.US,
                                            "For %.2f gal (%.2f L) • %s",
                                            parsedVolume,
                                            mixResult.volumeLiters,
                                            state.strength.shortLabel
                                        )
                                    }
                                } else {
                                    "Enter a water volume above"
                                }
                                Text(
                                    text = volumeDesc,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (parsedVolume <= 0.0 || mixResult.ingredients.isEmpty()) {
                            Text(
                                text = "Enter a water volume greater than 0 to compute exact ingredient amounts.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            mixResult.ingredients.forEach { item ->
                                IngredientResultRow(item = item)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Target pH: ${mixResult.targetPhRange}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Target EC: ${mixResult.targetEcRange}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }

                        if (mixResult.mixingWarning.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = mixResult.mixingWarning,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FormulaEditorDialog(
    initialFormula: NutrientFormulaEntity?,
    canDelete: Boolean,
    onDismiss: () -> Unit,
    onSave: (NutrientFormulaEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onResetDefault: (NutrientFormulaEntity) -> Unit
) {
    val isEditing = initialFormula != null
    val hasDefaultPreset = initialFormula?.presetKey != null &&
        DefaultLettuceFormulas.defaultByKey(initialFormula.presetKey) != null

    var name by remember { mutableStateOf(initialFormula?.name ?: "") }
    var shortLabel by remember { mutableStateOf(initialFormula?.shortLabel ?: "") }
    var dosageUnit by remember { mutableStateOf(initialFormula?.resolvedDosageUnit() ?: DosageUnit.GRAMS) }

    var part1Name by remember { mutableStateOf(initialFormula?.part1Name ?: "Part A") }
    var part1Rate by remember {
        mutableStateOf(initialFormula?.part1PerLiter?.takeIf { it > 0 }?.let { formatEditableRate(it) } ?: "1.0")
    }
    var part2Name by remember { mutableStateOf(initialFormula?.part2Name ?: "Part B") }
    var part2Rate by remember {
        mutableStateOf(initialFormula?.part2PerLiter?.takeIf { it > 0 }?.let { formatEditableRate(it) } ?: "1.0")
    }
    var part3Name by remember { mutableStateOf(initialFormula?.part3Name ?: "") }
    var part3Rate by remember {
        mutableStateOf(initialFormula?.part3PerLiter?.takeIf { it > 0 }?.let { formatEditableRate(it) } ?: "")
    }

    var targetPh by remember { mutableStateOf(initialFormula?.targetPhRange ?: "5.5 – 6.5") }
    var targetEc by remember { mutableStateOf(initialFormula?.targetEcRange ?: "1.2 – 1.4 mS/cm") }
    var warning by remember {
        mutableStateOf(
            initialFormula?.mixingWarning
                ?: "Dissolve or dilute each part into water separately, stirring thoroughly between additions."
        )
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) "Edit Lettuce Formula" else "New Lettuce Formula") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                errorText?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorText = null },
                    label = { Text("Formula Name *") },
                    placeholder = { Text("e.g., MasterBlend 8-15-36 Lettuce") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = shortLabel,
                    onValueChange = { shortLabel = it; errorText = null },
                    label = { Text("Short Chip Label") },
                    placeholder = { Text("e.g., MasterBlend 8-15-36") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Unit:", style = MaterialTheme.typography.labelLarge)
                    DosageUnit.entries.forEach { unit ->
                        FilterChip(
                            selected = dosageUnit == unit,
                            onClick = { dosageUnit = unit },
                            label = { Text(unit.perLiterLabel) }
                        )
                    }
                }

                HorizontalDivider()
                Text(
                    text = "Ingredients (per 1 Liter at 100% Lettuce Strength)",
                    style = MaterialTheme.typography.labelLarge
                )

                PartRateFields(
                    stepLabel = "Part 1 *",
                    name = part1Name,
                    onNameChange = { part1Name = it; errorText = null },
                    rate = part1Rate,
                    onRateChange = { part1Rate = filterDecimalInput(it); errorText = null },
                    unitLabel = dosageUnit.perLiterLabel
                )
                PartRateFields(
                    stepLabel = "Part 2 (Optional)",
                    name = part2Name,
                    onNameChange = { part2Name = it; errorText = null },
                    rate = part2Rate,
                    onRateChange = { part2Rate = filterDecimalInput(it); errorText = null },
                    unitLabel = dosageUnit.perLiterLabel
                )
                PartRateFields(
                    stepLabel = "Part 3 (Optional)",
                    name = part3Name,
                    onNameChange = { part3Name = it; errorText = null },
                    rate = part3Rate,
                    onRateChange = { part3Rate = filterDecimalInput(it); errorText = null },
                    unitLabel = dosageUnit.perLiterLabel
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = targetPh,
                        onValueChange = { targetPh = it },
                        label = { Text("Target pH") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = targetEc,
                        onValueChange = { targetEc = it },
                        label = { Text("Target EC") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = warning,
                    onValueChange = { warning = it },
                    label = { Text("Mixing Order Note") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                if (hasDefaultPreset && initialFormula != null) {
                    TextButton(
                        onClick = { onResetDefault(initialFormula) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset to Default Lettuce Formula")
                    }
                }

                if (canDelete && initialFormula != null) {
                    TextButton(
                        onClick = { onDelete(initialFormula.id) },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete Formula")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmedName = name.trim()
                    val r1 = part1Rate.toDoubleOrNull()
                    val r2 = part2Rate.takeIf { it.isNotBlank() }?.toDoubleOrNull() ?: 0.0
                    val r3 = part3Rate.takeIf { it.isNotBlank() }?.toDoubleOrNull() ?: 0.0
                    when {
                        trimmedName.isEmpty() -> errorText = "Enter a formula name."
                        part1Name.isBlank() || r1 == null || r1 <= 0.0 -> {
                            errorText = "Enter a valid Part 1 name and rate > 0."
                        }
                        else -> {
                            val chipLabel = shortLabel.trim().ifEmpty { trimmedName.take(18) }
                            val entity = (initialFormula ?: NutrientFormulaEntity(
                                name = trimmedName,
                                shortLabel = chipLabel,
                                part1Name = part1Name.trim(),
                                part1PerLiter = r1
                            )).copy(
                                name = trimmedName,
                                shortLabel = chipLabel,
                                dosageUnit = dosageUnit.name,
                                part1Name = part1Name.trim(),
                                part1PerLiter = r1,
                                part2Name = part2Name.trim(),
                                part2PerLiter = if (part2Name.isNotBlank()) r2 else 0.0,
                                part3Name = part3Name.trim(),
                                part3PerLiter = if (part3Name.isNotBlank()) r3 else 0.0,
                                targetPhRange = targetPh.trim().ifEmpty { "5.5 – 6.5" },
                                targetEcRange = targetEc.trim().ifEmpty { "1.0 – 1.4 mS/cm" },
                                mixingWarning = warning.trim()
                            )
                            onSave(entity)
                        }
                    }
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun PartRateFields(
    stepLabel: String,
    name: String,
    onNameChange: (String) -> Unit,
    rate: String,
    onRateChange: (String) -> Unit,
    unitLabel: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text(stepLabel) },
            singleLine = true,
            modifier = Modifier.weight(1.3f)
        )
        OutlinedTextField(
            value = rate,
            onValueChange = onRateChange,
            label = { Text(unitLabel) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(0.9f)
        )
    }
}

@Composable
private fun IngredientResultRow(item: CalculatedIngredient) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = item.stepOrder.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = item.note,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatDosage(item.amount, item.unit),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun formatDosage(amount: Double, unit: DosageUnit): String {
    return when {
        amount < 10.0 -> String.format(Locale.US, "%.2f %s", amount, unit.symbol)
        else -> String.format(Locale.US, "%.1f %s", amount, unit.symbol)
    }
}

private fun formatEditableRate(rate: Double): String {
    return String.format(Locale.US, "%.2f", rate).trimEnd('0').trimEnd('.')
}

private fun filterDecimalInput(input: String): String {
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
