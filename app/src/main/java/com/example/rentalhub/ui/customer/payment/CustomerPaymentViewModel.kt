package com.example.rentalhub.ui.customer.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.BillStatus
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentMethod
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.model.RentalMapping
import com.example.rentalhub.domain.repository.BillRepository
import com.example.rentalhub.domain.repository.CustomerRepository
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.repository.RentalRepository
import com.example.rentalhub.domain.usecase.NotifyRentPaymentUseCase
import com.example.rentalhub.domain.util.RentFineCalculator
import com.example.rentalhub.util.Formatters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

/** Stage of the simulated checkout, driving what the gateway screen renders. */
enum class GatewayStage { CONFIRM, AUTHENTICATING, PROCESSING, SUCCESS, FAILED, PENDING }

data class CustomerPaymentState(
    val isLoading: Boolean = true,
    val rentalMapping: RentalMapping? = null,
    val monthlyRent: Double = 0.0,
    val outstandingAmount: Double = 0.0,
    val fineAmount: Double = 0.0,
    val totalPayable: Double = 0.0,
    val unpaidMonths: Int = 0,
    val selectedMethod: PaymentMethod = PaymentMethod.UPI,
    val currentRentMonth: String = "",
    val stage: GatewayStage = GatewayStage.CONFIRM,
    val transactionId: String = "",
    val paidAt: Long = 0L,
    /** Row id of the payment just written, so the receipt can be opened directly. */
    val lastPaymentId: Long = 0L,
    val failureReason: String? = null
) {
    val canPay: Boolean get() = totalPayable > 0 && rentalMapping != null
}

