package com.hydrotrack.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "nutrient_logs",
    foreignKeys = [
        ForeignKey(
            entity = BatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["batchId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["batchId"]), Index(value = ["loggedAtEpochMillis"])]
)
data class NutrientLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val batchId: Long,
    val ph: Double,
    val ecMsCm: Double? = null,
    val ppm: Int? = null,
    val waterTempC: Double? = null,
    val actionType: String = "READING_ONLY",
    val notes: String = "",
    val loggedAtEpochMillis: Long = System.currentTimeMillis()
)
