package com.hydrotrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hydrotrack.app.data.local.entity.NutrientLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NutrientLogDao {
    @Query("SELECT * FROM nutrient_logs ORDER BY loggedAtEpochMillis DESC")
    fun observeAllLogs(): Flow<List<NutrientLogEntity>>

    @Query("SELECT * FROM nutrient_logs WHERE batchId = :batchId ORDER BY loggedAtEpochMillis DESC")
    fun observeLogsForBatch(batchId: Long): Flow<List<NutrientLogEntity>>

    @Query("SELECT * FROM nutrient_logs ORDER BY loggedAtEpochMillis DESC")
    suspend fun getAllLogsSync(): List<NutrientLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: NutrientLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<NutrientLogEntity>)

    @Delete
    suspend fun delete(log: NutrientLogEntity)

    @Query("DELETE FROM nutrient_logs WHERE id = :logId")
    suspend fun deleteById(logId: Long)
}
