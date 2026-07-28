package com.example.rentalhub.data.local.dao

import androidx.room.*
import com.example.rentalhub.data.local.entity.PaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments ORDER BY payment_date DESC")
    fun getAll(): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE id = :id LIMIT 1")
    fun getById(id: Long): Flow<PaymentEntity?>

    @Query("SELECT * FROM payments WHERE rental_mapping_id = :mappingId ORDER BY payment_date DESC")
    fun getByRentalMappingId(mappingId: Long): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE status = :status ORDER BY payment_date DESC")
    fun getByStatus(status: String): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE payment_date BETWEEN :startDate AND :endDate ORDER BY payment_date DESC")
    fun getByDateRange(startDate: Long, endDate: Long): Flow<List<PaymentEntity>>

    @Query("SELECT SUM(rent_amount) FROM payments WHERE status = 'SUCCESS'")
    fun sumTotalCollections(): Flow<Double?>

    @Query("SELECT SUM(fine_amount) FROM payments WHERE status = 'SUCCESS'")
    fun sumFineCollections(): Flow<Double?>

    @Query("SELECT SUM(rent_amount) FROM payments WHERE status = 'SUCCESS' AND payment_date BETWEEN :startDate AND :endDate")
    fun sumCollectionsInDateRange(startDate: Long, endDate: Long): Flow<Double?>

    @Query("SELECT SUM(fine_amount) FROM payments WHERE status = 'SUCCESS' AND payment_date BETWEEN :startDate AND :endDate")
    fun sumFinesInDateRange(startDate: Long, endDate: Long): Flow<Double?>

    @Query("SELECT SUM(total_paid) FROM payments WHERE status = 'SUCCESS' AND payment_date BETWEEN :startDate AND :endDate")
    fun sumTotalPaidInDateRange(startDate: Long, endDate: Long): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: PaymentEntity): Long

    @Update
    suspend fun update(payment: PaymentEntity)

    @Delete
    suspend fun delete(payment: PaymentEntity)
}
