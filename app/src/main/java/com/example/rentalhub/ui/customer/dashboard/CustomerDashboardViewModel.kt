package com.example.rentalhub.ui.customer.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.Customer
import com.example.rentalhub.domain.model.EbUtility
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.model.Property
import com.example.rentalhub.domain.model.RentalMapping
import com.example.rentalhub.domain.model.WaterUtility
import com.example.rentalhub.domain.repository.AuthRepository
import com.example.rentalhub.domain.repository.CustomerRepository
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.repository.PropertyRepository
import com.example.rentalhub.domain.repository.RentalRepository
import com.example.rentalhub.domain.repository.UtilityRepository
import com.example.rentalhub.domain.util.RentFineCalculator
import com.example.rentalhub.util.Formatters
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
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class CustomerDashboardState(
    val isLoading: Boolean = true,
    val customer: Customer? = null,
    val property: Property? = null,
    val rentalMapping: RentalMapping? = null,
    val monthlyRent: Double = 0.0,
    val dueDay: Int = 1,
    val outstandingAmount: Double = 0.0,
    val fineAmount: Double = 0.0,
    val totalPayable: Double = 0.0,
    val ebUtility: EbUtility? = null,
    val waterUtility: WaterUtility? = null,
    val recentPayments: List<Payment> = emptyList(),
    val isRentalActive: Boolean = false,
    val unpaidMonths: Int = 0,
    val profileImagePath: String? = null,
    val nextDueDateMillis: Long = 0L,
    val daysUntilDue: Int = 0,
    val isOverdue: Boolean = false,
    val totalPaidToDate: Double = 0.0,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class CustomerDashboardViewModel @Inject constructor(
    private val rentalRepository: RentalRepository,
    private val paymentRepository: PaymentRepository,
    private val customerRepository: CustomerRepository,
    private val propertyRepository: PropertyRepository,
    private val utilityRepository: UtilityRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CustomerDashboardState())
    val state: StateFlow<CustomerDashboardState> = _state.asStateFlow()

    fun loadCustomerData(customerId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = !it.isRefreshing, errorMessage = null) }
            try {
                // Load customer info
                val customer = customerRepository.getByIdSync(customerId)
                if (customer == null) {
                    _state.update {
                        it.copy(isLoading = false, isRefreshing = false, errorMessage = "Customer not found")
                    }
                    return@launch
                }

                // Load active rental mapping
                val rentals = rentalRepository.getActiveByCustomerId(customerId)
                    .catch { emit(emptyList()) }
                    .firstOrNull() ?: emptyList()

                val activeRental = rentals.firstOrNull()
                val user = authRepository.getUserByCustomerId(customerId)
                    .catch { emit(null) }
                    .firstOrNull()

                if (activeRental == null) {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            customer = customer,
                            isRentalActive = false,
                            profileImagePath = user?.profileImagePath
                        )
                    }
                    return@launch
                }

                // Load property
                val property = propertyRepository.getById(activeRental.propertyIdRef)
                    .catch { emit(null) }
                    .firstOrNull()

                // Load utilities
                val ebUtilities = utilityRepository.getEbUtilitiesByPropertyId(activeRental.propertyIdRef)
                    .catch { emit(emptyList()) }
                    .firstOrNull() ?: emptyList()
                val waterUtilities = utilityRepository.getWaterUtilitiesByPropertyId(activeRental.propertyIdRef)
                    .catch { emit(emptyList()) }
                    .firstOrNull() ?: emptyList()

                // Load payments for this rental
                val payments = paymentRepository.getByRentalMappingId(activeRental.id)
                    .catch { emit(emptyList()) }
                    .firstOrNull() ?: emptyList()

                // Calculate outstanding and fine
                val outstandingInfo = calculateOutstanding(activeRental, payments)
                val nextDue = nextDueDate(activeRental.dueDay)
                val daysUntilDue = Formatters.daysBetween(System.currentTimeMillis(), nextDue)

                _state.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        customer = customer,
                        property = property,
                        rentalMapping = activeRental,
                        monthlyRent = activeRental.monthlyRent,
                        dueDay = activeRental.dueDay,
                        outstandingAmount = outstandingInfo.first,
                        fineAmount = outstandingInfo.second,
                        totalPayable = outstandingInfo.first + outstandingInfo.second,
                        ebUtility = ebUtilities.firstOrNull(),
                        waterUtility = waterUtilities.firstOrNull(),
                        recentPayments = payments.sortedByDescending { p -> p.paymentDate }.take(5),
                        isRentalActive = activeRental.isActive,
                        unpaidMonths = outstandingInfo.third,
                        profileImagePath = user?.profileImagePath,
                        nextDueDateMillis = nextDue,
                        daysUntilDue = daysUntilDue,
                        isOverdue = outstandingInfo.second > 0.0 || outstandingInfo.third > 1,
                        totalPaidToDate = payments
                            .filter { p -> p.status == PaymentStatus.SUCCESS }
                            .sumOf { p -> p.totalPaid }
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = e.message ?: "Failed to load data"
                    )
                }
            }
        }
    }

    /** The upcoming rent due date: this month's due day, or next month's once it has passed. */
    private fun nextDueDate(dueDay: Int): Long {
        val cal = Calendar.getInstance()
        val today = Formatters.startOfDay(System.currentTimeMillis())
        cal.timeInMillis = today
        cal.set(Calendar.DAY_OF_MONTH, minOf(dueDay, cal.getActualMaximum(Calendar.DAY_OF_MONTH)))
        if (cal.timeInMillis < today) {
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.add(Calendar.MONTH, 1)
            cal.set(Calendar.DAY_OF_MONTH, minOf(dueDay, cal.getActualMaximum(Calendar.DAY_OF_MONTH)))
        }
        return cal.timeInMillis
    }

    /**
     * Calculates outstanding amount, fine, and number of unpaid months.
     * Returns Triple(outstandingAmount, fineAmount, unpaidMonthsCount)
     */
    private fun calculateOutstanding(
        rental: RentalMapping,
        payments: List<Payment>
    ): Triple<Double, Double, Int> {
        val dateFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        val startCal = Calendar.getInstance().apply { timeInMillis = rental.rentStartDate }
        val nowCal = Calendar.getInstance()

        val paidMonths = payments
            .filter { it.status == PaymentStatus.SUCCESS }
            .map { it.rentMonth }
            .toSet()

        var unpaidCount = 0
        val tempCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, startCal.get(Calendar.YEAR))
            set(Calendar.MONTH, startCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, 1)
        }

        while (tempCal.before(nowCal) || (tempCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR)
                    && tempCal.get(Calendar.MONTH) == nowCal.get(Calendar.MONTH))
        ) {
            val monthKey = dateFormat.format(tempCal.time)
            if (!paidMonths.contains(monthKey)) {
                unpaidCount++
            }
            tempCal.add(Calendar.MONTH, 1)
        }

        val outstanding = unpaidCount * rental.monthlyRent
        val totalFine = RentFineCalculator.calculateTotalFine(rental, payments)

        return Triple(outstanding, totalFine, unpaidCount)
    }

    fun refresh(customerId: Long) {
        _state.update { it.copy(isRefreshing = true) }
        loadCustomerData(customerId)
    }
}
