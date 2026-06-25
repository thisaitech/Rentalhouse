package com.example.rentalhub.ui.admin.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.data.local.ProfileImageStore
import com.example.rentalhub.domain.model.User
import com.example.rentalhub.domain.repository.AuthRepository
import com.example.rentalhub.ui.util.filterTenDigitMobile
import com.example.rentalhub.ui.util.isValidTenDigitMobile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminProfileUiState(
    val user: User? = null,
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val profileImagePath: String? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val phoneError: String? = null,
    val saveMessage: String? = null
)

@HiltViewModel
class AdminProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileImageStore: ProfileImageStore
) : ViewModel() {

    private var userId: Long = 0L
    private var observeJob: Job? = null

    private val _uiState = MutableStateFlow(AdminProfileUiState())
    val uiState: StateFlow<AdminProfileUiState> = _uiState.asStateFlow()

    fun load(userId: Long) {
        if (this.userId == userId && observeJob?.isActive == true) return
        this.userId = userId
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            authRepository.getUserById(userId).collect { user ->
                _uiState.update {
                    it.copy(
                        user = user,
                        displayName = user?.displayName?.takeIf { it.isNotBlank() } ?: user?.username.orEmpty(),
                        email = user?.email.orEmpty(),
                        phone = user?.phone.orEmpty(),
                        profileImagePath = user?.profileImagePath,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onDisplayNameChange(value: String) {
        _uiState.update { it.copy(displayName = value, saveMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, saveMessage = null) }
    }

    fun onPhoneChange(value: String) {
        _uiState.update {
            it.copy(phone = filterTenDigitMobile(value), phoneError = null, saveMessage = null)
        }
    }

    fun onProfileImageSelected(uri: Uri) {
        viewModelScope.launch {
            val path = profileImageStore.saveProfileImage(userId, uri) ?: return@launch
            val state = _uiState.value
            authRepository.updateUserProfile(
                userId = userId,
                displayName = state.displayName,
                email = state.email,
                phone = state.phone,
                profileImagePath = path
            )
            _uiState.update { it.copy(profileImagePath = path, saveMessage = "Profile photo updated") }
        }
    }

    fun saveProfile() {
        val state = _uiState.value
        if (state.phone.isNotBlank() && !isValidTenDigitMobile(state.phone)) {
            _uiState.update { it.copy(phoneError = "Enter a valid 10-digit mobile number") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, saveMessage = null) }
            authRepository.updateUserProfile(
                userId = userId,
                displayName = state.displayName.trim(),
                email = state.email.trim(),
                phone = state.phone,
                profileImagePath = state.profileImagePath
            )
            _uiState.update { it.copy(isSaving = false, saveMessage = "Profile saved") }
        }
    }
}
