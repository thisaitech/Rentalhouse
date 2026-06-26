package com.example.rentalhub.domain.repository

import com.example.rentalhub.domain.model.Bill
import kotlinx.coroutines.flow.Flow

interface BillRepository {
    fun getAll(): Flow<List<Bill>>
    fun getById(id: Long): Flow<Bill?>
    suspend fun getByIdSync(id: Long): Bill?
    fun getByBillingMonth(billingMonth: String): Flow<List<Bill>>
    fun getByRentalMappingId(rentalMappingId: Long): Flow<List<Bill>>
    fun getByRentalMappingIds(rentalMappingIds: List<Long>): Flow<List<Bill>>
    suspend fun countByBillingMonth(billingMonth: String): Int
    suspend fun getByRentalAndMonth(rentalMappingId: Long, billingMonth: String): Bill?
    suspend fun insert(bill: Bill): Long
    suspend fun update(bill: Bill)
    suspend fun delete(id: Long)
}
