package com.example.rentalhub.data.local.dao

import androidx.room.*
import com.example.rentalhub.data.local.entity.RentalMappingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RentalMappingDao {
    @Query("SELECT * FROM rental_mappings ORDER BY id DESC")
    fun getAll(): Flow<List<RentalMappingEntity>>

    @Query("SELECT * FROM rental_mappings WHERE id = :id LIMIT 1")
    fun getById(id: Long): Flow<RentalMappingEntity?>

    @Query("SELECT * FROM rental_mappings WHERE customer_id = :customerId")
    fun getByCustomerId(customerId: Long): Flow<List<RentalMappingEntity>>

    @Query("SELECT * FROM rental_mappings WHERE customer_id = :customerId AND is_active = 1")
    fun getActiveByCustomerId(customerId: Long): Flow<List<RentalMappingEntity>>

    @Query("SELECT * FROM rental_mappings WHERE property_id_ref = :propertyId")
    fun getByPropertyId(propertyId: Long): Flow<List<RentalMappingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mapping: RentalMappingEntity): Long

    @Update
    suspend fun update(mapping: RentalMappingEntity)

    @Delete
    suspend fun delete(mapping: RentalMappingEntity)
}
