package com.example.rentalhub.data.local.dao

import androidx.room.*
import com.example.rentalhub.data.local.entity.EbUtilityEntity
import com.example.rentalhub.data.local.entity.WaterUtilityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UtilityDao {
    // EB Utility
    @Query("SELECT * FROM eb_utilities")
    fun getAllEbUtilities(): Flow<List<EbUtilityEntity>>

    @Query("SELECT * FROM eb_utilities WHERE property_id_ref = :propertyId LIMIT 1")
    fun getEbUtilityByPropertyId(propertyId: Long): Flow<EbUtilityEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEbUtility(utility: EbUtilityEntity): Long

    @Update
    suspend fun updateEbUtility(utility: EbUtilityEntity)

    @Delete
    suspend fun deleteEbUtility(utility: EbUtilityEntity)

    // Water Utility
    @Query("SELECT * FROM water_utilities")
    fun getAllWaterUtilities(): Flow<List<WaterUtilityEntity>>

    @Query("SELECT * FROM water_utilities WHERE property_id_ref = :propertyId LIMIT 1")
    fun getWaterUtilityByPropertyId(propertyId: Long): Flow<WaterUtilityEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterUtility(utility: WaterUtilityEntity): Long

    @Update
    suspend fun updateWaterUtility(utility: WaterUtilityEntity)

    @Delete
    suspend fun deleteWaterUtility(utility: WaterUtilityEntity)
}
