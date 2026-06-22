package com.example.rentalhub.ui.admin.property

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.Property
import com.example.rentalhub.domain.repository.PropertyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PropertyViewModel @Inject constructor(
    private val propertyRepository: PropertyRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedType = MutableStateFlow<String?>(null)
    val selectedType: StateFlow<String?> = _selectedType

    val properties = combine(
        propertyRepository.getAll(),
        _searchQuery,
        _selectedType
    ) { props, query, type ->
        var filtered = props
        if (query.isNotBlank()) {
            filtered = filtered.filter { it.name.contains(query, ignoreCase = true) || it.address.contains(query, ignoreCase = true) }
        }
        if (type != null && type != "All") {
            filtered = filtered.filter { it.type.name == type }
        }
        filtered
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSelectedType(type: String?) {
        _selectedType.value = type
    }

    fun addProperty(property: Property) {
        viewModelScope.launch {
            propertyRepository.insert(property)
        }
    }

    fun updateProperty(property: Property) {
        viewModelScope.launch {
            propertyRepository.update(property)
        }
    }

    fun deleteProperty(propertyId: Long) {
        viewModelScope.launch {
            propertyRepository.delete(propertyId)
        }
    }
}
