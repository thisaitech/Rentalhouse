package com.example.rentalhub.data.repository

import com.example.rentalhub.data.local.dao.UserDao
import com.example.rentalhub.data.local.entity.UserEntity
import com.example.rentalhub.data.security.PasswordHasher
import com.example.rentalhub.domain.model.User
import com.example.rentalhub.domain.model.UserRole
import com.example.rentalhub.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao
) : AuthRepository {

    private companion object {
        const val MIN_USERNAME_LENGTH = 3
        const val MIN_PASSWORD_LENGTH = 6
    }

    override suspend fun login(username: String, password: String): User? {
        val user = userDao.findByUsername(username.trim()).firstOrNull() ?: return null
        if (!PasswordHasher.verify(password, user.passwordHash)) return null

        // Migrate accounts still on the legacy unsalted hash the first time they sign in.
        if (PasswordHasher.needsUpgrade(user.passwordHash)) {
            val upgraded = user.copy(passwordHash = PasswordHasher.hash(password))
            userDao.update(upgraded)
            return upgraded.toDomain()
        }
        return user.toDomain()
    }

    override suspend fun register(
        username: String,
        password: String,
        role: UserRole,
        customerId: Long?
    ): Long {
        val normalised = username.trim()
        require(normalised.length >= MIN_USERNAME_LENGTH) {
            "Username must be at least $MIN_USERNAME_LENGTH characters"
        }
        require(password.length >= MIN_PASSWORD_LENGTH) {
            "Password must be at least $MIN_PASSWORD_LENGTH characters"
        }
        val existing = userDao.findByUsername(normalised).firstOrNull()
        if (existing != null) {
            throw IllegalArgumentException("Username '$normalised' is already taken")
        }
        val userEntity = UserEntity(
            username = normalised,
            passwordHash = PasswordHasher.hash(password),
            role = role.name,
            customerId = customerId
        )
        return userDao.insert(userEntity)
    }

    override suspend fun changePassword(
        userId: Long,
        oldPassword: String,
        newPassword: String
    ): Boolean {
        if (newPassword.length < MIN_PASSWORD_LENGTH) return false
        val user = userDao.getById(userId).firstOrNull() ?: return false
        if (!PasswordHasher.verify(oldPassword, user.passwordHash)) return false
        userDao.update(user.copy(passwordHash = PasswordHasher.hash(newPassword)))
        return true
    }

    override suspend fun setCustomerCredentials(
        customerId: Long,
        username: String,
        newPassword: String
    ): Result<Unit> {
        val normalised = username.trim()
        if (normalised.length < MIN_USERNAME_LENGTH) {
            return Result.failure(
                IllegalArgumentException("Username must be at least $MIN_USERNAME_LENGTH characters")
            )
        }

        val clash = userDao.findByUsername(normalised).firstOrNull()
        val existing = userDao.getByCustomerId(customerId).firstOrNull()
        if (clash != null && clash.id != existing?.id) {
            return Result.failure(IllegalArgumentException("Username '$normalised' is already taken"))
        }

        if (existing == null) {
            if (newPassword.length < MIN_PASSWORD_LENGTH) {
                return Result.failure(
                    IllegalArgumentException("Password must be at least $MIN_PASSWORD_LENGTH characters")
                )
            }
            userDao.insert(
                UserEntity(
                    username = normalised,
                    passwordHash = PasswordHasher.hash(newPassword),
                    role = UserRole.CUSTOMER.name,
                    customerId = customerId
                )
            )
            return Result.success(Unit)
        }

        if (newPassword.isNotBlank() && newPassword.length < MIN_PASSWORD_LENGTH) {
            return Result.failure(
                IllegalArgumentException("Password must be at least $MIN_PASSWORD_LENGTH characters")
            )
        }
        userDao.update(
            existing.copy(
                username = normalised,
                passwordHash = if (newPassword.isBlank()) {
                    existing.passwordHash
                } else {
                    PasswordHasher.hash(newPassword)
                }
            )
        )
        return Result.success(Unit)
    }

    override fun getUserById(id: Long): Flow<User?> {
        return userDao.getById(id).map { it?.toDomain() }
    }

    override fun getUserByCustomerId(customerId: Long): Flow<User?> {
        return userDao.getByCustomerId(customerId).map { it?.toDomain() }
    }

    override fun getUserByUsername(username: String): Flow<User?> {
        return userDao.findByUsername(username).map { it?.toDomain() }
    }

    override fun getUsersByRole(role: UserRole): Flow<List<User>> {
        return userDao.findByRole(role.name).map { entities -> entities.map { it.toDomain() } }
    }

    override fun getAllUsers(): Flow<List<User>> {
        return userDao.getAll().map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun deleteUser(id: Long) {
        userDao.deleteById(id)
    }

    override suspend fun updateUserProfile(
        userId: Long,
        displayName: String,
        email: String,
        phone: String,
        profileImagePath: String?
    ) {
        val user = userDao.getById(userId).firstOrNull() ?: return
        userDao.update(
            user.copy(
                displayName = displayName,
                email = email,
                phone = phone,
                profileImagePath = profileImagePath
            )
        )
    }
}

// ---- Mapping Extensions ----

internal fun UserEntity.toDomain(): User = User(
    id = id,
    username = username,
    passwordHash = passwordHash,
    role = UserRole.fromString(role),
    customerId = customerId,
    displayName = displayName,
    email = email,
    phone = phone,
    profileImagePath = profileImagePath,
    createdAt = createdAt
)

internal fun User.toEntity(): UserEntity = UserEntity(
    id = id,
    username = username,
    passwordHash = passwordHash,
    role = role.name,
    customerId = customerId,
    displayName = displayName,
    email = email,
    phone = phone,
    profileImagePath = profileImagePath,
    createdAt = createdAt
)
