package com.example.rentalhub.ui.customer.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.theme.*
import com.example.rentalhub.ui.components.AppBackTopBar
import com.example.rentalhub.ui.components.EmptyStateView
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentHistoryScreen(
    userId: Long,
    onViewReceipt: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: PaymentHistoryViewModel = hiltViewModel()
) {
    val payments by viewModel.payments.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(userId) { viewModel.loadHistory(userId) }

    DisposableEffect(lifecycleOwner, userId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadHistory(userId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        topBar = {
            AppBackTopBar(title = "Payment History", onBack = onBack)
        },
        containerColor = DarkNavy
    ) { padding ->
        if (payments.isEmpty()) {
            EmptyStateView(
                modifier = Modifier.padding(padding),
                icon = Icons.Default.Receipt,
                title = "No Payment History",
                description = "Your past payments will appear here once you make a payment"
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(payments, key = { it.id }) { payment ->
                    PaymentHistoryCard(payment = payment, onClick = { onViewReceipt(payment.id) })
                }
            }
        }
    }
}

@Composable
fun PaymentHistoryCard(payment: Payment, onClick: () -> Unit) {
    val dateTimeFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val monthKeyFormat = remember { SimpleDateFormat("yyyy-MM", Locale.getDefault()) }
    val monthLabelFormat = remember { SimpleDateFormat("MMM yyyy", Locale.getDefault()) }
    val rentMonthLabel = remember(payment.rentMonth) {
        runCatching {
            monthKeyFormat.parse(payment.rentMonth)?.let { monthLabelFormat.format(it) }
        }.getOrNull() ?: payment.rentMonth
    }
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(rentMonthLabel, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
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
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = dateTimeFormat.format(Date(payment.paymentDate)),
                color = Teal,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Rent", color = TextMuted, fontSize = 12.sp)
                    Text("₹${String.format("%.2f", payment.rentAmount)}", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
                if (payment.fineAmount > 0) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Late Fee", color = TextMuted, fontSize = 12.sp)
                        Text("₹${String.format("%.2f", payment.fineAmount)}", color = Red, fontWeight = FontWeight.Bold)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Total Paid", color = TextMuted, fontSize = 12.sp)
                    Text("₹${String.format("%.2f", payment.totalPaid)}", color = Teal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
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
    val selectedPayment by viewModel.selectedPayment.collectAsStateWithLifecycle()
    val payments by viewModel.payments.collectAsStateWithLifecycle()
    val payment = selectedPayment ?: payments.find { it.id == paymentId }
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

    LaunchedEffect(paymentId) {
        viewModel.loadPayment(paymentId)
    }

    Scaffold(
        topBar = {
            AppBackTopBar(title = "Receipt", onBack = onBack)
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
                    ReceiptRow("Payment Date & Time", sdf.format(Date(payment.paymentDate)))
                    ReceiptRow("Payment Method", payment.paymentMethod.name.replace("_", " "))
                    HorizontalDivider(color = DarkNavy)
                    ReceiptRow("Rent Amount", "₹${String.format("%.2f", payment.rentAmount)}")
                    if (payment.fineAmount > 0) {
                        ReceiptRow("Late Fee", "₹${String.format("%.2f", payment.fineAmount)}", valueColor = Red)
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
