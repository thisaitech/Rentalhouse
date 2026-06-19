package com.example.rentalhub.ui.customer.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.model.Receipt
import com.example.rentalhub.domain.repository.CustomerRepository
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.repository.PropertyRepository
import com.example.rentalhub.domain.repository.RentalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

data class HistoryState(
    val isLoading: Boolean = true,
    val payments: List<Payment> = emptyList(),
    val filteredPayments: List<Payment> = emptyList(),
    val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    val selectedMonth: Int? = null,
    val availableYears: List<Int> = listOf(Calendar.getInstance().get(Calendar.YEAR)),
    val totalPaidThisYear: Double = 0.0,
    val paymentCountThisYear: Int = 0,
    val selectedReceipt: Receipt? = null,
    val isReceiptLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class PaymentHistoryViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository,
    private val rentalRepository: RentalRepository,
    private val customerRepository: CustomerRepository,
    private val propertyRepository: PropertyRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HistoryState())
    val state: StateFlow<HistoryState> = _state.asStateFlow()

    private var rentalMappingId: Long = 0

    fun loadPaymentHistory(customerId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                // Get active rental mapping
                val rentals = rentalRepository.getActiveByCustomerId(customerId)
                    .catch { emit(emptyList()) }
                    .firstOrNull() ?: emptyList()

                val rental = rentals.firstOrNull()
                if (rental == null) {
                    _state.update { it.copy(isLoading = false, errorMessage = "No active rental found") }
                    return@launch
                }

                rentalMappingId = rental.id

                val payments = paymentRepository.getByRentalMappingId(rental.id)
                    .catch { emit(emptyList()) }
                    .firstOrNull() ?: emptyList()

                val sortedPayments = payments.sortedByDescending { it.paymentDate }

                // Extract available years
                val years = sortedPayments
                    .map { payment ->
                        val cal = Calendar.getInstance()
                        cal.timeInMillis = payment.paymentDate
                        cal.get(Calendar.YEAR)
                    }
                    .distinct()
                    .sorted()
                    .reversed()
                    .ifEmpty { listOf(Calendar.getInstance().get(Calendar.YEAR)) }

                val currentYear = _state.value.selectedYear
                val yearPayments = sortedPayments.filter { payment ->
                    val cal = Calendar.getInstance()
                    cal.timeInMillis = payment.paymentDate
                    cal.get(Calendar.YEAR) == currentYear
                }

                val successPayments = yearPayments.filter { it.status == PaymentStatus.SUCCESS }

                _state.update {
                    it.copy(
                        isLoading = false,
                        payments = sortedPayments,
                        filteredPayments = yearPayments,
                        availableYears = years,
                        totalPaidThisYear = successPayments.sumOf { p -> p.totalPaid },
                        paymentCountThisYear = successPayments.size
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Failed to load payment history"
                    )
                }
            }
        }
    }

    fun filterByYear(year: Int) {
        _state.update { current ->
            val filtered = current.payments.filter { payment ->
                val cal = Calendar.getInstance()
                cal.timeInMillis = payment.paymentDate
                cal.get(Calendar.YEAR) == year
            }

            val monthFiltered = if (current.selectedMonth != null) {
                filtered.filter { payment ->
                    val cal = Calendar.getInstance()
                    cal.timeInMillis = payment.paymentDate
                    cal.get(Calendar.MONTH) == current.selectedMonth
                }
            } else {
                filtered
            }

            val successPayments = filtered.filter { it.status == PaymentStatus.SUCCESS }

            current.copy(
                selectedYear = year,
                filteredPayments = monthFiltered,
                totalPaidThisYear = successPayments.sumOf { it.totalPaid },
                paymentCountThisYear = successPayments.size
            )
        }
    }

    fun filterByMonth(month: Int?) {
        _state.update { current ->
            val yearFiltered = current.payments.filter { payment ->
                val cal = Calendar.getInstance()
                cal.timeInMillis = payment.paymentDate
                cal.get(Calendar.YEAR) == current.selectedYear
            }

            val filtered = if (month != null) {
                yearFiltered.filter { payment ->
                    val cal = Calendar.getInstance()
                    cal.timeInMillis = payment.paymentDate
                    cal.get(Calendar.MONTH) == month
                }
            } else {
                yearFiltered
            }

            current.copy(
                selectedMonth = month,
                filteredPayments = filtered
            )
        }
    }

    fun generateReceipt(paymentId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isReceiptLoading = true) }
            try {
                val payment = paymentRepository.getByIdSync(paymentId)
                if (payment == null) {
                    _state.update { it.copy(isReceiptLoading = false, errorMessage = "Payment not found") }
                    return@launch
                }

                val rental = rentalRepository.getByIdSync(payment.rentalMappingId)
                val customer = rental?.let { customerRepository.getByIdSync(it.customerId) }
                val property = rental?.let {
                    propertyRepository.getById(it.propertyIdRef)
                        .catch { emit(null) }
                        .firstOrNull()
                }

                val receipt = Receipt(
                    receiptId = "RCP-${UUID.randomUUID().toString().take(8).uppercase()}",
                    transactionId = payment.transactionId,
                    customerName = customer?.name ?: rental?.customerName ?: "N/A",
                    customerMobile = customer?.mobile ?: rental?.customerMobile ?: "N/A",
                    propertyName = property?.name ?: rental?.propertyName ?: "N/A",
                    propertyAddress = property?.address ?: rental?.propertyAddress ?: "N/A",
                    rentMonth = payment.rentMonth,
                    rentAmount = payment.rentAmount,
                    fineAmount = payment.fineAmount,
                    totalPaid = payment.totalPaid,
                    paymentMethod = payment.paymentMethod,
                    paymentDate = payment.paymentDate
                )

                _state.update {
                    it.copy(
                        isReceiptLoading = false,
                        selectedReceipt = receipt
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isReceiptLoading = false,
                        errorMessage = e.message ?: "Failed to generate receipt"
                    )
                }
            }
        }
    }

    fun clearReceipt() {
        _state.update { it.copy(selectedReceipt = null) }
    }
}
