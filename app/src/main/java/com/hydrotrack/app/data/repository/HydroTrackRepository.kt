package com.hydrotrack.app.data.repository

import com.hydrotrack.app.data.local.SettingsDataStore
import com.hydrotrack.app.data.local.dao.BatchDao
import com.hydrotrack.app.data.local.dao.NutrientFormulaDao
import com.hydrotrack.app.data.local.dao.NutrientLogDao
import com.hydrotrack.app.data.local.dao.TaskDao
import com.hydrotrack.app.data.local.entity.BatchEntity
import com.hydrotrack.app.data.local.entity.NutrientFormulaEntity
import com.hydrotrack.app.data.local.entity.NutrientLogEntity
import com.hydrotrack.app.data.local.entity.TaskEntity
import com.hydrotrack.app.domain.logic.DefaultLettuceFormulas
import com.hydrotrack.app.domain.logic.MilestoneGenerator
import com.hydrotrack.app.domain.logic.StageConfig
import com.hydrotrack.app.domain.model.NutrientActionType
import com.hydrotrack.app.domain.model.SystemType
import com.hydrotrack.app.domain.model.ThemeMode
import com.hydrotrack.app.domain.model.UserSettings
import com.hydrotrack.app.util.DateTimeUtil
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.util.concurrent.TimeUnit

data class ExportSnapshot(
    val batches: List<BatchEntity>,
    val tasks: List<TaskEntity>,
    val nutrientLogs: List<NutrientLogEntity>
)

