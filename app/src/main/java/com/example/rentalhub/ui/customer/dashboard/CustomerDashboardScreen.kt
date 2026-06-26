package com.example.rentalhub.ui.customer.dashboard

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.rentalhub.theme.*
import com.example.rentalhub.ui.components.AppTopBar
import com.example.rentalhub.ui.components.GradientButton
import com.example.rentalhub.ui.components.StatCard
import com.example.rentalhub.ui.components.StatusBadge
import com.example.rentalhub.ui.theme.SlideUpFadeIn
import com.example.rentalhub.ui.theme.UiDimens
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDashboardScreen(
    userId: Long,
    viewModel: CustomerDashboardViewModel = hiltViewModel(),
    onPayNow: () -> Unit,
    onViewUtilities: () -> Unit,
    onProfileClick: () -> Unit = {}
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(userId) {
        viewModel.loadCustomerData(userId)
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "My Rental",
                actions = {
                    IconButton(onClick = onProfileClick) {
                        if (uiState.profileImagePath != null) {
                            AsyncImage(
                                model = File(uiState.profileImagePath!!),
                                contentDescription = "Profile",
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, Teal, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = TextPrimary)
                        }
                    }
                }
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
                .padding(horizontal = UiDimens.screenHorizontal)
        ) {
            item {
                SlideUpFadeIn(index = 0) {
                    Text(
                        text = "Hello, ${uiState.customer?.name ?: "Customer"}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(top = 8.dp, bottom = UiDimens.sectionSpacing)
                    )
                }
            }

            uiState.property?.let { property ->
                item {
                    SlideUpFadeIn(index = 1) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = UiDimens.sectionSpacing),
                            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                            shape = CardShape,
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(UiDimens.cardPadding)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusBadge(text = "Active", color = Green)
                                    Text(
                                        text = property.type.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextMuted
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = property.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = property.address,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            item {
                SlideUpFadeIn(index = 2) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp),
                        horizontalArrangement = Arrangement.spacedBy(UiDimens.itemSpacing),
                        verticalArrangement = Arrangement.spacedBy(UiDimens.itemSpacing),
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
            }

            item {
                SlideUpFadeIn(index = 3) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = UiDimens.sectionSpacing),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        shape = CardShape,
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Total Payable",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextSecondary
                            )
                            Text(
                                "₹${uiState.totalPayable}",
                                style = MaterialTheme.typography.displaySmall,
                                color = TextPrimary,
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
            }

            item { Spacer(modifier = Modifier.height(UiDimens.screenVertical)) }
        }
    }
}
