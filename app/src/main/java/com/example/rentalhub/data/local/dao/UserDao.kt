package com.example.rentalhub.data.local.dao

import androidx.room.*
import com.example.rentalhub.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAll(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    fun findByUsername(username: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE role = :role")
    fun findByRole(role: String): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity): Long

    @Update
    suspend fun update(user: UserEntity)

    @Delete
    suspend fun delete(user: UserEntity)

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun getById(id: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE customer_id = :customerId LIMIT 1")
    fun getByCustomerId(customerId: Long): Flow<UserEntity?>

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteById(id: Long)
}