class HydroTrackRepository(
    private val batchDao: BatchDao,
    private val taskDao: TaskDao,
    private val nutrientLogDao: NutrientLogDao,
    private val nutrientFormulaDao: NutrientFormulaDao,
    private val settingsDataStore: SettingsDataStore
) {
    val batchesFlow: Flow<List<BatchEntity>> = batchDao.observeAllBatches()
    val allTasksFlow: Flow<List<TaskEntity>> = taskDao.observeAllTasks()
    val allNutrientLogsFlow: Flow<List<NutrientLogEntity>> = nutrientLogDao.observeAllLogs()
    val nutrientFormulasFlow: Flow<List<NutrientFormulaEntity>> = nutrientFormulaDao.observeAllFormulas()
    val settingsFlow: Flow<UserSettings> = settingsDataStore.settingsFlow

    fun observeBatch(batchId: Long): Flow<BatchEntity?> = batchDao.observeBatchById(batchId)

    fun observeTasksForBatch(batchId: Long): Flow<List<TaskEntity>> =
        taskDao.observeTasksForBatch(batchId)

    fun observeLogsForBatch(batchId: Long): Flow<List<NutrientLogEntity>> =
        nutrientLogDao.observeLogsForBatch(batchId)

    suspend fun getBatchById(batchId: Long): BatchEntity? = batchDao.getBatchById(batchId)

    suspend fun createBatch(
        name: String,
        cultivar: String,
        cellCount: Int,
        systemType: SystemType,
        sowingDate: LocalDate,
        targetHarvestDays: Int,
        stageConfig: StageConfig,
        notes: String,
        seedsSown: Int? = null,
        germinatedCount: Int? = null,
        healthySeedlingsCount: Int? = null
    ): Long {
        val safeCells = cellCount.coerceAtLeast(1)
        val safeSeedsSown = (seedsSown ?: safeCells).coerceAtLeast(1)
        val safeGerminated = germinatedCount?.coerceIn(0, safeSeedsSown)
        val maxHealthy = safeGerminated ?: safeSeedsSown
        val safeHealthy = healthySeedlingsCount?.coerceIn(0, maxHealthy)

        val batch = BatchEntity(
            name = name.trim(),
            cultivar = cultivar.trim(),
            cellCount = safeCells,
            systemType = systemType.name,
            sowingDateEpochDay = sowingDate.toEpochDay(),
            targetHarvestDays = targetHarvestDays.coerceAtLeast(1),
            germinationEndDay = stageConfig.germinationEndDay,
            seedlingEndDay = stageConfig.seedlingEndDay,
            vegetativeEndDay = stageConfig.vegetativeEndDay,
            notes = notes.trim(),
            seedsSown = safeSeedsSown,
            germinatedCount = safeGerminated,
            healthySeedlingsCount = safeHealthy
        )
        val batchId = batchDao.insert(batch)

        val generatedTasks = MilestoneGenerator.generateMilestones(
            sowingDate = sowingDate,
            targetHarvestDays = batch.targetHarvestDays
        ).map { milestone ->
            TaskEntity(
                batchId = batchId,
                title = milestone.title,
                dueDateEpochDay = milestone.dueDate.toEpochDay(),
                dayOffset = milestone.dayOffset,
                isCompleted = false,
                isCustom = false
            )
        }
        taskDao.insertAll(generatedTasks)
        return batchId
    }

    suspend fun updateBatch(
        existingBatch: BatchEntity,
        name: String,
        cultivar: String,
        cellCount: Int,
        systemType: SystemType,
        sowingDate: LocalDate,
        targetHarvestDays: Int,
        stageConfig: StageConfig,
        notes: String,
        seedsSown: Int? = existingBatch.seedsSown,
        germinatedCount: Int? = existingBatch.germinatedCount,
        healthySeedlingsCount: Int? = existingBatch.healthySeedlingsCount,
        rescheduleMilestones: Boolean = true
    ) {
        val safeHarvestDays = targetHarvestDays.coerceAtLeast(1)
        val safeCells = cellCount.coerceAtLeast(1)
        val safeSeedsSown = (seedsSown ?: safeCells).coerceAtLeast(1)
        val safeGerminated = germinatedCount?.coerceIn(0, safeSeedsSown)
        val maxHealthy = safeGerminated ?: safeSeedsSown
        val safeHealthy = healthySeedlingsCount?.coerceIn(0, maxHealthy)

        val updated = existingBatch.copy(
            name = name.trim(),
            cultivar = cultivar.trim(),
            cellCount = safeCells,
            systemType = systemType.name,
            sowingDateEpochDay = sowingDate.toEpochDay(),
            targetHarvestDays = safeHarvestDays,
            germinationEndDay = stageConfig.germinationEndDay,
            seedlingEndDay = stageConfig.seedlingEndDay,
            vegetativeEndDay = stageConfig.vegetativeEndDay,
            notes = notes.trim(),
            seedsSown = safeSeedsSown,
            germinatedCount = safeGerminated,
            healthySeedlingsCount = safeHealthy
        )
        batchDao.update(updated)

        val sowingChanged = existingBatch.sowingDateEpochDay != updated.sowingDateEpochDay
        val harvestChanged = existingBatch.targetHarvestDays != updated.targetHarvestDays
        if (rescheduleMilestones && (sowingChanged || harvestChanged)) {
            val tasks = taskDao.getTasksForBatchSync(updated.id)
            tasks.forEach { task ->
                if (!task.isCustom && !task.isCompleted && task.dayOffset != null) {
                    val isHarvestTask = task.title == MilestoneGenerator.HARVEST_TASK_TITLE
                    val normalizedDay = if (task.dayOffset <= 0) 1 else task.dayOffset
                    val dayNumber = if (isHarvestTask) safeHarvestDays else normalizedDay
                    val newDueDate = MilestoneGenerator.dateForDay(sowingDate, dayNumber)
                    taskDao.update(
                        task.copy(
                            dayOffset = dayNumber,
                            dueDateEpochDay = newDueDate.toEpochDay()
                        )
                    )
                }
            }
        }
    }

    suspend fun updateBatchSeedlingCounts(
        batchId: Long,
        seedsSown: Int,
        germinatedCount: Int?,
        healthySeedlingsCount: Int?
    ) {
        val safeSown = seedsSown.coerceAtLeast(1)
        val safeGerminated = germinatedCount?.coerceIn(0, safeSown)
        val maxHealthy = safeGerminated ?: safeSown
        val safeHealthy = healthySeedlingsCount?.coerceIn(0, maxHealthy)
        batchDao.updateSeedlingCounts(batchId, safeSown, safeGerminated, safeHealthy)
    }

    suspend fun deleteBatch(batchId: Long) {
        batchDao.deleteById(batchId)
    }

    suspend fun toggleTaskCompletion(taskId: Long, completed: Boolean) {
        val completedAt = if (completed) System.currentTimeMillis() else null
        taskDao.updateCompletion(taskId, completed, completedAt)
    }

    suspend fun addCustomTask(batchId: Long, title: String, dueDate: LocalDate): Long {
        val task = TaskEntity(
            batchId = batchId,
            title = title.trim(),
            dueDateEpochDay = dueDate.toEpochDay(),
            dayOffset = null,
            isCompleted = false,
            isCustom = true
        )
        return taskDao.insert(task)
    }

    suspend fun updateTaskDueDate(taskId: Long, newDueDate: LocalDate) {
        taskDao.updateDueDate(taskId, newDueDate.toEpochDay())
    }

    suspend fun deleteTask(taskId: Long) {
        taskDao.deleteById(taskId)
    }

    suspend fun addNutrientLog(
        batchId: Long,
        ph: Double,
        ecMsCm: Double?,
        ppm: Int?,
        waterTempC: Double?,
        actionType: NutrientActionType,
        notes: String
    ): Long {
        val log = NutrientLogEntity(
            batchId = batchId,
            ph = ph,
            ecMsCm = ecMsCm,
            ppm = ppm,
            waterTempC = waterTempC,
            actionType = actionType.name,
            notes = notes.trim(),
            loggedAtEpochMillis = System.currentTimeMillis()
        )
        return nutrientLogDao.insert(log)
    }

    suspend fun deleteNutrientLog(logId: Long) {
        nutrientLogDao.deleteById(logId)
    }

    suspend fun ensureDefaultNutrientFormulas() {
        if (nutrientFormulaDao.getCount() == 0) {
            nutrientFormulaDao.insertAll(DefaultLettuceFormulas.allDefaults())
        }
    }

    suspend fun saveNutrientFormula(formula: NutrientFormulaEntity): Long {
        return if (formula.id == 0L) {
            val nextOrder = nutrientFormulaDao.getCount()
            nutrientFormulaDao.insert(formula.copy(sortOrder = nextOrder))
        } else {
            nutrientFormulaDao.update(formula)
            formula.id
        }
    }

    suspend fun deleteNutrientFormula(formulaId: Long) {
        nutrientFormulaDao.deleteById(formulaId)
    }

    suspend fun resetNutrientFormulaToDefault(formula: NutrientFormulaEntity): Boolean {
        val defaultFormula = DefaultLettuceFormulas.defaultByKey(formula.presetKey) ?: return false
        nutrientFormulaDao.update(
            defaultFormula.copy(
                id = formula.id,
                sortOrder = formula.sortOrder
            )
        )
        return true
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        settingsDataStore.setRemindersEnabled(enabled)
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        settingsDataStore.setReminderTime(hour, minute)
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        settingsDataStore.setThemeMode(themeMode)
    }

    suspend fun getSettings(): UserSettings = settingsDataStore.getSettings()

    suspend fun getExportSnapshot(): ExportSnapshot = ExportSnapshot(
        batches = batchDao.getAllBatchesSync(),
        tasks = taskDao.getAllTasksSync(),
        nutrientLogs = nutrientLogDao.getAllLogsSync()
    )

    suspend fun getPendingTasksDueOnOrBefore(today: LocalDate): List<TaskEntity> =
        taskDao.getPendingTasksDueOnOrBefore(today.toEpochDay())

    suspend fun getAllBatchesSync(): List<BatchEntity> = batchDao.getAllBatchesSync()

    suspend fun seedInitialSampleDataIfNeeded(today: LocalDate = DateTimeUtil.todayManila()) {
        if (settingsDataStore.hasSeededSampleData()) return
        if (batchDao.getBatchCount() > 0) {
            settingsDataStore.markSampleDataSeeded()
            return
        }

        val sowingDate = today.minusDays(9)
        val nowMillis = System.currentTimeMillis()

        val sampleBatch = BatchEntity(
            name = "Batch #01 – 42-Cell Romaine",
            cultivar = "Romaine",
            cellCount = 42,
            systemType = SystemType.KRATKY.name,
            sowingDateEpochDay = sowingDate.toEpochDay(),
            targetHarvestDays = MilestoneGenerator.DEFAULT_TARGET_HARVEST_DAYS,
            germinationEndDay = StageConfig.DEFAULT_GERMINATION_END_DAY,
            seedlingEndDay = StageConfig.DEFAULT_SEEDLING_END_DAY,
            vegetativeEndDay = StageConfig.DEFAULT_VEGETATIVE_END_DAY,
            notes = "42-cell plug tray on light-blocked 7x6 rack. Kratky totes ready for Day 15 transplant.",
            seedsSown = 42,
            germinatedCount = 39,
            healthySeedlingsCount = 37,
            createdAtEpochMillis = nowMillis - TimeUnit.DAYS.toMillis(10)
        )
        val batchId = batchDao.insert(sampleBatch)

        val tasks = MilestoneGenerator.generateMilestones(
            sowingDate = sowingDate,
            targetHarvestDays = sampleBatch.targetHarvestDays
        ).map { milestone ->
            val completedBeforeToday = milestone.dueDate.isBefore(today)
            val completedMillis = if (completedBeforeToday) {
                nowMillis - TimeUnit.DAYS.toMillis((10 - milestone.dayOffset).coerceAtLeast(1).toLong())
            } else {
                null
            }
            TaskEntity(
                batchId = batchId,
                title = milestone.title,
                dueDateEpochDay = milestone.dueDate.toEpochDay(),
                dayOffset = milestone.dayOffset,
                isCompleted = completedBeforeToday,
                completedAtEpochMillis = completedMillis,
                isCustom = false
            )
        }
        taskDao.insertAll(tasks)

        val sampleLogs = listOf(
            NutrientLogEntity(
                batchId = batchId,
                ph = 6.0,
                ecMsCm = 0.8,
                ppm = 400,
                waterTempC = 24.5,
                actionType = NutrientActionType.FULL_SOLUTION_CHANGE.name,
                notes = "Half-strength seedling mix on rack transfer; no algae bloom",
                loggedAtEpochMillis = nowMillis - TimeUnit.DAYS.toMillis(4)
            ),
            NutrientLogEntity(
                batchId = batchId,
                ph = 6.3,
                ecMsCm = 0.9,
                ppm = 450,
                waterTempC = 25.0,
                actionType = NutrientActionType.TOP_UP.name,
                notes = "White healthy roots; added pH down to keep inside 5.5–6.5 target",
                loggedAtEpochMillis = nowMillis - TimeUnit.DAYS.toMillis(1)
            )
        )
        nutrientLogDao.insertAll(sampleLogs)
        settingsDataStore.markSampleDataSeeded()
    }
}
