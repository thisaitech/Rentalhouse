package com.example.rentalhub.ui.customer.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.theme.*
import com.example.rentalhub.ui.components.GradientButton
import com.example.rentalhub.ui.components.StatCard
import com.example.rentalhub.ui.components.StatusBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDashboardScreen(
    userId: Long,
    viewModel: CustomerDashboardViewModel = hiltViewModel(),
    onPayNow: () -> Unit,
    onViewUtilities: () -> Unit
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(userId) {
        viewModel.loadCustomerData(userId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Rental", color = Teal, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { /* Profile */ }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        containerColor = DarkNavy
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Teal)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            item {
                Text(
                    text = "Hello, ${uiState.customer?.name ?: "Customer"}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                )
            }

            uiState.property?.let { property ->
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(text = "Active", color = Green)
                                Text(text = property.type.toString(), color = TextMuted, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(text = property.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text(text = property.address, fontSize = 14.sp, color = TextSecondary)
                        }
                    }
                }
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
                            title = "Monthly Rent",
                            value = "₹${uiState.monthlyRent}",
                            icon = Icons.Default.Home,
                            gradientColors = listOf(TealLight, Teal)
                        )
                    }
                    item {
                        StatCard(
                            title = "Due Date",
                            value = "${uiState.dueDay}",
                            icon = Icons.Default.CalendarMonth,
                            gradientColors = listOf(BlueLight, Blue)
                        )
                    }
                    item {
                        StatCard(
                            title = "Outstanding",
                            value = "₹${uiState.outstandingAmount}",
                            icon = Icons.Default.Warning,
                            gradientColors = if (uiState.outstandingAmount > 0) listOf(AmberLight, Amber) else listOf(GreenLight, Green)
                        )
                    }
                    item {
                        StatCard(
                            title = "Fine",
                            value = "₹${uiState.fineAmount}",
                            icon = Icons.Default.Warning,
                            gradientColors = if (uiState.fineAmount > 0) listOf(RedLight, Red) else listOf(GreenLight, Green)
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Total Payable", color = TextSecondary, fontSize = 16.sp)
                        Text(
                            "₹${uiState.totalPayable}",
                            color = TextPrimary,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        GradientButton(
                            text = "Pay Now",
                            onClick = onPayNow,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
