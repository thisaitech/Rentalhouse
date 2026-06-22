package com.example.rentalhub.ui.admin.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.theme.*
import com.example.rentalhub.ui.components.PaymentCard
import com.example.rentalhub.ui.components.StatCard
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: AdminDashboardViewModel = hiltViewModel(),
    onPropertyClick: (Long) -> Unit,
    onAddProperty: () -> Unit,
    onAddTenant: () -> Unit,
    onManageLeases: () -> Unit,
    onPaymentClick: (Long) -> Unit,
    onViewAllPayments: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val currentDate = dateFormat.format(Date())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("RentalHub", color = Teal, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { /* Notifications */ }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = TextPrimary)
                    }
                    IconButton(onClick = { /* Profile */ }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        containerColor = DarkNavy
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            item {
                Text(
                    text = "Welcome back, Admin",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
                Text(
                    text = currentDate,
                    fontSize = 14.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }

            item {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    userScrollEnabled = false
                ) {
                    item {
                        StatCard(
                            title = "Total Properties",
                            value = "${uiState.stats.totalProperties}",
                            icon = Icons.Default.LocationCity,
                            gradientColors = listOf(BlueLight, Blue)
                        )
                    }
                    item {
                        StatCard(
                            title = "Occupied",
                            value = "${uiState.stats.occupied}",
                            icon = Icons.Default.Home,
                            gradientColors = listOf(TealLight, Teal)
                        )
                    }
                    item {
                        StatCard(
                            title = "Vacant",
                            value = "${uiState.stats.vacant}",
                            icon = Icons.Default.HomeWork,
                            gradientColors = listOf(PurpleLight, Purple)
                        )
                    }
                    item {
                        StatCard(
                            title = "Collections",
                            value = "₹${uiState.stats.monthlyCollections}",
                            icon = Icons.Default.CurrencyRupee,
                            gradientColors = listOf(AmberLight, Amber)
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    QuickActionButton(icon = Icons.Default.AddHome, label = "Property", onClick = onAddProperty)
                    QuickActionButton(icon = Icons.Default.PersonAdd, label = "Tenant", onClick = onAddTenant)
                    QuickActionButton(icon = Icons.Default.Description, label = "Lease", onClick = onManageLeases)
                    QuickActionButton(icon = Icons.Default.Receipt, label = "Payment", onClick = onViewAllPayments)
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Payments",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    TextButton(onClick = onViewAllPayments) {
                        Text("View All", color = Teal)
                    }
                }
            }

            items(uiState.recentPaymentDisplays) { display ->
                PaymentCard(
                    tenantName = "${display.tenantName} – ${display.propertyName}",
                    amount = display.payment.totalPaid,
                    paymentDate = display.payment.paymentDate,
                    status = display.payment.status.name,
                    rentMonth = display.payment.rentMonth,
                    onClick = { onPaymentClick(display.payment.id) },
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
            
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun QuickActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Button(
            onClick = onClick,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = SurfaceCard),
            modifier = Modifier.size(64.dp)
        ) {
            Icon(icon, contentDescription = label, tint = Teal)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = label, fontSize = 12.sp, color = TextSecondary)
    }
}
