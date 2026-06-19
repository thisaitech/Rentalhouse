package com.example.rentalhub.data.repository

import com.example.rentalhub.data.local.dao.PaymentDao
import com.example.rentalhub.data.local.entity.PaymentEntity
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.repository.PaymentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlinx.coroutines.flow.firstOrNull
import com.example.rentalhub.domain.model.PaymentMethod

class PaymentRepositoryImpl @Inject constructor(
    private val paymentDao: PaymentDao
) : PaymentRepository {
    override fun getAll(): Flow<List<Payment>> = paymentDao.getAll().map { list -> list.map { it.toDomain() } }
    override fun getById(id: Long): Flow<Payment?> = paymentDao.getById(id).map { it?.toDomain() }
    override suspend fun getByIdSync(id: Long): Payment? = paymentDao.getById(id).firstOrNull()?.toDomain()
    override fun getByTransactionId(transactionId: String): Flow<Payment?> = paymentDao.getAll().map { list -> list.find { it.transactionId == transactionId }?.toDomain() }
    override fun getByRentalMappingId(rentalMappingId: Long): Flow<List<Payment>> = paymentDao.getByRentalMappingId(rentalMappingId).map { list -> list.map { it.toDomain() } }
    override fun getByStatus(status: PaymentStatus): Flow<List<Payment>> = paymentDao.getByStatus(status.name).map { list -> list.map { it.toDomain() } }
    override fun getByDateRange(startDate: Long, endDate: Long): Flow<List<Payment>> = paymentDao.getByDateRange(startDate, endDate).map { list -> list.map { it.toDomain() } }
    override fun getByRentMonth(rentMonth: String): Flow<List<Payment>> = paymentDao.getAll().map { list -> list.filter { it.rentMonth == rentMonth }.map { it.toDomain() } }
    override fun getByRentalMappingAndMonth(rentalMappingId: Long, rentMonth: String): Flow<Payment?> = paymentDao.getAll().map { list -> list.find { it.rentalMappingId == rentalMappingId && it.rentMonth == rentMonth }?.toDomain() }
    override fun getTotalCollections(): Flow<Double> = paymentDao.sumTotalCollections().map { it ?: 0.0 }
    override fun getTotalCollectionsByDateRange(startDate: Long, endDate: Long): Flow<Double> = paymentDao.sumCollectionsInDateRange(startDate, endDate).map { it ?: 0.0 }
    override fun getRentCollectionsByDateRange(startDate: Long, endDate: Long): Flow<Double> = paymentDao.sumCollectionsInDateRange(startDate, endDate).map { it ?: 0.0 }
    override fun getTotalFineCollections(): Flow<Double> = paymentDao.sumFineCollections().map { it ?: 0.0 }
    override fun getFineCollectionsByDateRange(startDate: Long, endDate: Long): Flow<Double> = paymentDao.sumFineCollections().map { it ?: 0.0 } // Approximate
    override fun getCount(): Flow<Int> = paymentDao.getAll().map { it.size }
    override suspend fun insert(payment: Payment): Long = paymentDao.insert(payment.toEntity())
    override suspend fun update(payment: Payment) = paymentDao.update(payment.toEntity())
    override suspend fun delete(id: Long) {
        val payment = getByIdSync(id)
        if (payment != null) paymentDao.delete(payment.toEntity())
    }
}

fun PaymentEntity.toDomain() = Payment(
    id = id,
    transactionId = transactionId,
    rentalMappingId = rentalMappingId,
    paymentDate = paymentDate,
    rentMonth = rentMonth,
    rentAmount = rentAmount,
    fineAmount = fineAmount,
    totalPaid = totalPaid,
    paymentMethod = if (paymentMethod.isEmpty()) PaymentMethod.CASH else PaymentMethod.valueOf(paymentMethod),
    status = PaymentStatus.valueOf(status),
    createdAt = createdAt
)

fun Payment.toEntity() = PaymentEntity(
    id = id,
    transactionId = transactionId,
    rentalMappingId = rentalMappingId,
    paymentDate = paymentDate,
    rentMonth = rentMonth,
    rentAmount = rentAmount,
    fineAmount = fineAmount,
    totalPaid = totalPaid,
    paymentMethod = paymentMethod.name,
    status = status.name,
    createdAt = createdAt
)
