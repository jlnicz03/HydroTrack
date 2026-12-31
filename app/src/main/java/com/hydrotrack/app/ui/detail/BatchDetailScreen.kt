package com.hydrotrack.app.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hydrotrack.app.data.local.entity.NutrientLogEntity
import com.hydrotrack.app.data.local.entity.TaskEntity
import com.hydrotrack.app.domain.model.NutrientActionType
import com.hydrotrack.app.domain.model.SystemType
import com.hydrotrack.app.ui.components.GrowthStageProgressBar
import com.hydrotrack.app.ui.components.PhStatusBadge
import com.hydrotrack.app.ui.components.PhTrendChart
import com.hydrotrack.app.ui.components.StagePill
import com.hydrotrack.app.ui.theme.HydroSemanticColors
import com.hydrotrack.app.util.DateTimeUtil
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BatchDetailScreen(
    viewModel: BatchDetailViewModel,
    onNavigateBack: () -> Unit,
    onEditBatch: (Long) -> Unit,
    onBatchDeleted: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showDeleteBatchDialog by remember { mutableStateOf(false) }
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var showGerminationDialog by remember { mutableStateOf(false) }
    var editingDateTask by remember { mutableStateOf<TaskEntity?>(null) }

    if (showGerminationDialog && state.batch != null) {
        val currentBatch = state.batch!!
        GerminationRateDialog(
            initialSeedsSown = currentBatch.effectiveSeedsSown(),
            initialGerminated = currentBatch.germinatedCount,
            initialHealthySeedlings = currentBatch.healthySeedlingsCount,
            onDismiss = { showGerminationDialog = false },
            onConfirm = { seedsSown, germinated, healthy ->
                viewModel.updateSeedlingCounts(seedsSown, germinated, healthy)
                showGerminationDialog = false
            }
        )
    }

    editingDateTask?.let { task ->
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateTimeUtil.localDateToUtcEpochMillis(
                LocalDate.ofEpochDay(task.dueDateEpochDay)
            )
        )
        DatePickerDialog(
            onDismissRequest = { editingDateTask = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            viewModel.updateTaskDueDate(task.id, DateTimeUtil.epochMillisToLocalDate(it))
                        }
                        editingDateTask = null
                    }
                ) { Text("Update") }
            },
            dismissButton = {
                TextButton(onClick = { editingDateTask = null }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showAddTaskDialog) {
        BatchCustomTaskDialog(
            onDismiss = { showAddTaskDialog = false },
            onConfirm = { title, date ->
                viewModel.addCustomTask(title, date)
                showAddTaskDialog = false
            }
        )
    }

    if (showDeleteBatchDialog && state.batch != null) {
        AlertDialog(
            onDismissRequest = { showDeleteBatchDialog = false },
            title = { Text("Delete Batch?") },
            text = {
                Text("Delete \"${state.batch!!.name}\" and all associated tasks and nutrient logs?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteBatchDialog = false
                        viewModel.deleteBatch(onBatchDeleted)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteBatchDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.batch?.name ?: "Batch Details",
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    state.batch?.let { batch ->
                        IconButton(onClick = { onEditBatch(batch.id) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit Batch")
                        }
                        IconButton(onClick = { showDeleteBatchDialog = true }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Delete Batch",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        val batch = state.batch
        val progress = state.progress
        val sowingDate = state.sowingDate

        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (batch == null || progress == null || sowingDate == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Batch not found.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header summary card
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${batch.cultivar} • ${batch.cellCount} cells • ${SystemType.fromName(batch.systemType).displayName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                StagePill(stage = progress.stage)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            val harvestDate = com.hydrotrack.app.domain.logic.GrowthStageCalculator.calculateHarvestDate(
                                sowingDate = sowingDate,
                                targetHarvestDays = batch.targetHarvestDays
                            )
                            Text(
                                text = "Sown ${DateTimeUtil.formatDate(sowingDate)} • Target harvest: ${DateTimeUtil.formatDate(harvestDate)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (progress.daysElapsed == 0) {
                                        "Starts ${DateTimeUtil.formatShortDate(sowingDate)}"
                                    } else {
                                        "Day ${progress.daysElapsed} of ${batch.targetHarvestDays}"
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = if (progress.isReadyToHarvest) "Harvest ready!" else "${progress.daysRemaining} days remaining",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (progress.isReadyToHarvest) HydroSemanticColors.StageHarvest else MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            GrowthStageProgressBar(
                                stage = progress.stage,
                                progressFraction = progress.progressFraction
                            )
                            if (batch.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = batch.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Germination & Seedling Survival Card
                item {
                    GerminationRateCard(
                        seedsSown = batch.effectiveSeedsSown(),
                        germinationSummary = state.germinationSummary,
                        survivalSummary = state.survivalSummary,
                        onEditClick = { showGerminationDialog = true }
                    )
                }

                // Section TabRow
                item {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("Nutrient Log (${state.nutrientLogs.size})") }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("Tasks (${state.tasks.size})") }
                        )
                    }
                }

                if (selectedTab == 0) {
                    // Quick-Add Nutrient & Water Log Form
                    item {
                        NutrientQuickAddCard(
                            form = state.form,
                            onPhChange = viewModel::updatePh,
                            onEcChange = viewModel::updateEc,
                            onPpmChange = viewModel::updatePpm,
                            onTempChange = viewModel::updateWaterTemp,
                            onActionChange = viewModel::updateActionType,
                            onNotesChange = viewModel::updateNotes,
                            onSubmit = viewModel::saveNutrientLog
                        )
                    }

                    // pH Trend Chart Card
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Recent pH Trend vs Target (5.5–6.5)",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                PhTrendChart(logs = state.nutrientLogs)
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Water & Nutrient History",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    if (state.nutrientLogs.isEmpty()) {
                        item {
                            Text(
                                text = "No readings logged for this batch yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(state.nutrientLogs, key = { it.id }) { log ->
                            NutrientLogHistoryCard(
                                log = log,
                                onDelete = { viewModel.deleteNutrientLog(log.id) }
                            )
                        }
                    }
                } else {
                    item {
                        OutlinedButton(
                            onClick = { showAddTaskDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Custom Task for This Batch")
                        }
                    }

                    items(state.tasks, key = { it.id }) { task ->
                        BatchTaskRow(
                            task = task,
                            onToggle = { viewModel.toggleTask(task.id, it) },
                            onEditDate = { editingDateTask = task },
                            onDelete = { viewModel.deleteTask(task.id) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NutrientQuickAddCard(
    form: NutrientFormState,
    onPhChange: (String) -> Unit,
    onEcChange: (String) -> Unit,
    onPpmChange: (String) -> Unit,
    onTempChange: (String) -> Unit,
    onActionChange: (NutrientActionType) -> Unit,
    onNotesChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val parsedPh = form.phInput.toDoubleOrNull()

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Quick-Add Reading", style = MaterialTheme.typography.titleMedium)
                }
                if (parsedPh != null && parsedPh in 0.0..14.0) {
                    PhStatusBadge(ph = parsedPh, showStatusLabel = true)
                }
            }

            form.errorMessage?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = form.phInput,
                    onValueChange = onPhChange,
                    label = { Text("pH *") },
                    placeholder = { Text("6.0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = form.ecInput,
                    onValueChange = onEcChange,
                    label = { Text("EC (mS/cm)") },
                    placeholder = { Text("1.2") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = form.ppmInput,
                    onValueChange = onPpmChange,
                    label = { Text("PPM") },
                    placeholder = { Text("600") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = form.waterTempInput,
                    onValueChange = onTempChange,
                    label = { Text("Temp (°C)") },
                    placeholder = { Text("24.5") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NutrientActionType.entries.forEach { action ->
                    FilterChip(
                        selected = form.actionType == action,
                        onClick = { onActionChange(action) },
                        label = { Text(action.displayName) }
                    )
                }
            }

            OutlinedTextField(
                value = form.notes,
                onValueChange = onNotesChange,
                label = { Text("Notes") },
                placeholder = { Text("e.g., no algae bloom, added pH down") },
                singleLine = false,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Nutrient Log")
            }
        }
    }
}

@Composable
private fun NutrientLogHistoryCard(
    log: NutrientLogEntity,
    onDelete: () -> Unit
) {
    val action = NutrientActionType.fromName(log.actionType)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PhStatusBadge(ph = log.ph, showStatusLabel = false)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = action.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete log",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val metrics = buildList {
                log.ecMsCm?.let { add(String.format(Locale.US, "EC %.2f mS/cm", it)) }
                log.ppm?.let { add("$it PPM") }
                log.waterTempC?.let { add(String.format(Locale.US, "%.1f °C", it)) }
            }
            if (metrics.isNotEmpty()) {
                Text(
                    text = metrics.joinToString("  •  "),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            if (log.notes.isNotBlank()) {
                Text(
                    text = log.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            Text(
                text = DateTimeUtil.formatDateTime(log.loggedAtEpochMillis),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BatchTaskRow(
    task: TaskEntity,
    onToggle: (Boolean) -> Unit,
    onEditDate: () -> Unit,
    onDelete: () -> Unit
) {
    val today = DateTimeUtil.todayManila()
    val dueDate = LocalDate.ofEpochDay(task.dueDateEpochDay)
    val isOverdue = !task.isCompleted && dueDate.isBefore(today)
    val isToday = !task.isCompleted && dueDate.isEqual(today)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!task.isCompleted) },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isOverdue) 1.5.dp else 1.dp,
            color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = task.isCompleted, onCheckedChange = onToggle)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = when {
                            isOverdue -> "Overdue • ${DateTimeUtil.formatShortDate(dueDate)}"
                            isToday -> "Due Today • ${DateTimeUtil.formatShortDate(dueDate)}"
                            else -> DateTimeUtil.formatDate(dueDate)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isOverdue -> MaterialTheme.colorScheme.error
                            isToday -> HydroSemanticColors.WarningAmberLight
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Text(
                        text = task.dayOffset?.let { "Day $it" } ?: "Custom",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            IconButton(onClick = onEditDate) {
                Icon(Icons.Filled.EditCalendar, contentDescription = "Edit date", modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete task", modifier = Modifier.size(20.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BatchCustomTaskDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, LocalDate) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf(DateTimeUtil.todayManila()) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateTimeUtil.localDateToUtcEpochMillis(dueDate)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            dueDate = DateTimeUtil.epochMillisToLocalDate(it)
                        }
                        showDatePicker = false
                    }
                ) { Text("Select") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Batch Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title") },
                    placeholder = { Text("e.g., Check solution level & roots") },
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Due: ${DateTimeUtil.formatDate(dueDate)}")
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(title, dueDate) },
                enabled = title.isNotBlank()
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun GerminationRateCard(
    seedsSown: Int,
    germinationSummary: com.hydrotrack.app.domain.logic.GerminationSummary?,
    survivalSummary: com.hydrotrack.app.domain.logic.SurvivalSummary?,
    onEditClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEditClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Germination & Seedling Survival",
                    style = MaterialTheme.typography.titleSmall
                )
                TextButton(onClick = onEditClick) {
                    Text(if (germinationSummary == null && survivalSummary == null) "Log Counts" else "Update")
                }
            }

            // Germination Row
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Germination Rate", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = if (germinationSummary != null) {
                                "${germinationSummary.germinatedCount} sprouted of ${germinationSummary.totalSeedsSown} sown"
                            } else {
                                "$seedsSown seeds sown • not counted yet"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    germinationSummary?.let { germ ->
                        com.hydrotrack.app.ui.components.GerminationRateBadge(
                            summary = germ,
                            compact = false
                        )
                    }
                }
                germinationSummary?.let { germ ->
                    androidx.compose.material3.LinearProgressIndicator(
                        progress = { (germ.ratePercent / 100.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = when (germ.quality) {
                            com.hydrotrack.app.domain.logic.GerminationQuality.EXCELLENT -> HydroSemanticColors.OptimalGreenLight
                            com.hydrotrack.app.domain.logic.GerminationQuality.FAIR -> HydroSemanticColors.WarningAmberLight
                            com.hydrotrack.app.domain.logic.GerminationQuality.LOW -> HydroSemanticColors.CriticalRedLight
                        },
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            androidx.compose.material3.HorizontalDivider()

            // Seedling Survival Row
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Seedling Survival Rate", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = if (survivalSummary != null) {
                                val baseWord = if (survivalSummary.basedOnGerminated) "germinated" else "sown"
                                String.format(
                                    Locale.US,
                                    "%d healthy of %d %s (%.1f%% of %d sown)",
                                    survivalSummary.healthySeedlingsCount,
                                    survivalSummary.baseCount,
                                    baseWord,
                                    survivalSummary.overallYieldPercent,
                                    survivalSummary.totalSeedsSown
                                )
                            } else {
                                "Tap Update to log healthy surviving seedlings"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    survivalSummary?.let { surv ->
                        com.hydrotrack.app.ui.components.SurvivalRateBadge(
                            summary = surv,
                            compact = false
                        )
                    }
                }
                survivalSummary?.let { surv ->
                    androidx.compose.material3.LinearProgressIndicator(
                        progress = { (surv.survivalRatePercent / 100.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = when (surv.quality) {
                            com.hydrotrack.app.domain.logic.GerminationQuality.EXCELLENT -> HydroSemanticColors.OptimalGreenLight
                            com.hydrotrack.app.domain.logic.GerminationQuality.FAIR -> HydroSemanticColors.WarningAmberLight
                            com.hydrotrack.app.domain.logic.GerminationQuality.LOW -> HydroSemanticColors.CriticalRedLight
                        },
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun GerminationRateDialog(
    initialSeedsSown: Int,
    initialGerminated: Int?,
    initialHealthySeedlings: Int?,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int?, Int?) -> Unit
) {
    var seedsSownInput by remember { mutableStateOf(initialSeedsSown.toString()) }
    var germinatedInput by remember { mutableStateOf(initialGerminated?.toString().orEmpty()) }
    var healthyInput by remember { mutableStateOf(initialHealthySeedlings?.toString().orEmpty()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val parsedSown = seedsSownInput.toIntOrNull()
    val parsedGerm = germinatedInput.toIntOrNull()
    val parsedHealthy = healthyInput.toIntOrNull()

    val liveGerm = if (parsedSown != null && parsedGerm != null && parsedGerm <= parsedSown) {
        com.hydrotrack.app.domain.logic.GerminationRateCalculator.calculate(parsedGerm, parsedSown)
    } else {
        null
    }
    val maxHealthy = parsedGerm ?: parsedSown
    val liveSurvival = if (parsedSown != null && parsedHealthy != null && maxHealthy != null && parsedHealthy <= maxHealthy) {
        com.hydrotrack.app.domain.logic.GerminationRateCalculator.calculateSurvival(
            healthySeedlingsCount = parsedHealthy,
            germinatedCount = parsedGerm,
            totalSeedsSown = parsedSown
        )
    } else {
        null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Germination & Survival") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Track sprouted seeds and healthy seedlings ready for transplant.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                errorText?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                OutlinedTextField(
                    value = seedsSownInput,
                    onValueChange = {
                        seedsSownInput = it.filter(Char::isDigit)
                        errorText = null
                    },
                    label = { Text("Total Seeds Sown") },
                    placeholder = { Text("e.g., 42") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = germinatedInput,
                    onValueChange = {
                        germinatedInput = it.filter(Char::isDigit)
                        errorText = null
                    },
                    label = { Text("Actual Germinated") },
                    placeholder = { Text("e.g., 39") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = healthyInput,
                    onValueChange = {
                        healthyInput = it.filter(Char::isDigit)
                        errorText = null
                    },
                    label = { Text("Healthy / Surviving Seedlings") },
                    placeholder = { Text("e.g., 37") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                liveGerm?.let { summary ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Germination:", style = MaterialTheme.typography.labelLarge)
                        com.hydrotrack.app.ui.components.GerminationRateBadge(
                            summary = summary,
                            compact = false
                        )
                    }
                }
                liveSurvival?.let { summary ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Survival:", style = MaterialTheme.typography.labelLarge)
                        com.hydrotrack.app.ui.components.SurvivalRateBadge(
                            summary = summary,
                            compact = false
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val sown = seedsSownInput.toIntOrNull()
                    val germ = germinatedInput.takeIf { it.isNotBlank() }?.toIntOrNull()
                    val healthy = healthyInput.takeIf { it.isNotBlank() }?.toIntOrNull()
                    val maxAllowedHealthy = germ ?: sown
                    when {
                        sown == null || sown <= 0 -> {
                            errorText = "Total seeds sown must be greater than 0."
                        }
                        germ != null && germ > sown -> {
                            errorText = "Germinated ($germ) cannot exceed total sown ($sown)."
                        }
                        healthy != null && maxAllowedHealthy != null && healthy > maxAllowedHealthy -> {
                            val label = if (germ != null) "germinated ($germ)" else "sown ($sown)"
                            errorText = "Healthy seedlings ($healthy) cannot exceed $label."
                        }
                        else -> onConfirm(sown, germ, healthy)
                    }
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
