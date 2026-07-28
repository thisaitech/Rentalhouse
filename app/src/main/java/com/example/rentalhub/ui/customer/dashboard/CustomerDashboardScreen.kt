package com.example.rentalhub.ui.customer.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.rentalhub.theme.*
import com.example.rentalhub.ui.components.AppTopBar
import com.example.rentalhub.ui.components.EmptyStateView
import com.example.rentalhub.ui.components.GradientButton
import com.example.rentalhub.ui.components.SectionHeader
import com.example.rentalhub.ui.components.ShimmerCard
import com.example.rentalhub.ui.components.ShimmerLine
import com.example.rentalhub.ui.components.StatCard
import com.example.rentalhub.ui.components.StatusBadge
import com.example.rentalhub.ui.theme.SlideUpFadeIn
import com.example.rentalhub.ui.theme.UiDimens
import com.example.rentalhub.util.Formatters
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDashboardScreen(
    userId: Long,
    viewModel: CustomerDashboardViewModel = hiltViewModel(),
    onPayNow: () -> Unit,
    onViewUtilities: () -> Unit,
    onViewHistory: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val pullState = rememberPullToRefreshState()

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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = UiDimens.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(Modifier.height(8.dp))
                ShimmerLine(widthFraction = 0.55f, height = 26.dp)
                ShimmerCard(height = 108.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ShimmerCard(modifier = Modifier.weight(1f), height = 110.dp)
                    ShimmerCard(modifier = Modifier.weight(1f), height = 110.dp)
                }
                ShimmerCard(height = 170.dp)
            }
            return@Scaffold
        }

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.refresh(userId) },
            state = pullState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (!uiState.isRentalActive && uiState.rentalMapping == null) {
                EmptyStateView(
                    icon = Icons.Outlined.HomeWork,
                    title = "No Active Lease",
                    description = "Your account is not mapped to a property yet. " +
                        "Please contact your property administrator to get started."
                )
                return@PullToRefreshBox
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = UiDimens.screenHorizontal)
            ) {
                item {
                    SlideUpFadeIn(index = 0) {
                        Column(modifier = Modifier.padding(top = 8.dp, bottom = UiDimens.sectionSpacing)) {
                            Text(
                                text = "Hello, ${uiState.customer?.name ?: "Customer"}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = dueSubtitle(uiState),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (uiState.isOverdue) Red else TextMuted
                            )
                        }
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
                                        StatusBadge(
                                            text = if (uiState.isRentalActive) "Active Lease" else "Inactive",
                                            color = if (uiState.isRentalActive) Green else TextMuted
                                        )
                                        Text(
                                            text = property.type.displayName(),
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
                                    uiState.customer?.let { customer ->
                                        Spacer(modifier = Modifier.height(12.dp))
                                        HorizontalDivider(color = SurfaceBorder)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        InfoLine("Tenant", customer.name)
                                        InfoLine("Mobile", customer.mobile)
                                        if (customer.email.isNotBlank()) InfoLine("Email", customer.email)
                                        uiState.rentalMapping?.let { lease ->
                                            InfoLine("Lease Started", Formatters.date(lease.rentStartDate))
                                            InfoLine("Security Deposit", Formatters.currency(lease.depositAmount))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    SlideUpFadeIn(index = 2) {
                        Column(verticalArrangement = Arrangement.spacedBy(UiDimens.itemSpacing)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(UiDimens.itemSpacing)) {
                                StatCard(
                                    title = "Monthly Rent",
                                    value = Formatters.currencyCompact(uiState.monthlyRent),
                                    icon = Icons.Default.Home,
                                    gradientColors = listOf(TealLight, Teal),
                                    compact = true,
                                    modifier = Modifier.weight(1f)
                                )
                                StatCard(
                                    title = "Next Due Date",
                                    value = Formatters.date(uiState.nextDueDateMillis),
                                    icon = Icons.Default.CalendarMonth,
                                    gradientColors = listOf(BlueLight, Blue),
                                    compact = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(UiDimens.itemSpacing)) {
                                StatCard(
                                    title = "Outstanding",
                                    value = Formatters.currencyCompact(uiState.outstandingAmount),
                                    icon = Icons.Default.ReceiptLong,
                                    gradientColors = if (uiState.outstandingAmount > 0) {
                                        listOf(AmberLight, Amber)
                                    } else {
                                        listOf(GreenLight, Green)
                                    },
                                    compact = true,
                                    modifier = Modifier.weight(1f)
                                )
                                StatCard(
                                    title = "Late Fine",
                                    value = Formatters.currencyCompact(uiState.fineAmount),
                                    icon = Icons.Default.Gavel,
                                    gradientColors = if (uiState.fineAmount > 0) {
                                        listOf(RedLight, Red)
                                    } else {
                                        listOf(GreenLight, Green)
                                    },
                                    compact = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                item {
                    SlideUpFadeIn(index = 3) {
                        PayableCard(
                            totalPayable = uiState.totalPayable,
                            rent = uiState.outstandingAmount,
                            fine = uiState.fineAmount,
                            unpaidMonths = uiState.unpaidMonths,
                            onPayNow = onPayNow
                        )
                    }
                }

                item {
                    SlideUpFadeIn(index = 4) {
                        Column(modifier = Modifier.padding(bottom = UiDimens.sectionSpacing)) {
                            SectionHeader(
                                title = "Utility Connections",
                                subtitle = "Read-only details shared by your administrator",
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                            UtilityTile(
                                icon = Icons.Default.Bolt,
                                accent = Amber,
                                label = "EB Service Number",
                                value = uiState.ebUtility?.ebServiceNumber ?: "Not linked",
                                consumer = uiState.ebUtility?.consumerName,
                                onClick = onViewUtilities
                            )
                            Spacer(Modifier.height(8.dp))
                            UtilityTile(
                                icon = Icons.Default.WaterDrop,
                                accent = BlueLight,
                                label = "Water Connection Number",
                                value = uiState.waterUtility?.waterConnectionNumber ?: "Not linked",
                                consumer = uiState.waterUtility?.consumerName,
                                onClick = onViewUtilities
                            )
                        }
                    }
                }

                item {
                    SlideUpFadeIn(index = 5) {
                        SectionHeader(
                            title = "Recent Payments",
                            subtitle = "${Formatters.currency(uiState.totalPaidToDate)} paid to date",
                            modifier = Modifier.padding(bottom = 10.dp),
                            trailing = {
                                TextButton(onClick = onViewHistory) { Text("View All", color = Teal) }
                            }
                        )
                    }
                }

                if (uiState.recentPayments.isEmpty()) {
                    item {
                        Text(
                            "No payments recorded yet.",
                            color = TextMuted,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                } else {
                    items(uiState.recentPayments.size) { index ->
                        val payment = uiState.recentPayments[index]
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        Formatters.monthKeyToLabel(payment.rentMonth),
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        "${Formatters.date(payment.paymentDate)} • ${payment.transactionId}",
                                        color = TextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        Formatters.currency(payment.totalPaid),
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        payment.status.displayName(),
                                        color = statusColor(payment.status.name),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(UiDimens.screenVertical)) }
            }
        }
    }
}

private fun dueSubtitle(state: CustomerDashboardState): String = when {
    state.totalPayable <= 0.0 -> "You are all settled — nothing due right now."
    state.fineAmount > 0.0 -> "Rent is overdue and a fine of ${Formatters.currency(state.fineAmount)} is accruing."
    state.daysUntilDue == 0 -> "Rent is due today."
    state.daysUntilDue == 1 -> "Rent is due tomorrow."
    else -> "Rent is due in ${state.daysUntilDue} days."
}

private fun statusColor(status: String): Color = when (status) {
    "SUCCESS" -> Green
    "PENDING" -> Amber
    else -> Red
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextMuted, fontSize = 12.sp)
        Text(value, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun PayableCard(
    totalPayable: Double,
    rent: Double,
    fine: Double,
    unpaidMonths: Int,
    onPayNow: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = UiDimens.sectionSpacing),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = CardShape,
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(SurfaceCard, if (totalPayable > 0) Red.copy(alpha = 0.16f) else Green.copy(alpha = 0.14f))
                    )
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Total Payable", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
            Text(
                Formatters.currency(totalPayable),
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            if (totalPayable > 0) {
                Text(
                    buildString {
                        append("Rent ${Formatters.currency(rent)}")
                        if (unpaidMonths > 1) append(" ($unpaidMonths months)")
                        if (fine > 0) append("  •  Fine ${Formatters.currency(fine)}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(Modifier.height(14.dp))
                GradientButton(
                    text = "Pay ${Formatters.currency(totalPayable)}",
                    onClick = onPayNow,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Spacer(Modifier.height(6.dp))
                StatusBadge(text = "All dues cleared", color = Green)
            }
        }
    }
}

@Composable
private fun UtilityTile(
    icon: ImageVector,
    accent: Color,
    label: String,
    value: String,
    consumer: String?,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = SurfaceCard
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(label, color = TextMuted, fontSize = 11.sp)
                Text(value, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                if (!consumer.isNullOrBlank()) {
                    Text("Consumer: $consumer", color = TextSecondary, fontSize = 11.sp)
                }
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextMuted)
        }
    }
}
