package com.example.rentalhub.ui.customer.payment

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.CreditScore
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.domain.model.PaymentChannel
import com.example.rentalhub.domain.model.PaymentMethod
import com.example.rentalhub.theme.Amber
import com.example.rentalhub.theme.Blue
import com.example.rentalhub.theme.DarkNavy
import com.example.rentalhub.theme.DarkSlate
import com.example.rentalhub.theme.Green
import com.example.rentalhub.theme.Red
import com.example.rentalhub.theme.SurfaceBorder
import com.example.rentalhub.theme.SurfaceCard
import com.example.rentalhub.theme.Teal
import com.example.rentalhub.theme.TextMuted
import com.example.rentalhub.theme.TextPrimary
import com.example.rentalhub.theme.TextSecondary
import com.example.rentalhub.ui.components.AppBackTopBar
import com.example.rentalhub.ui.components.EmptyStateView
import com.example.rentalhub.ui.components.GradientButton
import com.example.rentalhub.ui.components.SectionHeader
import com.example.rentalhub.ui.components.ShimmerCard
import com.example.rentalhub.ui.theme.UiDimens
import com.example.rentalhub.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerPaymentScreen(
    userId: Long,
    onProceedToGateway: (PaymentMethod) -> Unit,
    onBack: () -> Unit,
    viewModel: CustomerPaymentViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(userId) { viewModel.load(userId, force = true) }

    Scaffold(
        topBar = { AppBackTopBar(title = "Make Payment", onBack = onBack) },
        containerColor = DarkNavy
    ) { padding ->
        if (state.isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(UiDimens.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShimmerCard(height = 190.dp)
                ShimmerCard(height = 72.dp)
                ShimmerCard(height = 72.dp)
                ShimmerCard(height = 72.dp)
            }
            return@Scaffold
        }

        if (state.rentalMapping == null) {
            EmptyStateView(
                modifier = Modifier.padding(padding),
                icon = Icons.Default.Home,
                title = "No Active Lease",
                description = "Contact the owner to set up your rental before making payments"
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = UiDimens.screenHorizontal, vertical = UiDimens.screenVertical),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PaymentSummaryCard(state)

            SectionHeader("Choose how to pay", subtitle = "All online payments are processed securely")

            PaymentChannel.entries.forEach { channel ->
                val methods = PaymentMethod.entries.filter { it.channel == channel }
                if (methods.isEmpty()) return@forEach
                Text(
                    text = channel.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextMuted,
                    fontWeight = FontWeight.SemiBold
                )
                methods.forEach { method ->
                    PaymentMethodCard(
                        method = method,
                        isSelected = state.selectedMethod == method,
                        onClick = { viewModel.selectMethod(method) }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Green.copy(alpha = 0.1f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = Green, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    "Your payment details are never stored on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            GradientButton(
                text = if (state.selectedMethod.isOnline) {
                    "Pay ${Formatters.currency(state.totalPayable)}"
                } else {
                    "Record ${Formatters.currency(state.totalPayable)}"
                },
                onClick = { onProceedToGateway(state.selectedMethod) },
                enabled = state.canPay,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PaymentSummaryCard(state: CustomerPaymentState) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(DarkSlate, SurfaceCard)))
                .padding(20.dp)
        ) {
            Text(
                "Amount Payable",
                style = MaterialTheme.typography.labelLarge,
                color = TextMuted
            )
            Text(
                Formatters.currency(state.totalPayable),
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
            )
            PaymentRow("Monthly rent", Formatters.currency(state.monthlyRent))
            PaymentRow("Unpaid months", "${state.unpaidMonths}")
            PaymentRow("Rent due", Formatters.currency(state.outstandingAmount))
            if (state.fineAmount > 0) {
                PaymentRow("Late fine", Formatters.currency(state.fineAmount), valueColor = Red)
            }
            HorizontalDivider(color = SurfaceBorder, modifier = Modifier.padding(vertical = 10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total", color = TextPrimary, fontWeight = FontWeight.Bold)
                Text(
                    Formatters.currency(state.totalPayable),
                    color = Teal,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
fun PaymentMethodCard(
    method: PaymentMethod,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val accent = accentFor(method)
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) accent.copy(alpha = 0.1f) else SurfaceCard
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) accent else SurfaceBorder
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconFor(method),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    method.displayName,
                    color = if (isSelected) TextPrimary else TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    descriptionFor(method),
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (isSelected) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = accent)
            }
        }
    }
}

@Composable
fun PaymentRow(label: String, value: String, valueColor: Color = TextPrimary) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextMuted, style = MaterialTheme.typography.bodyMedium)
        Text(value, color = valueColor, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
    }
}

internal fun iconFor(method: PaymentMethod): ImageVector = when (method) {
    PaymentMethod.UPI -> Icons.Default.QrCode2
    PaymentMethod.GOOGLE_PAY, PaymentMethod.PHONEPE, PaymentMethod.PAYTM -> Icons.Default.Smartphone
    PaymentMethod.DEBIT_CARD -> Icons.Default.CreditCard
    PaymentMethod.CREDIT_CARD -> Icons.Default.CreditScore
    PaymentMethod.NET_BANKING -> Icons.Default.AccountBalance
    PaymentMethod.BANK_TRANSFER -> Icons.Default.AccountBalanceWallet
    PaymentMethod.CASH -> Icons.Default.Money
    PaymentMethod.CHEQUE -> Icons.Default.Description
    PaymentMethod.OTHER -> Icons.Default.MoreHoriz
}

internal fun accentFor(method: PaymentMethod): Color = when (method.channel) {
    PaymentChannel.UPI -> Teal
    PaymentChannel.CARD -> Blue
    PaymentChannel.NET_BANKING -> com.example.rentalhub.theme.Purple
    PaymentChannel.OFFLINE -> Amber
}

private fun descriptionFor(method: PaymentMethod): String = when (method) {
    PaymentMethod.UPI -> "Pay using any UPI ID or QR"
    PaymentMethod.GOOGLE_PAY -> "Pay through the Google Pay app"
    PaymentMethod.PHONEPE -> "Pay through the PhonePe app"
    PaymentMethod.PAYTM -> "Pay through the Paytm app"
    PaymentMethod.DEBIT_CARD -> "Visa, Mastercard, RuPay debit cards"
    PaymentMethod.CREDIT_CARD -> "Visa, Mastercard, Amex credit cards"
    PaymentMethod.NET_BANKING -> "All major Indian banks"
    PaymentMethod.BANK_TRANSFER -> "NEFT / IMPS — owner confirms receipt"
    PaymentMethod.CASH -> "Hand over in person — owner confirms receipt"
    PaymentMethod.CHEQUE -> "Cheque — marked paid once cleared"
    PaymentMethod.OTHER -> "Any other arrangement with the owner"
}

/** Shown while the gateway screen is still resolving the tenant's dues. */
@Composable
internal fun GatewayLoading() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Teal)
    }
}
