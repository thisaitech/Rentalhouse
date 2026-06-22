package com.example.rentalhub.ui.admin.payment

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.rentalhub.theme.*
import com.example.rentalhub.ui.components.PaymentCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentListScreen(
    onNavigateToDetail: (Long) -> Unit,
    onAddPayment: () -> Unit,
    viewModel: PaymentViewModel = hiltViewModel()
) {
    val payments by viewModel.payments.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payments", color = TextPrimary, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddPayment,
                containerColor = Teal,
                contentColor = TextOnGradient
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Payment")
            }
        },
        containerColor = DarkNavy
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(payments) { payment ->
                PaymentCard(
                    tenantName = "Tenant ID: ${payment.rentalMappingId}", // Or join with tenant data
                    amount = payment.totalPaid,
                    paymentDate = payment.paymentDate,
                    status = payment.status.name,
                    rentMonth = payment.rentMonth,
                    onClick = { onNavigateToDetail(payment.id) }
                )
            }
        }
    }
}
