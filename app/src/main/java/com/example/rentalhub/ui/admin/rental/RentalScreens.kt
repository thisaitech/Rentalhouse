package com.example.rentalhub.ui.admin.rental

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
fun RentalMappingScreen(onAddMapping: () -> Unit, onMappingClick: (Long) -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Rental Mapping Screen", color = Color.White)
    }
}

@Composable
fun AddEditRentalScreen(mappingId: Long?, onBack: () -> Unit, onSaved: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Add/Edit Rental Screen", color = Color.White)
    }
}

@HiltViewModel
class RentalViewModel @Inject constructor() : ViewModel()
