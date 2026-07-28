package com.example.rentalhub.ui.admin.bill

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.domain.model.Bill
import com.example.rentalhub.domain.model.BillStatus
import com.example.rentalhub.theme.Amber
import com.example.rentalhub.theme.BlueLight
import com.example.rentalhub.theme.DarkNavy
import com.example.rentalhub.theme.DarkSlate
import com.example.rentalhub.theme.Green
import com.example.rentalhub.theme.Purple
import com.example.rentalhub.theme.Red
import com.example.rentalhub.theme.Teal
import com.example.rentalhub.theme.TextMuted
import com.example.rentalhub.theme.TextPrimary
import com.example.rentalhub.ui.components.AppBackTopBar
import com.example.rentalhub.ui.components.EmptyStateView
import com.example.rentalhub.util.BillPdfExporter
import com.example.rentalhub.util.Formatters
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillListScreen(
    onBack: () -> Unit,
    onViewBill: (Long) -> Unit,
    onViewPayments: () -> Unit,
    viewModel: BillViewModel = hiltViewModel()
) {
    val bills by viewModel.bills.collectAsStateWithLifecycle()
    val billableTenants by viewModel.billableTenants.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val totals by viewModel.totals.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var billToDelete by remember { mutableStateOf<Bill?>(null) }
    var billToExport by remember { mutableStateOf<Bill?>(null) }
    var billToCharge by remember { mutableStateOf<Bill?>(null) }
    var showAssignUtility by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val chargeBill = billToCharge?.let { editing ->
        bills.find { it.id == editing.id } ?: editing
    }

    chargeBill?.let { bill ->
        BillChargesSheet(
            bill = bill,
            onDismiss = { billToCharge = null },
            onSave = { electricity, water, maintenance, other ->
                viewModel.updateCharges(bill.id, electricity, water, maintenance, other)
                billToCharge = null
            }
        )
    }

    if (showAssignUtility) {
        AssignUtilityChargesSheet(
            tenants = billableTenants,
            monthLabel = viewModel.currentBillingMonthLabel(),
            onDismiss = { showAssignUtility = false },
            onAssign = { rentalId, eb, water, maint, other ->
                viewModel.assignUtilityCharges(rentalId, eb, water, maint, other)
                showAssignUtility = false
            }
        )
    }

    billToExport?.let { bill ->
        BillExportSheet(
            bill = bill,
            onDismiss = { billToExport = null },
            onShare = {
                billToExport = null
                BillPdfExporter.sharePdf(context, bill)?.let { intent ->
                    context.startActivity(Intent.createChooser(intent, "Share Bill PDF"))
                }
            },
            onDownload = {
                billToExport = null
                scope.launch {
                    val saved = BillPdfExporter.saveToDownloads(context, bill)
                    snackbarHostState.showSnackbar(
                        saved?.let { "Saved to Downloads: $it" } ?: "Could not save the bill PDF"
                    )
                }
            }
        )
    }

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
                title = "Bills",
                onBack = onBack,
                actions = {
                    IconButton(onClick = onViewPayments) {
                        Icon(Icons.Default.Payment, contentDescription = "Payments", tint = Teal)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = DarkNavy
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Clear primary actions — always visible above the list
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.generateBillsNow() },
                    enabled = !uiState.isGenerating,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (uiState.isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.PlaylistAdd, contentDescription = null, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (uiState.isGenerating) "Generating…" else "Generate Bills",
                        color = Color.White,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
                Button(
                    onClick = { showAssignUtility = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Amber),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add EB / Water", color = Color.White, fontSize = 13.sp, maxLines = 1)
                }
            }

            Text(
                "1) Generate this month’s rent bills for all tenants  ·  2) Add electricity, water & other charges per tenant",
                color = TextMuted,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
            )

            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                placeholder = { Text("Search tenant, property or bill…", color = TextMuted, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Teal) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Teal,
                    unfocusedBorderColor = TextMuted.copy(alpha = 0.3f),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = Teal
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BillFilter.entries.forEach { option ->
                    FilterChip(
                        selected = filter == option,
                        onClick = { viewModel.onFilterChange(option) },
                        label = { Text(option.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Teal.copy(alpha = 0.22f),
                            selectedLabelColor = Teal,
                            labelColor = TextMuted,
                            containerColor = DarkSlate
                        )
                    )
                }
            }

            if (bills.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BillTotalTile("Bills", "${totals.count}", Teal, Modifier.weight(1f))
                    BillTotalTile("Billed", Formatters.currencyShort(totals.billed), BlueLight, Modifier.weight(1f))
                    BillTotalTile("Due", Formatters.currencyShort(totals.outstanding), Red, Modifier.weight(1f))
                }
            }

            if (bills.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Outlined.ReceiptLong,
                    title = if (query.isBlank() && filter == BillFilter.ALL) "No Bills Yet" else "No Matching Bills",
                    description = if (query.isBlank() && filter == BillFilter.ALL) {
                        "Tap Generate Bills to create this month’s rent bills for every active tenant, " +
                            "then use Add EB / Water to put electricity and water on each bill."
                    } else {
                        "Try a different search or filter."
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(bills, key = { it.id }) { bill ->
                        TenantBillCard(
                            bill = bill,
                            onView = { onViewBill(bill.id) },
                            onAddCharges = { billToCharge = bill },
                            onDownload = { billToExport = bill },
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
private fun TenantBillCard(
    bill: Bill,
    onView: () -> Unit,
    onAddCharges: () -> Unit,
    onDownload: () -> Unit,
    onSend: () -> Unit,
    onDelete: () -> Unit
) {
    val statusColor = if (bill.status == BillStatus.PAID) Green else Red
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSlate),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        bill.tenantName,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        bill.propertyDisplay,
                        color = TextMuted,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    color = statusColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        bill.status.name,
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "${bill.billNumber} · ${Formatters.monthKeyToLabel(bill.billingMonth)}",
                color = TextMuted,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChargePill("Rent", Formatters.currencyCompact(bill.rentAmount), Teal, Modifier.weight(1f))
                ChargePill("EB", Formatters.currencyCompact(bill.electricityCharge), Amber, Modifier.weight(1f))
                ChargePill("Water", Formatters.currencyCompact(bill.waterCharge), BlueLight, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChargePill("Maint.", Formatters.currencyCompact(bill.maintenanceCharge), Purple, Modifier.weight(1f))
                ChargePill("Other", Formatters.currencyCompact(bill.otherCharges), TextMuted, Modifier.weight(1f))
                ChargePill("Total", Formatters.currencyCompact(bill.totalAmount), Teal, Modifier.weight(1f), bold = true)
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (bill.status != BillStatus.PAID) {
                    ActionButton(
                        label = "EB / Water",
                        icon = Icons.Default.Bolt,
                        color = Amber,
                        onClick = onAddCharges,
                        modifier = Modifier.weight(1.2f)
                    )
                }
                ActionButton(
                    label = "View",
                    icon = Icons.Outlined.ReceiptLong,
                    color = Teal,
                    onClick = onView,
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    label = "PDF",
                    icon = Icons.Default.Download,
                    color = BlueLight,
                    onClick = onDownload,
                    modifier = Modifier.weight(0.9f)
                )
                ActionButton(
                    label = "Send",
                    icon = Icons.Default.Send,
                    color = Green,
                    onClick = onSend,
                    modifier = Modifier.weight(0.9f)
                )
                if (bill.status != BillStatus.PAID) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Red, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ChargePill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
    bold: Boolean = false
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(label, color = TextMuted, fontSize = 10.sp)
        Text(
            value,
            color = color,
            fontSize = 12.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun ActionButton(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        color = color.copy(alpha = 0.16f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun BillTotalTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.12f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(label, color = TextMuted, fontSize = 10.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, color = color, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BillChargesSheet(
    bill: Bill,
    onDismiss: () -> Unit,
    onSave: (Double, Double, Double, Double) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = DarkSlate) {
        BillChargesEditor(
            bill = bill,
            enabled = bill.status != BillStatus.PAID,
            onSave = onSave,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AssignUtilityChargesSheet(
    tenants: List<BillableTenant>,
    monthLabel: String,
    onDismiss: () -> Unit,
    onAssign: (rentalId: Long, eb: Double, water: Double, maint: Double, other: Double) -> Unit
) {
    var selected by remember { mutableStateOf<BillableTenant?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = DarkSlate) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "Add electricity / water bill",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Text(
                "Pick a tenant, enter charges for $monthLabel, then save. " +
                    "A rent bill is created automatically if needed.",
                color = TextMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
            )

            if (tenants.isEmpty()) {
                Text(
                    "No active leases found. Map a tenant to a property first.",
                    color = Red,
                    fontSize = 13.sp
                )
            } else if (selected == null) {
                tenants.forEach { tenant ->
                    Surface(
                        onClick = { selected = tenant },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = DarkNavy
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tenant.tenantName, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                Text(tenant.propertyName, color = TextMuted, fontSize = 12.sp)
                                Text(
                                    "Rent ${Formatters.currencyCompact(tenant.monthlyRent)}/mo" +
                                        if (tenant.currentMonthBill != null) " · Bill ready" else " · No bill yet",
                                    color = if (tenant.currentMonthBill != null) Teal else Amber,
                                    fontSize = 11.sp
                                )
                            }
                            Icon(Icons.Default.Bolt, contentDescription = null, tint = Amber)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.WaterDrop, contentDescription = null, tint = BlueLight)
                        }
                    }
                }
            } else {
                val tenant = selected!!
                val existing = tenant.currentMonthBill
                TextButton(onClick = { selected = null }) {
                    Text("← Change tenant", color = Teal)
                }
                Spacer(modifier = Modifier.height(4.dp))
                BillChargesEditor(
                    bill = existing ?: Bill(
                        billNumber = "NEW",
                        billDate = System.currentTimeMillis(),
                        dueDate = System.currentTimeMillis(),
                        billingMonth = "",
                        rentalMappingId = tenant.rentalMappingId,
                        tenantName = tenant.tenantName,
                        propertyName = tenant.propertyName,
                        propertyRef = tenant.propertyRef,
                        rentAmount = tenant.monthlyRent,
                        totalAmount = tenant.monthlyRent
                    ),
                    enabled = existing?.status != BillStatus.PAID,
                    onSave = { eb, water, maint, other ->
                        onAssign(tenant.rentalMappingId, eb, water, maint, other)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BillExportSheet(
    bill: Bill,
    onDismiss: () -> Unit,
    onShare: () -> Unit,
    onDownload: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = DarkSlate) {
        Column(modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            Text(bill.billNumber, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(
                "${bill.tenantName} • ${bill.propertyDisplay}",
                color = TextMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onDownload,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Teal),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save PDF to Downloads", color = Color.White)
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onShare,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, tint = Teal)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share Bill PDF", color = Teal)
            }
        }
    }
}
