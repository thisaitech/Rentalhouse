package com.example.rentalhub.domain.repository

import com.example.rentalhub.domain.model.EbUtility
import com.example.rentalhub.domain.model.WaterUtility
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for utility (EB and Water) operations.
 */
interface UtilityRepository {

    // ---- EB Utility ----

    fun getAllEbUtilities(): Flow<List<EbUtility>>

    fun getEbUtilityById(id: Long): Flow<EbUtility?>

    fun getEbUtilitiesByPropertyId(propertyId: Long): Flow<List<EbUtility>>

    suspend fun insertEbUtility(ebUtility: EbUtility): Long

    suspend fun updateEbUtility(ebUtility: EbUtility)

    suspend fun deleteEbUtility(id: Long)

    // ---- Water Utility ----

    fun getAllWaterUtilities(): Flow<List<WaterUtility>>

    fun getWaterUtilityById(id: Long): Flow<WaterUtility?>

    fun getWaterUtilitiesByPropertyId(propertyId: Long): Flow<List<WaterUtility>>

    suspend fun insertWaterUtility(waterUtility: WaterUtility): Long

    suspend fun updateWaterUtility(waterUtility: WaterUtility)

    suspend fun deleteWaterUtility(id: Long)
}
