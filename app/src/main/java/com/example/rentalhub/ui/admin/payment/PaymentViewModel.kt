package com.example.rentalhub.ui.admin.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.RentalMapping
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.repository.RentalRepository
import com.example.rentalhub.domain.usecase.NotifyRentPaymentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository,
    private val rentalRepository: RentalRepository,
    private val notifyRentPaymentUseCase: NotifyRentPaymentUseCase
) : ViewModel() {

    val payments: StateFlow<List<Payment>> = paymentRepository.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedPayment = MutableStateFlow<Payment?>(null)
    val selectedPayment: StateFlow<Payment?> = _selectedPayment.asStateFlow()

    fun loadPayment(id: Long) {
        viewModelScope.launch {
            _selectedPayment.value = paymentRepository.getByIdSync(id)
        }
    }

    val activeMappings: StateFlow<List<RentalMapping>> = rentalRepository.getActiveWithDetails()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun recordPayment(payment: Payment) {
        viewModelScope.launch {
            val id = paymentRepository.insert(payment)
            notifyRentPaymentUseCase(payment.copy(id = id))
        }
    }
}
