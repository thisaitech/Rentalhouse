package com.example.rentalhub.data.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.rentalhub.domain.model.User
import com.example.rentalhub.domain.model.UserRole
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The signed-in user, persisted in an AES-encrypted preference file so the app can
 * restore the session after a restart without ever storing credentials in clear text.
 */
data class Session(
    val userId: Long,
    val role: UserRole,
    /** Customer row id for tenants; null for owners. */
    val customerId: Long?,
    val username: String,
    val displayName: String
) {
    val isAdmin: Boolean get() = role == UserRole.ADMIN

    /** Id the tenant screens expect: the customer row for tenants, the user row for owners. */
    val profileId: Long get() = if (role == UserRole.CUSTOMER) customerId ?: userId else userId
}

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences by lazy { createPreferences() }

    private val _session = MutableStateFlow(readSession())
    val session: StateFlow<Session?> = _session.asStateFlow()

    val current: Session? get() = _session.value

    fun save(user: User, rememberMe: Boolean) {
        val session = Session(
            userId = user.id,
            role = user.role,
            customerId = user.customerId,
            username = user.username,
            displayName = user.displayName.ifBlank { user.username }
        )
        _session.value = session
        if (rememberMe) {
            prefs.edit()
                .putLong(KEY_USER_ID, session.userId)
                .putString(KEY_ROLE, session.role.name)
                .putLong(KEY_CUSTOMER_ID, session.customerId ?: -1L)
                .putString(KEY_USERNAME, session.username)
                .putString(KEY_DISPLAY_NAME, session.displayName)
                .putBoolean(KEY_REMEMBER, true)
                .apply()
        } else {
            clearStorage()
        }
    }

    fun clear() {
        _session.value = null
        clearStorage()
    }

    /** Last username typed, so the login form can pre-fill it after a logout. */
    fun lastUsername(): String = prefs.getString(KEY_LAST_USERNAME, "").orEmpty()

    fun rememberLastUsername(username: String) {
        prefs.edit().putString(KEY_LAST_USERNAME, username).apply()
    }

    private fun clearStorage() {
        prefs.edit()
            .remove(KEY_USER_ID)
            .remove(KEY_ROLE)
            .remove(KEY_CUSTOMER_ID)
            .remove(KEY_USERNAME)
            .remove(KEY_DISPLAY_NAME)
            .remove(KEY_REMEMBER)
            .apply()
    }

    private fun readSession(): Session? {
        if (!prefs.getBoolean(KEY_REMEMBER, false)) return null
        val userId = prefs.getLong(KEY_USER_ID, -1L)
        if (userId <= 0L) return null
        val role = UserRole.fromString(prefs.getString(KEY_ROLE, UserRole.CUSTOMER.name).orEmpty())
        val customerId = prefs.getLong(KEY_CUSTOMER_ID, -1L).takeIf { it > 0L }
        return Session(
            userId = userId,
            role = role,
            customerId = customerId,
            username = prefs.getString(KEY_USERNAME, "").orEmpty(),
            displayName = prefs.getString(KEY_DISPLAY_NAME, "").orEmpty()
        )
    }

    /**
     * Falls back to plain preferences if the keystore-backed file cannot be opened
     * (for example after a device restore invalidates the master key). A broken
     * keystore should degrade the session, not crash the app on launch.
     */
    private fun createPreferences(): SharedPreferences = runCatching {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            ENCRYPTED_FILE,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }.getOrElse {
        runCatching { context.deleteSharedPreferences(ENCRYPTED_FILE) }
        context.getSharedPreferences(FALLBACK_FILE, Context.MODE_PRIVATE)
    }

    private companion object {
        const val ENCRYPTED_FILE = "rentalhub_session"
        const val FALLBACK_FILE = "rentalhub_session_plain"
        const val KEY_USER_ID = "user_id"
        const val KEY_ROLE = "role"
        const val KEY_CUSTOMER_ID = "customer_id"
        const val KEY_USERNAME = "username"
        const val KEY_DISPLAY_NAME = "display_name"
        const val KEY_REMEMBER = "remember_me"
        const val KEY_LAST_USERNAME = "last_username"
    }
}
