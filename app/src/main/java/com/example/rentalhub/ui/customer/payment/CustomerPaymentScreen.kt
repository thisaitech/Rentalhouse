package com.example.rentalhub.ui.customer.payment

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.theme.*
import com.example.rentalhub.ui.components.AppBackTopBar
import com.example.rentalhub.ui.components.EmptyStateView
import com.example.rentalhub.ui.components.GradientButton
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerPaymentScreen(
    userId: Long,
    onProceedToGateway: () -> Unit,
    onBack: () -> Unit,
    viewModel: CustomerPaymentViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(userId) { viewModel.load(userId) }

    Scaffold(
        topBar = {
            AppBackTopBar(title = "Make Payment", onBack = onBack)
        },
        containerColor = DarkNavy
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Teal)
            }
            return@Scaffold
        }

        if (state.rentalMapping == null) {
            EmptyStateView(
                modifier = Modifier.padding(padding),
                icon = Icons.Default.Home,
                title = "No Active Lease",
                description = "Contact the owner to set up your rental before making payments"
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Amount Summary Card
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Payment Summary", color = Teal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    PaymentRow("Monthly Rent", "₹${String.format("%.2f", state.monthlyRent)}")
                    PaymentRow("Outstanding Months", "${state.unpaidMonths} month(s)")
                    PaymentRow("Rent Due", "₹${String.format("%.2f", state.outstandingAmount)}")
                    if (state.fineAmount > 0) {
                        PaymentRow("Fine Amount", "₹${String.format("%.2f", state.fineAmount)}", valueColor = Red)
                    }
                    HorizontalDivider(color = DarkNavy, modifier = Modifier.padding(vertical = 8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Payable", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("₹${String.format("%.2f", state.totalPayable)}", color = Teal, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                }
            }

            // Payment Method Selection
            Text("Select Payment Method", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)

            val methods = listOf(
                Triple("UPI", Icons.Default.QrCode, "Google Pay / PhonePe / Paytm"),
                Triple("DEBIT_CARD", Icons.Default.CreditCard, "Debit Card"),
                Triple("CREDIT_CARD", Icons.Default.CreditScore, "Credit Card"),
                Triple("NET_BANKING", Icons.Default.AccountBalance, "Net Banking"),
                Triple("CASH", Icons.Default.Money, "Cash Payment")
            )

            methods.forEach { (method, icon, desc) ->
                PaymentMethodCard(
                    method = method,
                    icon = icon,
                    description = desc,
                    isSelected = state.selectedMethod == method,
                    onClick = { viewModel.selectMethod(method) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            GradientButton(
                text = "Pay ₹${String.format("%.2f", state.totalPayable)}",
                onClick = onProceedToGateway,
                enabled = state.totalPayable > 0,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun PaymentMethodCard(method: String, icon: ImageVector, description: String, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = if (isSelected) DarkSlate else DarkNavy),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, Teal)
                 else androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(icon, contentDescription = method, tint = if (isSelected) Teal else TextMuted, modifier = Modifier.size(28.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(method.replace("_", " "), color = if (isSelected) TextPrimary else TextSecondary, fontWeight = FontWeight.Bold)
                Text(description, color = TextMuted, fontSize = 12.sp)
            }
            if (isSelected) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = Teal)
            }
        }
    }
}

@Composable
fun PaymentRow(label: String, value: String, valueColor: Color = TextPrimary) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = TextMuted, fontSize = 14.sp)
        Text(value, color = valueColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentGatewayScreen(
    onPaymentComplete: () -> Unit,
    onBack: () -> Unit,
    viewModel: CustomerPaymentViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var processing by remember { mutableStateOf(false) }
    var success by remember { mutableStateOf(false) }
    var transactionId by remember { mutableStateOf("") }
    var paymentTimeMs by remember { mutableStateOf(0L) }
    val dateTimeFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payment Gateway", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (!processing && !success) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        containerColor = DarkNavy
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (success) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Green, modifier = Modifier.size(80.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Payment Successful!", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSlate),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PaymentRow("Transaction ID", transactionId)
                            PaymentRow("Paid on", dateTimeFormat.format(Date(paymentTimeMs)))
                            PaymentRow("Rent Month", state.currentRentMonth)
                            PaymentRow("Method", state.selectedMethod.replace("_", " "))
                            PaymentRow("Rent", "₹${String.format("%.2f", state.outstandingAmount)}")
                            if (state.fineAmount > 0) {
                                PaymentRow("Late Fee", "₹${String.format("%.2f", state.fineAmount)}", valueColor = Red)
                            }
                            HorizontalDivider(color = DarkNavy)
                            PaymentRow("Total Paid", "₹${String.format("%.2f", state.totalPayable)}", valueColor = Green)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    GradientButton(text = "View My Bills", onClick = onPaymentComplete, modifier = Modifier.fillMaxWidth())
                }
            } else if (processing) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Teal, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Processing Payment...", color = TextPrimary, fontSize = 18.sp)
                    Text("Please do not close the app", color = TextMuted, fontSize = 13.sp)
                }
                LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay(2500)
                    val txnId = "TXN-${UUID.randomUUID().toString().substring(0, 8).uppercase()}"
                    paymentTimeMs = System.currentTimeMillis()
                    viewModel.recordPayment(txnId)
                    transactionId = txnId
                    success = true
                }
            } else {
                // Confirmation State
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Payment, contentDescription = null, tint = Teal, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Confirm Payment", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Method: ${state.selectedMethod.replace("_", " ")}", color = TextMuted, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("₹${String.format("%.2f", state.totalPayable)}", color = Teal, fontWeight = FontWeight.Bold, fontSize = 40.sp)
                    Spacer(modifier = Modifier.height(32.dp))
                    GradientButton(
                        text = "Confirm & Pay",
                        onClick = { processing = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            }
        }
    }
}
