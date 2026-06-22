package com.example.rentalhub.ui.admin.rental

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.Customer
import com.example.rentalhub.domain.model.Property
import com.example.rentalhub.domain.model.RentalMapping
import com.example.rentalhub.domain.repository.CustomerRepository
import com.example.rentalhub.domain.repository.PropertyRepository
import com.example.rentalhub.domain.repository.RentalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RentalViewModel @Inject constructor(
    private val rentalRepository: RentalRepository,
    private val customerRepository: CustomerRepository,
    private val propertyRepository: PropertyRepository
) : ViewModel() {

    val mappings = rentalRepository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customers = customerRepository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val properties = propertyRepository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addMapping(mapping: RentalMapping) {
        viewModelScope.launch {
            rentalRepository.insert(mapping)
            propertyRepository.updateStatus(mapping.propertyIdRef, com.example.rentalhub.domain.model.PropertyStatus.OCCUPIED)
        }
    }

    fun updateMapping(mapping: RentalMapping) {
        viewModelScope.launch {
            rentalRepository.update(mapping)
            if (!mapping.isActive) {
                propertyRepository.updateStatus(mapping.propertyIdRef, com.example.rentalhub.domain.model.PropertyStatus.VACANT)
            }
        }
    }
}
