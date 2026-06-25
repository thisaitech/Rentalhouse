package com.example.rentalhub.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rentalhub.domain.model.RentAlertType
import com.example.rentalhub.domain.model.RentDueAlert
import com.example.rentalhub.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RentDueAlertCard(
    alert: RentDueAlert,
    modifier: Modifier = Modifier
) {
    val isOverdue = alert.type == RentAlertType.OVERDUE
    val accentColor = if (isOverdue) Red else Amber
    val containerColor = if (isOverdue) Red.copy(alpha = 0.12f) else Amber.copy(alpha = 0.12f)
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val dueDateText = dateFormat.format(Date(alert.dueDateMillis))

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (isOverdue) Icons.Default.Warning else Icons.Default.Schedule,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alert.tenantName,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = alert.propertyName,
                    color = TextMuted,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (alert.lateFineAmount > 0) {
                        "${alert.rentMonthLabel} · ₹${String.format("%.0f", alert.amountDue)} + ₹${String.format("%.0f", alert.lateFineAmount)} late fee"
                    } else {
                        "${alert.rentMonthLabel} · ₹${String.format("%.0f", alert.amountDue)}"
                    },
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Text(
                    text = "Due: $dueDateText",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }
            Text(
                text = if (isOverdue) {
                    if (alert.unpaidMonths > 1) {
                        "${alert.daysOverdue}d late\n(${alert.unpaidMonths} mo)"
                    } else {
                        "${alert.daysOverdue}d late"
                    }
                } else if (alert.daysUntilDue == 0) {
                    "Due today"
                } else {
                    "In ${alert.daysUntilDue}d"
                },
                color = accentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    }
}
