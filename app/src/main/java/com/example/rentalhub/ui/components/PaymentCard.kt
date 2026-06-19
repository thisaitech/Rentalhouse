package com.example.rentalhub.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rentalhub.theme.*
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

    val statusColor = when (status) {
        "SUCCESS" -> Green
        "FAILED" -> Red
        "PENDING" -> Amber
        else -> SlateLight
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "₹$amount",
                    color = Teal,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(text = status, color = statusColor)
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = SurfaceBorder)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Tenant", color = TextMuted, fontSize = 12.sp)
                    Text(text = tenantName, color = TextPrimary, fontSize = 14.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Date / Month", color = TextMuted, fontSize = 12.sp)
                    Text(text = "$dateString / $rentMonth", color = TextPrimary, fontSize = 14.sp)
                }
            }
        }
    }
}
