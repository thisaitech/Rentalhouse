package com.example.rentalhub.ui.admin.utility

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.domain.model.EbUtility
import com.example.rentalhub.domain.model.WaterUtility
import com.example.rentalhub.theme.DarkNavy
import com.example.rentalhub.ui.components.AppBackTopBar
import com.example.rentalhub.ui.components.AppTextFieldShape
import com.example.rentalhub.ui.components.GradientButton
import com.example.rentalhub.ui.components.appTextFieldColors
import com.example.rentalhub.ui.theme.UiDimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddUtilityScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: UtilityViewModel = hiltViewModel()
) {
    val properties by viewModel.properties.collectAsStateWithLifecycle()
    val fieldColors = appTextFieldColors()

    var selectedPropertyId by remember { mutableStateOf<Long?>(null) }
    var utilityType by remember { mutableStateOf("Electricity (EB)") }
    var consumerName by remember { mutableStateOf("") }
    var connectionNumber by remember { mutableStateOf("") }

    var propertyExpanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppBackTopBar(title = "Add Utility", onBack = onBack)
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
            val selectedPropertyText = properties.find { it.id == selectedPropertyId }?.name ?: "Select Property"

            ExposedDropdownMenuBox(
                expanded = propertyExpanded,
                onExpandedChange = { propertyExpanded = !propertyExpanded }
            ) {
                OutlinedTextField(
                    value = selectedPropertyText,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select Property") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = propertyExpanded) },
                    colors = fieldColors,
                    shape = AppTextFieldShape,
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = propertyExpanded,
                    onDismissRequest = { propertyExpanded = false }
                ) {
                    properties.forEach { property ->
                        DropdownMenuItem(
                            text = { Text("${property.name} (${property.type.name})") },
                            onClick = {
                                selectedPropertyId = property.id
                                propertyExpanded = false
                            }
                        )
                    }
                }
            }

            val types = listOf("Electricity (EB)", "Water")
            ExposedDropdownMenuBox(
                expanded = typeExpanded,
                onExpandedChange = { typeExpanded = !typeExpanded }
            ) {
                OutlinedTextField(
                    value = utilityType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Utility Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                    colors = fieldColors,
                    shape = AppTextFieldShape,
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = typeExpanded,
                    onDismissRequest = { typeExpanded = false }
                ) {
                    types.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type) },
                            onClick = {
                                utilityType = type
                                typeExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = consumerName,
                onValueChange = { consumerName = it },
                label = { Text("Consumer Name") },
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors,
                shape = AppTextFieldShape
            )

            OutlinedTextField(
                value = connectionNumber,
                onValueChange = { connectionNumber = it },
                label = { Text(if (utilityType == "Water") "Water Connection No." else "EB Service No.") },
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors,
                shape = AppTextFieldShape
            )

            Spacer(modifier = Modifier.height(8.dp))

            GradientButton(
                text = "Save Utility",
                onClick = {
                    if (selectedPropertyId != null && consumerName.isNotBlank() && connectionNumber.isNotBlank()) {
                        if (utilityType == "Water") {
                            viewModel.addWaterUtility(
                                WaterUtility(
                                    propertyIdRef = selectedPropertyId!!,
                                    consumerName = consumerName,
                                    waterConnectionNumber = connectionNumber
                                )
                            )
                        } else {
                            viewModel.addEbUtility(
                                EbUtility(
                                    propertyIdRef = selectedPropertyId!!,
                                    consumerName = consumerName,
                                    ebServiceNumber = connectionNumber
                                )
                            )
                        }
                        onSaved()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
