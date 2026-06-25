package com.example.rentalhub.ui.admin.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.PropertyStatus
import com.example.rentalhub.domain.model.PropertyType
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.repository.PropertyRepository
import com.example.rentalhub.domain.repository.RentalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository,
    private val propertyRepository: PropertyRepository,
    private val rentalRepository: RentalRepository
) : ViewModel() {

    val totalCollections: StateFlow<Double> = paymentRepository.getTotalCollections()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalFineCollections: StateFlow<Double> = paymentRepository.getTotalFineCollections()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalPayments: StateFlow<Int> = paymentRepository.getCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalProperties: StateFlow<Int> = propertyRepository.getTotalCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val occupiedCount: StateFlow<Int> = propertyRepository.getCountByStatus(PropertyStatus.OCCUPIED)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val vacantCount: StateFlow<Int> = propertyRepository.getCountByStatus(PropertyStatus.VACANT)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val houseCount: StateFlow<Int> = propertyRepository.getCountByType(PropertyType.HOUSE)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val apartmentCount: StateFlow<Int> = propertyRepository.getCountByType(PropertyType.APARTMENT)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val villaCount: StateFlow<Int> = propertyRepository.getCountByType(PropertyType.VILLA)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val shopCount: StateFlow<Int> = propertyRepository.getCountByType(PropertyType.SHOP)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val commercialCount: StateFlow<Int> = propertyRepository.getCountByType(PropertyType.COMMERCIAL)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val activeLeases: StateFlow<Int> = rentalRepository.getActiveCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
}
