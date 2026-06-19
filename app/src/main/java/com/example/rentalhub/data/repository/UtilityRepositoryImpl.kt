package com.example.rentalhub.data.repository

import com.example.rentalhub.data.local.dao.UtilityDao
import com.example.rentalhub.data.local.entity.EbUtilityEntity
import com.example.rentalhub.data.local.entity.WaterUtilityEntity
import com.example.rentalhub.domain.model.EbUtility
import com.example.rentalhub.domain.model.WaterUtility
import com.example.rentalhub.domain.repository.UtilityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.firstOrNull

@Singleton
class UtilityRepositoryImpl @Inject constructor(
    private val utilityDao: UtilityDao
) : UtilityRepository {

    // ---- EB Utility ----

    override fun getAllEbUtilities(): Flow<List<EbUtility>> {
        return utilityDao.getAllEbUtilities().map { entities -> entities.map { it.toDomain() } }
    }

    override fun getEbUtilityById(id: Long): Flow<EbUtility?> {
        return utilityDao.getAllEbUtilities().map { list -> list.find { it.id == id }?.toDomain() }
    }

    override fun getEbUtilitiesByPropertyId(propertyId: Long): Flow<List<EbUtility>> {
        return utilityDao.getEbUtilityByPropertyId(propertyId).map { entity ->
            if (entity != null) listOf(entity.toDomain()) else emptyList()
        }
    }

    override suspend fun insertEbUtility(ebUtility: EbUtility): Long {
        return utilityDao.insertEbUtility(ebUtility.toEntity())
    }

    override suspend fun updateEbUtility(ebUtility: EbUtility) {
        utilityDao.updateEbUtility(ebUtility.toEntity())
    }

    override suspend fun deleteEbUtility(id: Long) {
        val utility = utilityDao.getAllEbUtilities().firstOrNull()?.find { it.id == id }
        if (utility != null) {
            utilityDao.deleteEbUtility(utility)
        }
    }

    // ---- Water Utility ----

    override fun getAllWaterUtilities(): Flow<List<WaterUtility>> {
        return utilityDao.getAllWaterUtilities().map { entities -> entities.map { it.toDomain() } }
    }

    override fun getWaterUtilityById(id: Long): Flow<WaterUtility?> {
        return utilityDao.getAllWaterUtilities().map { list -> list.find { it.id == id }?.toDomain() }
    }

    override fun getWaterUtilitiesByPropertyId(propertyId: Long): Flow<List<WaterUtility>> {
        return utilityDao.getWaterUtilityByPropertyId(propertyId).map { entity ->
            if (entity != null) listOf(entity.toDomain()) else emptyList()
        }
    }

    override suspend fun insertWaterUtility(waterUtility: WaterUtility): Long {
        return utilityDao.insertWaterUtility(waterUtility.toEntity())
    }

    override suspend fun updateWaterUtility(waterUtility: WaterUtility) {
        utilityDao.updateWaterUtility(waterUtility.toEntity())
    }

    override suspend fun deleteWaterUtility(id: Long) {
        val utility = utilityDao.getAllWaterUtilities().firstOrNull()?.find { it.id == id }
        if (utility != null) {
            utilityDao.deleteWaterUtility(utility)
        }
    }
}

// ---- Mapping Extensions ----

internal fun EbUtilityEntity.toDomain(): EbUtility = EbUtility(
    id = id,
    propertyIdRef = propertyIdRef,
    ebServiceNumber = ebServiceNumber,
    consumerName = consumerName,
    createdAt = createdAt
)

internal fun EbUtility.toEntity(): EbUtilityEntity = EbUtilityEntity(
    id = id,
    propertyIdRef = propertyIdRef,
    ebServiceNumber = ebServiceNumber,
    consumerName = consumerName,
    createdAt = createdAt
)

internal fun WaterUtilityEntity.toDomain(): WaterUtility = WaterUtility(
    id = id,
    propertyIdRef = propertyIdRef,
    waterConnectionNumber = waterConnectionNumber,
    consumerName = consumerName,
    createdAt = createdAt
)

internal fun WaterUtility.toEntity(): WaterUtilityEntity = WaterUtilityEntity(
    id = id,
    propertyIdRef = propertyIdRef,
    waterConnectionNumber = waterConnectionNumber,
    consumerName = consumerName,
    createdAt = createdAt
)
