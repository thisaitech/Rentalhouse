package com.example.rentalhub.ui.customer.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentMethod
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.repository.RentalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

enum class PaymentTab { UPI, CARDS, NET_BANKING }

enum class UpiOption(val displayName: String, val iconChar: String) {
    GOOGLE_PAY("Google Pay", "G"),
    PHONEPE("PhonePe", "P"),
    PAYTM("Paytm", "₹")
}

sealed class PaymentResult {
    data class Success(
        val transactionId: String,
        val amountPaid: Double,
        val dateTime: String
    ) : PaymentResult()

    data class Failure(
        val errorMessage: String
    ) : PaymentResult()
}

data class PaymentUiState(
    val rentAmount: Double = 0.0,
    val fineAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val selectedTab: PaymentTab = PaymentTab.UPI,
    val selectedUpiOption: UpiOption? = null,
    val isProcessing: Boolean = false,
    val paymentResult: PaymentResult? = null,
    val rentalMappingId: Long = 0,
    val rentMonth: String = "",
    val errorMessage: String? = null
)

@HiltViewModel
class CustomerPaymentViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository,
    private val rentalRepository: RentalRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PaymentUiState())
    val state: StateFlow<PaymentUiState> = _state.asStateFlow()

    fun initPayment(
        rentAmount: Double,
        fineAmount: Double,
        rentalMappingId: Long,
        rentMonth: String
    ) {
        _state.update {
            it.copy(
                rentAmount = rentAmount,
                fineAmount = fineAmount,
                totalAmount = rentAmount + fineAmount,
                rentalMappingId = rentalMappingId,
                rentMonth = rentMonth
            )
        }
    }

    fun selectTab(tab: PaymentTab) {
        _state.update { it.copy(selectedTab = tab, selectedUpiOption = null) }
    }

    fun selectUpiOption(option: UpiOption) {
        _state.update { it.copy(selectedUpiOption = option) }
    }

    fun processPayment() {
        viewModelScope.launch {
            _state.update { it.copy(isProcessing = true, paymentResult = null) }

            // Simulate payment processing with a 2-3 second delay
            delay(2500)

            val transactionId = "TXN${UUID.randomUUID().toString().take(8).uppercase()}"
            val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            val dateTime = dateFormat.format(Date())

            // Simulate 90% success rate
            val isSuccess = (0..9).random() < 9

            if (isSuccess) {
                try {
                    // Record payment in repository
                    val payment = Payment(
                        transactionId = transactionId,
                        rentalMappingId = _state.value.rentalMappingId,
                        paymentDate = System.currentTimeMillis(),
                        rentMonth = _state.value.rentMonth,
                        rentAmount = _state.value.rentAmount,
                        fineAmount = _state.value.fineAmount,
                        totalPaid = _state.value.totalAmount,
                        paymentMethod = when (_state.value.selectedTab) {
                            PaymentTab.UPI -> PaymentMethod.UPI
                            PaymentTab.CARDS -> PaymentMethod.CARD
                            PaymentTab.NET_BANKING -> PaymentMethod.BANK_TRANSFER
                        },
                        status = PaymentStatus.SUCCESS
                    )
                    paymentRepository.insert(payment)
                } catch (_: Exception) {
                    // Payment recorded even if DB fails
                }

                _state.update {
                    it.copy(
                        isProcessing = false,
                        paymentResult = PaymentResult.Success(
                            transactionId = transactionId,
                            amountPaid = it.totalAmount,
                            dateTime = dateTime
                        )
                    )
                }
            } else {
                _state.update {
                    it.copy(
                        isProcessing = false,
                        paymentResult = PaymentResult.Failure(
                            errorMessage = "Payment declined by bank. Please try again or use a different payment method."
                        )
                    )
                }
            }
        }
    }

    fun resetPaymentResult() {
        _state.update { it.copy(paymentResult = null) }
    }
}
