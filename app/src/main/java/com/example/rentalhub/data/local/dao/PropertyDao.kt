package com.example.rentalhub.data.local.dao

import androidx.room.*
import com.example.rentalhub.data.local.entity.PropertyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyDao {
    @Query("SELECT * FROM properties ORDER BY id DESC")
    fun getAll(): Flow<List<PropertyEntity>>

    @Query("SELECT * FROM properties WHERE id = :id LIMIT 1")
    fun getById(id: Long): Flow<PropertyEntity?>

    @Query("SELECT * FROM properties WHERE status = :status")
    fun getByStatus(status: String): Flow<List<PropertyEntity>>

    @Query("SELECT * FROM properties WHERE type = :type")
    fun getByType(type: String): Flow<List<PropertyEntity>>

    @Query("SELECT * FROM properties WHERE name LIKE '%' || :query || '%' OR property_id LIKE '%' || :query || '%'")
    fun searchByName(query: String): Flow<List<PropertyEntity>>

    @Query("SELECT COUNT(*) FROM properties")
    fun countProperties(): Flow<Int>

    @Query("SELECT COUNT(*) FROM properties WHERE status = 'OCCUPIED'")
    fun countOccupied(): Flow<Int>

    @Query("SELECT COUNT(*) FROM properties WHERE status = 'VACANT'")
    fun countVacant(): Flow<Int>

    @Query("SELECT COUNT(*) FROM properties WHERE type = :type")
    fun countByType(type: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(property: PropertyEntity): Long

    @Update
    suspend fun update(property: PropertyEntity)

    @Query("UPDATE properties SET status = :status, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, updatedAt: Long = System.currentTimeMillis())

    @Delete
    suspend fun delete(property: PropertyEntity)
}
