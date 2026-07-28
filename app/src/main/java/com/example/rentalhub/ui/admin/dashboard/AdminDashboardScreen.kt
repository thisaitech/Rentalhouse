package com.example.rentalhub.ui.admin.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.ui.admin.notifications.AdminNotificationBell
import com.example.rentalhub.ui.admin.notifications.AdminNotificationPanelSheet
import com.example.rentalhub.theme.*
import com.example.rentalhub.domain.model.PropertyType
import com.example.rentalhub.ui.components.PaymentCard
import com.example.rentalhub.ui.components.RentDueAlertCard
import com.example.rentalhub.ui.components.StatCard
import com.example.rentalhub.ui.theme.SlideUpFadeIn
import com.example.rentalhub.ui.theme.UiDimens
import com.example.rentalhub.ui.theme.pressScaleEffect
import com.example.rentalhub.util.Formatters
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: AdminDashboardViewModel = hiltViewModel(),
    onPropertyClick: (Long) -> Unit,
    onAddProperty: (String) -> Unit = {},
    onAddTenant: () -> Unit,
    onManageLeases: () -> Unit,
    onPaymentClick: (Long) -> Unit,
    onViewAllPayments: () -> Unit,
    onProfileClick: () -> Unit,
    onTotalPropertiesClick: () -> Unit = {},
    onOccupiedClick: () -> Unit = {},
    onVacantClick: () -> Unit = {},
    onCollectionsClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val notificationViewModel: com.example.rentalhub.ui.admin.notifications.AdminNotificationViewModel = hiltViewModel()
    val unreadCount by notificationViewModel.unreadCount.collectAsStateWithLifecycle()
    val recentNotifications by notificationViewModel.recentNotifications.collectAsStateWithLifecycle()
    var showNotificationPanel by remember { mutableStateOf(false) }
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val currentDate = dateFormat.format(Date())
    var showPropertyTypeDialog by remember { mutableStateOf(false) }
    var showUnpaidRentDialog by remember { mutableStateOf(false) }
    val unpaidCount = uiState.overdueAlerts.size

    if (showNotificationPanel) {
        AdminNotificationPanelSheet(
            notifications = recentNotifications,
            onDismiss = { showNotificationPanel = false },
            onMarkAllRead = { notificationViewModel.markAllAsRead() },
            onMarkRead = { notificationViewModel.markAsRead(it) },
            onDelete = { notificationViewModel.deleteNotification(it) },
            onViewAll = {
                showNotificationPanel = false
                onNotificationsClick()
            }
        )
    }

    if (showUnpaidRentDialog) {
        AlertDialog(
            onDismissRequest = { showUnpaidRentDialog = false },
            title = {
                Text("Unpaid Rent ($unpaidCount)", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (uiState.overdueAlerts.isEmpty()) {
                        Text("No unpaid rent at the moment.", color = TextMuted)
                    } else {
                        uiState.overdueAlerts.forEach { alert ->
                            RentDueAlertCard(alert = alert)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showUnpaidRentDialog = false }) {
                    Text("Close", color = TextMuted)
                }
            },
            dismissButton = null,
            containerColor = SurfaceElevated
        )
    }

    if (showPropertyTypeDialog) {
        AlertDialog(
            onDismissRequest = { showPropertyTypeDialog = false },
            title = {
                Text("Select Property Type", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    PropertyType.entries.forEach { propertyType ->
                        TextButton(
                            onClick = {
                                showPropertyTypeDialog = false
                                onAddProperty(propertyType.name)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                propertyType.displayName(),
                                color = Teal,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPropertyTypeDialog = false }) {
                    Text("Close", color = TextMuted)
                }
            },
            dismissButton = null,
            containerColor = SurfaceElevated
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "RentalHub",
                        style = MaterialTheme.typography.titleLarge,
                        color = Teal,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    AdminNotificationBell(
                        unreadCount = unreadCount,
                        onClick = { showNotificationPanel = true }
                    )
                    IconButton(onClick = onProfileClick) {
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
                .padding(horizontal = UiDimens.screenHorizontal)
        ) {
            item {
                SlideUpFadeIn(index = 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = UiDimens.sectionSpacing),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currentDate,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                        if (unpaidCount > 0) {
                            UnpaidRentBadge(count = unpaidCount, onClick = { showUnpaidRentDialog = true })
                        }
                    }
                }
            }

            item {
                SlideUpFadeIn(index = 1) {
                    val stats = uiState.stats
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatRow {
                            StatCard(
                                title = "Total Properties",
                                value = "${stats.totalProperties}",
                                icon = Icons.Default.LocationCity,
                                gradientColors = listOf(BlueLight, Blue),
                                compact = true,
                                modifier = Modifier.weight(1f),
                                onClick = onTotalPropertiesClick
                            )
                            StatCard(
                                title = "Occupied",
                                value = "${stats.occupied}",
                                icon = Icons.Default.Home,
                                gradientColors = listOf(TealLight, Teal),
                                compact = true,
                                modifier = Modifier.weight(1f),
                                onClick = onOccupiedClick
                            )
                        }
                        StatRow {
                            StatCard(
                                title = "Vacant",
                                value = "${stats.vacant}",
                                icon = Icons.Default.HomeWork,
                                gradientColors = listOf(PurpleLight, Purple),
                                compact = true,
                                modifier = Modifier.weight(1f),
                                onClick = onVacantClick
                            )
                            StatCard(
                                title = "Monthly Collections",
                                value = Formatters.currencyShort(stats.monthlyCollections),
                                icon = Icons.Default.CurrencyRupee,
                                gradientColors = listOf(AmberLight, Amber),
                                compact = true,
                                modifier = Modifier.weight(1f),
                                onClick = onCollectionsClick
                            )
                        }
                        StatRow {
                            StatCard(
                                title = "Houses",
                                value = "${stats.totalHouses}",
                                icon = Icons.Default.House,
                                gradientColors = listOf(TealLight, Teal),
                                compact = true,
                                modifier = Modifier.weight(1f),
                                onClick = onTotalPropertiesClick
                            )
                            StatCard(
                                title = "Shops",
                                value = "${stats.totalShops}",
                                icon = Icons.Default.Storefront,
                                gradientColors = listOf(BlueLight, Blue),
                                compact = true,
                                modifier = Modifier.weight(1f),
                                onClick = onTotalPropertiesClick
                            )
                        }
                        StatRow {
                            StatCard(
                                title = "Due Amount",
                                value = Formatters.currencyShort(stats.dueAmounts),
                                icon = Icons.Default.EventBusy,
                                gradientColors = listOf(Red.copy(alpha = 0.75f), Red),
                                compact = true,
                                modifier = Modifier.weight(1f),
                                onClick = { showUnpaidRentDialog = true }
                            )
                            StatCard(
                                title = "Fine Collections",
                                value = Formatters.currencyShort(stats.fineCollections),
                                icon = Icons.Default.Gavel,
                                gradientColors = listOf(PurpleLight, Purple),
                                compact = true,
                                modifier = Modifier.weight(1f),
                                onClick = onCollectionsClick
                            )
                        }
                        if (stats.overdueAccounts > 0) {
                            OverdueAccountsStrip(
                                count = stats.overdueAccounts,
                                onClick = { showUnpaidRentDialog = true }
                            )
                        }
                    }
                }
            }

            if (uiState.overdueAlerts.isNotEmpty() || uiState.upcomingAlerts.isNotEmpty()) {
                item {
                    SlideUpFadeIn(index = 2) {
                        Text(
                            text = "Rent Due Alerts",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                        )
                    }
                }

                if (uiState.overdueAlerts.isNotEmpty()) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Red.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Overdue (${uiState.overdueAlerts.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Red,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    items(uiState.overdueAlerts) { alert ->
                        RentDueAlertCard(
                            alert = alert,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }

                if (uiState.upcomingAlerts.isNotEmpty()) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Amber.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Upcoming (${uiState.upcomingAlerts.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Amber,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    items(uiState.upcomingAlerts) { alert ->
                        RentDueAlertCard(
                            alert = alert,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }

            item {
                SlideUpFadeIn(index = 3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = UiDimens.sectionSpacing),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    QuickActionButton(icon = Icons.Default.AddHome, label = "Property", onClick = { showPropertyTypeDialog = true })
                    QuickActionButton(icon = Icons.Default.PersonAdd, label = "Tenant", onClick = onAddTenant)
                    QuickActionButton(icon = Icons.Default.Description, label = "Lease", onClick = onManageLeases)
                    QuickActionButton(icon = Icons.Default.Receipt, label = "Payment", onClick = onViewAllPayments)
                }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = UiDimens.itemSpacing),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Payments",
                        style = MaterialTheme.typography.titleMedium,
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
private fun StatRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
private fun OverdueAccountsStrip(count: Int, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Red.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Red, modifier = Modifier.size(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "$count Overdue Account${if (count == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Red,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Rent past the grace period — fines are accruing daily",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Red)
        }
    }
}

@Composable
fun UnpaidRentBadge(count: Int, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = Modifier
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .pressScaleEffect(interactionSource),
        shape = RoundedCornerShape(20.dp),
        color = Red.copy(alpha = 0.18f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                Icons.Default.Notifications,
                contentDescription = "Unpaid rent",
                tint = Red,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "$count Unpaid",
                style = MaterialTheme.typography.labelSmall,
                color = Red,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun QuickActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Button(
            onClick = onClick,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
            contentPadding = PaddingValues(0.dp),
            interactionSource = interactionSource,
            modifier = Modifier
                .size(60.dp)
                .pressScaleEffect(interactionSource)
        ) {
            Icon(icon, contentDescription = label, tint = Teal, modifier = Modifier.size(32.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
    }
}
