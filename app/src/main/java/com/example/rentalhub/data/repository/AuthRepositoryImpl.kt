package com.example.rentalhub.data.repository

import com.example.rentalhub.data.local.RentalDatabase
import com.example.rentalhub.data.local.dao.UserDao
import com.example.rentalhub.data.local.entity.UserEntity
import com.example.rentalhub.domain.model.User
import com.example.rentalhub.domain.model.UserRole
import com.example.rentalhub.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import java.security.MessageDigest

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao
) : AuthRepository {

    private fun hashPassword(password: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(password.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    override suspend fun login(username: String, password: String): User? {
        val passwordHash = hashPassword(password)
        val user = userDao.findByUsername(username).firstOrNull()
        return if (user != null && user.passwordHash == passwordHash) {
            user.toDomain()
        } else {
            null
        }
    }

    override suspend fun register(
        username: String,
        password: String,
        role: UserRole,
        customerId: Long?
    ): Long {
        val existing = userDao.findByUsername(username).firstOrNull()
        if (existing != null) {
            throw IllegalArgumentException("Username '$username' already exists")
        }
        val passwordHash = hashPassword(password)
        val userEntity = UserEntity(
            username = username,
            passwordHash = passwordHash,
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
        val oldHash = hashPassword(oldPassword)
        val newHash = hashPassword(newPassword)

        val user = userDao.getById(userId).firstOrNull() ?: return false
        return if (user.passwordHash == oldHash) {
            userDao.update(user.copy(passwordHash = newHash))
            true
        } else {
            false
        }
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
