package com.example.rentalhub.ui.admin.payment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentMethod
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.theme.DarkNavy
import com.example.rentalhub.ui.components.AppBackTopBar
import com.example.rentalhub.ui.components.AppTextFieldShape
import com.example.rentalhub.ui.components.GradientButton
import com.example.rentalhub.ui.components.appTextFieldColors
import com.example.rentalhub.ui.theme.UiDimens
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPaymentScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: PaymentViewModel = hiltViewModel()
) {
    val activeMappings by viewModel.activeMappings.collectAsStateWithLifecycle()
    val fieldColors = appTextFieldColors()

    var selectedMappingId by remember { mutableStateOf<Long?>(null) }
    var rentAmount by remember { mutableStateOf("") }
    var fineAmount by remember { mutableStateOf("0.0") }
    var rentMonth by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.CASH.name) }

    var mappingExpanded by remember { mutableStateOf(false) }
    var methodExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppBackTopBar(title = "Record Payment", onBack = onBack)
        },
        containerColor = DarkNavy
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = UiDimens.screenHorizontal, vertical = UiDimens.screenVertical)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(UiDimens.itemSpacing)
        ) {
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
                    colors = fieldColors,
                    shape = AppTextFieldShape,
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

            OutlinedTextField(
                value = rentMonth,
                onValueChange = { rentMonth = it },
                label = { Text("Rent Month (e.g. Jun 2026)") },
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors,
                shape = AppTextFieldShape
            )

            OutlinedTextField(
                value = rentAmount,
                onValueChange = { rentAmount = it },
                label = { Text("Rent Amount") },
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors,
                shape = AppTextFieldShape
            )

            OutlinedTextField(
                value = fineAmount,
                onValueChange = { fineAmount = it },
                label = { Text("Fine Amount") },
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors,
                shape = AppTextFieldShape
            )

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
                    colors = fieldColors,
                    shape = AppTextFieldShape,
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

            Spacer(modifier = Modifier.height(8.dp))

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
