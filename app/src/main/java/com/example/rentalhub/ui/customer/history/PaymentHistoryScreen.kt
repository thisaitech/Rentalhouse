package com.example.rentalhub.ui.customer.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentHistoryScreen(
    userId: Long,
    onViewReceipt: (Long) -> Unit,
    viewModel: PaymentHistoryViewModel = hiltViewModel()
) {
    val payments by viewModel.payments.collectAsStateWithLifecycle()

    LaunchedEffect(userId) { viewModel.loadHistory(userId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payment History", color = TextPrimary, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        containerColor = DarkNavy
    ) { padding ->
        if (payments.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Receipt, contentDescription = null, tint = TextMuted, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No payment history", color = TextMuted, fontSize = 16.sp)
                    Text("Your past payments will appear here", color = TextMuted, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(payments) { payment ->
                    PaymentHistoryCard(payment = payment, onClick = { onViewReceipt(payment.id) })
                }
            }
        }
    }
}

@Composable
fun PaymentHistoryCard(payment: Payment, onClick: () -> Unit) {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val statusColor = when (payment.status) {
        PaymentStatus.SUCCESS -> Green
        PaymentStatus.PENDING -> Amber
        PaymentStatus.FAILED -> Red
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = DarkSlate),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(payment.rentMonth, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(payment.transactionId, color = TextMuted, fontSize = 11.sp)
                }
                Surface(color = statusColor.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp)) {
                    Text(
                        payment.status.name,
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Rent", color = TextMuted, fontSize = 12.sp)
                    Text("₹${String.format("%.2f", payment.rentAmount)}", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
                if (payment.fineAmount > 0) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Fine", color = TextMuted, fontSize = 12.sp)
                        Text("₹${String.format("%.2f", payment.fineAmount)}", color = Red, fontWeight = FontWeight.Bold)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Total Paid", color = TextMuted, fontSize = 12.sp)
                    Text("₹${String.format("%.2f", payment.totalPaid)}", color = Teal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("Paid on: ${sdf.format(Date(payment.paymentDate))}", color = TextMuted, fontSize = 12.sp)
            Text("Method: ${payment.paymentMethod.name.replace("_", " ")}", color = TextMuted, fontSize = 12.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptScreen(
    paymentId: Long,
    onBack: () -> Unit,
    viewModel: PaymentHistoryViewModel = hiltViewModel()
) {
    val payments by viewModel.payments.collectAsStateWithLifecycle()
    val payment = payments.find { it.id == paymentId }
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Receipt", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        containerColor = DarkNavy
    ) { padding ->
        if (payment == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Teal)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Receipt header
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Receipt, contentDescription = null, tint = Teal, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Payment Receipt", color = Teal, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(payment.transactionId, color = TextMuted, fontSize = 13.sp)
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ReceiptRow("Rent Month", payment.rentMonth)
                    ReceiptRow("Payment Date", sdf.format(Date(payment.paymentDate)))
                    ReceiptRow("Payment Method", payment.paymentMethod.name.replace("_", " "))
                    HorizontalDivider(color = DarkNavy)
                    ReceiptRow("Rent Amount", "₹${String.format("%.2f", payment.rentAmount)}")
                    if (payment.fineAmount > 0) {
                        ReceiptRow("Fine Amount", "₹${String.format("%.2f", payment.fineAmount)}", valueColor = Red)
                    }
                    HorizontalDivider(color = DarkNavy)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Paid", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("₹${String.format("%.2f", payment.totalPaid)}", color = Green, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                    HorizontalDivider(color = DarkNavy)
                    val statusColor = when (payment.status) {
                        PaymentStatus.SUCCESS -> Green
                        PaymentStatus.PENDING -> Amber
                        PaymentStatus.FAILED -> Red
                    }
                    ReceiptRow("Status", payment.status.name, valueColor = statusColor)
                }
            }
        }
    }
}

@Composable
fun ReceiptRow(label: String, value: String, valueColor: Color = TextPrimary) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = TextMuted, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(value, color = valueColor, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1.5f))
    }
}
