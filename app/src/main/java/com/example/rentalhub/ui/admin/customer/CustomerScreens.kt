package com.example.rentalhub.ui.admin.customer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@Composable
fun CustomerListScreen(onCustomerClick: (Long) -> Unit, onAddCustomer: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Customer List Screen", color = Color.White)
    }
}

@Composable
fun CustomerDetailScreen(customerId: Long, onBack: () -> Unit, onEdit: (Long) -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Customer Detail Screen $customerId", color = Color.White)
    }
}

@Composable
fun AddEditCustomerScreen(customerId: Long?, onBack: () -> Unit, onSaved: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Add/Edit Customer Screen", color = Color.White)
    }
}

@HiltViewModel
class CustomerViewModel @Inject constructor() : ViewModel()
