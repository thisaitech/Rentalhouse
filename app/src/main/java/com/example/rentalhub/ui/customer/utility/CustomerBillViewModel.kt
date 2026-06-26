package com.example.rentalhub.ui.customer.utility

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.Bill
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.repository.BillRepository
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
class CustomerBillViewModel @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val rentalRepository: RentalRepository,
    private val billRepository: BillRepository,
    private val paymentRepository: PaymentRepository
) : ViewModel() {

    private val _bills = MutableStateFlow<List<Bill>>(emptyList())
    val bills: StateFlow<List<Bill>> = _bills.asStateFlow()

    private val _payments = MutableStateFlow<List<Payment>>(emptyList())
    val payments: StateFlow<List<Payment>> = _payments.asStateFlow()

    fun load(userId: Long) {
        viewModelScope.launch {
            val customer = customerRepository.getByIdSync(userId) ?: return@launch
            val rentals = rentalRepository.getActiveByCustomerId(customer.id)
                .catch { emit(emptyList()) }
                .firstOrNull()
                .orEmpty()
            val rentalIds = rentals.map { it.id }
            if (rentalIds.isEmpty()) {
                _bills.value = emptyList()
                _payments.value = emptyList()
                return@launch
            }
            val billList = billRepository.getByRentalMappingIds(rentalIds)
                .catch { emit(emptyList()) }
                .firstOrNull()
                .orEmpty()
                .sortedByDescending { it.billDate }
            _bills.value = billList

            val paymentList = rentalIds.flatMap { rentalId ->
                paymentRepository.getByRentalMappingId(rentalId)
                    .catch { emit(emptyList()) }
                    .firstOrNull()
                    .orEmpty()
            }.sortedByDescending { it.paymentDate }
            _payments.value = paymentList
        }
    }
}
