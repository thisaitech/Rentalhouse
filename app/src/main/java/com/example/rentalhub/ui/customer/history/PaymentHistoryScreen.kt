package com.example.rentalhub.ui.customer.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.theme.Amber
import com.example.rentalhub.theme.DarkNavy
import com.example.rentalhub.theme.Green
import com.example.rentalhub.theme.Red
import com.example.rentalhub.theme.SurfaceCard
import com.example.rentalhub.theme.Teal
import com.example.rentalhub.theme.TextMuted
import com.example.rentalhub.theme.TextPrimary
import com.example.rentalhub.theme.TextSecondary
import com.example.rentalhub.ui.components.AppBackTopBar
import com.example.rentalhub.ui.components.EmptyStateView
import com.example.rentalhub.ui.components.SurfaceCardBox
import com.example.rentalhub.ui.theme.UiDimens
import com.example.rentalhub.util.Formatters

private enum class HistoryFilter(val label: String) {
    ALL("All"),
    SUCCESS("Successful"),
    PENDING("Pending"),
    FAILED("Failed")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentHistoryScreen(
    userId: Long,
    onViewReceipt: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: PaymentHistoryViewModel = hiltViewModel()
) {
    val payments by viewModel.payments.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    var filter by remember { mutableStateOf(HistoryFilter.ALL) }

    LaunchedEffect(userId) { viewModel.loadHistory(userId) }

    DisposableEffect(lifecycleOwner, userId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.loadHistory(userId)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val visible = remember(payments, filter) {
        when (filter) {
            HistoryFilter.ALL -> payments
            HistoryFilter.SUCCESS -> payments.filter { it.status == PaymentStatus.SUCCESS }
            HistoryFilter.PENDING -> payments.filter { it.status == PaymentStatus.PENDING }
            HistoryFilter.FAILED -> payments.filter { it.status == PaymentStatus.FAILED }
        }
    }
    val totalPaid = remember(payments) {
        payments.filter { it.status == PaymentStatus.SUCCESS }.sumOf { it.totalPaid }
    }

    Scaffold(
        topBar = { AppBackTopBar(title = "Payment History", onBack = onBack) },
        containerColor = DarkNavy
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (payments.isNotEmpty()) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = UiDimens.screenHorizontal,
                        vertical = 12.dp
                    )
                ) {
                    SurfaceCardBox {
                        Text("Total paid to date", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            Formatters.currency(totalPaid),
                            color = Teal,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Text(
                            "${payments.count { it.status == PaymentStatus.SUCCESS }} successful payment(s)",
                            color = TextMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HistoryFilter.entries.forEach { option ->
                            FilterChip(
                                selected = option == filter,
                                onClick = { filter = option },
                                label = { Text(option.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Teal.copy(alpha = 0.18f),
                                    selectedLabelColor = Teal
                                )
                            )
                        }
                    }
                }
            }

            if (visible.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.Receipt,
                    title = if (payments.isEmpty()) "No Payment History" else "Nothing to show",
                    description = if (payments.isEmpty()) {
                        "Your past payments will appear here once you make a payment"
                    } else {
                        "No ${filter.label.lowercase()} payments in your history"
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = UiDimens.screenHorizontal),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(visible, key = { it.id }) { payment ->
                        PaymentHistoryCard(payment = payment, onClick = { onViewReceipt(payment.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentHistoryCard(payment: Payment, onClick: () -> Unit) {
    val statusColor = when (payment.status) {
        PaymentStatus.SUCCESS -> Green
        PaymentStatus.PENDING -> Amber
        PaymentStatus.FAILED -> Red
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Receipt,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        Formatters.monthKeyToLabel(payment.rentMonth),
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        payment.transactionId,
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Surface(color = statusColor.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp)) {
                    Text(
                        payment.status.displayName(),
                        color = statusColor,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Rent", color = TextMuted, style = MaterialTheme.typography.labelSmall)
                    Text(
                        Formatters.currency(payment.rentAmount),
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (payment.fineAmount > 0) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Late fee", color = TextMuted, style = MaterialTheme.typography.labelSmall)
                        Text(
                            Formatters.currency(payment.fineAmount),
                            color = Red,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Total paid", color = TextMuted, style = MaterialTheme.typography.labelSmall)
                    Text(
                        Formatters.currency(payment.totalPaid),
                        color = Teal,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${payment.paymentMethod.displayName} • ${Formatters.dateTime(payment.paymentDate)}",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Receipt",
                    color = Teal,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = null,
                    tint = Teal,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}
