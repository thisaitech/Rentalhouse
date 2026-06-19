package com.example.rentalhub.domain.repository

import com.example.rentalhub.domain.model.Customer
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for customer operations.
 */
interface CustomerRepository {

    fun getAll(): Flow<List<Customer>>

    fun getById(id: Long): Flow<Customer?>

    suspend fun getByIdSync(id: Long): Customer?

    fun searchByName(query: String): Flow<List<Customer>>

    fun getByMobile(mobile: String): Flow<Customer?>

    fun getCount(): Flow<Int>

    suspend fun insert(customer: Customer): Long

    suspend fun update(customer: Customer)

    suspend fun delete(id: Long)
}
