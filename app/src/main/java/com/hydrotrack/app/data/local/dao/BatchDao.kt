package com.hydrotrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hydrotrack.app.data.local.entity.BatchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BatchDao {
    @Query("SELECT * FROM batches ORDER BY sowingDateEpochDay ASC, id ASC")
    fun observeAllBatches(): Flow<List<BatchEntity>>

    @Query("SELECT * FROM batches WHERE id = :batchId")
    fun observeBatchById(batchId: Long): Flow<BatchEntity?>

    @Query("SELECT * FROM batches WHERE id = :batchId")
    suspend fun getBatchById(batchId: Long): BatchEntity?

    @Query("SELECT * FROM batches ORDER BY sowingDateEpochDay ASC, id ASC")
    suspend fun getAllBatchesSync(): List<BatchEntity>

    @Query("SELECT COUNT(*) FROM batches")
    suspend fun getBatchCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(batch: BatchEntity): Long

    @Update
    suspend fun update(batch: BatchEntity)

    @Delete
    suspend fun delete(batch: BatchEntity)

    @Query(
        "UPDATE batches SET seedsSown = :seedsSown, germinatedCount = :germinatedCount, " +
            "healthySeedlingsCount = :healthySeedlingsCount WHERE id = :batchId"
    )
    suspend fun updateSeedlingCounts(
        batchId: Long,
        seedsSown: Int?,
        germinatedCount: Int?,
        healthySeedlingsCount: Int?
    )

    @Query("DELETE FROM batches WHERE id = :batchId")
    suspend fun deleteById(batchId: Long)
}
