package com.hydrotrack.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.hydrotrack.app.data.local.dao.BatchDao
import com.hydrotrack.app.data.local.dao.NutrientFormulaDao
import com.hydrotrack.app.data.local.dao.NutrientLogDao
import com.hydrotrack.app.data.local.dao.TaskDao
import com.hydrotrack.app.data.local.entity.BatchEntity
import com.hydrotrack.app.data.local.entity.NutrientFormulaEntity
import com.hydrotrack.app.data.local.entity.NutrientLogEntity
import com.hydrotrack.app.data.local.entity.TaskEntity

@Database(
    entities = [
        BatchEntity::class,
        TaskEntity::class,
        NutrientLogEntity::class,
        NutrientFormulaEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class HydroTrackDatabase : RoomDatabase() {
    abstract fun batchDao(): BatchDao
    abstract fun taskDao(): TaskDao
    abstract fun nutrientLogDao(): NutrientLogDao
    abstract fun nutrientFormulaDao(): NutrientFormulaDao

    companion object {
        private const val DATABASE_NAME = "hydrotrack.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE batches ADD COLUMN seedsSown INTEGER")
                db.execSQL("ALTER TABLE batches ADD COLUMN germinatedCount INTEGER")
                db.execSQL("ALTER TABLE batches ADD COLUMN healthySeedlingsCount INTEGER")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `nutrient_formulas` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `presetKey` TEXT,
                        `name` TEXT NOT NULL,
                        `shortLabel` TEXT NOT NULL,
                        `dosageUnit` TEXT NOT NULL,
                        `part1Name` TEXT NOT NULL,
                        `part1PerLiter` REAL NOT NULL,
                        `part1Note` TEXT NOT NULL,
                        `part2Name` TEXT NOT NULL,
                        `part2PerLiter` REAL NOT NULL,
                        `part2Note` TEXT NOT NULL,
                        `part3Name` TEXT NOT NULL,
                        `part3PerLiter` REAL NOT NULL,
                        `part3Note` TEXT NOT NULL,
                        `targetPhRange` TEXT NOT NULL,
                        `targetEcRange` TEXT NOT NULL,
                        `mixingWarning` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Convert 0-based auto-generated milestones to 1-based (sowing date = Day 1)
                db.execSQL(
                    "UPDATE tasks SET dueDateEpochDay = dueDateEpochDay - 1 " +
                        "WHERE isCustom = 0 AND isCompleted = 0 AND dayOffset IS NOT NULL AND dayOffset > 0"
                )
                db.execSQL(
                    "UPDATE tasks SET dayOffset = 1 WHERE isCustom = 0 AND dayOffset = 0"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Update batches using previous default stage boundaries (5, 14) to new defaults (3, 15)
                db.execSQL(
                    "UPDATE batches SET germinationEndDay = 3, seedlingEndDay = 15 " +
                        "WHERE germinationEndDay = 5 AND seedlingEndDay = 14"
                )
            }
        }

        @Volatile
        private var instance: HydroTrackDatabase? = null

        fun getInstance(context: Context): HydroTrackDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HydroTrackDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
