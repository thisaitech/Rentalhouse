package com.example.rentalhub.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.rentalhub.data.local.entity.BillEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BillDao {
    @Query("SELECT * FROM bills ORDER BY bill_date DESC, id DESC")
    fun getAll(): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills WHERE id = :id")
    fun getById(id: Long): Flow<BillEntity?>

    @Query("SELECT * FROM bills WHERE id = :id LIMIT 1")
    suspend fun getByIdSync(id: Long): BillEntity?

    @Query("SELECT * FROM bills WHERE billing_month = :billingMonth ORDER BY bill_number ASC")
    fun getByBillingMonth(billingMonth: String): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills WHERE rental_mapping_id = :rentalMappingId ORDER BY bill_date DESC")
    fun getByRentalMappingId(rentalMappingId: Long): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills WHERE rental_mapping_id IN (:rentalMappingIds) ORDER BY bill_date DESC")
    fun getByRentalMappingIds(rentalMappingIds: List<Long>): Flow<List<BillEntity>>

    @Query("SELECT COUNT(*) FROM bills WHERE billing_month = :billingMonth")
    suspend fun countByBillingMonth(billingMonth: String): Int

    @Query("SELECT * FROM bills WHERE rental_mapping_id = :rentalMappingId AND billing_month = :billingMonth LIMIT 1")
    suspend fun getByRentalAndMonth(rentalMappingId: Long, billingMonth: String): BillEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(bill: BillEntity): Long

    @Update
    suspend fun update(bill: BillEntity)

    @Delete
    suspend fun delete(bill: BillEntity)
}
