package com.hydrotrack.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.hydrotrack.app.domain.logic.StageConfig

@Entity(tableName = "batches")
data class BatchEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val cultivar: String,
    val cellCount: Int = 42,
    val systemType: String = "KRATKY",
    val sowingDateEpochDay: Long,
    val targetHarvestDays: Int = 36,
    val germinationEndDay: Int = StageConfig.DEFAULT_GERMINATION_END_DAY,
    val seedlingEndDay: Int = StageConfig.DEFAULT_SEEDLING_END_DAY,
    val vegetativeEndDay: Int = StageConfig.DEFAULT_VEGETATIVE_END_DAY,
    val notes: String = "",
    val seedsSown: Int? = null,
    val germinatedCount: Int? = null,
    val healthySeedlingsCount: Int? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis()
) {
    fun stageConfig(): StageConfig = StageConfig(
        germinationEndDay = germinationEndDay,
        seedlingEndDay = seedlingEndDay,
        vegetativeEndDay = vegetativeEndDay
    )

    fun effectiveSeedsSown(): Int = seedsSown ?: cellCount
}
