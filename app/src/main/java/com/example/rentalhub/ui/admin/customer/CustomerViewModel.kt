package com.example.rentalhub.ui.admin.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.Bill
import com.example.rentalhub.domain.model.BillStatus
import com.example.rentalhub.domain.model.Customer
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.model.RentalMapping
import com.example.rentalhub.domain.model.UserRole
import com.example.rentalhub.domain.repository.AuthRepository
import com.example.rentalhub.domain.repository.BillRepository
import com.example.rentalhub.domain.repository.CustomerRepository
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.repository.RentalRepository
import com.example.rentalhub.domain.util.RentFineCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

data class CustomerFormState(
    val isSaving: Boolean = false,
    val existingUsername: String? = null,
    val hasLogin: Boolean = false,
    val message: String? = null,
    val savedSuccessfully: Boolean = false
)

/** One row on the Tenants list: profile + assigned property + outstanding dues. */
data class TenantListItem(
    val customer: Customer,
    val propertyLabel: String? = null,
    val propertyAddress: String? = null,
    val monthlyRent: Double = 0.0,
    /** Security deposit held for the lease — never part of rent "pending". */
    val depositHeld: Double = 0.0,
    val outstandingRent: Double = 0.0,
    val fineAmount: Double = 0.0,
    val unpaidMonths: Int = 0,
    /** Current/next month rent not yet past its due date. */
    val upcomingRent: Double = 0.0,
    val dueDay: Int = 0,
    val rentStartDate: Long = 0L,
    val hasActiveLease: Boolean = false,
    /** Latest bill (prefer unpaid / current month) utility breakdown. */
    val electricityCharge: Double = 0.0,
    val waterCharge: Double = 0.0,
    val maintenanceCharge: Double = 0.0,
    val otherCharges: Double = 0.0,
    val latestBillTotal: Double = 0.0,
    val latestBillingMonth: String? = null,
    /** Sum of EB+water+maint+other on all unpaid bills for this lease. */
    val unpaidUtilityCharges: Double = 0.0
) {
    val utilityCharges: Double
        get() = electricityCharge + waterCharge + maintenanceCharge + otherCharges
    val hasBillCharges: Boolean get() = utilityCharges > 0.0

    /** Unpaid rent + unpaid utility charges on bills + late fine. Deposit never included. */
    val totalDue: Double get() = outstandingRent + unpaidUtilityCharges + fineAmount
    val hasPendingDue: Boolean get() = totalDue > 0.0
}

