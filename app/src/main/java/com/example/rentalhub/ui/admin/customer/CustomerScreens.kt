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
import com.example.rentalhub.theme.DarkNavy
import com.example.rentalhub.theme.DarkSlate
import com.example.rentalhub.theme.Teal
import com.example.rentalhub.theme.TextMuted
import com.example.rentalhub.theme.TextPrimary
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.People
import com.example.rentalhub.ui.components.EmptyStateView
import com.example.rentalhub.ui.components.GradientButton
import com.example.rentalhub.ui.util.filterTenDigitMobile
import com.example.rentalhub.ui.util.filterTwelveDigitAadhaar
import com.example.rentalhub.ui.util.isValidTenDigitMobile
import com.example.rentalhub.ui.util.isValidTwelveDigitAadhaar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerListScreen(
    onCustomerClick: (Long) -> Unit,
    onAddCustomer: () -> Unit,
    viewModel: CustomerViewModel = hiltViewModel()
) {
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tenants", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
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
                placeholder = { Text("Search tenants...") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Teal,
                    unfocusedBorderColor = DarkSlate,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (customers.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.People,
                    title = "No Tenants Found",
                    description = "Add a tenant to create leases and collect rent"
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(customers) { customer ->
                        CustomerItem(customer, onClick = { onCustomerClick(customer.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerItem(customer: Customer, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = DarkSlate),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(customer.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(customer.mobile, color = Teal, fontSize = 14.sp)
                if (customer.email.isNotBlank()) {
                    Text(customer.email, color = TextMuted, fontSize = 12.sp)
                }
            }
        }
    }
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
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val customer = customers.find { it.id == customerId }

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
            Spacer(modifier = Modifier.height(24.dp))
            GradientButton(text = "Edit Tenant", onClick = { onEdit(customerId) }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { onAssignProperty(customerId) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = DarkSlate),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Assign to Property / Create Lease", color = Color.White)
            }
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
    val existingCustomer = customers.find { it.id == customerId }

    var name by remember { mutableStateOf(existingCustomer?.name ?: "") }
    var mobile by remember { mutableStateOf(existingCustomer?.mobile ?: "") }
    var email by remember { mutableStateOf(existingCustomer?.email ?: "") }
    var address by remember { mutableStateOf(existingCustomer?.address ?: "") }
    var aadhaar by remember { mutableStateOf(existingCustomer?.aadhaarNumber ?: "") }
    var occupation by remember { mutableStateOf(existingCustomer?.occupation ?: "") }
    var emergency by remember { mutableStateOf(existingCustomer?.emergencyContact ?: "") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mobileError by remember { mutableStateOf<String?>(null) }
    var emergencyError by remember { mutableStateOf<String?>(null) }
    var aadhaarError by remember { mutableStateOf<String?>(null) }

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
            OutlinedTextField(value = name, onValueChange = { name = it },
                label = { Text("Full Name *") }, modifier = Modifier.fillMaxWidth(), colors = textFieldColors)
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
                    aadhaar = filterTwelveDigitAadhaar(it)
                    aadhaarError = null
                },
                label = { Text("Aadhaar Number") },
                placeholder = { Text("12-digit Aadhaar number") },
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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

            if (customerId == null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Login Credentials", color = Teal, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                OutlinedTextField(value = username, onValueChange = { username = it },
                    label = { Text("Username *") }, modifier = Modifier.fillMaxWidth(), colors = textFieldColors)
                OutlinedTextField(value = password, onValueChange = { password = it },
                    label = { Text("Password *") }, modifier = Modifier.fillMaxWidth(), colors = textFieldColors)
            }

            Spacer(modifier = Modifier.height(8.dp))
            GradientButton(
                text = if (customerId == null) "Create Tenant" else "Save Changes",
                onClick = {
                    if (!isValidTenDigitMobile(mobile)) {
                        mobileError = "Enter a valid 10-digit mobile number"
                        return@GradientButton
                    }
                    if (emergency.isNotBlank() && !isValidTenDigitMobile(emergency)) {
                        emergencyError = "Enter a valid 10-digit mobile number"
                        return@GradientButton
                    }
                    if (aadhaar.isNotBlank() && !isValidTwelveDigitAadhaar(aadhaar)) {
                        aadhaarError = "Enter a valid 12-digit Aadhaar number"
                        return@GradientButton
                    }
                    if (name.isNotBlank()) {
                        val cust = Customer(
                            id = customerId ?: 0,
                            name = name, mobile = mobile, email = email,
                            address = address, aadhaarNumber = aadhaar,
                            occupation = occupation, emergencyContact = emergency
                        )
                        if (customerId == null) viewModel.addCustomer(cust, username, password)
                        else viewModel.updateCustomer(cust)
                        onSaved()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
