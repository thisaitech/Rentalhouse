package com.example.rentalhub.ui.customer.utility

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.domain.model.Bill
import com.example.rentalhub.domain.model.BillStatus
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.theme.*
import com.example.rentalhub.ui.components.AppBackTopBar
import com.example.rentalhub.ui.components.EmptyStateView
import com.example.rentalhub.ui.components.GradientButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerUtilityScreen(
    userId: Long,
    onBack: () -> Unit,
    onPayNow: () -> Unit = {},
    onViewReceipt: (Long) -> Unit = {},
    viewModel: CustomerBillViewModel = hiltViewModel()
) {
    val bills by viewModel.bills.collectAsStateWithLifecycle()
    val payments by viewModel.payments.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val hasUnpaidBills = bills.any { it.status == BillStatus.UNPAID }

    LaunchedEffect(userId) { viewModel.load(userId) }

    DisposableEffect(lifecycleOwner, userId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.load(userId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        topBar = {
            AppBackTopBar(title = "My Bills", onBack = onBack)
        },
        containerColor = DarkNavy
    ) { padding ->
        if (bills.isEmpty() && payments.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.Receipt,
                title = "No Bills Yet",
                description = "Your monthly bills will appear here on the 1st of each month.",
                modifier = Modifier.fillMaxSize().padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (hasUnpaidBills) {
                    item {
                        GradientButton(
                            text = "Pay Outstanding Bills",
                            onClick = onPayNow,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (bills.isNotEmpty()) {
                    item {
                        Text(
                            "Monthly Bills",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    items(bills, key = { it.id }) { bill ->
                        TenantBillCard(bill)
                    }
                }

                if (payments.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Payment History",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    items(payments, key = { it.id }) { payment ->
                        TenantPaymentCard(payment, onViewReceipt)
                    }
                }
            }
        }
    }
}

@Composable
private fun TenantBillCard(bill: Bill) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val statusColor = if (bill.status == BillStatus.PAID) Green else Red

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSlate),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(bill.billNumber, color = Teal, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(bill.status.name, color = statusColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Text(bill.propertyDisplay, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text("Bill Date: ${dateFormat.format(Date(bill.billDate))}", color = TextMuted, fontSize = 12.sp)
            Text("Due Date: ${dateFormat.format(Date(bill.dueDate))}", color = TextMuted, fontSize = 12.sp)
            if (bill.status == BillStatus.PAID) {
                Text("Paid", color = Green, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            HorizontalDivider(color = DarkNavy)
            BillLine("Rent", bill.rentAmount)
            if (bill.electricityCharge > 0) BillLine("Electricity", bill.electricityCharge)
            if (bill.waterCharge > 0) BillLine("Water", bill.waterCharge)
            if (bill.maintenanceCharge > 0) BillLine("Maintenance", bill.maintenanceCharge)
            if (bill.otherCharges > 0) BillLine("Other", bill.otherCharges)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total", color = TextPrimary, fontWeight = FontWeight.Bold)
                Text("₹${"%.2f".format(bill.totalAmount)}", color = Teal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun TenantPaymentCard(payment: Payment, onViewReceipt: (Long) -> Unit) {
    val dateTimeFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    val statusColor = if (payment.status == PaymentStatus.SUCCESS) Green else Red

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSlate),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewReceipt(payment.id) }
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(payment.transactionId, color = Teal, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(payment.status.name, color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                dateTimeFormat.format(Date(payment.paymentDate)),
                color = TextMuted,
                fontSize = 12.sp
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Rent: ${payment.rentMonth}", color = TextSecondary, fontSize = 12.sp)
                Text("₹${"%.2f".format(payment.totalPaid)}", color = TextPrimary, fontWeight = FontWeight.Bold)
            }
            Text("Tap to view receipt", color = TextMuted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun BillLine(label: String, amount: Double) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = TextMuted, fontSize = 12.sp)
        Text("₹${"%.2f".format(amount)}", color = TextSecondary, fontSize = 12.sp)
    }
}
