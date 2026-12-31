package com.hydrotrack.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.hydrotrack.app.data.local.dao.BatchDao
import com.hydrotrack.app.data.local.dao.NutrientLogDao
import com.hydrotrack.app.data.local.dao.TaskDao
import com.hydrotrack.app.data.local.entity.BatchEntity
import com.hydrotrack.app.data.local.entity.NutrientLogEntity
import com.hydrotrack.app.data.local.entity.TaskEntity

@Database(
    entities = [
        BatchEntity::class,
        TaskEntity::class,
        NutrientLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HydroTrackDatabase : RoomDatabase() {
    abstract fun batchDao(): BatchDao
    abstract fun taskDao(): TaskDao
    abstract fun nutrientLogDao(): NutrientLogDao

    companion object {
        private const val DATABASE_NAME = "hydrotrack.db"

        @Volatile
        private var instance: HydroTrackDatabase? = null

        fun getInstance(context: Context): HydroTrackDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HydroTrackDatabase::class.java,
                    DATABASE_NAME
                ).build().also { instance = it }
            }
        }
    }
}
