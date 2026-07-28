package com.example.rentalhub.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.data.security.SessionManager
import com.example.rentalhub.domain.model.UserRole
import com.example.rentalhub.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val selectedRole: UserRole = UserRole.ADMIN,
    val rememberMe: Boolean = true,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoggedIn: Boolean = false,
    val userRole: UserRole? = null,
    val userId: Long? = null,
    val passwordVisible: Boolean = false
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LoginUiState(username = sessionManager.lastUsername())
    )
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsernameChange(username: String) {
        _uiState.update { it.copy(username = username.trim(), errorMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    fun onRoleSelect(role: UserRole) {
        _uiState.update { it.copy(selectedRole = role, errorMessage = null) }
    }

    fun onRememberMeChange(remember: Boolean) {
        _uiState.update { it.copy(rememberMe = remember) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun login() {
        val state = _uiState.value

        if (state.username.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Username is required") }
            return
        }
        if (state.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Password is required") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val username = state.username.trim()
                val user = authRepository.login(username, state.password.trim())
                when {
                    user == null -> _uiState.update {
                        it.copy(isLoading = false, errorMessage = "Invalid username or password")
                    }

                    user.role != state.selectedRole -> _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "This account doesn't have ${roleAccessLabel(state.selectedRole)} access"
                        )
                    }

                    user.role == UserRole.CUSTOMER && user.customerId == null -> _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "This tenant login isn't linked to a tenant record yet. Ask the owner to re-create it."
                        )
                    }

                    else -> {
                        sessionManager.save(user, state.rememberMe)
                        sessionManager.rememberLastUsername(username)
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isLoggedIn = true,
                                userRole = user.role,
                                password = "",
                                userId = if (user.role == UserRole.CUSTOMER) user.customerId else user.id
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.message ?: "Something went wrong")
                }
            }
        }
    }

    fun resetLoginState() {
        _uiState.update { it.copy(isLoggedIn = false, userRole = null) }
    }

    private fun roleAccessLabel(role: UserRole): String = when (role) {
        UserRole.ADMIN -> "owner"
        UserRole.CUSTOMER -> "tenant"
    }
}
