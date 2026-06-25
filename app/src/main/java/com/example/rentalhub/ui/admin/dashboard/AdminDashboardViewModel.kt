package com.example.rentalhub.ui.admin.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.DashboardStats
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.RentDueAlert
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.repository.CustomerRepository
import com.example.rentalhub.domain.repository.RentalRepository
import com.example.rentalhub.domain.usecase.GetDashboardStatsUseCase
import com.example.rentalhub.domain.usecase.GetRentDueAlertsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecentPaymentDisplay(
    val payment: Payment,
    val tenantName: String,
    val propertyName: String
)

data class DashboardUiState(
    val stats: DashboardStats = DashboardStats(),
    val recentPayments: List<Payment> = emptyList(),
    val recentPaymentDisplays: List<RecentPaymentDisplay> = emptyList(),
    val overdueAlerts: List<RentDueAlert> = emptyList(),
    val upcomingAlerts: List<RentDueAlert> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val getDashboardStatsUseCase: GetDashboardStatsUseCase,
    private val getRentDueAlertsUseCase: GetRentDueAlertsUseCase,
    private val paymentRepository: PaymentRepository,
    private val rentalRepository: RentalRepository,
    private val customerRepository: CustomerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init { loadDashboardData() }

    private fun loadDashboardData() {
        viewModelScope.launch {
            getDashboardStatsUseCase().collect { stats ->
                _uiState.update { it.copy(stats = stats) }
            }
        }
        viewModelScope.launch {
            getRentDueAlertsUseCase().collect { (overdue, upcoming) ->
                _uiState.update {
                    it.copy(overdueAlerts = overdue, upcomingAlerts = upcoming)
                }
            }
        }
        viewModelScope.launch {
            combine(
                paymentRepository.getAll(),
                rentalRepository.getAllWithDetails(),
                customerRepository.getAll()
            ) { payments, rentals, customers ->
                val recent = payments.sortedByDescending { it.paymentDate }.take(5)
                val displays = recent.map { payment ->
                    val rental = rentals.find { it.id == payment.rentalMappingId }
                    val tenantName = rental?.customerName
                        ?: customers.find { it.id == rental?.customerId }?.name
                        ?: "Tenant #${payment.rentalMappingId}"
                    val propertyName = rental?.propertyName ?: "Property"
                    RecentPaymentDisplay(payment, tenantName, propertyName)
                }
                Pair(recent, displays)
            }.collect { (recent, displays) ->
                _uiState.update {
                    it.copy(recentPayments = recent, recentPaymentDisplays = displays, isLoading = false)
                }
            }
        }
    }
}
