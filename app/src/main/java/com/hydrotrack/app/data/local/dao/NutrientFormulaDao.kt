package com.hydrotrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hydrotrack.app.data.local.entity.NutrientFormulaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NutrientFormulaDao {
    @Query("SELECT * FROM nutrient_formulas ORDER BY sortOrder ASC, id ASC")
    fun observeAllFormulas(): Flow<List<NutrientFormulaEntity>>

    @Query("SELECT * FROM nutrient_formulas ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllFormulasSync(): List<NutrientFormulaEntity>

    @Query("SELECT COUNT(*) FROM nutrient_formulas")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(formula: NutrientFormulaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(formulas: List<NutrientFormulaEntity>)

    @Update
    suspend fun update(formula: NutrientFormulaEntity)

    @Query("DELETE FROM nutrient_formulas WHERE id = :formulaId")
    suspend fun deleteById(formulaId: Long)
}
