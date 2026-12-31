package com.hydrotrack.app.ui.schedule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hydrotrack.app.data.local.entity.BatchEntity
import com.hydrotrack.app.domain.model.TaskWithBatchInfo
import com.hydrotrack.app.ui.theme.HydroSemanticColors
import com.hydrotrack.app.util.DateTimeUtil
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel,
    onBatchClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var editingDateTask by remember { mutableStateOf<TaskWithBatchInfo?>(null) }

    editingDateTask?.let { taskInfo ->
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateTimeUtil.localDateToUtcEpochMillis(taskInfo.dueDate)
        )
        DatePickerDialog(
            onDismissRequest = { editingDateTask = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            viewModel.updateTaskDate(
                                taskInfo.task.id,
                                DateTimeUtil.epochMillisToLocalDate(millis)
                            )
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

    if (showAddTaskDialog && state.batches.isNotEmpty()) {
        AddCustomTaskDialog(
            batches = state.batches,
            initialBatchId = state.selectedBatchId ?: state.batches.first().id,
            onDismiss = { showAddTaskDialog = false },
            onConfirm = { batchId, title, dueDate ->
                viewModel.addCustomTask(batchId, title, dueDate)
                showAddTaskDialog = false
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Schedule & Checklist") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            if (state.batches.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { showAddTaskDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Custom Task")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Status filter chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TaskStatusFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = state.statusFilter == filter,
                            onClick = { viewModel.selectStatusFilter(filter) },
                            label = { Text(filter.label) }
                        )
                    }
                }
            }

            // Batch filter chips
            if (state.batches.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = state.selectedBatchId == null,
                            onClick = { viewModel.selectBatchFilter(null) },
                            label = { Text("All Batches") }
                        )
                        state.batches.forEach { batch ->
                            FilterChip(
                                selected = state.selectedBatchId == batch.id,
                                onClick = { viewModel.selectBatchFilter(batch.id) },
                                label = { Text(batch.name) }
                            )
                        }
                    }
                }
            }

            // Overdue Section
            if (state.overdueTasks.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Overdue",
                        count = state.overdueTasks.size,
                        accentColor = MaterialTheme.colorScheme.error
                    )
                }
                items(state.overdueTasks, key = { "overdue_${it.task.id}" }) { item ->
                    ScheduleTaskCard(
                        item = item,
                        highlightColor = MaterialTheme.colorScheme.error,
                        isOverdue = true,
                        onToggle = { viewModel.toggleTask(item.task.id, it) },
                        onEditDate = { editingDateTask = item },
                        onDelete = { viewModel.deleteTask(item.task.id) },
                        onBatchClick = { onBatchClick(item.task.batchId) }
                    )
                }
            }

            // Due Today Section
            if (state.dueTodayTasks.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Due Today",
                        count = state.dueTodayTasks.size,
                        accentColor = HydroSemanticColors.WarningAmberLight
                    )
                }
                items(state.dueTodayTasks, key = { "today_${it.task.id}" }) { item ->
                    ScheduleTaskCard(
                        item = item,
                        highlightColor = HydroSemanticColors.WarningAmberLight,
                        isOverdue = false,
                        onToggle = { viewModel.toggleTask(item.task.id, it) },
                        onEditDate = { editingDateTask = item },
                        onDelete = { viewModel.deleteTask(item.task.id) },
                        onBatchClick = { onBatchClick(item.task.batchId) }
                    )
                }
            }

            // Upcoming (Next 7 Days)
            if (state.upcomingNext7DaysTasks.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Upcoming (Next 7 Days)",
                        count = state.upcomingNext7DaysTasks.size,
                        accentColor = MaterialTheme.colorScheme.primary
                    )
                }
                items(state.upcomingNext7DaysTasks, key = { "upcoming_${it.task.id}" }) { item ->
                    ScheduleTaskCard(
                        item = item,
                        highlightColor = MaterialTheme.colorScheme.primary,
                        isOverdue = false,
                        onToggle = { viewModel.toggleTask(item.task.id, it) },
                        onEditDate = { editingDateTask = item },
                        onDelete = { viewModel.deleteTask(item.task.id) },
                        onBatchClick = { onBatchClick(item.task.batchId) }
                    )
                }
            }

            // Later tasks
            if (state.laterTasks.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Later",
                        count = state.laterTasks.size,
                        accentColor = MaterialTheme.colorScheme.secondary
                    )
                }
                items(state.laterTasks, key = { "later_${it.task.id}" }) { item ->
                    ScheduleTaskCard(
                        item = item,
                        highlightColor = MaterialTheme.colorScheme.secondary,
                        isOverdue = false,
                        onToggle = { viewModel.toggleTask(item.task.id, it) },
                        onEditDate = { editingDateTask = item },
                        onDelete = { viewModel.deleteTask(item.task.id) },
                        onBatchClick = { onBatchClick(item.task.batchId) }
                    )
                }
            }

            // Completed tasks
            if (state.completedTasks.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Completed",
                        count = state.completedTasks.size,
                        accentColor = HydroSemanticColors.OptimalGreenLight
                    )
                }
                items(state.completedTasks, key = { "done_${it.task.id}" }) { item ->
                    ScheduleTaskCard(
                        item = item,
                        highlightColor = HydroSemanticColors.OptimalGreenLight,
                        isOverdue = false,
                        onToggle = { viewModel.toggleTask(item.task.id, it) },
                        onEditDate = { editingDateTask = item },
                        onDelete = { viewModel.deleteTask(item.task.id) },
                        onBatchClick = { onBatchClick(item.task.batchId) }
                    )
                }
            }

            val allEmpty = state.overdueTasks.isEmpty() &&
                state.dueTodayTasks.isEmpty() &&
                state.upcomingNext7DaysTasks.isEmpty() &&
                state.laterTasks.isEmpty() &&
                state.completedTasks.isEmpty()

            if (allEmpty) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "All caught up!",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "No tasks match the current filter.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    count: Int,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = accentColor,
            fontWeight = FontWeight.Bold
        )
        Surface(
            shape = RoundedCornerShape(50),
            color = accentColor.copy(alpha = 0.14f)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun ScheduleTaskCard(
    item: TaskWithBatchInfo,
    highlightColor: Color,
    isOverdue: Boolean,
    onToggle: (Boolean) -> Unit,
    onEditDate: () -> Unit,
    onDelete: () -> Unit,
    onBatchClick: () -> Unit
) {
    val completed = item.task.isCompleted
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!completed) },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isOverdue && !completed) {
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isOverdue && !completed) 1.5.dp else 1.dp,
            color = if (isOverdue && !completed) highlightColor else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = completed,
                onCheckedChange = onToggle
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (completed) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (completed) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = DateTimeUtil.formatShortDate(item.dueDate),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = highlightColor
                    )
                    item.task.dayOffset?.let { offset ->
                        Text(
                            text = "Day $offset",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "• ${item.batchName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable(onClick = onBatchClick)
                    )
                }
            }
            IconButton(onClick = onEditDate) {
                Icon(
                    imageVector = Icons.Filled.EditCalendar,
                    contentDescription = "Edit due date",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Delete task",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCustomTaskDialog(
    batches: List<BatchEntity>,
    initialBatchId: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long, String, LocalDate) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedBatchId by remember { mutableStateOf(initialBatchId) }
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
        title = { Text("Add Custom Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Description") },
                    placeholder = { Text("e.g., Rinse net cups & inspect air stone") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Batch", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    batches.forEach { batch ->
                        FilterChip(
                            selected = batch.id == selectedBatchId,
                            onClick = { selectedBatchId = batch.id },
                            label = { Text(batch.name) }
                        )
                    }
                }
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
                onClick = { onConfirm(selectedBatchId, title, dueDate) },
                enabled = title.isNotBlank()
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
