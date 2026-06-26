package com.example.rentalhub.ui.admin.bill

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.Bill
import com.example.rentalhub.domain.model.BillStatus
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.repository.BillRepository
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.usecase.GenerateMonthlyBillsUseCase
import com.example.rentalhub.util.BillNotificationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BillUiState(
    val isGenerating: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class BillViewModel @Inject constructor(
    private val billRepository: BillRepository,
    private val paymentRepository: PaymentRepository,
    private val generateMonthlyBillsUseCase: GenerateMonthlyBillsUseCase,
    private val billNotificationHelper: BillNotificationHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(BillUiState())
    val uiState: StateFlow<BillUiState> = _uiState.asStateFlow()

    val bills = combine(
        billRepository.getAll(),
        paymentRepository.getAll()
    ) { billList, payments ->
        billList.map { bill ->
            val paid = payments.any {
                it.rentalMappingId == bill.rentalMappingId &&
                    it.rentMonth == bill.billingMonth &&
                    it.status == PaymentStatus.SUCCESS
            }
            if (paid && bill.status != BillStatus.PAID) {
                bill.copy(status = BillStatus.PAID)
            } else {
                bill
            }
        }.sortedByDescending { it.billDate }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            generateMonthlyBillsUseCase.invokeIfFirstOfMonth(sendNotifications = true)
        }
    }

    fun generateBillsNow() {
        viewModelScope.launch {
            _uiState.value = BillUiState(isGenerating = true)
            val result = generateMonthlyBillsUseCase(sendNotifications = true)
            _uiState.value = BillUiState(
                isGenerating = false,
                message = if (result.createdCount > 0) {
                    "${result.createdCount} bill(s) generated for ${result.billingMonth}"
                } else {
                    "Bills for ${result.billingMonth} are already up to date"
                }
            )
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    fun updateCharges(
        billId: Long,
        electricity: Double,
        water: Double,
        maintenance: Double,
        other: Double
    ) {
        viewModelScope.launch {
            val bill = billRepository.getByIdSync(billId) ?: return@launch
            val total = bill.rentAmount + electricity + water + maintenance + other
            billRepository.update(
                bill.copy(
                    electricityCharge = electricity,
                    waterCharge = water,
                    maintenanceCharge = maintenance,
                    otherCharges = other,
                    totalAmount = total
                )
            )
        }
    }

    fun sendBill(billId: Long) {
        viewModelScope.launch {
            val bill = billRepository.getByIdSync(billId) ?: return@launch
            billNotificationHelper.notifyTenantBill(bill)
            billRepository.update(bill.copy(sentAt = System.currentTimeMillis()))
            _uiState.value = _uiState.value.copy(message = "Bill sent to ${bill.tenantName}")
        }
    }

    fun deleteBill(billId: Long) {
        viewModelScope.launch {
            val bill = billRepository.getByIdSync(billId) ?: return@launch
            if (bill.status == BillStatus.PAID) {
                _uiState.value = _uiState.value.copy(message = "Paid bills cannot be deleted")
                return@launch
            }
            billRepository.delete(billId)
            _uiState.value = _uiState.value.copy(message = "Bill ${bill.billNumber} deleted")
        }
    }

    suspend fun getBill(billId: Long): Bill? = billRepository.getByIdSync(billId)
}
