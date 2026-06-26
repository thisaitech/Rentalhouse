package com.example.rentalhub.domain.repository

import com.example.rentalhub.domain.model.AdminNotification
import kotlinx.coroutines.flow.Flow

interface AdminNotificationRepository {
    fun getAll(): Flow<List<AdminNotification>>
    fun getUnreadCount(): Flow<Int>
    fun getRecent(limit: Int = 10): Flow<List<AdminNotification>>
    suspend fun insert(notification: AdminNotification): Long
    suspend fun markAsRead(id: Long)
    suspend fun markAllAsRead()
    suspend fun delete(id: Long)
}
