package com.example.rentalhub.ui.customer.utility

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.EbUtility
import com.example.rentalhub.domain.model.WaterUtility
import com.example.rentalhub.domain.repository.UtilityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UtilityViewState(
    val isLoading: Boolean = true,
    val ebUtility: EbUtility? = null,
    val waterUtility: WaterUtility? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class CustomerUtilityViewModel @Inject constructor(
    private val utilityRepository: UtilityRepository
) : ViewModel() {

    private val _state = MutableStateFlow(UtilityViewState())
    val state: StateFlow<UtilityViewState> = _state.asStateFlow()

    fun loadUtilities(propertyId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val ebUtilities = utilityRepository.getEbUtilitiesByPropertyId(propertyId)
                    .catch { emit(emptyList()) }
                    .firstOrNull() ?: emptyList()

                val waterUtilities = utilityRepository.getWaterUtilitiesByPropertyId(propertyId)
                    .catch { emit(emptyList()) }
                    .firstOrNull() ?: emptyList()

                _state.update {
                    it.copy(
                        isLoading = false,
                        ebUtility = ebUtilities.firstOrNull(),
                        waterUtility = waterUtilities.firstOrNull()
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Failed to load utilities"
                    )
                }
            }
        }
    }
}
