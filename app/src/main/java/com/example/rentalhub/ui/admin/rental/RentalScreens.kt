package com.example.rentalhub.ui.admin.rental

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.EventNote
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
import com.example.rentalhub.domain.model.RentalMapping
import com.example.rentalhub.theme.*
import androidx.compose.material.icons.filled.Description
import com.example.rentalhub.ui.components.EmptyStateView
import com.example.rentalhub.ui.components.GradientButton
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentalMappingScreen(
    onAddMapping: () -> Unit,
    onMappingClick: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: RentalViewModel = hiltViewModel()
) {
    val mappings by viewModel.mappings.collectAsStateWithLifecycle()
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val properties by viewModel.properties.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rental Leases", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddMapping, containerColor = Teal) {
                Icon(Icons.Default.Add, contentDescription = "Add Lease", tint = Color.White)
            }
        },
        containerColor = DarkNavy
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            if (mappings.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.Description,
                    title = "No Leases Found",
                    description = "Tap + to create a lease between a tenant and property"
                )
            } else {
                val active = mappings.filter { it.isActive }
                val inactive = mappings.filter { !it.isActive }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (active.isNotEmpty()) {
                        item { Text("Active Leases", color = Teal, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                        items(active) { mapping ->
                            LeaseMappingCard(mapping, customers, properties, onMappingClick, viewModel)
                        }
                    }
                    if (inactive.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Past Leases", color = TextMuted, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        items(inactive) { mapping ->
                            LeaseMappingCard(mapping, customers, properties, onMappingClick, viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeaseMappingCard(
    mapping: RentalMapping,
    customers: List<com.example.rentalhub.domain.model.Customer>,
    properties: List<com.example.rentalhub.domain.model.Property>,
    onMappingClick: (Long) -> Unit,
    viewModel: RentalViewModel
) {
    val customerName = customers.find { it.id == mapping.customerId }?.name ?: "Unknown"
    val propertyName = properties.find { it.id == mapping.propertyIdRef }?.name ?: "Unknown"
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    var showEndDialog by remember { mutableStateOf(false) }

    if (showEndDialog) {
        AlertDialog(
            onDismissRequest = { showEndDialog = false },
            title = { Text("End Lease", color = Color.White) },
            text = { Text("Are you sure you want to end this lease? The property will be marked as Vacant.", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateMapping(mapping.copy(isActive = false))
                    showEndDialog = false
                }) { Text("End Lease", color = Red) }
            },
            dismissButton = {
                TextButton(onClick = { showEndDialog = false }) { Text("Cancel", color = Teal) }
            },
            containerColor = DarkSlate
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onMappingClick(mapping.id) },
        colors = CardDefaults.cardColors(containerColor = DarkSlate),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("$customerName → $propertyName", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(
                    if (mapping.isActive) "ACTIVE" else "ENDED",
                    color = if (mapping.isActive) Green else TextMuted,
                    fontSize = 11.sp, fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Rent: ₹${mapping.monthlyRent}/month", color = Teal)
            Text("Started: ${sdf.format(Date(mapping.rentStartDate))}", color = Color.Gray, fontSize = 12.sp)
            Text("Due Day: ${mapping.dueDay} | Grace: ${mapping.gracePeriodDays} days | Fine: ₹${mapping.finePerDay}/day", color = Color.Gray, fontSize = 12.sp)
            if (mapping.isActive) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = { showEndDialog = true }) {
                        Text("End Lease", color = Red, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditRentalScreen(
    mappingId: Long?,
    prefillCustomerId: Long? = null,
    prefillPropertyId: Long? = null,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: RentalViewModel = hiltViewModel()
) {
    val mappings by viewModel.mappings.collectAsStateWithLifecycle()
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val properties by viewModel.properties.collectAsStateWithLifecycle()

    val existing = mappings.find { it.id == mappingId }

    var selectedCustomerId by remember { mutableStateOf(existing?.customerId ?: prefillCustomerId) }
    var selectedPropertyId by remember { mutableStateOf(existing?.propertyIdRef ?: prefillPropertyId) }
    var rent by remember { mutableStateOf(existing?.monthlyRent?.toString() ?: "") }
    var deposit by remember { mutableStateOf(existing?.depositAmount?.toString() ?: "") }
    var fine by remember { mutableStateOf(existing?.finePerDay?.toString() ?: "50") }
    var dueDay by remember { mutableStateOf(existing?.dueDay?.toString() ?: "5") }
    var gracePeriod by remember { mutableStateOf(existing?.gracePeriodDays?.toString() ?: "0") }
    var startDateMs by remember { mutableStateOf(existing?.rentStartDate ?: System.currentTimeMillis()) }
    var endDateMs by remember {
        mutableStateOf(
            existing?.leaseEndDate ?: Calendar.getInstance().apply {
                timeInMillis = existing?.rentStartDate ?: System.currentTimeMillis()
                add(Calendar.YEAR, 1)
            }.timeInMillis
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }

    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
        focusedBorderColor = Teal, unfocusedBorderColor = DarkSlate,
        focusedLabelColor = Teal, cursorColor = Teal
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = startDateMs)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { startDateMs = it }
                    showDatePicker = false
                }) { Text("OK", color = Teal) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = Color.Gray) }
            },
            colors = DatePickerDefaults.colors(containerColor = DarkSlate)
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showEndDatePicker) {
        val endPickerState = rememberDatePickerState(initialSelectedDateMillis = endDateMs)
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    endPickerState.selectedDateMillis?.let { endDateMs = it }
                    showEndDatePicker = false
                }) { Text("OK", color = Teal) }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) { Text("Cancel", color = Color.Gray) }
            },
            colors = DatePickerDefaults.colors(containerColor = DarkSlate)
        ) {
            DatePicker(state = endPickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (mappingId == null) "New Lease" else "Edit Lease", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        containerColor = DarkNavy
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            var customerExpanded by remember { mutableStateOf(false) }
            var propertyExpanded by remember { mutableStateOf(false) }

            val selectedCustomerText = customers.find { it.id == selectedCustomerId }?.let { "${it.name} (${it.mobile})" } ?: "Select Tenant"
            val selectedPropertyText = properties.find { it.id == selectedPropertyId }?.let { "${it.name} – ${it.type.name}" } ?: "Select Property"

            Text("Tenant & Property", color = Teal, fontWeight = FontWeight.Bold, fontSize = 14.sp)

            ExposedDropdownMenuBox(expanded = customerExpanded, onExpandedChange = { customerExpanded = !customerExpanded }) {
                OutlinedTextField(
                    value = selectedCustomerText, onValueChange = {}, readOnly = true,
                    label = { Text("Select Tenant") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = customerExpanded) },
                    colors = textFieldColors, modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = customerExpanded, onDismissRequest = { customerExpanded = false }) {
                    customers.forEach { customer ->
                        DropdownMenuItem(
                            text = { Text("${customer.name} (${customer.mobile})") },
                            onClick = { selectedCustomerId = customer.id; customerExpanded = false }
                        )
                    }
                }
            }

            ExposedDropdownMenuBox(expanded = propertyExpanded, onExpandedChange = { propertyExpanded = !propertyExpanded }) {
                OutlinedTextField(
                    value = selectedPropertyText, onValueChange = {}, readOnly = true,
                    label = { Text("Select Property") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = propertyExpanded) },
                    colors = textFieldColors, modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = propertyExpanded, onDismissRequest = { propertyExpanded = false }) {
                    properties.filter { it.status.name == "VACANT" || existing?.propertyIdRef == it.id }.forEach { property ->
                        DropdownMenuItem(
                            text = { Text("${property.name} (${property.type.name}) – ₹${property.monthlyRent}/mo") },
                            onClick = {
                                selectedPropertyId = property.id
                                if (rent.isBlank()) rent = property.monthlyRent.toString()
                                propertyExpanded = false
                            }
                        )
                    }
                }
            }

            Text("Lease Terms", color = Teal, fontWeight = FontWeight.Bold, fontSize = 14.sp)

            OutlinedTextField(
                value = sdf.format(Date(startDateMs)), onValueChange = {},
                readOnly = true,
                label = { Text("Rent Start Date") },
                trailingIcon = { Icon(Icons.Default.EventNote, contentDescription = null, tint = Teal) },
                colors = textFieldColors,
                modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }
            )

            OutlinedTextField(
                value = sdf.format(Date(endDateMs)), onValueChange = {},
                readOnly = true,
                label = { Text("Lease End Date") },
                trailingIcon = { Icon(Icons.Default.EventNote, contentDescription = null, tint = Teal) },
                colors = textFieldColors,
                modifier = Modifier.fillMaxWidth().clickable { showEndDatePicker = true }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = dueDay, onValueChange = { dueDay = it },
                    label = { Text("Due Day (5th)") }, modifier = Modifier.weight(1f), colors = textFieldColors)
                OutlinedTextField(value = gracePeriod, onValueChange = { gracePeriod = it },
                    label = { Text("Grace (days)") }, modifier = Modifier.weight(1f), colors = textFieldColors,
                    supportingText = { Text("0 = late fee from 6th", color = Color.Gray, fontSize = 11.sp) })
            }

            OutlinedTextField(value = rent, onValueChange = { rent = it },
                label = { Text("Monthly Rent (₹)") }, modifier = Modifier.fillMaxWidth(), colors = textFieldColors)
            OutlinedTextField(value = deposit, onValueChange = { deposit = it },
                label = { Text("Security Deposit (₹)") }, modifier = Modifier.fillMaxWidth(), colors = textFieldColors)
            OutlinedTextField(value = fine, onValueChange = { fine = it },
                label = { Text("Late Fee Per Day (₹50)") }, modifier = Modifier.fillMaxWidth(), colors = textFieldColors)

            Spacer(modifier = Modifier.height(8.dp))
            GradientButton(
                text = if (mappingId == null) "Create Lease" else "Update Lease",
                onClick = {
                    if (selectedCustomerId != null && selectedPropertyId != null && rent.isNotBlank()) {
                        val mapping = RentalMapping(
                            id = mappingId ?: 0,
                            customerId = selectedCustomerId!!,
                            propertyIdRef = selectedPropertyId!!,
                            rentStartDate = startDateMs,
                            monthlyRent = rent.toDoubleOrNull() ?: 0.0,
                            dueDay = dueDay.toIntOrNull()?.coerceIn(1, 28) ?: 5,
                            gracePeriodDays = gracePeriod.toIntOrNull() ?: 0,
                            finePerDay = fine.toDoubleOrNull() ?: 50.0,
                            depositAmount = deposit.toDoubleOrNull() ?: 0.0,
                            leaseEndDate = endDateMs,
                            isActive = true
                        )
                        if (mappingId == null) viewModel.addMapping(mapping) else viewModel.updateMapping(mapping)
                        onSaved()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