@HiltViewModel
class CustomerPaymentViewModel @Inject constructor(
    private val rentalRepository: RentalRepository,
    private val paymentRepository: PaymentRepository,
    private val customerRepository: CustomerRepository,
    private val billRepository: BillRepository,
    private val notifyRentPaymentUseCase: NotifyRentPaymentUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CustomerPaymentState())
    val state: StateFlow<CustomerPaymentState> = _state.asStateFlow()

    private var loadedCustomerId: Long? = null

    fun load(customerId: Long, force: Boolean = false) {
        if (!force && loadedCustomerId == customerId && !_state.value.isLoading) return
        loadedCustomerId = customerId
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val customer = customerRepository.getByIdSync(customerId)
            if (customer == null) {
                _state.update { it.copy(isLoading = false, rentalMapping = null) }
                return@launch
            }
            val active = rentalRepository.getActiveByCustomerId(customer.id)
                .catch { emit(emptyList()) }
                .firstOrNull()
                ?.firstOrNull()
            if (active == null) {
                _state.update { it.copy(isLoading = false, rentalMapping = null) }
                return@launch
            }
            val payments = paymentRepository.getByRentalMappingId(active.id)
                .catch { emit(emptyList()) }
                .firstOrNull()
                .orEmpty()

            val (rentDue, fine, unpaid) = calculateOutstanding(active, payments)
            _state.update {
                it.copy(
                    isLoading = false,
                    rentalMapping = active,
                    monthlyRent = active.monthlyRent,
                    outstandingAmount = rentDue,
                    fineAmount = fine,
                    totalPayable = rentDue + fine,
                    unpaidMonths = unpaid,
                    currentRentMonth = Formatters.monthLabel(System.currentTimeMillis())
                )
            }
        }
    }

    fun selectMethod(method: PaymentMethod) {
        _state.update { it.copy(selectedMethod = method) }
    }

    fun resetGateway() {
        _state.update {
            it.copy(
                stage = GatewayStage.CONFIRM,
                failureReason = null,
                transactionId = "",
                lastPaymentId = 0L
            )
        }
    }

    /**
     * Runs the checkout. [requiresAuthentication] adds the OTP/PIN step used by cards
     * and net banking; UPI and offline methods skip straight to processing.
     */
    fun submitPayment(requiresAuthentication: Boolean) {
        val current = _state.value
        if (!current.canPay || current.stage == GatewayStage.PROCESSING) return

        viewModelScope.launch {
            if (requiresAuthentication) {
                _state.update { it.copy(stage = GatewayStage.AUTHENTICATING, failureReason = null) }
                delay(900)
            }
            _state.update { it.copy(stage = GatewayStage.PROCESSING, failureReason = null) }
            delay(1_800)

            val transactionId = "TXN-${UUID.randomUUID().toString().take(8).uppercase(Locale.US)}"
            val paidAt = System.currentTimeMillis()
            val status = if (current.selectedMethod.isOnline) PaymentStatus.SUCCESS else PaymentStatus.PENDING

            val paymentId = recordPayment(current, transactionId, paidAt, status)

            _state.update {
                it.copy(
                    stage = if (status == PaymentStatus.SUCCESS) GatewayStage.SUCCESS else GatewayStage.PENDING,
                    transactionId = transactionId,
                    paidAt = paidAt,
                    lastPaymentId = paymentId
                )
            }
        }
    }

    /** Records a gateway rejection so it shows up in history and the admin reports. */
    fun failPayment(reason: String) {
        val current = _state.value
        viewModelScope.launch {
            val transactionId = "TXN-${UUID.randomUUID().toString().take(8).uppercase(Locale.US)}"
            val paidAt = System.currentTimeMillis()
            val paymentId = recordPayment(current, transactionId, paidAt, PaymentStatus.FAILED)
            _state.update {
                it.copy(
                    stage = GatewayStage.FAILED,
                    transactionId = transactionId,
                    paidAt = paidAt,
                    lastPaymentId = paymentId,
                    failureReason = reason
                )
            }
        }
    }

    /** Persists the payment and returns its row id, or 0 when there is no lease. */
    private suspend fun recordPayment(
        snapshot: CustomerPaymentState,
        transactionId: String,
        paidAt: Long,
        status: PaymentStatus
    ): Long {
        val mapping = snapshot.rentalMapping ?: return 0L
        val payment = Payment(
            transactionId = transactionId,
            rentalMappingId = mapping.id,
            paymentDate = paidAt,
            rentMonth = Formatters.monthKeyOf(paidAt),
            rentAmount = snapshot.outstandingAmount,
            fineAmount = snapshot.fineAmount,
            totalPaid = snapshot.totalPayable,
            paymentMethod = snapshot.selectedMethod,
            status = status
        )
        val id = paymentRepository.insert(payment)

        if (status != PaymentStatus.SUCCESS) return id

        notifyRentPaymentUseCase(payment.copy(id = id))
        billRepository.getByRentalMappingId(mapping.id)
            .catch { emit(emptyList()) }
            .firstOrNull()
            .orEmpty()
            .filter { it.status == BillStatus.UNPAID }
            .forEach { bill -> billRepository.update(bill.copy(status = BillStatus.PAID)) }
        return id
    }

    private fun calculateOutstanding(
        rental: RentalMapping,
        payments: List<Payment>
    ): Triple<Double, Double, Int> {
        val paidMonths = payments
            .filter { it.status == PaymentStatus.SUCCESS }
            .map { it.rentMonth }
            .toSet()

        val start = Calendar.getInstance().apply { timeInMillis = rental.rentStartDate }
        val now = Calendar.getInstance()
        val cursor = Calendar.getInstance().apply {
            set(Calendar.YEAR, start.get(Calendar.YEAR))
            set(Calendar.MONTH, start.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, 1)
        }

        var unpaid = 0
        while (!cursor.after(now)) {
            if (!paidMonths.contains(Formatters.monthKeyOf(cursor.timeInMillis))) unpaid++
            cursor.add(Calendar.MONTH, 1)
        }

        return Triple(
            unpaid * rental.monthlyRent,
            RentFineCalculator.calculateTotalFine(rental, payments),
            unpaid
        )
    }
}
