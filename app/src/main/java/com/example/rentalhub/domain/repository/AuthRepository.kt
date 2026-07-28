package com.example.rentalhub.domain.repository

import com.example.rentalhub.domain.model.User
import com.example.rentalhub.domain.model.UserRole
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for authentication and user management operations.
 */
interface AuthRepository {

    /**
     * Authenticates a user with the given credentials.
     * @return the [User] if authentication succeeds, null otherwise.
     */
    suspend fun login(username: String, password: String): User?

    /**
     * Registers a new user.
     * @return the ID of the newly created user.
     * @throws IllegalArgumentException if the username already exists.
     */
    suspend fun register(username: String, password: String, role: UserRole, customerId: Long? = null): Long

    /**
     * Changes the password for a user.
     * @return true if successful, false if old password doesn't match.
     */
    suspend fun changePassword(userId: Long, oldPassword: String, newPassword: String): Boolean

    /**
     * Admin-only credential management for a tenant account: creates the login if the
     * customer has none, otherwise renames it and optionally resets the password.
     * Unlike [changePassword] this does not require the tenant's current password,
     * because the owner is issuing the credentials rather than the tenant changing them.
     *
     * @param newPassword blank to keep the existing password (only valid when a login exists).
     */
    suspend fun setCustomerCredentials(
        customerId: Long,
        username: String,
        newPassword: String
    ): Result<Unit>

    fun getUserById(id: Long): Flow<User?>

    fun getUserByCustomerId(customerId: Long): Flow<User?>

    fun getUserByUsername(username: String): Flow<User?>

    fun getUsersByRole(role: UserRole): Flow<List<User>>

    fun getAllUsers(): Flow<List<User>>

    suspend fun deleteUser(id: Long)

    suspend fun updateUserProfile(
        userId: Long,
        displayName: String,
        email: String,
        phone: String,
        profileImagePath: String?
    )
}
