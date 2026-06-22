package com.example.rentalhub.ui.admin.utility

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.EbUtility
import com.example.rentalhub.domain.model.WaterUtility
import com.example.rentalhub.domain.model.Property
import com.example.rentalhub.domain.repository.UtilityRepository
import com.example.rentalhub.domain.repository.PropertyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UtilityViewModel @Inject constructor(
    private val utilityRepository: UtilityRepository,
    private val propertyRepository: PropertyRepository
) : ViewModel() {

    val ebUtilities: StateFlow<List<EbUtility>> = utilityRepository.getAllEbUtilities()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val waterUtilities: StateFlow<List<WaterUtility>> = utilityRepository.getAllWaterUtilities()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val properties: StateFlow<List<Property>> = propertyRepository.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addEbUtility(ebUtility: EbUtility) {
        viewModelScope.launch {
            utilityRepository.insertEbUtility(ebUtility)
        }
    }

    fun addWaterUtility(waterUtility: WaterUtility) {
        viewModelScope.launch {
            utilityRepository.insertWaterUtility(waterUtility)
        }
    }
}