@HiltViewModel
class CustomerViewModel @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val authRepository: AuthRepository,
    private val rentalRepository: RentalRepository,
    private val paymentRepository: PaymentRepository,
    private val billRepository: BillRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _formState = MutableStateFlow(CustomerFormState())
    val formState: StateFlow<CustomerFormState> = _formState.asStateFlow()

    private val monthKeyFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())

    val customers = combine(
        customerRepository.getAll(),
        _searchQuery
    ) { list, query ->
        if (query.isBlank()) list else list.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.mobile.contains(query) ||
                it.email.contains(query, ignoreCase = true) ||
                it.occupation.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Tenants enriched with their active lease property, unpaid rent / fine,
     * and electricity / water / other bill amounts.
     */
    val tenantItems: StateFlow<List<TenantListItem>> = combine(
        customerRepository.getAll(),
        rentalRepository.getActiveWithDetails(),
        paymentRepository.getAll(),
        billRepository.getAll(),
        _searchQuery
    ) { customers, rentals, payments, bills, query ->
        val rentalsByCustomer = rentals.groupBy { it.customerId }
        val billsByRental = bills.groupBy { it.rentalMappingId }
        customers.map { customer ->
            val lease = rentalsByCustomer[customer.id]?.firstOrNull()
            buildTenantItem(
                customer = customer,
                lease = lease,
                payments = payments,
                leaseBills = lease?.let { billsByRental[it.id].orEmpty() }.orEmpty()
            )
        }.filter { item ->
            if (query.isBlank()) return@filter true
            val c = item.customer
            c.name.contains(query, ignoreCase = true) ||
                c.mobile.contains(query) ||
                c.email.contains(query, ignoreCase = true) ||
                item.propertyLabel?.contains(query, ignoreCase = true) == true ||
                item.propertyAddress?.contains(query, ignoreCase = true) == true
        }.sortedWith(
            compareByDescending<TenantListItem> { it.hasPendingDue }
                .thenByDescending { it.totalDue }
                .thenBy { it.customer.name.lowercase() }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun buildTenantItem(
        customer: Customer,
        lease: RentalMapping?,
        payments: List<Payment>,
        leaseBills: List<Bill>
    ): TenantListItem {
        if (lease == null) {
            return TenantListItem(customer = customer)
        }
        val leasePayments = payments.filter { it.rentalMappingId == lease.id }
        val dues = calculateDues(lease, leasePayments)
        val unpaidBills = leaseBills.filter { it.status != BillStatus.PAID }
        val unpaidUtilities = unpaidBills.sumOf {
            it.electricityCharge + it.waterCharge + it.maintenanceCharge + it.otherCharges
        }
        val displayBill = pickDisplayBill(leaseBills, unpaidBills)
        return TenantListItem(
            customer = customer,
            propertyLabel = lease.propertyName ?: "Assigned property",
            propertyAddress = lease.propertyAddress,
            monthlyRent = lease.monthlyRent,
            depositHeld = lease.depositAmount,
            outstandingRent = dues.outstandingRent,
            fineAmount = dues.fineAmount,
            unpaidMonths = dues.overdueMonths,
            upcomingRent = dues.upcomingRent,
            dueDay = lease.dueDay,
            rentStartDate = lease.rentStartDate,
            hasActiveLease = true,
            electricityCharge = displayBill?.electricityCharge ?: 0.0,
            waterCharge = displayBill?.waterCharge ?: 0.0,
            maintenanceCharge = displayBill?.maintenanceCharge ?: 0.0,
            otherCharges = displayBill?.otherCharges ?: 0.0,
            latestBillTotal = displayBill?.totalAmount ?: 0.0,
            latestBillingMonth = displayBill?.billingMonth,
            unpaidUtilityCharges = unpaidUtilities
        )
    }

    /** Prefer unpaid current-month bill, then any unpaid, then latest paid. */
    private fun pickDisplayBill(all: List<Bill>, unpaid: List<Bill>): Bill? {
        if (all.isEmpty()) return null
        val currentMonth = monthKeyFormat.format(Calendar.getInstance().time)
        return unpaid.firstOrNull { it.billingMonth == currentMonth }
            ?: unpaid.maxByOrNull { it.billingMonth }
            ?: all.firstOrNull { it.billingMonth == currentMonth }
            ?: all.maxByOrNull { it.billingMonth }
    }

    /**
     * Pending due = unpaid monthly rent whose due date has already passed, plus late fine.
     * Security deposit is never included — it is held with the landlord, not rent pending.
     *
     * Example: rent ₹10,000, due day 5, lease started this month, today is the 28th
     * → ₹10,000 rent overdue + late fine (days after due/grace × fine per day).
     * Deposit ₹50,000 does not appear in that total.
     */
    private fun calculateDues(
        rental: RentalMapping,
        payments: List<Payment>
    ): LeaseDues {
        val now = RentFineCalculator.startOfDay(Calendar.getInstance())
        val leaseStart = RentFineCalculator.startOfDay(
            Calendar.getInstance().apply { timeInMillis = rental.rentStartDate }
        )
        val paidMonths = payments
            .filter { it.status == PaymentStatus.SUCCESS }
            .map { it.rentMonth }
            .toSet()

        val cursor = Calendar.getInstance().apply {
            set(Calendar.YEAR, leaseStart.get(Calendar.YEAR))
            set(Calendar.MONTH, leaseStart.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        var overdueMonths = 0
        var upcomingRent = 0.0

        while (
            cursor.get(Calendar.YEAR) < now.get(Calendar.YEAR) ||
            (cursor.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                cursor.get(Calendar.MONTH) <= now.get(Calendar.MONTH))
        ) {
            val monthKey = monthKeyFormat.format(cursor.time)
            if (monthKey !in paidMonths) {
                val dueCal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, cursor.get(Calendar.YEAR))
                    set(Calendar.MONTH, cursor.get(Calendar.MONTH))
                    set(
                        Calendar.DAY_OF_MONTH,
                        minOf(rental.dueDay, getActualMaximum(Calendar.DAY_OF_MONTH))
                    )
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                // If the lease started after this month's due day, rent becomes payable
                // from the lease start date (not earlier) so assigning mid-month is fair.
                val payableFrom = maxOf(dueCal.timeInMillis, leaseStart.timeInMillis)
                when {
                    now.timeInMillis < payableFrom -> upcomingRent += rental.monthlyRent
                    else -> overdueMonths++
                }
            }
            cursor.add(Calendar.MONTH, 1)
        }

        return LeaseDues(
            outstandingRent = overdueMonths * rental.monthlyRent,
            fineAmount = RentFineCalculator.calculateTotalFine(rental, payments, now),
            overdueMonths = overdueMonths,
            upcomingRent = upcomingRent
        )
    }

    private data class LeaseDues(
        val outstandingRent: Double,
        val fineAmount: Double,
        val overdueMonths: Int,
        val upcomingRent: Double
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    /** Loads the login attached to a tenant so the edit form can show and rename it. */
    fun loadLogin(customerId: Long?) {
        if (customerId == null) {
            _formState.value = CustomerFormState()
            return
        }
        viewModelScope.launch {
            val user = authRepository.getUserByCustomerId(customerId).firstOrNull()
            _formState.update {
                it.copy(existingUsername = user?.username, hasLogin = user != null)
            }
        }
    }

    fun clearMessage() {
        _formState.update { it.copy(message = null) }
    }

    /**
     * Creates the tenant. Login credentials are optional — leave them blank to
     * create a tenant without app access, then add a login later from Edit Tenant.
     */
    fun addCustomer(customer: Customer, username: String = "", password: String = "") {
        viewModelScope.launch {
            _formState.update { it.copy(isSaving = true, message = null) }
            val customerId = customerRepository.insert(customer)

            val wantsLogin = username.isNotBlank() || password.isNotBlank()
            if (wantsLogin) {
                if (username.isBlank() || password.isBlank()) {
                    customerRepository.delete(customerId)
                    _formState.update {
                        it.copy(
                            isSaving = false,
                            message = "Enter both username and password to create a login, or leave both blank"
                        )
                    }
                    return@launch
                }
                val result = runCatching {
                    authRepository.register(
                        username = username,
                        password = password,
                        role = UserRole.CUSTOMER,
                        customerId = customerId
                    )
                }
                if (result.isFailure) {
                    customerRepository.delete(customerId)
                    _formState.update {
                        it.copy(
                            isSaving = false,
                            message = result.exceptionOrNull()?.message ?: "Could not create the login"
                        )
                    }
                    return@launch
                }
            }

            _formState.update {
                it.copy(
                    isSaving = false,
                    savedSuccessfully = true,
                    message = if (wantsLogin) "Tenant created with login" else "Tenant created"
                )
            }
        }
    }

    /** Saves tenant details and, when credentials are supplied, creates or updates the login. */
    fun updateCustomer(customer: Customer, username: String, newPassword: String) {
        viewModelScope.launch {
            _formState.update { it.copy(isSaving = true, message = null) }
            customerRepository.update(customer)

            if (username.isNotBlank()) {
                val result = authRepository.setCustomerCredentials(customer.id, username, newPassword)
                if (result.isFailure) {
                    _formState.update {
                        it.copy(
                            isSaving = false,
                            message = result.exceptionOrNull()?.message ?: "Could not update the login"
                        )
                    }
                    return@launch
                }
            }
            _formState.update {
                it.copy(isSaving = false, savedSuccessfully = true, message = "Tenant updated")
            }
        }
    }

    fun deleteCustomer(id: Long) {
        viewModelScope.launch {
            customerRepository.delete(id)
        }
    }
}
