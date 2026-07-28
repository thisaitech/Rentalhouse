package com.example.rentalhub.ui.admin.bill

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rentalhub.domain.model.Bill
import com.example.rentalhub.theme.Amber
import com.example.rentalhub.theme.BlueLight
import com.example.rentalhub.theme.DarkNavy
import com.example.rentalhub.theme.Purple
import com.example.rentalhub.theme.Teal
import com.example.rentalhub.theme.TextMuted
import com.example.rentalhub.theme.TextPrimary
import com.example.rentalhub.ui.components.GradientButton
import com.example.rentalhub.util.Formatters

/**
 * Per-tenant bill charge editor: Electricity (EB), Water, Maintenance, Other.
 * Rent is fixed from the lease; these extras are added on top for that month's bill.
 */
@Composable
fun BillChargesEditor(
    bill: Bill,
    onSave: (electricity: Double, water: Double, maintenance: Double, other: Double) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var electricity by remember(bill.id, bill.electricityCharge) {
        mutableStateOf(formatAmountInput(bill.electricityCharge))
    }
    var water by remember(bill.id, bill.waterCharge) {
        mutableStateOf(formatAmountInput(bill.waterCharge))
    }
    var maintenance by remember(bill.id, bill.maintenanceCharge) {
        mutableStateOf(formatAmountInput(bill.maintenanceCharge))
    }
    var other by remember(bill.id, bill.otherCharges) {
        mutableStateOf(formatAmountInput(bill.otherCharges))
    }

    val eb = electricity.toDoubleOrNull() ?: 0.0
    val wt = water.toDoubleOrNull() ?: 0.0
    val mt = maintenance.toDoubleOrNull() ?: 0.0
    val ot = other.toDoubleOrNull() ?: 0.0
    val extras = eb + wt + mt + ot
    val total = bill.rentAmount + extras

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Add utility & extra charges for ${bill.tenantName}",
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
        Text(
            text = "${bill.propertyDisplay} · ${Formatters.monthKeyToLabel(bill.billingMonth)}",
            color = TextMuted,
            fontSize = 12.sp
        )

        ChargeField(
            icon = Icons.Default.Bolt,
            accent = Amber,
            label = "Electricity (EB)",
            value = electricity,
            onValueChange = { electricity = filterAmount(it) },
            enabled = enabled
        )
        ChargeField(
            icon = Icons.Default.WaterDrop,
            accent = BlueLight,
            label = "Water",
            value = water,
            onValueChange = { water = filterAmount(it) },
            enabled = enabled
        )
        ChargeField(
            icon = Icons.Default.Build,
            accent = Purple,
            label = "Maintenance",
            value = maintenance,
            onValueChange = { maintenance = filterAmount(it) },
            enabled = enabled
        )
        ChargeField(
            icon = Icons.Default.MoreHoriz,
            accent = Teal,
            label = "Other charges",
            value = other,
            onValueChange = { other = filterAmount(it) },
            enabled = enabled
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkNavy),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TotalLine(label = "Monthly rent", value = Formatters.currency(bill.rentAmount))
                TotalLine(label = "Utility & extras", value = Formatters.currency(extras))
                TotalLine(label = "Bill total", value = Formatters.currency(total), emphasise = true)
            }
        }

        if (enabled) {
            GradientButton(
                text = "Save Charges",
                onClick = { onSave(eb, wt, mt, ot) },
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Text(
                text = "This bill is already paid — charges are locked.",
                color = TextMuted,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun ChargeField(
    icon: ImageVector,
    accent: Color,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
        },
        prefix = { Text(text = "₹ ", color = TextMuted) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            disabledTextColor = TextMuted,
            focusedBorderColor = accent,
            unfocusedBorderColor = DarkNavy,
            focusedLabelColor = accent,
            cursorColor = accent
        )
    )
}

@Composable
private fun TotalLine(
    label: String,
    value: String,
    emphasise: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = if (emphasise) TextPrimary else TextMuted,
            fontWeight = if (emphasise) FontWeight.Bold else FontWeight.Normal,
            fontSize = if (emphasise) 14.sp else 12.sp
        )
        Text(
            text = value,
            color = if (emphasise) Teal else TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = if (emphasise) 16.sp else 13.sp
        )
    }
}

private fun filterAmount(input: String): String {
    val filtered = buildString {
        var dotSeen = false
        input.forEach { ch ->
            when {
                ch.isDigit() -> append(ch)
                ch == '.' && !dotSeen -> {
                    append(ch)
                    dotSeen = true
                }
            }
        }
    }
    val parts = filtered.split('.')
    return if (parts.size == 1) {
        parts[0].take(9)
    } else {
        parts[0].take(9) + "." + parts[1].take(2)
    }
}

private fun formatAmountInput(value: Double): String =
    if (value == 0.0) {
        ""
    } else if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        "%.2f".format(value)
    }
