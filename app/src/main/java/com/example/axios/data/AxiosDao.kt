package com.example.axios.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AxiosDao {
    @Query("SELECT * FROM constituents ORDER BY createdAtEpochMs DESC")
    fun observeConstituents(): Flow<List<ConstituentEntity>>

    @Query("SELECT COUNT(*) FROM constituents")
    suspend fun countConstituents(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConstituent(entity: ConstituentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllConstituents(entities: List<ConstituentEntity>)

    @Query("DELETE FROM constituents WHERE id = :id")
    suspend fun deleteConstituent(id: String)

    @Query("SELECT * FROM production_rules ORDER BY createdAtEpochMs DESC")
    fun observeProductionRules(): Flow<List<ProductionRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: ProductionRuleEntity)

    @Query("SELECT * FROM twin_profile WHERE id = 1")
    fun observeTwinProfile(): Flow<TwinProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTwinProfile(profile: TwinProfileEntity)
}
