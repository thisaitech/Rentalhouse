package com.example.rentalhub.ui.admin.property

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.data.local.PropertyImageStore
import com.example.rentalhub.domain.model.Property
import com.example.rentalhub.domain.model.PropertyStatus
import com.example.rentalhub.domain.repository.PropertyRepository
import com.example.rentalhub.domain.repository.RentalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PropertyViewModel @Inject constructor(
    private val propertyRepository: PropertyRepository,
    private val rentalRepository: RentalRepository,
    private val propertyImageStore: PropertyImageStore,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedType = MutableStateFlow<String?>(null)
    val selectedType: StateFlow<String?> = _selectedType

    private val _selectedStatus = MutableStateFlow(
        savedStateHandle.get<String>("statusFilter")?.takeIf { it != "ALL" }
    )
    val selectedStatus: StateFlow<String?> = _selectedStatus

    private val _detailPropertyId = MutableStateFlow<Long?>(null)

    private val occupiedPropertyIds = rentalRepository.getActiveRentals()
        .map { rentals -> rentals.filter { it.isActive }.map { it.propertyIdRef }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val properties = combine(
        propertyRepository.getAll(),
        occupiedPropertyIds,
        _searchQuery,
        _selectedType,
        _selectedStatus
    ) { props, occupiedIds, query, type, status ->
        var filtered = props.map { it.withEffectiveStatus(occupiedIds) }
        if (query.isNotBlank()) {
            filtered = filtered.filter {
                it.name.contains(query, ignoreCase = true) || it.address.contains(query, ignoreCase = true)
            }
        }
        if (type != null && type != "All") {
            filtered = filtered.filter { it.type.name == type }
        }
        if (status != null) {
            filtered = filtered.filter { it.status.name == status }
        }
        filtered
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val detailProperty: StateFlow<Property?> = combine(
        _detailPropertyId,
        propertyRepository.getAll(),
        occupiedPropertyIds
    ) { id, props, occupiedIds ->
        id?.let { propertyId ->
            props.find { it.id == propertyId }?.withEffectiveStatus(occupiedIds)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun loadPropertyDetail(propertyId: Long) {
        _detailPropertyId.value = propertyId
    }

    fun clearPropertyDetail() {
        _detailPropertyId.value = null
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSelectedType(type: String?) {
        _selectedType.value = type
    }

    fun updateSelectedStatus(status: String?) {
        _selectedStatus.value = status?.takeIf { it != "ALL" }
    }

    fun resetFilters() {
        _searchQuery.value = ""
        _selectedType.value = null
        _selectedStatus.value = null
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

    /**
     * Refuses to delete a property that still has an active lease, otherwise the
     * tenant's rental mapping would point at a row that no longer exists.
     */
    fun deleteProperty(propertyId: Long, onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            if (propertyId in occupiedPropertyIds.value) {
                onResult(false, "This property has an active lease. End the lease before deleting it.")
                return@launch
            }
            propertyRepository.delete(propertyId)
            onResult(true, "Property deleted")
        }
    }

    /** Copies picked photos into app storage and appends their paths to the draft. */
    fun stageImages(uris: List<Uri>, current: List<String>, onResult: (List<String>) -> Unit) {
        viewModelScope.launch {
            val saved = uris.mapNotNull { propertyImageStore.save(it) }
            onResult(current + saved)
        }
    }

    fun discardImage(path: String) {
        propertyImageStore.delete(path)
    }

    private fun Property.withEffectiveStatus(occupiedIds: Set<Long>): Property {
        if (status == PropertyStatus.MAINTENANCE) return this
        return if (id in occupiedIds) copy(status = PropertyStatus.OCCUPIED)
        else copy(status = PropertyStatus.VACANT)
    }
}
