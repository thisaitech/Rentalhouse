package com.example.rentalhub.ui.customer.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.repository.CustomerRepository
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.repository.RentalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentHistoryViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository,
    private val rentalRepository: RentalRepository,
    private val customerRepository: CustomerRepository
) : ViewModel() {

    private val _payments = MutableStateFlow<List<Payment>>(emptyList())
    val payments: StateFlow<List<Payment>> = _payments.asStateFlow()

    private val _selectedPayment = MutableStateFlow<Payment?>(null)
    val selectedPayment: StateFlow<Payment?> = _selectedPayment.asStateFlow()

    fun loadHistory(userId: Long) {
        viewModelScope.launch {
            val customer = customerRepository.getByIdSync(userId) ?: return@launch
            val rentals = rentalRepository.getByCustomerId(customer.id)
                .catch { emit(emptyList()) }.firstOrNull() ?: emptyList()
            val allPayments = mutableListOf<Payment>()
            for (rental in rentals) {
                val rentalPayments = paymentRepository.getByRentalMappingId(rental.id)
                    .catch { emit(emptyList()) }.firstOrNull() ?: emptyList()
                allPayments.addAll(rentalPayments)
            }
            _payments.value = allPayments.sortedByDescending { it.paymentDate }
        }
    }

    fun loadPayment(paymentId: Long) {
        viewModelScope.launch {
            _selectedPayment.value = paymentRepository.getByIdSync(paymentId)
        }
    }
}
