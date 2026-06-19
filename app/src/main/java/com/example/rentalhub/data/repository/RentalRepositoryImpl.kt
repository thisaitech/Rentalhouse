package com.example.rentalhub.data.repository

import com.example.rentalhub.data.local.dao.RentalMappingDao
import com.example.rentalhub.data.local.entity.RentalMappingEntity
import com.example.rentalhub.domain.model.RentalMapping
import com.example.rentalhub.domain.repository.RentalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlinx.coroutines.flow.firstOrNull

class RentalRepositoryImpl @Inject constructor(
    private val rentalMappingDao: RentalMappingDao
) : RentalRepository {

    override fun getAll(): Flow<List<RentalMapping>> {
        return rentalMappingDao.getAll().map { list -> list.map { it.toDomain() } }
    }

    override fun getById(id: Long): Flow<RentalMapping?> {
        return rentalMappingDao.getById(id).map { it?.toDomain() }
    }

    override suspend fun getByIdSync(id: Long): RentalMapping? {
        return rentalMappingDao.getById(id).firstOrNull()?.toDomain()
    }

    override fun getByCustomerId(customerId: Long): Flow<List<RentalMapping>> {
        return rentalMappingDao.getByCustomerId(customerId).map { list -> list.map { it.toDomain() } }
    }

    override fun getActiveByCustomerId(customerId: Long): Flow<List<RentalMapping>> {
        return rentalMappingDao.getActiveByCustomerId(customerId).map { list -> list.map { it.toDomain() } }
    }

    override fun getByPropertyId(propertyId: Long): Flow<List<RentalMapping>> {
        return rentalMappingDao.getByPropertyId(propertyId).map { list -> list.map { it.toDomain() } }
    }
    
    override fun getActiveRentals(): Flow<List<RentalMapping>> {
        return rentalMappingDao.getAll().map { list -> list.filter { it.isActive }.map { it.toDomain() } }
    }

    override fun getAllWithDetails(): Flow<List<RentalMapping>> {
        return getAll()
    }

    override fun getActiveWithDetails(): Flow<List<RentalMapping>> {
        return getActiveRentals()
    }

    override fun getActiveCount(): Flow<Int> {
        return rentalMappingDao.getAll().map { list -> list.count { it.isActive } }
    }

    override suspend fun insert(rentalMapping: RentalMapping): Long {
        return rentalMappingDao.insert(rentalMapping.toEntity())
    }

    override suspend fun update(rentalMapping: RentalMapping) {
        rentalMappingDao.update(rentalMapping.toEntity())
    }

    override suspend fun deactivate(id: Long) {
        val mapping = getByIdSync(id)
        if (mapping != null) {
            update(mapping.copy(isActive = false))
        }
    }

    override suspend fun delete(id: Long) {
        val mapping = getByIdSync(id)
        if (mapping != null) {
            rentalMappingDao.delete(mapping.toEntity())
        }
    }
}

fun RentalMappingEntity.toDomain() = RentalMapping(
    id = id,
    customerId = customerId,
    propertyIdRef = propertyIdRef,
    rentStartDate = rentStartDate,
    monthlyRent = monthlyRent,
    dueDay = dueDay,
    gracePeriodDays = gracePeriodDays,
    finePerDay = finePerDay,
    depositAmount = depositAmount,
    isActive = isActive,
    createdAt = createdAt
)

fun RentalMapping.toEntity() = RentalMappingEntity(
    id = id,
    customerId = customerId,
    propertyIdRef = propertyIdRef,
    rentStartDate = rentStartDate,
    monthlyRent = monthlyRent,
    dueDay = dueDay,
    gracePeriodDays = gracePeriodDays,
    finePerDay = finePerDay,
    depositAmount = depositAmount,
    isActive = isActive,
    createdAt = createdAt
)
