package com.example.rentalhub.domain.repository

import com.example.rentalhub.domain.model.Property
import com.example.rentalhub.domain.model.PropertyStatus
import com.example.rentalhub.domain.model.PropertyType
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for property operations.
 */
interface PropertyRepository {

    fun getAll(): Flow<List<Property>>

    fun getById(id: Long): Flow<Property?>

    suspend fun getByIdSync(id: Long): Property?

    fun getByStatus(status: PropertyStatus): Flow<List<Property>>

    fun getByType(type: PropertyType): Flow<List<Property>>

    fun searchByName(query: String): Flow<List<Property>>

    fun getTotalCount(): Flow<Int>

    fun getCountByStatus(status: PropertyStatus): Flow<Int>

    fun getCountByType(type: PropertyType): Flow<Int>

    suspend fun insert(property: Property): Long

    suspend fun update(property: Property)

    suspend fun updateStatus(id: Long, status: PropertyStatus)

    suspend fun delete(id: Long)
}
