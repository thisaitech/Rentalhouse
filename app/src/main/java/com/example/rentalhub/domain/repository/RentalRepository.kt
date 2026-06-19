package com.example.rentalhub.domain.repository

import com.example.rentalhub.domain.model.RentalMapping
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for rental mapping operations.
 */
interface RentalRepository {

    fun getAll(): Flow<List<RentalMapping>>

    fun getById(id: Long): Flow<RentalMapping?>

    suspend fun getByIdSync(id: Long): RentalMapping?

    fun getByCustomerId(customerId: Long): Flow<List<RentalMapping>>

    fun getByPropertyId(propertyId: Long): Flow<List<RentalMapping>>

    fun getActiveByCustomerId(customerId: Long): Flow<List<RentalMapping>>

    fun getActiveRentals(): Flow<List<RentalMapping>>

    fun getAllWithDetails(): Flow<List<RentalMapping>>

    fun getActiveWithDetails(): Flow<List<RentalMapping>>

    fun getActiveCount(): Flow<Int>

    suspend fun insert(rentalMapping: RentalMapping): Long

    suspend fun update(rentalMapping: RentalMapping)

    suspend fun deactivate(id: Long)

    suspend fun delete(id: Long)
}
