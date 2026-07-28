package com.example.rentalhub.ui.customer.history

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.theme.Amber
import com.example.rentalhub.theme.DarkNavy
import com.example.rentalhub.theme.Green
import com.example.rentalhub.theme.Red
import com.example.rentalhub.theme.RedLight
import com.example.rentalhub.theme.SurfaceBorder
import com.example.rentalhub.theme.SurfaceCard
import com.example.rentalhub.theme.Teal
import com.example.rentalhub.theme.TextMuted
import com.example.rentalhub.theme.TextPrimary
import com.example.rentalhub.theme.TextSecondary
import com.example.rentalhub.ui.components.AppBackTopBar
import com.example.rentalhub.ui.components.EmptyStateView
import com.example.rentalhub.ui.components.GradientButton
import com.example.rentalhub.ui.components.SurfaceCardBox
import com.example.rentalhub.ui.theme.UiDimens
import com.example.rentalhub.util.Formatters
import com.example.rentalhub.util.pdf.DocumentShare
import com.example.rentalhub.util.pdf.ReceiptPdfExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Tenant payment receipt with PDF download and share (SRS §13).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptScreen(
    paymentId: Long,
    onBack: () -> Unit,
    viewModel: ReceiptViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(paymentId) { viewModel.load(paymentId) }

    val receipt = uiState.receipt

    fun exportPdf(download: Boolean) {
        val current = receipt ?: return
        scope.launch {
            val message = withContext(Dispatchers.IO) {
                val file = ReceiptPdfExporter.createPdf(context, current, uiState.status)
                    ?: return@withContext "Could not build the receipt PDF"
                if (download) {
                    DocumentShare.saveToDownloads(context, file, ReceiptPdfExporter.fileName(current))
                        ?.let { "Saved to $it" } ?: "Could not save to Downloads"
                } else {
                    context.startActivity(
                        DocumentShare.shareIntent(
                            context = context,
                            file = file,
                            subject = "Rent receipt ${current.receiptId}",
                            body = ReceiptPdfExporter.summaryText(current)
                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                    "Sharing receipt"
                }
            }
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        topBar = { AppBackTopBar(title = "Payment Receipt", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = DarkNavy
    ) { padding ->
        when {
            uiState.isLoading -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Teal)
            }

            receipt == null -> EmptyStateView(
                modifier = Modifier.padding(padding),
                icon = Icons.Default.Receipt,
                title = "Receipt Unavailable",
                description = "We couldn't find the payment details for this receipt"
            )

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = UiDimens.screenHorizontal, vertical = UiDimens.screenVertical),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ReceiptHeader(receiptId = receipt.receiptId, status = uiState.status)

                SurfaceCardBox {
                    SectionLabel("Transaction")
                    ReceiptRow("Transaction ID", receipt.transactionId)
                    ReceiptRow("Paid on", Formatters.dateTime(receipt.paymentDate))
                    ReceiptRow("Rent month", Formatters.monthKeyToLabel(receipt.rentMonth))
                    ReceiptRow("Method", receipt.paymentMethod.displayName)
                }

                SurfaceCardBox {
                    SectionLabel("Tenant & Property")
                    ReceiptRow("Tenant", receipt.customerName)
                    ReceiptRow("Mobile", receipt.customerMobile)
                    ReceiptRow("Property", receipt.propertyName)
                    ReceiptRow("Address", receipt.propertyAddress)
                }

                SurfaceCardBox {
                    SectionLabel("Amount")
                    ReceiptRow("Rent", Formatters.currency(receipt.rentAmount))
                    if (receipt.fineAmount > 0) {
                        ReceiptRow("Late fine", Formatters.currency(receipt.fineAmount), valueColor = RedLight)
                    }
                    HorizontalDivider(color = SurfaceBorder, modifier = Modifier.padding(vertical = 10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total paid", color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text(
                            Formatters.currency(receipt.totalPaid),
                            color = statusColor(uiState.status),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                GradientButton(
                    text = "Download PDF Receipt",
                    onClick = { exportPdf(download = true) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { exportPdf(download = false) },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, SurfaceBorder)
                ) {
                    Icon(Icons.Default.IosShare, contentDescription = null, tint = Teal, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Share Receipt", color = TextSecondary)
                }

                Text(
                    "Computer generated receipt — no signature required.",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                )
                Spacer(Modifier.height(UiDimens.screenVertical))
            }
        }
    }
}

@Composable
private fun ReceiptHeader(receiptId: String, status: PaymentStatus) {
    val accent = statusColor(status)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceCard)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when (status) {
                    PaymentStatus.SUCCESS -> Icons.Default.Verified
                    PaymentStatus.PENDING -> Icons.Default.HourglassTop
                    PaymentStatus.FAILED -> Icons.Default.ErrorOutline
                },
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Payment ${status.displayName()}",
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge
        )
        Text(receiptId, color = TextMuted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        color = Teal,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 10.dp)
    )
}

@Composable
fun ReceiptRow(label: String, value: String, valueColor: Color = TextPrimary) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            color = TextMuted,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            color = valueColor,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.4f)
        )
    }
}

private fun statusColor(status: PaymentStatus): Color = when (status) {
    PaymentStatus.SUCCESS -> Green
    PaymentStatus.PENDING -> Amber
    PaymentStatus.FAILED -> Red
}
