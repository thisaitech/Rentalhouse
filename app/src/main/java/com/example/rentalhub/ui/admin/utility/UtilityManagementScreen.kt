package com.example.rentalhub.ui.admin.utility

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.rentalhub.domain.model.EbUtility
import com.example.rentalhub.domain.model.WaterUtility
import com.example.rentalhub.theme.*
import com.example.rentalhub.ui.components.AppBackTopBar
import com.example.rentalhub.ui.components.EmptyStateView
import com.example.rentalhub.ui.theme.UiDimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtilityManagementScreen(
    onAddUtility: () -> Unit,
    onBack: () -> Unit,
    viewModel: UtilityViewModel = hiltViewModel()
) {
    val ebUtilities by viewModel.ebUtilities.collectAsState()
    val waterUtilities by viewModel.waterUtilities.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Electricity (EB)", "Water")

    Scaffold(
        topBar = {
            AppBackTopBar(title = "Utilities Management", onBack = onBack)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddUtility,
                containerColor = Teal,
                shape = MaterialTheme.shapes.large
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Utility", tint = Color.White)
            }
        },
        containerColor = DarkNavy
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = DarkNavy,
                contentColor = Teal,
                divider = { HorizontalDivider(color = SurfaceBorder) }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selectedTab == index) Teal else TextMuted,
                                fontWeight = if (selectedTab == index) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            when {
                selectedTab == 0 && ebUtilities.isEmpty() -> {
                    EmptyStateView(
                        icon = Icons.Outlined.Bolt,
                        title = "No Electricity Records",
                        description = "Add EB utility details for your properties"
                    )
                }
                selectedTab == 1 && waterUtilities.isEmpty() -> {
                    EmptyStateView(
                        icon = Icons.Outlined.WaterDrop,
                        title = "No Water Records",
                        description = "Add water connection details for your properties"
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = UiDimens.screenHorizontal, vertical = UiDimens.screenVertical),
                        verticalArrangement = Arrangement.spacedBy(UiDimens.itemSpacing)
                    ) {
                        if (selectedTab == 0) {
                            items(ebUtilities) { eb ->
                                EbUtilityCard(eb)
                            }
                        } else {
                            items(waterUtilities) { water ->
                                WaterUtilityCard(water)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EbUtilityCard(ebUtility: EbUtility) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(UiDimens.cardPadding)) {
            Text(
                text = "EB Service No: ${ebUtility.ebServiceNumber}",
                style = MaterialTheme.typography.titleMedium,
                color = Teal,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Consumer: ${ebUtility.consumerName}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(text = "Property ID: ${ebUtility.propertyIdRef}", style = MaterialTheme.typography.labelMedium, color = TextMuted)
        }
    }
}

@Composable
fun WaterUtilityCard(waterUtility: WaterUtility) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(UiDimens.cardPadding)) {
            Text(
                text = "Water Conn No: ${waterUtility.waterConnectionNumber}",
                style = MaterialTheme.typography.titleMedium,
                color = Blue,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Consumer: ${waterUtility.consumerName}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(text = "Property ID: ${waterUtility.propertyIdRef}", style = MaterialTheme.typography.labelMedium, color = TextMuted)
        }
    }
}
