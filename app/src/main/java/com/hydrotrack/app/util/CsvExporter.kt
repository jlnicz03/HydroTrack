package com.hydrotrack.app.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.hydrotrack.app.data.repository.ExportSnapshot
import java.io.File
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object CsvExporter {

    private val fileTimestampFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.US)

    fun buildCsvContent(snapshot: ExportSnapshot): String {
        val batchNames = snapshot.batches.associate { it.id to it.name }
        val sb = StringBuilder()

        sb.appendLine("# BANGLAGO BY JLC PROJECTS BACKUP EXPORT")
        sb.appendLine()

        sb.appendLine("[BATCHES]")
        sb.appendLine(
            "id,name,cultivar,cell_count,system_type,sowing_date,target_harvest_days," +
                "germination_end_day,seedling_end_day,vegetative_end_day,seeds_sown,germinated_count," +
                "germination_rate_pct,healthy_seedlings_count,seedling_survival_rate_pct,notes"
        )
        snapshot.batches.forEach { batch ->
            val sowingDate = LocalDate.ofEpochDay(batch.sowingDateEpochDay).toString()
            val germ = com.hydrotrack.app.domain.logic.GerminationRateCalculator.calculate(
                germinatedCount = batch.germinatedCount,
                totalSeedsSown = batch.effectiveSeedsSown()
            )
            val survival = com.hydrotrack.app.domain.logic.GerminationRateCalculator.calculateSurvival(
                healthySeedlingsCount = batch.healthySeedlingsCount,
                germinatedCount = batch.germinatedCount,
                totalSeedsSown = batch.effectiveSeedsSown()
            )
            sb.appendLine(
                listOf(
                    batch.id.toString(),
                    batch.name,
                    batch.cultivar,
                    batch.cellCount.toString(),
                    batch.systemType,
                    sowingDate,
                    batch.targetHarvestDays.toString(),
                    batch.germinationEndDay.toString(),
                    batch.seedlingEndDay.toString(),
                    batch.vegetativeEndDay.toString(),
                    batch.effectiveSeedsSown().toString(),
                    batch.germinatedCount?.toString().orEmpty(),
                    germ?.let { String.format(Locale.US, "%.1f", it.ratePercent) }.orEmpty(),
                    batch.healthySeedlingsCount?.toString().orEmpty(),
                    survival?.let { String.format(Locale.US, "%.1f", it.survivalRatePercent) }.orEmpty(),
                    batch.notes
                ).joinToString(",") { escapeCsv(it) }
            )
        }

        sb.appendLine()
        sb.appendLine("[TASKS]")
        sb.appendLine("id,batch_id,batch_name,title,due_date,day_offset,is_completed,is_custom,completed_at")
        snapshot.tasks.forEach { task ->
            val dueDate = LocalDate.ofEpochDay(task.dueDateEpochDay).toString()
            val completedAt = task.completedAtEpochMillis?.let { DateTimeUtil.formatIsoDateTime(it) } ?: ""
            sb.appendLine(
                listOf(
                    task.id.toString(),
                    task.batchId.toString(),
                    batchNames[task.batchId].orEmpty(),
                    task.title,
                    dueDate,
                    task.dayOffset?.toString().orEmpty(),
                    task.isCompleted.toString(),
                    task.isCustom.toString(),
                    completedAt
                ).joinToString(",") { escapeCsv(it) }
            )
        }

        sb.appendLine()
        sb.appendLine("[NUTRIENT_LOGS]")
        sb.appendLine("id,batch_id,batch_name,logged_at,ph,ec_ms_cm,ppm,water_temp_c,action_type,notes")
        snapshot.nutrientLogs.forEach { log ->
            sb.appendLine(
                listOf(
                    log.id.toString(),
                    log.batchId.toString(),
                    batchNames[log.batchId].orEmpty(),
                    DateTimeUtil.formatIsoDateTime(log.loggedAtEpochMillis),
                    String.format(Locale.US, "%.2f", log.ph),
                    log.ecMsCm?.let { String.format(Locale.US, "%.2f", it) }.orEmpty(),
                    log.ppm?.toString().orEmpty(),
                    log.waterTempC?.let { String.format(Locale.US, "%.1f", it) }.orEmpty(),
                    log.actionType,
                    log.notes
                ).joinToString(",") { escapeCsv(it) }
            )
        }

        return sb.toString()
    }

    fun exportToShareableUri(context: Context, snapshot: ExportSnapshot): Uri {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val stamp = ZonedDateTime.now(DateTimeUtil.MANILA_ZONE).format(fileTimestampFormatter)
        val csvFile = File(exportDir, "banglago_backup_$stamp.csv")
        csvFile.writeText(buildCsvContent(snapshot), Charsets.UTF_8)

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            csvFile
        )
    }

    internal fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') ||
            value.contains('"') ||
            value.contains('\n') ||
            value.contains('\r')
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
