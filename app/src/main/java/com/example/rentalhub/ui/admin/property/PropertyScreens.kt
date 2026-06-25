package com.example.rentalhub.ui.admin.property

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.domain.model.Property
import com.example.rentalhub.domain.model.PropertyStatus
import com.example.rentalhub.domain.model.PropertyType
import com.example.rentalhub.theme.DarkNavy
import com.example.rentalhub.theme.DarkSlate
import com.example.rentalhub.theme.Teal
import androidx.compose.material.icons.filled.HomeWork
import com.example.rentalhub.ui.components.EmptyStateView
import com.example.rentalhub.ui.components.GradientButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertyListScreen(
    onPropertyClick: (Long) -> Unit,
    onAddProperty: () -> Unit,
    viewModel: PropertyViewModel = hiltViewModel()
) {
    val properties by viewModel.properties.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedType by viewModel.selectedType.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Properties", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddProperty, containerColor = Teal) {
                Icon(Icons.Default.Add, contentDescription = "Add Property", tint = Color.White)
            }
        },
        containerColor = DarkNavy
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search properties...") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Teal,
                    unfocusedBorderColor = DarkSlate,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            val types = listOf("All") + PropertyType.values().map { it.name }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(types) { type ->
                    val isSelected = selectedType == type || (selectedType == null && type == "All")
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) Teal else DarkSlate)
                            .clickable { viewModel.updateSelectedType(if (type == "All") null else type) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(type, color = Color.White)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (properties.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.HomeWork,
                    title = "No Properties Found",
                    description = "Add your first property to start managing rentals"
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(properties) { property ->
                        PropertyItem(property, onClick = { onPropertyClick(property.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun PropertyItem(property: Property, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = DarkSlate),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = property.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    property.status.name,
                    color = when(property.status) {
                        PropertyStatus.VACANT -> Teal
                        PropertyStatus.OCCUPIED -> Color.Green
                        PropertyStatus.MAINTENANCE -> Color.Red
                    },
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(property.address, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Text("₹${property.monthlyRent}/month", color = Teal, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertyDetailScreen(
    propertyId: Long,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onAssignTenant: (Long) -> Unit,
    onManageUtilities: () -> Unit,
    viewModel: PropertyViewModel = hiltViewModel()
) {
    val properties by viewModel.properties.collectAsStateWithLifecycle()
    val property = properties.find { it.id == propertyId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(property?.name ?: "Details", color = Color.White) },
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
        if (property == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading...", color = Color.White)
            }
            return@Scaffold
        }

        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSlate)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Type: ${property.type.name}", color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Address: ${property.address}", color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Status: ${property.status.name}", color = Teal)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Monthly Rent: ₹${property.monthlyRent}", color = Color.White)
                    Text("Security Deposit: ₹${property.securityDeposit}", color = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            GradientButton(text = "Edit Property", onClick = { onEdit(propertyId) }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { onAssignTenant(propertyId) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = DarkSlate)
            ) {
                Text("Assign to Tenant", color = Color.White)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onManageUtilities,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = DarkSlate)
            ) {
                Text("Manage Utilities", color = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPropertyScreen(
    propertyId: Long?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: PropertyViewModel = hiltViewModel()
) {
    val properties by viewModel.properties.collectAsStateWithLifecycle()
    val existingProperty = properties.find { it.id == propertyId }

    var name by remember { mutableStateOf(existingProperty?.name ?: "") }
    var address by remember { mutableStateOf(existingProperty?.address ?: "") }
    var type by remember { mutableStateOf(existingProperty?.type?.name ?: PropertyType.HOUSE.name) }
    var rent by remember { mutableStateOf(existingProperty?.monthlyRent?.toString() ?: "") }
    var deposit by remember { mutableStateOf(existingProperty?.securityDeposit?.toString() ?: "") }
    var status by remember { mutableStateOf(existingProperty?.status?.name ?: PropertyStatus.VACANT.name) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (propertyId == null) "Add Property" else "Edit Property", color = Color.White) },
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
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Property Name") }, modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = address, onValueChange = { address = it },
                label = { Text("Address") }, modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            var typeExpanded by remember { mutableStateOf(false) }
            val typeOptions = listOf(PropertyType.HOUSE.name, PropertyType.SHOP.name)
            
            ExposedDropdownMenuBox(
                expanded = typeExpanded,
                onExpandedChange = { typeExpanded = !typeExpanded }
            ) {
                OutlinedTextField(
                    value = type,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Property Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = typeExpanded,
                    onDismissRequest = { typeExpanded = false }
                ) {
                    typeOptions.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                type = selectionOption
                                typeExpanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = rent, onValueChange = { rent = it },
                label = { Text("Monthly Rent") }, modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = deposit, onValueChange = { deposit = it },
                label = { Text("Security Deposit") }, modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )
            Spacer(modifier = Modifier.height(24.dp))
            GradientButton(
                text = "Save Property",
                onClick = {
                    val prop = Property(
                        id = propertyId ?: 0,
                        propertyId = existingProperty?.propertyId ?: "PROP-${System.currentTimeMillis()}",
                        name = name,
                        address = address,
                        type = PropertyType.valueOf(type),
                        monthlyRent = rent.toDoubleOrNull() ?: 0.0,
                        securityDeposit = deposit.toDoubleOrNull() ?: 0.0,
                        status = PropertyStatus.valueOf(status)
                    )
                    if (propertyId == null) viewModel.addProperty(prop) else viewModel.updateProperty(prop)
                    onSaved()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
