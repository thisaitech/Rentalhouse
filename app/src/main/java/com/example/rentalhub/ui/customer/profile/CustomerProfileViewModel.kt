package com.example.rentalhub.ui.customer.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.data.local.ProfileImageStore
import com.example.rentalhub.domain.model.Customer
import com.example.rentalhub.domain.model.Property
import com.example.rentalhub.domain.model.RentalMapping
import com.example.rentalhub.domain.model.User
import com.example.rentalhub.domain.repository.AuthRepository
import com.example.rentalhub.domain.repository.CustomerRepository
import com.example.rentalhub.domain.repository.PropertyRepository
import com.example.rentalhub.domain.repository.RentalRepository
import com.example.rentalhub.ui.util.filterTenDigitMobile
import com.example.rentalhub.ui.util.isValidTenDigitMobile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CustomerProfileUiState(
    val user: User? = null,
    val customer: Customer? = null,
    val property: Property? = null,
    val rentalMapping: RentalMapping? = null,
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
class CustomerProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val customerRepository: CustomerRepository,
    private val rentalRepository: RentalRepository,
    private val propertyRepository: PropertyRepository,
    private val profileImageStore: ProfileImageStore
) : ViewModel() {

    private var customerId: Long = 0L
    private var userId: Long = 0L
    private var observeJob: Job? = null

    private val _uiState = MutableStateFlow(CustomerProfileUiState())
    val uiState: StateFlow<CustomerProfileUiState> = _uiState.asStateFlow()

    fun load(customerId: Long) {
        if (this.customerId == customerId && observeJob?.isActive == true) return
        this.customerId = customerId
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val customer = customerRepository.getByIdSync(customerId)
            val rentals = rentalRepository.getActiveByCustomerId(customerId)
                .catch { emit(emptyList()) }
                .firstOrNull()
                .orEmpty()
            val activeRental = rentals.firstOrNull()
            val property = activeRental?.let {
                propertyRepository.getById(it.propertyIdRef)
                    .catch { emit(null) }
                    .firstOrNull()
            }

            authRepository.getUserByCustomerId(customerId).collect { user ->
                userId = user?.id ?: 0L
                _uiState.update {
                    it.copy(
                        user = user,
                        customer = customer,
                        property = property,
                        rentalMapping = activeRental,
                        displayName = user?.displayName?.takeIf { name -> name.isNotBlank() }
                            ?: customer?.name.orEmpty(),
                        email = user?.email?.takeIf { e -> e.isNotBlank() }
                            ?: customer?.email.orEmpty(),
                        phone = user?.phone?.takeIf { p -> p.isNotBlank() }
                            ?: customer?.mobile.orEmpty(),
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
        if (userId == 0L) return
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
        if (userId == 0L) return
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
