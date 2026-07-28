package com.example.rentalhub.ui.admin.bill

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.domain.model.Bill
import com.example.rentalhub.domain.model.BillStatus
import com.example.rentalhub.theme.DarkNavy
import com.example.rentalhub.theme.DarkSlate
import com.example.rentalhub.theme.Green
import com.example.rentalhub.theme.Red
import com.example.rentalhub.theme.Teal
import com.example.rentalhub.theme.TextMuted
import com.example.rentalhub.theme.TextPrimary
import com.example.rentalhub.ui.components.AppBackTopBar
import com.example.rentalhub.ui.components.GradientButton
import com.example.rentalhub.util.BillPdfExporter
import com.example.rentalhub.util.Formatters
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillDetailScreen(
    billId: Long,
    onBack: () -> Unit,
    viewModel: BillViewModel = hiltViewModel()
) {
    val bills by viewModel.bills.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val bill = bills.find { it.id == billId }
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = { AppBackTopBar(title = bill?.billNumber ?: "Bill Details", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = DarkNavy
    ) { padding ->
        if (bill == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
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
            BillDetailCard(bill = bill, dateFormat = dateFormat)

            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                shape = RoundedCornerShape(12.dp)
            ) {
                BillChargesEditor(
                    bill = bill,
                    enabled = bill.status != BillStatus.PAID,
                    onSave = { electricity, water, maintenance, other ->
                        viewModel.updateCharges(billId, electricity, water, maintenance, other)
                    },
                    modifier = Modifier.padding(16.dp)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                GradientButton(
                    text = "Send Bill",
                    onClick = { viewModel.sendBill(billId) },
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = {
                        BillPdfExporter.sharePdf(context, bill)?.let { intent ->
                            context.startActivity(Intent.createChooser(intent, "Download PDF"))
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "Download PDF", color = Teal)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun BillDetailCard(
    bill: Bill,
    dateFormat: SimpleDateFormat
) {
    val statusColor = if (bill.status == BillStatus.PAID) Green else Red
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSlate),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DetailRow(label = "Bill Number", value = bill.billNumber)
            DetailRow(label = "Billing Month", value = Formatters.monthKeyToLabel(bill.billingMonth))
            DetailRow(label = "Bill Date", value = dateFormat.format(Date(bill.billDate)))
            DetailRow(label = "Due Date", value = dateFormat.format(Date(bill.dueDate)))
            DetailRow(label = "Tenant Name", value = bill.tenantName)
            DetailRow(label = "Property", value = bill.propertyDisplay)
            HorizontalDivider(color = DarkNavy)
            DetailRow(label = "Rent Amount", value = Formatters.currency(bill.rentAmount))
            DetailRow(label = "Electricity (EB)", value = Formatters.currency(bill.electricityCharge))
            DetailRow(label = "Water", value = Formatters.currency(bill.waterCharge))
            DetailRow(label = "Maintenance", value = Formatters.currency(bill.maintenanceCharge))
            DetailRow(label = "Other Charges", value = Formatters.currency(bill.otherCharges))
            HorizontalDivider(color = DarkNavy)
            DetailRow(
                label = "Total Amount",
                value = Formatters.currency(bill.totalAmount),
                valueColor = Teal
            )
            DetailRow(
                label = "Payment Status",
                value = bill.status.name,
                valueColor = statusColor
            )
            bill.sentAt?.let {
                DetailRow(label = "Sent On", value = dateFormat.format(Date(it)))
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    valueColor: Color = TextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextMuted, fontSize = 13.sp)
        Text(text = value, color = valueColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}
