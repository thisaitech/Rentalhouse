package com.example.rentalhub.ui.auth

import androidx.lifecycle.ViewModel
import com.example.rentalhub.data.security.SessionManager
import com.example.rentalhub.domain.model.UserRole
import com.example.rentalhub.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

/** Where the splash screen should send the user once startup work finishes. */
sealed interface SplashDestination {
    data object Login : SplashDestination
    data class Admin(val userId: Long) : SplashDestination
    data class Customer(val customerId: Long) : SplashDestination
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val authRepository: AuthRepository
) : ViewModel() {

    /**
     * Revalidates the stored session against the database — the account may have been
     * deleted or had its role changed since the last launch. Waits at least
     * [minimumDisplayMillis] so the intro animation never flickers.
     */
    suspend fun resolveDestination(minimumDisplayMillis: Long): SplashDestination {
        val startedAt = System.currentTimeMillis()
        val destination = resolve()
        val elapsed = System.currentTimeMillis() - startedAt
        if (elapsed < minimumDisplayMillis) delay(minimumDisplayMillis - elapsed)
        return destination
    }

    private suspend fun resolve(): SplashDestination {
        val session = sessionManager.current ?: return SplashDestination.Login
        val user = runCatching { authRepository.getUserById(session.userId).firstOrNull() }.getOrNull()
        if (user == null || user.role != session.role) {
            sessionManager.clear()
            return SplashDestination.Login
        }
        return when (user.role) {
            UserRole.ADMIN -> SplashDestination.Admin(user.id)
            UserRole.CUSTOMER -> {
                val customerId = user.customerId
                if (customerId == null) {
                    sessionManager.clear()
                    SplashDestination.Login
                } else {
                    SplashDestination.Customer(customerId)
                }
            }
        }
    }
}
