package com.example.rentalhub.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.rentalhub.data.local.entity.AdminNotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AdminNotificationDao {
    @Query("SELECT * FROM admin_notifications ORDER BY created_at DESC")
    fun getAll(): Flow<List<AdminNotificationEntity>>

    @Query("SELECT COUNT(*) FROM admin_notifications WHERE is_read = 0")
    fun getUnreadCount(): Flow<Int>

    @Query("SELECT * FROM admin_notifications ORDER BY created_at DESC LIMIT :limit")
    fun getRecent(limit: Int): Flow<List<AdminNotificationEntity>>

    @Query("SELECT * FROM admin_notifications WHERE id = :id LIMIT 1")
    suspend fun getByIdSync(id: Long): AdminNotificationEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(notification: AdminNotificationEntity): Long

    @Update
    suspend fun update(notification: AdminNotificationEntity)

    @Query("UPDATE admin_notifications SET is_read = 1 WHERE id = :id")
    suspend fun markAsRead(id: Long)

    @Query("UPDATE admin_notifications SET is_read = 1")
    suspend fun markAllAsRead()

    @Delete
    suspend fun delete(notification: AdminNotificationEntity)

    @Query("DELETE FROM admin_notifications WHERE id = :id")
    suspend fun deleteById(id: Long)
}
