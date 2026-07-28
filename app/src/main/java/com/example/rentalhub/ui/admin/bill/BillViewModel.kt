package com.example.rentalhub.ui.admin.bill

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.Bill
import com.example.rentalhub.domain.model.BillStatus
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.model.RentalMapping
import com.example.rentalhub.domain.repository.BillRepository
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.repository.PropertyRepository
import com.example.rentalhub.domain.repository.RentalRepository
import com.example.rentalhub.domain.usecase.GenerateMonthlyBillsUseCase
import com.example.rentalhub.util.BillNotificationHelper
import com.example.rentalhub.util.Formatters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class BillUiState(
    val isGenerating: Boolean = false,
    val isSavingCharges: Boolean = false,
    val message: String? = null
)

enum class BillFilter(val label: String) {
    ALL("All"),
    UNPAID("Unpaid"),
    PAID("Paid")
}

data class BillTotals(
    val count: Int = 0,
    val billed: Double = 0.0,
    val outstanding: Double = 0.0
)

/** Active lease used when assigning electricity / water charges to a tenant. */
data class BillableTenant(
    val rentalMappingId: Long,
    val customerId: Long,
    val tenantName: String,
    val propertyName: String,
    val propertyRef: String,
    val monthlyRent: Double,
    val dueDay: Int,
    val currentMonthBill: Bill?
)

