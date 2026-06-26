package com.example.rentalhub.ui.admin.bill

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.domain.model.Bill
import com.example.rentalhub.domain.model.BillStatus
import com.example.rentalhub.theme.*
import com.example.rentalhub.ui.components.AppBackTopBar
import com.example.rentalhub.ui.components.EmptyStateView
import com.example.rentalhub.util.BillPdfExporter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillListScreen(
    onBack: () -> Unit,
    onViewBill: (Long) -> Unit,
    onViewPayments: () -> Unit,
    viewModel: BillViewModel = hiltViewModel()
) {
    val bills by viewModel.bills.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var billToDelete by remember { mutableStateOf<Bill?>(null) }
    val context = LocalContext.current

    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    if (billToDelete != null) {
        AlertDialog(
            onDismissRequest = { billToDelete = null },
            title = { Text("Delete Bill", color = TextPrimary) },
            text = { Text("Delete ${billToDelete!!.billNumber}?", color = TextMuted) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteBill(billToDelete!!.id)
                    billToDelete = null
                }) { Text("Delete", color = Red) }
            },
            dismissButton = {
                TextButton(onClick = { billToDelete = null }) { Text("Cancel", color = TextMuted) }
            },
            containerColor = DarkSlate
        )
    }

    Scaffold(
        topBar = {
            AppBackTopBar(
                title = "Monthly Bills",
                onBack = onBack,
                actions = {
                    IconButton(onClick = onViewPayments) {
                        Icon(Icons.Default.Payment, contentDescription = "Payments", tint = Teal)
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.generateBillsNow() },
                containerColor = Teal,
                icon = {
                    if (uiState.isGenerating) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.PlaylistAdd, contentDescription = null, tint = Color.White)
                    }
                },
                text = { Text(if (uiState.isGenerating) "Generating..." else "Generate Bills", color = Color.White) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = DarkNavy
    ) { padding ->
        if (bills.isEmpty()) {
            EmptyStateView(
                modifier = Modifier.padding(padding),
                icon = Icons.Outlined.ReceiptLong,
                title = "No Bills Yet",
                description = "Bills are auto-generated on the 1st of each month. Tap Generate Bills to create them now."
            )
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                BillTableHeader()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(bills, key = { it.id }) { bill ->
                        BillListRow(
                            bill = bill,
                            onView = { onViewBill(bill.id) },
                            onDownload = {
                                BillPdfExporter.sharePdf(context, bill)?.let { intent ->
                                    context.startActivity(Intent.createChooser(intent, "Download / Share Bill PDF"))
                                }
                            },
                            onSend = { viewModel.sendBill(bill.id) },
                            onDelete = { billToDelete = bill }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BillTableHeader() {
    val scroll = rememberScrollState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scroll)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BillHeaderCell("Bill No", 100.dp)
        BillHeaderCell("Bill Date", 92.dp)
        BillHeaderCell("Due Date", 92.dp)
        BillHeaderCell("Tenant", 110.dp)
        BillHeaderCell("Property / No", 140.dp)
        BillHeaderCell("Rent", 72.dp)
        BillHeaderCell("EB", 60.dp)
        BillHeaderCell("Water", 60.dp)
        BillHeaderCell("Maint.", 68.dp)
        BillHeaderCell("Other", 60.dp)
        BillHeaderCell("Total", 78.dp)
        BillHeaderCell("Status", 72.dp)
        BillHeaderCell("Actions", 220.dp)
    }
}

@Composable
private fun BillHeaderCell(text: String, width: androidx.compose.ui.unit.Dp) {
    Text(
        text = text,
        modifier = Modifier.width(width),
        color = Teal,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun BillListRow(
    bill: Bill,
    onView: () -> Unit,
    onDownload: () -> Unit,
    onSend: () -> Unit,
    onDelete: () -> Unit
) {
    val scroll = rememberScrollState()
    val dateFormat = remember { SimpleDateFormat("dd/MM/yy", Locale.getDefault()) }
    val statusColor = if (bill.status == BillStatus.PAID) Green else Red

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSlate),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(scroll)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BillValueCell(bill.billNumber, 100.dp, fontWeight = FontWeight.Bold)
            BillValueCell(dateFormat.format(Date(bill.billDate)), 92.dp)
            BillValueCell(dateFormat.format(Date(bill.dueDate)), 92.dp)
            BillValueCell(bill.tenantName, 110.dp)
            BillValueCell(bill.propertyDisplay, 140.dp)
            BillValueCell("₹${"%.0f".format(bill.rentAmount)}", 72.dp)
            BillValueCell("₹${"%.0f".format(bill.electricityCharge)}", 60.dp)
            BillValueCell("₹${"%.0f".format(bill.waterCharge)}", 60.dp)
            BillValueCell("₹${"%.0f".format(bill.maintenanceCharge)}", 68.dp)
            BillValueCell("₹${"%.0f".format(bill.otherCharges)}", 60.dp)
            BillValueCell("₹${"%.0f".format(bill.totalAmount)}", 78.dp, color = Teal, fontWeight = FontWeight.Bold)
            Box(modifier = Modifier.width(72.dp)) {
                Surface(color = statusColor.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp)) {
                    Text(
                        bill.status.name,
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
            Row(modifier = Modifier.width(220.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                BillActionChip("View", Teal, onView)
                BillActionChip("PDF", BlueLight, onDownload)
                BillActionChip("Send", Amber, onSend)
                if (bill.status != BillStatus.PAID) {
                    BillActionChip("Delete", Red, onDelete)
                }
            }
        }
    }
}

@Composable
private fun BillValueCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    color: Color = TextPrimary,
    fontWeight: FontWeight = FontWeight.Normal
) {
    Text(
        text = text,
        modifier = Modifier.width(width),
        color = color,
        fontWeight = fontWeight,
        fontSize = 11.sp,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun BillActionChip(label: String, color: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = color.copy(alpha = 0.18f),
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            label,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
