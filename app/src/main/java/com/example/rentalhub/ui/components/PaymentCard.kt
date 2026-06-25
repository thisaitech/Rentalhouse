package com.example.rentalhub.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rentalhub.theme.*
import com.example.rentalhub.ui.theme.UiDimens
import com.example.rentalhub.ui.theme.pressScaleEffect
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PaymentCard(
    tenantName: String,
    amount: Double,
    paymentDate: Long,
    status: String,
    rentMonth: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val dateString = dateFormat.format(Date(paymentDate))
    val interactionSource = remember { MutableInteractionSource() }

    val statusColor = when (status) {
        "SUCCESS" -> Green
        "FAILED" -> Red
        "PENDING" -> Amber
        else -> SlateLight
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, CardShape, ambientColor = Teal.copy(alpha = 0.08f))
            .pressScaleEffect(interactionSource)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = SurfaceElevated),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(UiDimens.cardPadding)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "₹$amount",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Teal,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(text = status, color = statusColor)
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = SurfaceBorder.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Tenant", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text(text = tenantName, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Date / Month", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text(
                        text = "$dateString / $rentMonth",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}
