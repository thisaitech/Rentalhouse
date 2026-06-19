package com.example.rentalhub.domain.repository

import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentStatus
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for payment operations.
 */
interface PaymentRepository {

    fun getAll(): Flow<List<Payment>>

    fun getById(id: Long): Flow<Payment?>

    suspend fun getByIdSync(id: Long): Payment?

    fun getByTransactionId(transactionId: String): Flow<Payment?>

    fun getByRentalMappingId(rentalMappingId: Long): Flow<List<Payment>>

    fun getByStatus(status: PaymentStatus): Flow<List<Payment>>

    fun getByDateRange(startDate: Long, endDate: Long): Flow<List<Payment>>

    fun getByRentMonth(rentMonth: String): Flow<List<Payment>>

    fun getByRentalMappingAndMonth(rentalMappingId: Long, rentMonth: String): Flow<Payment?>

    fun getTotalCollections(): Flow<Double>

    fun getTotalCollectionsByDateRange(startDate: Long, endDate: Long): Flow<Double>

    fun getRentCollectionsByDateRange(startDate: Long, endDate: Long): Flow<Double>

    fun getTotalFineCollections(): Flow<Double>

    fun getFineCollectionsByDateRange(startDate: Long, endDate: Long): Flow<Double>

    fun getCount(): Flow<Int>

    suspend fun insert(payment: Payment): Long

    suspend fun update(payment: Payment)

    suspend fun delete(id: Long)
}