@HiltViewModel
class BillViewModel @Inject constructor(
    private val billRepository: BillRepository,
    private val paymentRepository: PaymentRepository,
    private val rentalRepository: RentalRepository,
    private val propertyRepository: PropertyRepository,
    private val generateMonthlyBillsUseCase: GenerateMonthlyBillsUseCase,
    private val billNotificationHelper: BillNotificationHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(BillUiState())
    val uiState: StateFlow<BillUiState> = _uiState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _filter = MutableStateFlow(BillFilter.ALL)
    val filter: StateFlow<BillFilter> = _filter.asStateFlow()

    private val reconciledBills = combine(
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
    }

    val bills = combine(reconciledBills, _query, _filter) { list, query, filter ->
        val term = query.trim()
        list.asSequence()
            .filter { bill ->
                when (filter) {
                    BillFilter.ALL -> true
                    BillFilter.PAID -> bill.status == BillStatus.PAID
                    BillFilter.UNPAID -> bill.status != BillStatus.PAID
                }
            }
            .filter { bill ->
                term.isEmpty() ||
                    bill.billNumber.contains(term, ignoreCase = true) ||
                    bill.tenantName.contains(term, ignoreCase = true) ||
                    bill.propertyDisplay.contains(term, ignoreCase = true) ||
                    bill.billingMonth.contains(term, ignoreCase = true)
            }
            .toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totals = bills.map { list ->
        BillTotals(
            count = list.size,
            billed = list.sumOf { it.totalAmount },
            outstanding = list.filter { it.status != BillStatus.PAID }.sumOf { it.totalAmount }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BillTotals())

    /** Tenants with an active lease — for assigning EB / water / etc. this month. */
    val billableTenants: StateFlow<List<BillableTenant>> = combine(
        rentalRepository.getActiveWithDetails(),
        reconciledBills
    ) { rentals, bills ->
        val monthKey = currentBillingMonth()
        rentals.map { rental ->
            BillableTenant(
                rentalMappingId = rental.id,
                customerId = rental.customerId,
                tenantName = rental.customerName.orEmpty().ifBlank { "Tenant #${rental.customerId}" },
                propertyName = rental.propertyName.orEmpty().ifBlank { "Property" },
                propertyRef = "",
                monthlyRent = rental.monthlyRent,
                dueDay = rental.dueDay,
                currentMonthBill = bills.find {
                    it.rentalMappingId == rental.id && it.billingMonth == monthKey
                }
            )
        }.sortedBy { it.tenantName.lowercase() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onQueryChange(value: String) { _query.value = value }

    fun onFilterChange(value: BillFilter) { _filter.value = value }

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
                    "${result.createdCount} bill(s) generated for ${Formatters.monthKeyToLabel(result.billingMonth)}. " +
                        "Now add electricity / water charges on each tenant."
                } else {
                    "Bills for ${Formatters.monthKeyToLabel(result.billingMonth)} are already created. " +
                        "Use Add Charges to enter electricity / water for each tenant."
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
            if (bill.status == BillStatus.PAID) {
                _uiState.value = _uiState.value.copy(message = "Paid bills cannot be edited")
                return@launch
            }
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
            _uiState.value = _uiState.value.copy(
                message = "Charges saved for ${bill.tenantName} · Total ${Formatters.currencyCompact(total)}"
            )
        }
    }

    /**
     * Assign electricity / water / maintenance / other to a tenant for the current month.
     * Creates the monthly bill first if it does not exist yet.
     */
    fun assignUtilityCharges(
        rentalMappingId: Long,
        electricity: Double,
        water: Double,
        maintenance: Double,
        other: Double
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSavingCharges = true, message = null)
            val monthKey = currentBillingMonth()
            var bill = billRepository.getByRentalAndMonth(rentalMappingId, monthKey)
            if (bill == null) {
                bill = createBillForRental(rentalMappingId, monthKey) ?: run {
                    _uiState.value = BillUiState(
                        message = "Could not create a bill for this tenant. Check the lease is active."
                    )
                    return@launch
                }
            }
            if (bill.status == BillStatus.PAID) {
                _uiState.value = BillUiState(message = "This month's bill is already paid")
                return@launch
            }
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
            _uiState.value = BillUiState(
                message = "Utility charges assigned to ${bill.tenantName} · " +
                    "EB ${Formatters.currencyCompact(electricity)} · " +
                    "Water ${Formatters.currencyCompact(water)} · " +
                    "Total ${Formatters.currencyCompact(total)}"
            )
        }
    }

    private suspend fun createBillForRental(rentalMappingId: Long, billingMonth: String): Bill? {
        val rental = rentalRepository.getActiveWithDetails().firstOrNull()
            ?.find { it.id == rentalMappingId }
            ?: return null
        return insertBillFromRental(rental, billingMonth)
    }

    private suspend fun insertBillFromRental(rental: RentalMapping, billingMonth: String): Bill {
        val property = propertyRepository.getByIdSync(rental.propertyIdRef)
        val parts = billingMonth.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
        val monthIndex = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
        val monthCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthIndex)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dueCal = (monthCal.clone() as Calendar).apply {
            set(
                Calendar.DAY_OF_MONTH,
                minOf(rental.dueDay, getActualMaximum(Calendar.DAY_OF_MONTH))
            )
        }
        val sequence = billRepository.countByBillingMonth(billingMonth) + 1
        val monthNum = monthIndex + 1
        val bill = Bill(
            billNumber = "BILL-$year${monthNum.toString().padStart(2, '0')}-${sequence.toString().padStart(3, '0')}",
            billDate = monthCal.timeInMillis,
            dueDate = dueCal.timeInMillis,
            billingMonth = billingMonth,
            rentalMappingId = rental.id,
            tenantName = rental.customerName.orEmpty().ifBlank { "Tenant #${rental.customerId}" },
            propertyName = rental.propertyName.orEmpty().ifBlank { "Property #${rental.propertyIdRef}" },
            propertyRef = property?.propertyId.orEmpty(),
            rentAmount = rental.monthlyRent,
            totalAmount = rental.monthlyRent,
            status = BillStatus.UNPAID
        )
        val id = billRepository.insert(bill)
        return bill.copy(id = id)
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

    fun currentBillingMonthLabel(): String = Formatters.monthKeyToLabel(currentBillingMonth())

    private fun currentBillingMonth(): String {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        return "$year-${month.toString().padStart(2, '0')}"
    }
}
