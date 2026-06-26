package com.example.rentalhub.data.repository

import com.example.rentalhub.data.local.dao.AdminNotificationDao
import com.example.rentalhub.data.local.entity.AdminNotificationEntity
import com.example.rentalhub.domain.model.AdminNotification
import com.example.rentalhub.domain.model.AdminNotificationType
import com.example.rentalhub.domain.repository.AdminNotificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AdminNotificationRepositoryImpl @Inject constructor(
    private val dao: AdminNotificationDao
) : AdminNotificationRepository {
    override fun getAll(): Flow<List<AdminNotification>> =
        dao.getAll().map { list -> list.map { it.toDomain() } }

    override fun getUnreadCount(): Flow<Int> = dao.getUnreadCount()

    override fun getRecent(limit: Int): Flow<List<AdminNotification>> =
        dao.getRecent(limit).map { list -> list.map { it.toDomain() } }

    override suspend fun insert(notification: AdminNotification): Long =
        dao.insert(notification.toEntity())

    override suspend fun markAsRead(id: Long) = dao.markAsRead(id)

    override suspend fun markAllAsRead() = dao.markAllAsRead()

    override suspend fun delete(id: Long) = dao.deleteById(id)
}

fun AdminNotificationEntity.toDomain() = AdminNotification(
    id = id,
    type = AdminNotificationType.fromString(type),
    title = title,
    message = message,
    isRead = isRead,
    dedupeKey = dedupeKey,
    referenceId = referenceId,
    createdAt = createdAt
)

fun AdminNotification.toEntity() = AdminNotificationEntity(
    id = id,
    type = type.name,
    title = title,
    message = message,
    isRead = isRead,
    dedupeKey = dedupeKey,
    referenceId = referenceId,
    createdAt = createdAt
)
