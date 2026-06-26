package com.example.rentalhub.ui.admin.reports

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.rentalhub.domain.model.PropertyType
import com.example.rentalhub.theme.*
import com.example.rentalhub.ui.components.AppBackTopBar
import com.example.rentalhub.ui.components.StatCard
import com.example.rentalhub.ui.theme.SlideUpFadeIn
import com.example.rentalhub.ui.theme.UiDimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: ReportsViewModel = hiltViewModel(),
    onTotalCollectionsClick: () -> Unit = {},
    onFineCollectionsClick: () -> Unit = {},
    onTotalPaymentsClick: () -> Unit = {},
    onActiveLeasesClick: () -> Unit = {},
    onTotalPropertiesClick: () -> Unit = {},
    onOccupiedClick: () -> Unit = {},
    onVacantClick: () -> Unit = {},
    onOccupancyRateClick: () -> Unit = {},
    onPropertyTypeClick: (PropertyType) -> Unit = {},
    onBack: () -> Unit = {}
) {
    val totalCollections by viewModel.totalCollections.collectAsState()
    val totalFineCollections by viewModel.totalFineCollections.collectAsState()
    val totalProperties by viewModel.totalProperties.collectAsState()
    val occupiedCount by viewModel.occupiedCount.collectAsState()
    val vacantCount by viewModel.vacantCount.collectAsState()
    val houseCount by viewModel.houseCount.collectAsState()
    val apartmentCount by viewModel.apartmentCount.collectAsState()
    val villaCount by viewModel.villaCount.collectAsState()
    val shopCount by viewModel.shopCount.collectAsState()
    val commercialCount by viewModel.commercialCount.collectAsState()
    val activeLeases by viewModel.activeLeases.collectAsState()
    val totalPayments by viewModel.totalPayments.collectAsState()

    Scaffold(
        topBar = {
            AppBackTopBar(title = "Reports & Analytics", onBack = onBack)
        },
        containerColor = DarkNavy
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = UiDimens.screenHorizontal, vertical = UiDimens.screenVertical)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(UiDimens.itemSpacing)
        ) {
            SlideUpFadeIn(index = 0) {
                Text(
                    "Financial Overview",
                    style = MaterialTheme.typography.titleMedium,
                    color = Teal,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            SlideUpFadeIn(index = 1) {
                ReportStatRow {
                    StatCard(
                        title = "Total Collections",
                        value = "₹${String.format("%.0f", totalCollections)}",
                        icon = Icons.Default.CurrencyRupee,
                        gradientColors = listOf(TealLight, Teal),
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        compact = true,
                        onClick = onTotalCollectionsClick
                    )
                    StatCard(
                        title = "Fine Collections",
                        value = "₹${String.format("%.0f", totalFineCollections)}",
                        icon = Icons.Default.Warning,
                        gradientColors = listOf(AmberLight, Amber),
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        compact = true,
                        onClick = onFineCollectionsClick
                    )
                }
            }
            SlideUpFadeIn(index = 2) {
                ReportStatRow {
                    StatCard(
                        title = "Total Payments",
                        value = "$totalPayments",
                        icon = Icons.Default.Receipt,
                        gradientColors = listOf(BlueLight, Blue),
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        compact = true,
                        onClick = onTotalPaymentsClick
                    )
                    StatCard(
                        title = "Active Leases",
                        value = "$activeLeases",
                        icon = Icons.Default.Description,
                        gradientColors = listOf(PurpleLight, Purple),
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        compact = true,
                        onClick = onActiveLeasesClick
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            SlideUpFadeIn(index = 3) {
                Text(
                    "Property Overview",
                    style = MaterialTheme.typography.titleMedium,
                    color = Teal,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            SlideUpFadeIn(index = 4) {
                ReportStatRow {
                    StatCard(
                        title = "Total Properties",
                        value = "$totalProperties",
                        icon = Icons.Default.LocationCity,
                        gradientColors = listOf(BlueLight, Blue),
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        compact = true,
                        onClick = onTotalPropertiesClick
                    )
                    StatCard(
                        title = "Occupied",
                        value = "$occupiedCount",
                        icon = Icons.Default.Home,
                        gradientColors = listOf(TealLight, Teal),
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        compact = true,
                        onClick = onOccupiedClick
                    )
                }
            }
            SlideUpFadeIn(index = 5) {
                ReportStatRow {
                    StatCard(
                        title = "Vacant",
                        value = "$vacantCount",
                        icon = Icons.Default.HomeWork,
                        gradientColors = listOf(PurpleLight, Purple),
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        compact = true,
                        onClick = onVacantClick
                    )
                    StatCard(
                        title = "Occupancy Rate",
                        value = if (totalProperties > 0) "${(occupiedCount * 100 / totalProperties)}%" else "0%",
                        icon = Icons.Default.Percent,
                        gradientColors = listOf(AmberLight, Amber),
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        compact = true,
                        onClick = onOccupancyRateClick
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            SlideUpFadeIn(index = 6) {
                Text(
                    "Property Types",
                    style = MaterialTheme.typography.titleMedium,
                    color = Teal,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            SlideUpFadeIn(index = 7) {
                ReportStatRow {
                    PropertyTypeStatCard(PropertyType.HOUSE, houseCount, onPropertyTypeClick)
                    PropertyTypeStatCard(PropertyType.APARTMENT, apartmentCount, onPropertyTypeClick)
                }
            }
            SlideUpFadeIn(index = 8) {
                ReportStatRow {
                    PropertyTypeStatCard(PropertyType.VILLA, villaCount, onPropertyTypeClick)
                    PropertyTypeStatCard(PropertyType.SHOP, shopCount, onPropertyTypeClick)
                }
            }
            SlideUpFadeIn(index = 9) {
                ReportStatRow {
                    PropertyTypeStatCard(PropertyType.COMMERCIAL, commercialCount, onPropertyTypeClick)
                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            SlideUpFadeIn(index = 10) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    shape = CardShape,
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(UiDimens.cardPadding)) {
                        Text(
                            "Summary",
                            style = MaterialTheme.typography.titleMedium,
                            color = Teal,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        ReportRow("Total Revenue", "₹${String.format("%.2f", totalCollections)}")
                        ReportRow("Fine Revenue", "₹${String.format("%.2f", totalFineCollections)}")
                        ReportRow("Total Revenue (incl. fines)", "₹${String.format("%.2f", totalCollections + totalFineCollections)}")
                        HorizontalDivider(
                            color = SurfaceBorder,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                        ReportRow("Properties", "$totalProperties")
                        ReportRow("Houses", "$houseCount")
                        ReportRow("Apartments", "$apartmentCount")
                        ReportRow("Villas", "$villaCount")
                        ReportRow("Shops", "$shopCount")
                        ReportRow("Commercial", "$commercialCount")
                        ReportRow("Occupied / Vacant", "$occupiedCount / $vacantCount")
                    }
                }
            }

            Spacer(modifier = Modifier.height(UiDimens.screenVertical))
        }
    }
}

@Composable
private fun RowScope.PropertyTypeStatCard(
    type: PropertyType,
    count: Int,
    onClick: (PropertyType) -> Unit
) {
    val (icon, colors) = when (type) {
        PropertyType.HOUSE -> Icons.Default.House to listOf(TealLight, TealDark)
        PropertyType.APARTMENT -> Icons.Default.Apartment to listOf(BlueLight, Blue)
        PropertyType.VILLA -> Icons.Default.Villa to listOf(PurpleLight, Purple)
        PropertyType.SHOP -> Icons.Default.Store to listOf(AmberLight, Amber)
        PropertyType.COMMERCIAL -> Icons.Default.Business to listOf(RedLight, Red)
    }
    StatCard(
        title = type.displayName() + "s",
        value = "$count",
        icon = icon,
        gradientColors = colors,
        modifier = Modifier.weight(1f).fillMaxHeight(),
        compact = true,
        onClick = { onClick(type) }
    )
}

@Composable
private fun ReportStatRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
fun ReportRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
    }
}
