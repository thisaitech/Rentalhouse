package com.example.rentalhub.ui.customer.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.model.Receipt
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.usecase.GenerateReceiptUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReceiptUiState(
    val isLoading: Boolean = true,
    val receipt: Receipt? = null,
    val status: PaymentStatus = PaymentStatus.SUCCESS,
    val notFound: Boolean = false
)

@HiltViewModel
class ReceiptViewModel @Inject constructor(
    private val generateReceipt: GenerateReceiptUseCase,
    private val paymentRepository: PaymentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReceiptUiState())
    val uiState: StateFlow<ReceiptUiState> = _uiState.asStateFlow()

    fun load(paymentId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, notFound = false) }
            val receipt = runCatching { generateReceipt(paymentId) }.getOrNull()
            val status = paymentRepository.getByIdSync(paymentId)?.status ?: PaymentStatus.SUCCESS
            _uiState.update {
                it.copy(
                    isLoading = false,
                    receipt = receipt,
                    status = status,
                    notFound = receipt == null
                )
            }
        }
    }
}
