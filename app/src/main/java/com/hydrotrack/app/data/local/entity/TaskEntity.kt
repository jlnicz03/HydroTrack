package com.hydrotrack.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = BatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["batchId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["batchId"]), Index(value = ["dueDateEpochDay"])]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val batchId: Long,
    val title: String,
    val dueDateEpochDay: Long,
    val dayOffset: Int? = null,
    val isCompleted: Boolean = false,
    val completedAtEpochMillis: Long? = null,
    val isCustom: Boolean = false
)
