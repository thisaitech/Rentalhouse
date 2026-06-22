package com.example.rentalhub.ui.admin.payment

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentMethod
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.theme.DarkNavy
import com.example.rentalhub.theme.Teal
import com.example.rentalhub.ui.components.GradientButton
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPaymentScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: PaymentViewModel = hiltViewModel()
) {
    val activeMappings by viewModel.activeMappings.collectAsStateWithLifecycle()

    var selectedMappingId by remember { mutableStateOf<Long?>(null) }
    var rentAmount by remember { mutableStateOf("") }
    var fineAmount by remember { mutableStateOf("0.0") }
    var rentMonth by remember { mutableStateOf("") } // e.g., "June 2026"
    var paymentMethod by remember { mutableStateOf(PaymentMethod.CASH.name) }
    
    var mappingExpanded by remember { mutableStateOf(false) }
    var methodExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Record Payment", color = Color.White) },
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
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            // Select Lease Dropdown
            val selectedMappingText = activeMappings.find { it.id == selectedMappingId }?.let { "${it.customerName} - ${it.propertyName}" } ?: "Select Tenant/Property"
            
            ExposedDropdownMenuBox(
                expanded = mappingExpanded,
                onExpandedChange = { mappingExpanded = !mappingExpanded }
            ) {
                OutlinedTextField(
                    value = selectedMappingText,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select Lease") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = mappingExpanded) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = mappingExpanded,
                    onDismissRequest = { mappingExpanded = false }
                ) {
                    activeMappings.forEach { mapping ->
                        DropdownMenuItem(
                            text = { Text("${mapping.customerName} - ${mapping.propertyName}") },
                            onClick = {
                                selectedMappingId = mapping.id
                                rentAmount = mapping.monthlyRent.toString()
                                mappingExpanded = false
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = rentMonth, onValueChange = { rentMonth = it },
                label = { Text("Rent Month (e.g. Jun 2026)") }, modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = rentAmount, onValueChange = { rentAmount = it },
                label = { Text("Rent Amount") }, modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = fineAmount, onValueChange = { fineAmount = it },
                label = { Text("Fine Amount") }, modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Payment Method Dropdown
            val methods = listOf(PaymentMethod.CASH.name, PaymentMethod.UPI.name, PaymentMethod.BANK_TRANSFER.name)
            
            ExposedDropdownMenuBox(
                expanded = methodExpanded,
                onExpandedChange = { methodExpanded = !methodExpanded }
            ) {
                OutlinedTextField(
                    value = paymentMethod,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Payment Method") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = methodExpanded) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = methodExpanded,
                    onDismissRequest = { methodExpanded = false }
                ) {
                    methods.forEach { method ->
                        DropdownMenuItem(
                            text = { Text(method) },
                            onClick = {
                                paymentMethod = method
                                methodExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            
            GradientButton(
                text = "Save Payment",
                onClick = {
                    if (selectedMappingId != null && rentAmount.isNotBlank() && rentMonth.isNotBlank()) {
                        val rent = rentAmount.toDoubleOrNull() ?: 0.0
                        val fine = fineAmount.toDoubleOrNull() ?: 0.0
                        val payment = Payment(
                            transactionId = "TXN-${UUID.randomUUID().toString().substring(0, 8).uppercase()}",
                            rentalMappingId = selectedMappingId!!,
                            paymentDate = System.currentTimeMillis(),
                            rentMonth = rentMonth,
                            rentAmount = rent,
                            fineAmount = fine,
                            totalPaid = rent + fine,
                            paymentMethod = PaymentMethod.valueOf(paymentMethod),
                            status = PaymentStatus.SUCCESS
                        )
                        viewModel.recordPayment(payment)
                        onSaved()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
