package com.example.rentalhub.ui.admin.bill

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.domain.model.BillStatus
import com.example.rentalhub.theme.*
import com.example.rentalhub.ui.components.AppBackTopBar
import com.example.rentalhub.ui.components.GradientButton
import com.example.rentalhub.util.BillPdfExporter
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
    val bill = bills.find { it.id == billId }
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    var electricity by remember(bill) { mutableStateOf(bill?.electricityCharge?.toString() ?: "0") }
    var water by remember(bill) { mutableStateOf(bill?.waterCharge?.toString() ?: "0") }
    var maintenance by remember(bill) { mutableStateOf(bill?.maintenanceCharge?.toString() ?: "0") }
    var other by remember(bill) { mutableStateOf(bill?.otherCharges?.toString() ?: "0") }

    Scaffold(
        topBar = { AppBackTopBar(title = bill?.billNumber ?: "Bill Details", onBack = onBack) },
        containerColor = DarkNavy
    ) { padding ->
        if (bill == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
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
            BillDetailCard(bill, dateFormat)

            if (bill.status != BillStatus.PAID) {
                Card(colors = CardDefaults.cardColors(containerColor = DarkSlate), shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Edit Charges", color = Teal, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = electricity, onValueChange = { electricity = it },
                            label = { Text("Electricity Charge (₹)") }, modifier = Modifier.fillMaxWidth(),
                            colors = outlinedFieldColors()
                        )
                        OutlinedTextField(
                            value = water, onValueChange = { water = it },
                            label = { Text("Water Charge (₹)") }, modifier = Modifier.fillMaxWidth(),
                            colors = outlinedFieldColors()
                        )
                        OutlinedTextField(
                            value = maintenance, onValueChange = { maintenance = it },
                            label = { Text("Maintenance Charge (₹)") }, modifier = Modifier.fillMaxWidth(),
                            colors = outlinedFieldColors()
                        )
                        OutlinedTextField(
                            value = other, onValueChange = { other = it },
                            label = { Text("Other Charges (₹)") }, modifier = Modifier.fillMaxWidth(),
                            colors = outlinedFieldColors()
                        )
                        GradientButton(
                            text = "Update Charges",
                            onClick = {
                                viewModel.updateCharges(
                                    billId,
                                    electricity.toDoubleOrNull() ?: 0.0,
                                    water.toDoubleOrNull() ?: 0.0,
                                    maintenance.toDoubleOrNull() ?: 0.0,
                                    other.toDoubleOrNull() ?: 0.0
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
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
                    Text("Download PDF", color = Teal)
                }
            }
        }
    }
}

@Composable
private fun BillDetailCard(
    bill: com.example.rentalhub.domain.model.Bill,
    dateFormat: SimpleDateFormat
) {
    val statusColor = if (bill.status == BillStatus.PAID) Green else Red
    Card(colors = CardDefaults.cardColors(containerColor = DarkSlate), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DetailRow("Bill Number", bill.billNumber)
            DetailRow("Bill Date", dateFormat.format(Date(bill.billDate)))
            DetailRow("Due Date", dateFormat.format(Date(bill.dueDate)))
            DetailRow("Tenant Name", bill.tenantName)
            DetailRow("Property", bill.propertyDisplay)
            HorizontalDivider(color = DarkNavy)
            DetailRow("Rent Amount", "₹${"%.2f".format(bill.rentAmount)}")
            DetailRow("Electricity Charge", "₹${"%.2f".format(bill.electricityCharge)}")
            DetailRow("Water Charge", "₹${"%.2f".format(bill.waterCharge)}")
            DetailRow("Maintenance Charge", "₹${"%.2f".format(bill.maintenanceCharge)}")
            DetailRow("Other Charges", "₹${"%.2f".format(bill.otherCharges)}")
            HorizontalDivider(color = DarkNavy)
            DetailRow("Total Amount", "₹${"%.2f".format(bill.totalAmount)}", valueColor = Teal)
            DetailRow("Payment Status", bill.status.name, valueColor = statusColor)
            bill.sentAt?.let {
                DetailRow("Sent On", dateFormat.format(Date(it)))
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, valueColor: Color = TextPrimary) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = TextMuted, fontSize = 13.sp)
        Text(value, color = valueColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
private fun outlinedFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = Teal,
    unfocusedBorderColor = DarkNavy,
    focusedLabelColor = Teal,
    cursorColor = Teal
)
