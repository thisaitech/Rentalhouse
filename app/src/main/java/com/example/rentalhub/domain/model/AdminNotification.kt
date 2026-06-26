package com.example.rentalhub.domain.model

enum class AdminNotificationType {
    LEASE_EXPIRY,
    RENT_PAYMENT;

    companion object {
        fun fromString(value: String): AdminNotificationType {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: RENT_PAYMENT
        }
    }
}

data class AdminNotification(
    val id: Long = 0,
    val type: AdminNotificationType,
    val title: String,
    val message: String,
    val isRead: Boolean = false,
    val dedupeKey: String? = null,
    val referenceId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
