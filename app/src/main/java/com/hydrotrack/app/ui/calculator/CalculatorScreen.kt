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
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.hydrotrack.app.domain.logic.CalculatedIngredient
import com.hydrotrack.app.domain.logic.CustomIngredientInput
import com.hydrotrack.app.domain.logic.DosageUnit
import com.hydrotrack.app.domain.logic.FeedingStrength
import com.hydrotrack.app.domain.logic.NutrientFormulaPreset
import com.hydrotrack.app.domain.logic.NutrientSolutionCalculator
import com.hydrotrack.app.domain.logic.VolumeUnit
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CalculatorScreen(
    modifier: Modifier = Modifier
) {
    var selectedFormula by remember { mutableStateOf(NutrientFormulaPreset.MASTERBLEND_LETTUCE) }
    var volumeInput by remember { mutableStateOf("10") }
    var volumeUnit by remember { mutableStateOf(VolumeUnit.LITERS) }
    var strength by remember { mutableStateOf(FeedingStrength.FULL_LETTUCE) }

    // Custom recipe state
    var customUnit by remember { mutableStateOf(DosageUnit.MILLILITERS) }
    var customPartAName by remember { mutableStateOf("Part A (Grow)") }
    var customPartARate by remember { mutableStateOf("1.0") }
    var customPartBName by remember { mutableStateOf("Part B (Bloom)") }
    var customPartBRate by remember { mutableStateOf("1.0") }
    var customPartCName by remember { mutableStateOf("Part C (Optional)") }
    var customPartCRate by remember { mutableStateOf("") }

    val parsedVolume = volumeInput.toDoubleOrNull() ?: 0.0

    val result = remember(
        selectedFormula,
        parsedVolume,
        volumeUnit,
        strength,
        customUnit,
        customPartAName,
        customPartARate,
        customPartBName,
        customPartBRate,
        customPartCName,
        customPartCRate
    ) {
        if (selectedFormula == NutrientFormulaPreset.CUSTOM) {
            val parts = listOfNotNull(
                customPartARate.toDoubleOrNull()?.takeIf { it > 0.0 }?.let {
                    CustomIngredientInput(customPartAName.ifBlank { "Part A" }, it, customUnit)
                },
                customPartBRate.toDoubleOrNull()?.takeIf { it > 0.0 }?.let {
                    CustomIngredientInput(customPartBName.ifBlank { "Part B" }, it, customUnit)
                },
                customPartCRate.toDoubleOrNull()?.takeIf { it > 0.0 }?.let {
                    CustomIngredientInput(customPartCName.ifBlank { "Part C" }, it, customUnit)
                }
            )
            NutrientSolutionCalculator.calculateCustom(
                volume = parsedVolume,
                volumeUnit = volumeUnit,
                strength = strength,
                parts = parts
            )
        } else {
            NutrientSolutionCalculator.calculatePreset(
                formula = selectedFormula,
                volume = parsedVolume,
                volumeUnit = volumeUnit,
                strength = strength
            )
        }
    }

    val quickVolumes = if (volumeUnit == VolumeUnit.LITERS) {
        listOf("2", "5", "10", "20", "50", "100")
    } else {
        listOf("1", "2", "5", "10", "20")
    }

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
                            Text("Nutrient Mix Calculator", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "MasterBlend, NutriHydro, SNAP & more",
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
                    Text("1. Select Nutrient Solution", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NutrientFormulaPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = selectedFormula == preset,
                                onClick = { selectedFormula = preset },
                                label = { Text(preset.shortLabel) }
                            )
                        }
                    }
                    Text(
                        text = selectedFormula.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = selectedFormula.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Custom formula inputs when Custom is selected
            if (selectedFormula == NutrientFormulaPreset.CUSTOM) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Custom Per-Liter Rates", style = MaterialTheme.typography.titleSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                DosageUnit.entries.forEach { unit ->
                                    FilterChip(
                                        selected = customUnit == unit,
                                        onClick = { customUnit = unit },
                                        label = { Text("${unit.symbol}/L") }
                                    )
                                }
                            }
                        }
                        CustomPartRow(
                            name = customPartAName,
                            onNameChange = { customPartAName = it },
                            rate = customPartARate,
                            onRateChange = { customPartARate = filterDecimalInput(it) },
                            unitLabel = "${customUnit.symbol}/L"
                        )
                        CustomPartRow(
                            name = customPartBName,
                            onNameChange = { customPartBName = it },
                            rate = customPartBRate,
                            onRateChange = { customPartBRate = filterDecimalInput(it) },
                            unitLabel = "${customUnit.symbol}/L"
                        )
                        CustomPartRow(
                            name = customPartCName,
                            onNameChange = { customPartCName = it },
                            rate = customPartCRate,
                            onRateChange = { customPartCRate = filterDecimalInput(it) },
                            unitLabel = "${customUnit.symbol}/L"
                        )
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
                            value = volumeInput,
                            onValueChange = { volumeInput = filterDecimalInput(it) },
                            label = { Text("Water Volume (${volumeUnit.shortLabel})") },
                            placeholder = { Text("10") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            VolumeUnit.entries.forEach { unit ->
                                FilterChip(
                                    selected = volumeUnit == unit,
                                    onClick = { volumeUnit = unit },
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
                                selected = volumeInput == presetVol,
                                onClick = { volumeInput = presetVol },
                                label = { Text("$presetVol ${volumeUnit.shortLabel}") }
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
                                selected = strength == level,
                                onClick = { strength = level },
                                label = { Text(level.label) }
                            )
                        }
                    }
                    Text(
                        text = strength.stageHint,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Results Card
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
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
                                    if (volumeUnit == VolumeUnit.LITERS) {
                                        val gal = result.volumeLiters / VolumeUnit.US_GALLONS.litersPerUnit
                                        String.format(
                                            Locale.US,
                                            "For %.2f L (%.2f US gal) • %s",
                                            result.volumeLiters,
                                            gal,
                                            strength.shortLabel
                                        )
                                    } else {
                                        String.format(
                                            Locale.US,
                                            "For %.2f gal (%.2f L) • %s",
                                            parsedVolume,
                                            result.volumeLiters,
                                            strength.shortLabel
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
                    }

                    if (parsedVolume <= 0.0 || result.ingredients.isEmpty()) {
                        Text(
                            text = "Enter a water volume greater than 0 to compute exact ingredient amounts.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        result.ingredients.forEach { item ->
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
                                text = "Target pH: ${selectedFormula.targetPhRange}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Target EC: ${selectedFormula.targetEcRange}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }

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
                                text = selectedFormula.mixingWarning,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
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

@Composable
private fun CustomPartRow(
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
            label = { Text("Ingredient") },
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

private fun formatDosage(amount: Double, unit: DosageUnit): String {
    return when {
        amount < 10.0 -> String.format(Locale.US, "%.2f %s", amount, unit.symbol)
        amount < 100.0 -> String.format(Locale.US, "%.1f %s", amount, unit.symbol)
        else -> String.format(Locale.US, "%.1f %s", amount, unit.symbol)
    }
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
