package com.example.rentalhub.domain.model

/**
 * Domain model representing a user in the system.
 */
data class User(
    val id: Long = 0,
    val username: String,
    val passwordHash: String,
    val role: UserRole,
    val customerId: Long? = null,
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val profileImagePath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Enum representing the roles a user can have.
 */
enum class UserRole {
    ADMIN,
    CUSTOMER;

    companion object {
        fun fromString(value: String): UserRole {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: CUSTOMER
        }
    }
}
