package com.example.rentalhub.data.repository

import com.example.rentalhub.data.local.dao.CustomerDao
import com.example.rentalhub.data.local.entity.CustomerEntity
import com.example.rentalhub.domain.model.Customer
import com.example.rentalhub.domain.repository.CustomerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlinx.coroutines.flow.firstOrNull

class CustomerRepositoryImpl @Inject constructor(
    private val customerDao: CustomerDao
) : CustomerRepository {
    override fun getAll(): Flow<List<Customer>> = customerDao.getAll().map { list -> list.map { it.toDomain() } }
    override fun getById(id: Long): Flow<Customer?> = customerDao.getById(id).map { it?.toDomain() }
    override suspend fun getByIdSync(id: Long): Customer? = customerDao.getById(id).firstOrNull()?.toDomain()
    override fun searchByName(query: String): Flow<List<Customer>> = customerDao.searchByName(query).map { list -> list.map { it.toDomain() } }
    override fun getByMobile(mobile: String): Flow<Customer?> = customerDao.getAll().map { list -> list.find { it.mobile == mobile }?.toDomain() }
    override fun getCount(): Flow<Int> = customerDao.getAll().map { it.size }
    override suspend fun insert(customer: Customer): Long = customerDao.insert(customer.toEntity())
    override suspend fun update(customer: Customer) = customerDao.update(customer.toEntity())
    override suspend fun delete(id: Long) {
        val customer = getByIdSync(id)
        if (customer != null) customerDao.delete(customer.toEntity())
    }
}

fun CustomerEntity.toDomain() = Customer(
    id = id,
    name = name,
    mobile = mobile,
    email = email,
    address = address,
    aadhaarNumber = aadhaarNumber,
    occupation = occupation,
    emergencyContact = emergencyContact,
    createdAt = createdAt
)

fun Customer.toEntity() = CustomerEntity(
    id = id,
    name = name,
    mobile = mobile,
    email = email,
    address = address,
    aadhaarNumber = aadhaarNumber,
    occupation = occupation,
    emergencyContact = emergencyContact,
    createdAt = createdAt
)
