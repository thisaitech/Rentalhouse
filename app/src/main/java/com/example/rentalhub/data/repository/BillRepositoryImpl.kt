package com.example.rentalhub.data.repository

import com.example.rentalhub.data.local.dao.BillDao
import com.example.rentalhub.data.local.entity.BillEntity
import com.example.rentalhub.domain.model.Bill
import com.example.rentalhub.domain.model.BillStatus
import com.example.rentalhub.domain.repository.BillRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class BillRepositoryImpl @Inject constructor(
    private val billDao: BillDao
) : BillRepository {
    override fun getAll(): Flow<List<Bill>> =
        billDao.getAll().map { list -> list.map { it.toDomain() } }

    override fun getById(id: Long): Flow<Bill?> =
        billDao.getById(id).map { it?.toDomain() }

    override suspend fun getByIdSync(id: Long): Bill? =
        billDao.getByIdSync(id)?.toDomain()

    override fun getByBillingMonth(billingMonth: String): Flow<List<Bill>> =
        billDao.getByBillingMonth(billingMonth).map { list -> list.map { it.toDomain() } }

    override fun getByRentalMappingId(rentalMappingId: Long): Flow<List<Bill>> =
        billDao.getByRentalMappingId(rentalMappingId).map { list -> list.map { it.toDomain() } }

    override fun getByRentalMappingIds(rentalMappingIds: List<Long>): Flow<List<Bill>> =
        billDao.getByRentalMappingIds(rentalMappingIds).map { list -> list.map { it.toDomain() } }

    override suspend fun countByBillingMonth(billingMonth: String): Int =
        billDao.countByBillingMonth(billingMonth)

    override suspend fun getByRentalAndMonth(rentalMappingId: Long, billingMonth: String): Bill? =
        billDao.getByRentalAndMonth(rentalMappingId, billingMonth)?.toDomain()

    override suspend fun insert(bill: Bill): Long = billDao.insert(bill.toEntity())

    override suspend fun update(bill: Bill) = billDao.update(bill.toEntity())

    override suspend fun delete(id: Long) {
        billDao.getByIdSync(id)?.let { billDao.delete(it) }
    }
}

fun BillEntity.toDomain() = Bill(
    id = id,
    billNumber = billNumber,
    billDate = billDate,
    dueDate = dueDate,
    billingMonth = billingMonth,
    rentalMappingId = rentalMappingId,
    tenantName = tenantName,
    propertyName = propertyName,
    propertyRef = propertyRef,
    rentAmount = rentAmount,
    electricityCharge = electricityCharge,
    waterCharge = waterCharge,
    maintenanceCharge = maintenanceCharge,
    otherCharges = otherCharges,
    totalAmount = totalAmount,
    status = BillStatus.fromString(status),
    sentAt = sentAt,
    createdAt = createdAt
)

fun Bill.toEntity() = BillEntity(
    id = id,
    billNumber = billNumber,
    billDate = billDate,
    dueDate = dueDate,
    billingMonth = billingMonth,
    rentalMappingId = rentalMappingId,
    tenantName = tenantName,
    propertyName = propertyName,
    propertyRef = propertyRef,
    rentAmount = rentAmount,
    electricityCharge = electricityCharge,
    waterCharge = waterCharge,
    maintenanceCharge = maintenanceCharge,
    otherCharges = otherCharges,
    totalAmount = totalAmount,
    status = status.name,
    sentAt = sentAt,
    createdAt = createdAt
)
