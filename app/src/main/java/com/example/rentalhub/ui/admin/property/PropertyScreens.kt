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
    initialStatusFilter: String = "ALL",
    initialTypeFilter: String = "ALL",
    viewModel: PropertyViewModel = hiltViewModel()
) {
    val properties by viewModel.properties.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedType by viewModel.selectedType.collectAsStateWithLifecycle()
    val selectedStatus by viewModel.selectedStatus.collectAsStateWithLifecycle()

    LaunchedEffect(initialStatusFilter, initialTypeFilter) {
        if (initialStatusFilter == "ALL" && initialTypeFilter == "ALL") {
            viewModel.resetFilters()
        } else {
            viewModel.updateSelectedStatus(initialStatusFilter.takeIf { it != "ALL" })
            viewModel.updateSelectedType(initialTypeFilter.takeIf { it != "ALL" })
        }
    }

    val screenTitle = when {
        selectedType != null && selectedType != "All" && selectedStatus != null -> {
            val typeLabel = PropertyType.valueOf(selectedType!!).displayName()
            val statusLabel = PropertyStatus.valueOf(selectedStatus!!).name.lowercase()
                .replaceFirstChar { it.uppercase() }
            "$statusLabel $typeLabel${if (typeLabel.endsWith("s", ignoreCase = true)) "" else "s"}"
        }
        selectedType != null && selectedType != "All" -> {
            PropertyType.valueOf(selectedType!!).displayName() + " Properties"
        }
        selectedStatus == PropertyStatus.OCCUPIED.name -> "Occupied Properties"
        selectedStatus == PropertyStatus.VACANT.name -> "Vacant Properties"
        selectedStatus == PropertyStatus.MAINTENANCE.name -> "Under Maintenance"
        else -> "All Properties"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(screenTitle, color = Color.White) },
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

            val statuses = listOf("All") + PropertyStatus.values().map { it.name }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(statuses) { status ->
                    val isSelected = selectedStatus == status || (selectedStatus == null && status == "All")
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) Teal else DarkSlate)
                            .clickable { viewModel.updateSelectedStatus(if (status == "All") null else status) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(status, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            val types = listOf("All") + PropertyType.entries.map { it.name }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(types) { type ->
                    val isSelected = selectedType == type || (selectedType == null && type == "All")
                    val label = if (type == "All") "All" else PropertyType.valueOf(type).displayName()
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) Teal else DarkSlate)
                            .clickable { viewModel.updateSelectedType(if (type == "All") null else type) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(label, color = Color.White)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (properties.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.HomeWork,
                    modifier = Modifier.weight(1f),
                    title = when {
                        selectedType != null && selectedType != "All" && selectedStatus != null -> {
                            val typeLabel = PropertyType.valueOf(selectedType!!).displayName()
                            "No ${selectedStatus!!.lowercase()} $typeLabel${if (typeLabel.endsWith("s", ignoreCase = true)) "" else "s"}"
                        }
                        selectedType != null && selectedType != "All" -> {
                            "No ${PropertyType.valueOf(selectedType!!).displayName()} Properties"
                        }
                        selectedStatus == PropertyStatus.OCCUPIED.name -> "No Occupied Properties"
                        selectedStatus == PropertyStatus.VACANT.name -> "No Vacant Properties"
                        selectedStatus == PropertyStatus.MAINTENANCE.name -> "No Properties Under Maintenance"
                        else -> "No Properties Found"
                    },
                    description = when {
                        selectedType != null && selectedType != "All" && selectedStatus != null ->
                            "No properties match the selected type and status."
                        selectedType != null && selectedType != "All" ->
                            "No properties of this type. Add a property or change the filter."
                        selectedStatus == PropertyStatus.OCCUPIED.name -> "No properties are currently occupied"
                        selectedStatus == PropertyStatus.VACANT.name -> "No vacant properties available"
                        selectedStatus == PropertyStatus.MAINTENANCE.name -> "No properties are under maintenance"
                        else -> "Add your first property to start managing rentals"
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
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
            Spacer(modifier = Modifier.height(4.dp))
            Text(property.type.displayName(), color = Color.Gray, style = MaterialTheme.typography.labelMedium)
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
    LaunchedEffect(propertyId) {
        viewModel.loadPropertyDetail(propertyId)
    }
    val property by viewModel.detailProperty.collectAsStateWithLifecycle()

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

        val currentProperty = checkNotNull(property)

        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSlate)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Type: ${currentProperty.type.displayName()}", color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Address: ${currentProperty.address}", color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Status: ${currentProperty.status.name}", color = when (currentProperty.status) {
                        PropertyStatus.VACANT -> Teal
                        PropertyStatus.OCCUPIED -> Color.Green
                        PropertyStatus.MAINTENANCE -> Color.Red
                    }, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Monthly Rent: ₹${currentProperty.monthlyRent}", color = Color.White)
                    Text("Security Deposit: ₹${currentProperty.securityDeposit}", color = Color.White)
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
    prefillType: String = PropertyType.HOUSE.name,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: PropertyViewModel = hiltViewModel()
) {
    LaunchedEffect(propertyId) {
        if (propertyId != null) viewModel.loadPropertyDetail(propertyId)
        else viewModel.clearPropertyDetail()
    }
    val existingProperty by viewModel.detailProperty.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(PropertyType.HOUSE.name) }
    var rent by remember { mutableStateOf("") }
    var deposit by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(PropertyStatus.VACANT.name) }

    LaunchedEffect(prefillType, propertyId) {
        if (propertyId == null) {
            type = prefillType
        }
    }

    LaunchedEffect(existingProperty, propertyId) {
        if (propertyId == null) return@LaunchedEffect
        existingProperty?.let { prop ->
            name = prop.name
            address = prop.address
            type = prop.type.name
            rent = prop.monthlyRent.toString()
            deposit = prop.securityDeposit.toString()
            status = prop.status.name
        }
    }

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

            Text("Property Type", color = Color.Gray, style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PropertyType.entries) { propertyType ->
                    val isSelected = type == propertyType.name
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) Teal else DarkSlate)
                            .clickable { type = propertyType.name }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(propertyType.displayName(), color = Color.White)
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
