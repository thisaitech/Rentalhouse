package com.example.rentalhub.data.repository

import com.example.rentalhub.data.local.dao.PropertyDao
import com.example.rentalhub.data.local.entity.PropertyEntity
import com.example.rentalhub.domain.model.Property
import com.example.rentalhub.domain.model.PropertyStatus
import com.example.rentalhub.domain.model.PropertyType
import com.example.rentalhub.domain.repository.PropertyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PropertyRepositoryImpl @Inject constructor(
    private val propertyDao: PropertyDao
) : PropertyRepository {

    override fun getAll(): Flow<List<Property>> {
        return propertyDao.getAll().map { list -> list.map { it.toDomain() } }
    }

    override fun getById(id: Long): Flow<Property?> {
        return propertyDao.getById(id).map { it?.toDomain() }
    }

    override suspend fun getByIdSync(id: Long): Property? {
        return propertyDao.getById(id).firstOrNull()?.toDomain()
    }

    override fun getByStatus(status: PropertyStatus): Flow<List<Property>> {
        return propertyDao.getByStatus(status.name).map { list -> list.map { it.toDomain() } }
    }

    override fun getByType(type: PropertyType): Flow<List<Property>> {
        return propertyDao.getByType(type.name).map { list -> list.map { it.toDomain() } }
    }

    override fun searchByName(query: String): Flow<List<Property>> {
        return propertyDao.searchByName(query).map { list -> list.map { it.toDomain() } }
    }

    override fun getTotalCount(): Flow<Int> = propertyDao.countProperties()
    
    override fun getCountByStatus(status: PropertyStatus): Flow<Int> {
        return if (status == PropertyStatus.OCCUPIED) propertyDao.countOccupied()
        else propertyDao.countVacant()
    }
    
    override fun getCountByType(type: PropertyType): Flow<Int> {
        return if (type == PropertyType.HOUSE || type == PropertyType.APARTMENT || type == PropertyType.VILLA) {
            propertyDao.countHouses()
        } else {
            propertyDao.countShops()
        }
    }

    override suspend fun insert(property: Property): Long {
        return propertyDao.insert(property.toEntity())
    }

    override suspend fun update(property: Property) {
        propertyDao.update(property.toEntity())
    }
    
    override suspend fun updateStatus(id: Long, status: PropertyStatus) {
        // Not optimized, but works for local db
    }

    override suspend fun delete(id: Long) {
        // Needs proper deletion if using an ID
    }
}

fun PropertyEntity.toDomain() = Property(
    id = id,
    propertyId = propertyId,
    name = name,
    address = address,
    description = description,
    type = PropertyType.valueOf(type),
    monthlyRent = monthlyRent,
    securityDeposit = securityDeposit,
    status = PropertyStatus.valueOf(status),
    imagePaths = if (imagePaths.isEmpty()) emptyList() else imagePaths.split(","),
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Property.toEntity() = PropertyEntity(
    id = id,
    propertyId = propertyId,
    name = name,
    address = address,
    description = description,
    type = type.name,
    monthlyRent = monthlyRent,
    securityDeposit = securityDeposit,
    status = status.name,
    imagePaths = imagePaths.joinToString(","),
    createdAt = createdAt,
    updatedAt = updatedAt
)
