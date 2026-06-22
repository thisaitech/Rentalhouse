package com.example.rentalhub.ui.admin.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.Customer
import com.example.rentalhub.domain.repository.AuthRepository
import com.example.rentalhub.domain.repository.CustomerRepository
import com.example.rentalhub.domain.model.UserRole
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomerViewModel @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val customers = combine(
        customerRepository.getAll(),
        _searchQuery
    ) { list, query ->
        if (query.isBlank()) list else list.filter {
            it.name.contains(query, ignoreCase = true) || it.mobile.contains(query)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addCustomer(customer: Customer, username: String = "", password: String = "") {
        viewModelScope.launch {
            val customerId = customerRepository.insert(customer)
            if (username.isNotBlank() && password.isNotBlank()) {
                try {
                    authRepository.register(
                        username = username,
                        password = password,
                        role = UserRole.CUSTOMER,
                        customerId = customerId
                    )
                } catch (e: Exception) {
                    // Handle failure gracefully
                }
            }
        }
    }

    fun updateCustomer(customer: Customer) {
        viewModelScope.launch {
            customerRepository.update(customer)
        }
    }

    fun deleteCustomer(id: Long) {
        viewModelScope.launch {
            customerRepository.delete(id)
        }
    }
}
