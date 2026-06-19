package com.example.rentalhub.ui.admin.payment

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
fun PaymentListScreen(onPaymentClick: (Long) -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Payment List Screen", color = Color.White)
    }
}

@Composable
fun PaymentDetailScreen(paymentId: Long, onBack: () -> Unit, onViewReceipt: (Long) -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Payment Detail Screen", color = Color.White)
    }
}

@HiltViewModel
class PaymentViewModel @Inject constructor() : ViewModel()
