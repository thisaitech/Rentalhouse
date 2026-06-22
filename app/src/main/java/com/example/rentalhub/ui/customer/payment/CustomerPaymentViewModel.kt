package com.example.rentalhub.ui.customer.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentMethod
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.model.RentalMapping
import com.example.rentalhub.domain.repository.CustomerRepository
import com.example.rentalhub.domain.repository.PaymentRepository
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
import java.util.*
import javax.inject.Inject

data class CustomerPaymentState(
    val isLoading: Boolean = true,
    val rentalMapping: RentalMapping? = null,
    val monthlyRent: Double = 0.0,
    val outstandingAmount: Double = 0.0,
    val fineAmount: Double = 0.0,
    val totalPayable: Double = 0.0,
    val unpaidMonths: Int = 0,
    val selectedMethod: String = "UPI",
    val currentRentMonth: String = ""
)

@HiltViewModel
class CustomerPaymentViewModel @Inject constructor(
    private val rentalRepository: RentalRepository,
    private val paymentRepository: PaymentRepository,
    private val customerRepository: CustomerRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CustomerPaymentState())
    val state: StateFlow<CustomerPaymentState> = _state.asStateFlow()

    fun load(userId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val customer = customerRepository.getByIdSync(userId) ?: run {
                _state.update { it.copy(isLoading = false) }
                return@launch
            }
            val rentals = rentalRepository.getActiveByCustomerId(customer.id)
                .catch { emit(emptyList()) }.firstOrNull() ?: emptyList()
            val active = rentals.firstOrNull()
            if (active == null) {
                _state.update { it.copy(isLoading = false) }
                return@launch
            }
            val payments = paymentRepository.getByRentalMappingId(active.id)
                .catch { emit(emptyList()) }.firstOrNull() ?: emptyList()

            val outstanding = calculateOutstanding(active, payments)
            val monthFmt = SimpleDateFormat("MMM yyyy", Locale.getDefault())
            _state.update {
                it.copy(
                    isLoading = false,
                    rentalMapping = active,
                    monthlyRent = active.monthlyRent,
                    outstandingAmount = outstanding.first,
                    fineAmount = outstanding.second,
                    totalPayable = outstanding.first + outstanding.second,
                    unpaidMonths = outstanding.third,
                    currentRentMonth = monthFmt.format(Date())
                )
            }
        }
    }

    fun selectMethod(method: String) {
        _state.update { it.copy(selectedMethod = method) }
    }

    fun recordPayment(transactionId: String) {
        viewModelScope.launch {
            val s = _state.value
            val mapping = s.rentalMapping ?: return@launch
            val monthFmt = SimpleDateFormat("yyyy-MM", Locale.getDefault())
            val payment = Payment(
                transactionId = transactionId,
                rentalMappingId = mapping.id,
                paymentDate = System.currentTimeMillis(),
                rentMonth = monthFmt.format(Date()),
                rentAmount = s.outstandingAmount,
                fineAmount = s.fineAmount,
                totalPaid = s.totalPayable,
                paymentMethod = try { PaymentMethod.valueOf(s.selectedMethod) } catch (e: Exception) { PaymentMethod.UPI },
                status = PaymentStatus.SUCCESS
            )
            paymentRepository.insert(payment)
        }
    }

    private fun calculateOutstanding(rental: RentalMapping, payments: List<Payment>): Triple<Double, Double, Int> {
        val dateFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        val startCal = Calendar.getInstance().apply { timeInMillis = rental.rentStartDate }
        val nowCal = Calendar.getInstance()
        val paidMonths = payments.filter { it.status == PaymentStatus.SUCCESS }.map { it.rentMonth }.toSet()
        var unpaidCount = 0
        val tempCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, startCal.get(Calendar.YEAR))
            set(Calendar.MONTH, startCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, 1)
        }
        while (!tempCal.after(nowCal)) {
            val monthKey = dateFormat.format(tempCal.time)
            if (!paidMonths.contains(monthKey)) unpaidCount++
            tempCal.add(Calendar.MONTH, 1)
        }
        val outstanding = unpaidCount * rental.monthlyRent
        var totalFine = 0.0
        val fineCal = Calendar.getInstance()
        val checkCal = Calendar.getInstance().apply {
            set(startCal.get(Calendar.YEAR), startCal.get(Calendar.MONTH), 1)
        }
        while (!checkCal.after(nowCal)) {
            val monthKey = dateFormat.format(checkCal.time)
            if (!paidMonths.contains(monthKey)) {
                fineCal.set(checkCal.get(Calendar.YEAR), checkCal.get(Calendar.MONTH),
                    minOf(rental.dueDay, checkCal.getActualMaximum(Calendar.DAY_OF_MONTH)))
                fineCal.add(Calendar.DAY_OF_MONTH, rental.gracePeriodDays)
                if (nowCal.after(fineCal)) {
                    val overdueDays = ((nowCal.timeInMillis - fineCal.timeInMillis) / 86400000).toInt()
                    totalFine += overdueDays * rental.finePerDay
                }
            }
            checkCal.add(Calendar.MONTH, 1)
        }
        return Triple(outstanding, totalFine, unpaidCount)
    }
}
