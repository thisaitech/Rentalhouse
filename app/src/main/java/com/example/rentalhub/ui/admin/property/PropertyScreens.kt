package com.example.rentalhub.ui.admin.property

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
fun PropertyListScreen(onPropertyClick: (Long) -> Unit, onAddProperty: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Property List Screen", color = Color.White)
    }
}

@Composable
fun PropertyDetailScreen(propertyId: Long, onBack: () -> Unit, onEdit: (Long) -> Unit, onManageUtilities: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Property Detail Screen $propertyId", color = Color.White)
    }
}

@Composable
fun AddEditPropertyScreen(propertyId: Long?, onBack: () -> Unit, onSaved: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Add/Edit Property Screen", color = Color.White)
    }
}

@HiltViewModel
class PropertyViewModel @Inject constructor() : ViewModel()
