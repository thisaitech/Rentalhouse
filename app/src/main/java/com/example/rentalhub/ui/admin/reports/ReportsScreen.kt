package com.example.rentalhub.ui.admin.reports

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.rentalhub.theme.*
import com.example.rentalhub.ui.components.StatCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: ReportsViewModel = hiltViewModel()
) {
    val totalCollections by viewModel.totalCollections.collectAsState()
    val totalFineCollections by viewModel.totalFineCollections.collectAsState()
    val totalProperties by viewModel.totalProperties.collectAsState()
    val occupiedCount by viewModel.occupiedCount.collectAsState()
    val vacantCount by viewModel.vacantCount.collectAsState()
    val totalHouses by viewModel.totalHouses.collectAsState()
    val totalShops by viewModel.totalShops.collectAsState()
    val activeLeases by viewModel.activeLeases.collectAsState()
    val totalPayments by viewModel.totalPayments.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reports & Analytics", color = TextPrimary, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        containerColor = DarkNavy
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Collections Section
            Text("Financial Overview", color = Teal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard(
                    title = "Total Collections",
                    value = "₹${String.format("%.0f", totalCollections)}",
                    icon = Icons.Default.CurrencyRupee,
                    gradientColors = listOf(TealLight, Teal),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Fine Collections",
                    value = "₹${String.format("%.0f", totalFineCollections)}",
                    icon = Icons.Default.Warning,
                    gradientColors = listOf(AmberLight, Amber),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard(
                    title = "Total Payments",
                    value = "$totalPayments",
                    icon = Icons.Default.Receipt,
                    gradientColors = listOf(BlueLight, Blue),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Active Leases",
                    value = "$activeLeases",
                    icon = Icons.Default.Description,
                    gradientColors = listOf(PurpleLight, Purple),
                    modifier = Modifier.weight(1f)
                )
            }

            // Property Section
            Text("Property Overview", color = Teal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard(
                    title = "Total Properties",
                    value = "$totalProperties",
                    icon = Icons.Default.LocationCity,
                    gradientColors = listOf(BlueLight, Blue),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Occupied",
                    value = "$occupiedCount",
                    icon = Icons.Default.Home,
                    gradientColors = listOf(TealLight, Teal),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard(
                    title = "Vacant",
                    value = "$vacantCount",
                    icon = Icons.Default.HomeWork,
                    gradientColors = listOf(PurpleLight, Purple),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Occupancy Rate",
                    value = if (totalProperties > 0) "${(occupiedCount * 100 / totalProperties)}%" else "0%",
                    icon = Icons.Default.Percent,
                    gradientColors = listOf(AmberLight, Amber),
                    modifier = Modifier.weight(1f)
                )
            }

            // Property Type Section
            Text("Property Types", color = Teal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard(
                    title = "Houses",
                    value = "$totalHouses",
                    icon = Icons.Default.House,
                    gradientColors = listOf(TealLight, TealDark),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Shops",
                    value = "$totalShops",
                    icon = Icons.Default.Store,
                    gradientColors = listOf(PurpleLight, Purple),
                    modifier = Modifier.weight(1f)
                )
            }

            // Summary Card
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Summary", color = Teal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    ReportRow("Total Revenue", "₹${String.format("%.2f", totalCollections)}")
                    ReportRow("Fine Revenue", "₹${String.format("%.2f", totalFineCollections)}")
                    ReportRow("Total Revenue (incl. fines)", "₹${String.format("%.2f", totalCollections + totalFineCollections)}")
                    HorizontalDivider(color = DarkNavy, modifier = Modifier.padding(vertical = 8.dp))
                    ReportRow("Properties", "$totalProperties")
                    ReportRow("Houses / Shops", "$totalHouses / $totalShops")
                    ReportRow("Occupied / Vacant", "$occupiedCount / $vacantCount")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ReportRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextMuted, fontSize = 14.sp)
        Text(value, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}
