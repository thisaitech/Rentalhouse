package com.example.rentalhub.ui.admin.customer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import com.example.rentalhub.domain.model.Customer
import com.example.rentalhub.theme.Amber
import com.example.rentalhub.theme.DarkNavy
import com.example.rentalhub.theme.DarkSlate
import com.example.rentalhub.theme.Green
import com.example.rentalhub.theme.Red
import com.example.rentalhub.theme.Teal
import com.example.rentalhub.theme.TextMuted
import com.example.rentalhub.theme.TextPrimary
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Warning
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import com.example.rentalhub.ui.components.AppBackTopBar
import com.example.rentalhub.ui.components.EmptyStateView
import com.example.rentalhub.ui.components.GradientButton
import com.example.rentalhub.util.Formatters
import com.example.rentalhub.ui.util.filterAadhaar
import com.example.rentalhub.ui.util.filterTenDigitMobile
import com.example.rentalhub.ui.util.isValidAadhaar
import com.example.rentalhub.ui.util.isValidTenDigitMobile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerListScreen(
    onCustomerClick: (Long) -> Unit,
    onAddCustomer: () -> Unit,
    onBack: () -> Unit,
    viewModel: CustomerViewModel = hiltViewModel()
) {
    val tenants by viewModel.tenantItems.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            AppBackTopBar(title = "Tenants", onBack = onBack)
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddCustomer, containerColor = Teal) {
                Icon(Icons.Default.Add, contentDescription = "Add Tenant", tint = Color.White)
            }
        },
        containerColor = DarkNavy
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search name, mobile or house…") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Teal,
                    unfocusedBorderColor = DarkSlate,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (tenants.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.People,
                    title = "No Tenants Found",
                    description = "Add a tenant to create leases and collect rent"
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(tenants, key = { it.customer.id }) { item ->
                        TenantListCard(item, onClick = { onCustomerClick(item.customer.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun TenantListCard(item: TenantListItem, onClick: () -> Unit) {
    val customer = item.customer
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = DarkSlate),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(customer.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(customer.mobile, color = Teal, fontSize = 14.sp)
                }
                when {
                    item.hasPendingDue -> DueBadge(
                        label = if (item.fineAmount > 0) "Overdue" else "Due",
                        color = if (item.fineAmount > 0) Red else Amber
                    )
                    item.upcomingRent > 0 -> DueBadge(label = "Upcoming", color = Amber)
                    item.hasActiveLease -> DueBadge(label = "Settled", color = Green)
                    else -> DueBadge(label = "No lease", color = TextMuted)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (item.hasActiveLease) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Home,
                        contentDescription = null,
                        tint = Teal,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            item.propertyLabel ?: "Assigned property",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (!item.propertyAddress.isNullOrBlank()) {
                            Text(
                                item.propertyAddress,
                                color = TextMuted,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Rent ${Formatters.currencyCompact(item.monthlyRent)}/mo" +
                        if (item.depositHeld > 0) {
                            " · Deposit ${Formatters.currencyCompact(item.depositHeld)} (held)"
                        } else {
                            ""
                        },
                    color = TextMuted,
                    fontSize = 12.sp
                )
                if (item.hasBillCharges) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        buildString {
                            if (item.electricityCharge > 0) {
                                append("EB ${Formatters.currencyCompact(item.electricityCharge)}")
                            }
                            if (item.waterCharge > 0) {
                                if (isNotEmpty()) append(" · ")
                                append("Water ${Formatters.currencyCompact(item.waterCharge)}")
                            }
                            if (item.maintenanceCharge > 0) {
                                if (isNotEmpty()) append(" · ")
                                append("Maint ${Formatters.currencyCompact(item.maintenanceCharge)}")
                            }
                            if (item.otherCharges > 0) {
                                if (isNotEmpty()) append(" · ")
                                append("Other ${Formatters.currencyCompact(item.otherCharges)}")
                            }
                            if (item.latestBillTotal > 0) {
                                if (isNotEmpty()) append(" · ")
                                append("Bill total ${Formatters.currencyCompact(item.latestBillTotal)}")
                            }
                        },
                        color = Teal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                Text(
                    "Not assigned to any property yet",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }

            if (item.hasPendingDue) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            (if (item.fineAmount > 0) Red else Amber).copy(alpha = 0.12f)
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (item.fineAmount > 0) Red else Amber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            buildString {
                                append(Formatters.currency(item.outstandingRent))
                                append(" rent")
                                if (item.unpaidMonths > 0) {
                                    append(" · ${item.unpaidMonths} month")
                                    if (item.unpaidMonths > 1) append("s")
                                }
                                if (item.unpaidUtilityCharges > 0) {
                                    append(" + ${Formatters.currency(item.unpaidUtilityCharges)} utilities")
                                }
                                if (item.fineAmount > 0) {
                                    append(" + ${Formatters.currency(item.fineAmount)} fine")
                                }
                            },
                            color = if (item.fineAmount > 0) Red else Amber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            "Total due ${Formatters.currency(item.totalDue)} · Deposit not included",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            } else if (item.upcomingRent > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    buildString {
                        append("Next rent ${Formatters.currency(item.upcomingRent)}")
                        if (item.utilityCharges > 0) {
                            append(" + utilities ${Formatters.currency(item.utilityCharges)}")
                            if (item.latestBillTotal > 0) {
                                append(" · Bill ${Formatters.currency(item.latestBillTotal)}")
                            }
                        }
                        append(" due at month end")
                    },
                    color = Amber,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun DueBadge(label: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(label, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

/** Kept for any call sites that still pass a bare [Customer]. */
@Composable
fun CustomerItem(customer: Customer, onClick: () -> Unit) {
    TenantListCard(
        item = TenantListItem(customer = customer),
        onClick = onClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDetailScreen(
    customerId: Long,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onAssignProperty: (Long) -> Unit,
    viewModel: CustomerViewModel = hiltViewModel()
) {
    val tenants by viewModel.tenantItems.collectAsStateWithLifecycle()
    val item = tenants.find { it.customer.id == customerId }
    val customer = item?.customer

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(customer?.name ?: "Details", color = Color.White) },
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
        if (customer == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading...", color = Color.White)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tenant Information", color = Teal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    HorizontalDivider(color = DarkNavy)
                    InfoRow("Mobile", customer.mobile)
                    if (customer.email.isNotBlank()) InfoRow("Email", customer.email)
                    if (customer.address.isNotBlank()) InfoRow("Address", customer.address)
                    if (customer.aadhaarNumber.isNotBlank()) InfoRow("Aadhaar", customer.aadhaarNumber)
                    if (customer.occupation.isNotBlank()) InfoRow("Occupation", customer.occupation)
                    if (customer.emergencyContact.isNotBlank()) InfoRow("Emergency Contact", customer.emergencyContact)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Assigned Property", color = Teal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    HorizontalDivider(color = DarkNavy)
                    if (item.hasActiveLease) {
                        InfoRow("Property", item.propertyLabel ?: "—")
                        if (!item.propertyAddress.isNullOrBlank()) {
                            InfoRow("Address", item.propertyAddress)
                        }
                        InfoRow("Monthly Rent", Formatters.currency(item.monthlyRent))
                        if (item.electricityCharge > 0) {
                            InfoRow("Electricity (EB)", Formatters.currency(item.electricityCharge))
                        }
                        if (item.waterCharge > 0) {
                            InfoRow("Water", Formatters.currency(item.waterCharge))
                        }
                        if (item.maintenanceCharge > 0) {
                            InfoRow("Maintenance", Formatters.currency(item.maintenanceCharge))
                        }
                        if (item.otherCharges > 0) {
                            InfoRow("Other Charges", Formatters.currency(item.otherCharges))
                        }
                        if (item.latestBillTotal > 0) {
                            InfoRow(
                                "Latest Bill Total",
                                Formatters.currency(item.latestBillTotal) +
                                    (item.latestBillingMonth?.let { " (${Formatters.monthKeyToLabel(it)})" } ?: "")
                            )
                        }
                        InfoRow("Security Deposit", Formatters.currency(item.depositHeld) + " (held)")
                        if (item.rentStartDate > 0) {
                            InfoRow("Lease Start", Formatters.date(item.rentStartDate))
                        }
                        if (item.dueDay > 0) {
                            InfoRow(
                                "Rent Due",
                                if (item.dueDay >= 28) "End of each month"
                                else "Day ${item.dueDay} of each month"
                            )
                        }
                    } else {
                        Text(
                            "No property assigned yet. Tap Assign below to create a lease.",
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            if (item.hasActiveLease) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSlate),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Rent & Bill Status", color = Teal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        HorizontalDivider(color = DarkNavy)
                        InfoRow(
                            "Outstanding Rent",
                            Formatters.currency(item.outstandingRent) +
                                if (item.unpaidMonths > 0) " (${item.unpaidMonths} month${if (item.unpaidMonths > 1) "s" else ""})" else ""
                        )
                        InfoRow("Unpaid Utilities (EB/Water/etc.)", Formatters.currency(item.unpaidUtilityCharges))
                        InfoRow("Late Fine", Formatters.currency(item.fineAmount))
                        InfoRow("Total Payable", Formatters.currency(item.totalDue))
                        if (item.upcomingRent > 0) {
                            InfoRow("Upcoming rent (not yet due)", Formatters.currency(item.upcomingRent))
                        }
                        if (item.utilityCharges > 0 && item.upcomingRent > 0) {
                            InfoRow("Utilities on current bill", Formatters.currency(item.utilityCharges))
                        }
                        Text(
                            "Total payable is unpaid rent + unpaid bill utilities + late fine. " +
                                "Security deposit is held separately and is not added here.",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            GradientButton(text = "Edit Tenant", onClick = { onEdit(customerId) }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { onAssignProperty(customerId) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = DarkSlate),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    if (item.hasActiveLease) "Change Lease / Assign Another" else "Assign to Property / Create Lease",
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = TextMuted, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(value, color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(2f))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCustomerScreen(
    customerId: Long?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: CustomerViewModel = hiltViewModel()
) {
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val existingCustomer = customers.find { it.id == customerId }
    val snackbarHostState = remember { SnackbarHostState() }

    var name by remember { mutableStateOf(existingCustomer?.name ?: "") }
    var mobile by remember { mutableStateOf(existingCustomer?.mobile ?: "") }
    var email by remember { mutableStateOf(existingCustomer?.email ?: "") }
    var address by remember { mutableStateOf(existingCustomer?.address ?: "") }
    var aadhaar by remember { mutableStateOf(existingCustomer?.aadhaarNumber ?: "") }
    var occupation by remember { mutableStateOf(existingCustomer?.occupation ?: "") }
    var emergency by remember { mutableStateOf(existingCustomer?.emergencyContact ?: "") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var mobileError by remember { mutableStateOf<String?>(null) }
    var emergencyError by remember { mutableStateOf<String?>(null) }
    var aadhaarError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(customerId) {
        viewModel.loadLogin(customerId)
    }

    LaunchedEffect(formState.existingUsername) {
        formState.existingUsername?.let { if (username.isBlank()) username = it }
    }

    LaunchedEffect(formState.savedSuccessfully) {
        if (formState.savedSuccessfully) onSaved()
    }

    LaunchedEffect(formState.message) {
        formState.message?.let {
            if (!formState.savedSuccessfully) {
                snackbarHostState.showSnackbar(it)
                viewModel.clearMessage()
            }
        }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = Teal,
        unfocusedBorderColor = DarkSlate,
        focusedLabelColor = Teal,
        cursorColor = Teal
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (customerId == null) "Add Tenant" else "Edit Tenant", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = DarkNavy
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Personal Details", color = Teal, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; nameError = null },
                label = { Text("Full Name *") },
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors,
                isError = nameError != null,
                supportingText = nameError?.let { error -> { Text(error, color = Color.Red) } }
            )
            OutlinedTextField(
                value = mobile,
                onValueChange = {
                    mobile = filterTenDigitMobile(it)
                    mobileError = null
                },
                label = { Text("Mobile Number *") },
                placeholder = { Text("10-digit mobile number") },
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                isError = mobileError != null,
                supportingText = mobileError?.let { error -> { Text(error, color = Color.Red) } }
            )
            OutlinedTextField(value = email, onValueChange = { email = it },
                label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth(), colors = textFieldColors)
            OutlinedTextField(value = address, onValueChange = { address = it },
                label = { Text("Residential Address") }, modifier = Modifier.fillMaxWidth(),
                minLines = 2, colors = textFieldColors)
            OutlinedTextField(
                value = aadhaar,
                onValueChange = {
                    aadhaar = filterAadhaar(it)
                    aadhaarError = null
                },
                label = { Text("Aadhaar / ID Number") },
                placeholder = { Text("Letters and numbers, 8–16 characters") },
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                singleLine = true,
                isError = aadhaarError != null,
                supportingText = aadhaarError?.let { error -> { Text(error, color = Color.Red) } }
            )
            OutlinedTextField(value = occupation, onValueChange = { occupation = it },
                label = { Text("Occupation") }, modifier = Modifier.fillMaxWidth(), colors = textFieldColors)
            OutlinedTextField(
                value = emergency,
                onValueChange = {
                    emergency = filterTenDigitMobile(it)
                    emergencyError = null
                },
                label = { Text("Emergency Contact") },
                placeholder = { Text("10-digit mobile number") },
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                isError = emergencyError != null,
                supportingText = emergencyError?.let { error -> { Text(error, color = Color.Red) } }
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text("Login Credentials (optional)", color = Teal, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(
                when {
                    customerId == null ->
                        "Optional. Leave blank to create the tenant without app login. You can add credentials later."
                    formState.hasLogin ->
                        "Leave the password blank to keep the current password. Clear both fields only if you do not want to change the login."
                    else ->
                        "Optional. Set a username and password if this tenant should sign in to the app."
                },
                color = TextMuted,
                fontSize = 12.sp
            )
            OutlinedTextField(
                value = username,
                onValueChange = { username = it.trim() },
                label = { Text("Username") },
                placeholder = { Text("Optional") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = textFieldColors
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = {
                    Text(if (formState.hasLogin) "New Password" else "Password")
                },
                placeholder = { Text(if (formState.hasLogin) "Leave blank to keep current" else "Optional · at least 6 characters") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = if (showPassword) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (showPassword) "Hide password" else "Show password",
                            tint = TextMuted
                        )
                    }
                },
                colors = textFieldColors
            )

            Spacer(modifier = Modifier.height(8.dp))
            GradientButton(
                text = when {
                    formState.isSaving -> "Saving…"
                    customerId == null -> "Create Tenant"
                    else -> "Save Changes"
                },
                enabled = !formState.isSaving,
                onClick = {
                    nameError = if (name.isBlank()) "Full name is required" else null
                    mobileError = if (!isValidTenDigitMobile(mobile)) "Enter a valid 10-digit mobile number" else null
                    emergencyError = if (emergency.isNotBlank() && !isValidTenDigitMobile(emergency)) {
                        "Enter a valid 10-digit mobile number"
                    } else {
                        null
                    }
                    aadhaarError = if (aadhaar.isNotBlank() && !isValidAadhaar(aadhaar)) {
                        "Enter 8–16 letters or numbers"
                    } else {
                        null
                    }
                    if (nameError != null || mobileError != null ||
                        emergencyError != null || aadhaarError != null
                    ) {
                        return@GradientButton
                    }

                    val cust = Customer(
                        id = customerId ?: 0,
                        name = name.trim(), mobile = mobile, email = email.trim(),
                        address = address.trim(), aadhaarNumber = aadhaar,
                        occupation = occupation.trim(), emergencyContact = emergency
                    )
                    if (customerId == null) {
                        viewModel.addCustomer(cust, username, password)
                    } else {
                        viewModel.updateCustomer(cust, username, password)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
