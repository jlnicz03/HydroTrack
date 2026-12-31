package com.hydrotrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hydrotrack.app.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY dueDateEpochDay ASC, id ASC")
    fun observeAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE batchId = :batchId ORDER BY dueDateEpochDay ASC, id ASC")
    fun observeTasksForBatch(batchId: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE batchId = :batchId ORDER BY dueDateEpochDay ASC, id ASC")
    suspend fun getTasksForBatchSync(batchId: Long): List<TaskEntity>

    @Query("SELECT * FROM tasks ORDER BY dueDateEpochDay ASC, id ASC")
    suspend fun getAllTasksSync(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 AND dueDateEpochDay <= :todayEpochDay ORDER BY dueDateEpochDay ASC")
    suspend fun getPendingTasksDueOnOrBefore(todayEpochDay: Long): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<TaskEntity>)

    @Update
    suspend fun update(task: TaskEntity)

    @Query("UPDATE tasks SET isCompleted = :completed, completedAtEpochMillis = :completedAt WHERE id = :taskId")
    suspend fun updateCompletion(taskId: Long, completed: Boolean, completedAt: Long?)

    @Query("UPDATE tasks SET dueDateEpochDay = :dueDateEpochDay WHERE id = :taskId")
    suspend fun updateDueDate(taskId: Long, dueDateEpochDay: Long)

    @Delete
    suspend fun delete(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteById(taskId: Long)
}
