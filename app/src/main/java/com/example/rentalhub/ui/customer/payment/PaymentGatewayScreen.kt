package com.example.rentalhub.ui.customer.payment

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.domain.model.PaymentChannel
import com.example.rentalhub.domain.model.PaymentMethod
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
import com.example.rentalhub.ui.components.AppTextFieldShape
import com.example.rentalhub.ui.components.GradientButton
import com.example.rentalhub.ui.components.SurfaceCardBox
import com.example.rentalhub.ui.components.appTextFieldColors
import com.example.rentalhub.ui.theme.UiDimens
import com.example.rentalhub.util.Formatters

/**
 * Simulated checkout. Each channel collects the credentials a real gateway would ask
 * for, validates them locally, then runs the authenticate → process → result sequence.
 *
 * No card or UPI data is persisted; only the resulting [com.example.rentalhub.domain.model.Payment] is stored.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentGatewayScreen(
    userId: Long,
    method: PaymentMethod,
    onPaymentComplete: () -> Unit,
    onViewReceipt: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: CustomerPaymentViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(userId, method) {
        viewModel.load(userId, force = true)
        viewModel.selectMethod(method)
        viewModel.resetGateway()
    }

    val busy = state.stage == GatewayStage.PROCESSING || state.stage == GatewayStage.AUTHENTICATING
    val settled = state.stage == GatewayStage.SUCCESS ||
        state.stage == GatewayStage.FAILED ||
        state.stage == GatewayStage.PENDING

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Secure Checkout", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text(
                            method.displayName,
                            color = TextMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                navigationIcon = {
                    if (!busy && !settled) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                        }
                    }
                },
                actions = {
                    Icon(
                        Icons.Default.Shield,
                        contentDescription = null,
                        tint = Green,
                        modifier = Modifier.padding(end = 16.dp).size(20.dp)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        containerColor = DarkNavy
    ) { padding ->
        if (state.isLoading) {
            GatewayLoading()
            return@Scaffold
        }

        AnimatedContent(
            targetState = state.stage,
            transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(180)) },
            label = "gatewayStage",
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) { stage ->
            when (stage) {
                GatewayStage.CONFIRM -> ConfirmStage(
                    state = state,
                    method = method,
                    onSubmit = { requiresAuth -> viewModel.submitPayment(requiresAuth) },
                    onFail = viewModel::failPayment,
                    onCancel = onBack
                )

                GatewayStage.AUTHENTICATING -> BusyStage(
                    title = "Authenticating",
                    subtitle = "Confirming with your bank…"
                )

                GatewayStage.PROCESSING -> BusyStage(
                    title = "Processing Payment",
                    subtitle = "Please don't close the app"
                )

                GatewayStage.SUCCESS -> ResultStage(
                    state = state,
                    icon = Icons.Default.CheckCircle,
                    accent = Green,
                    heading = "Payment Successful",
                    message = "Your rent has been recorded and the owner has been notified.",
                    primaryLabel = "View My Bills",
                    onPrimary = onPaymentComplete,
                    secondaryLabel = "View Receipt".takeIf { state.lastPaymentId > 0L },
                    onSecondary = { onViewReceipt(state.lastPaymentId) }
                )

                GatewayStage.PENDING -> ResultStage(
                    state = state,
                    icon = Icons.Default.HourglassTop,
                    accent = Amber,
                    heading = "Awaiting Confirmation",
                    message = "Recorded as pending. The owner will mark it paid once the ${method.displayName.lowercase()} is received.",
                    primaryLabel = "Done",
                    onPrimary = onPaymentComplete
                )

                GatewayStage.FAILED -> ResultStage(
                    state = state,
                    icon = Icons.Default.ErrorOutline,
                    accent = Red,
                    heading = "Payment Failed",
                    message = state.failureReason ?: "The payment could not be completed.",
                    primaryLabel = "Try Again",
                    onPrimary = viewModel::resetGateway,
                    secondaryLabel = "Cancel",
                    onSecondary = onBack
                )
            }
        }
    }
}

@Composable
private fun ConfirmStage(
    state: CustomerPaymentState,
    method: PaymentMethod,
    onSubmit: (requiresAuthentication: Boolean) -> Unit,
    onFail: (String) -> Unit,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = UiDimens.screenHorizontal, vertical = UiDimens.screenVertical),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AmountHeader(state.totalPayable, state.currentRentMonth)

        when (method.channel) {
            PaymentChannel.UPI -> UpiForm(method = method, onSubmit = onSubmit, onFail = onFail)
            PaymentChannel.CARD -> CardForm(method = method, onSubmit = onSubmit, onFail = onFail)
            PaymentChannel.NET_BANKING -> NetBankingForm(onSubmit = onSubmit)
            PaymentChannel.OFFLINE -> OfflineForm(method = method, onSubmit = onSubmit)
        }

        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, SurfaceBorder)
        ) {
            Text("Cancel", color = TextMuted)
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun AmountHeader(amount: Double, rentMonth: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Paying", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
        Text(
            Formatters.currency(amount),
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.padding(top = 2.dp)
        )
        Text(
            "Rent for $rentMonth",
            color = TextMuted,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun UpiForm(
    method: PaymentMethod,
    onSubmit: (Boolean) -> Unit,
    onFail: (String) -> Unit
) {
    var vpa by remember { mutableStateOf("") }
    var touched by remember { mutableStateOf(false) }
    val colors = appTextFieldColors()
    val valid = vpa.matches(Regex("^[\\w.\\-]{2,}@[a-zA-Z]{2,}$"))

    SurfaceCardBox {
        Text(
            if (method == PaymentMethod.UPI) "Enter your UPI ID" else "Confirm your ${method.displayName} UPI ID",
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            "You'll approve the request inside your UPI app.",
            color = TextMuted,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 2.dp, bottom = 14.dp)
        )
        OutlinedTextField(
            value = vpa,
            onValueChange = { vpa = it.trim(); touched = true },
            label = { Text("UPI ID") },
            placeholder = { Text(placeholderVpaFor(method)) },
            singleLine = true,
            isError = touched && !valid,
            supportingText = {
                if (touched && !valid) {
                    Text("Enter a valid UPI ID, e.g. ${placeholderVpaFor(method)}", color = RedLight)
                }
            },
            shape = AppTextFieldShape,
            colors = colors,
            modifier = Modifier.fillMaxWidth()
        )
    }

    SecurityNote()

    GradientButton(
        text = "Pay via ${method.displayName}",
        onClick = {
            touched = true
            if (valid) onSubmit(false) else onFail("The UPI ID you entered isn't valid.")
        },
        enabled = vpa.isNotBlank(),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun CardForm(
    method: PaymentMethod,
    onSubmit: (Boolean) -> Unit,
    onFail: (String) -> Unit
) {
    var number by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var touched by remember { mutableStateOf(false) }
    val colors = appTextFieldColors()

    val digits = number.filter(Char::isDigit)
    val numberValid = digits.length in 13..19 && passesLuhn(digits)
    val expiryValid = isExpiryValid(expiry)
    val cvvValid = cvv.length in 3..4
    val nameValid = name.trim().length >= 2
    val allValid = numberValid && expiryValid && cvvValid && nameValid

    SurfaceCardBox {
        Text("${method.displayName} details", color = TextPrimary, fontWeight = FontWeight.SemiBold)
        Text(
            cardBrandOf(digits)?.let { "$it card detected" } ?: "Visa, Mastercard, RuPay and Amex accepted",
            color = TextMuted,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 2.dp, bottom = 14.dp)
        )

        OutlinedTextField(
            value = formatCardNumber(digits),
            onValueChange = { input ->
                number = input.filter(Char::isDigit).take(19)
                touched = true
            },
            label = { Text("Card number") },
            placeholder = { Text("1234 5678 9012 3456") },
            singleLine = true,
            isError = touched && number.isNotEmpty() && !numberValid,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = AppTextFieldShape,
            colors = colors,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it; touched = true },
            label = { Text("Name on card") },
            singleLine = true,
            isError = touched && name.isNotEmpty() && !nameValid,
            shape = AppTextFieldShape,
            colors = colors,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = expiry,
                onValueChange = { input ->
                    expiry = formatExpiry(input)
                    touched = true
                },
                label = { Text("MM/YY") },
                singleLine = true,
                isError = touched && expiry.isNotEmpty() && !expiryValid,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = AppTextFieldShape,
                colors = colors,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = cvv,
                onValueChange = { cvv = it.filter(Char::isDigit).take(4); touched = true },
                label = { Text("CVV") },
                singleLine = true,
                isError = touched && cvv.isNotEmpty() && !cvvValid,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                shape = AppTextFieldShape,
                colors = colors,
                modifier = Modifier.weight(1f)
            )
        }
        if (touched && !allValid) {
            Text(
                text = cardErrorMessage(numberValid, nameValid, expiryValid, cvvValid, number.isEmpty()),
                color = RedLight,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }

    SecurityNote()

    GradientButton(
        text = "Pay securely",
        onClick = {
            touched = true
            if (allValid) onSubmit(true) else onFail("Your card details couldn't be verified.")
        },
        enabled = number.isNotBlank(),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun NetBankingForm(onSubmit: (Boolean) -> Unit) {
    val banks = remember {
        listOf(
            "State Bank of India", "HDFC Bank", "ICICI Bank", "Axis Bank",
            "Kotak Mahindra Bank", "Punjab National Bank", "Bank of Baroda",
            "Canara Bank", "Union Bank of India", "IndusInd Bank"
        )
    }
    var selected by remember { mutableStateOf<String?>(null) }

    SurfaceCardBox {
        Text("Select your bank", color = TextPrimary, fontWeight = FontWeight.SemiBold)
        Text(
            "You'll be taken to your bank's secure page.",
            color = TextMuted,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
        )
        banks.forEach { bank ->
            val isSelected = bank == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) Teal.copy(alpha = 0.12f) else Color.Transparent)
                    .clickable { selected = bank }
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.AccountBalance,
                    contentDescription = null,
                    tint = if (isSelected) Teal else TextMuted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    bank,
                    color = if (isSelected) TextPrimary else TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                if (isSelected) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Teal, modifier = Modifier.size(18.dp))
                }
            }
            HorizontalDivider(color = SurfaceBorder.copy(alpha = 0.4f))
        }
    }

    SecurityNote()

    GradientButton(
        text = selected?.let { "Continue to $it" } ?: "Select a bank to continue",
        onClick = { onSubmit(true) },
        enabled = selected != null,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun OfflineForm(method: PaymentMethod, onSubmit: (Boolean) -> Unit) {
    SurfaceCardBox {
        Text("Record ${method.displayName.lowercase()} payment", color = TextPrimary, fontWeight = FontWeight.SemiBold)
        Text(
            "This is logged as pending. The owner confirms it once the money is received, " +
                "and only then does it count towards your paid months.",
            color = TextMuted,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 6.dp)
        )
    }

    GradientButton(
        text = "Record as pending",
        onClick = { onSubmit(false) },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun SecurityNote() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceCard)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Lock, contentDescription = null, tint = Green, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            "Details are used only to authorise this payment and are never saved.",
            color = TextMuted,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun BusyStage(title: String, subtitle: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Teal, strokeWidth = 4.dp, modifier = Modifier.size(58.dp))
            Spacer(Modifier.height(20.dp))
            Text(title, color = TextPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = TextMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ResultStage(
    state: CustomerPaymentState,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    heading: String,
    message: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = UiDimens.screenHorizontal, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(48.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text(heading, color = TextPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)
        Text(
            message,
            color = TextMuted,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, start = 8.dp, end = 8.dp)
        )
        Spacer(Modifier.height(22.dp))

        SurfaceCardBox {
            PaymentRow("Transaction ID", state.transactionId)
            PaymentRow("Date & time", Formatters.dateTime(state.paidAt))
            PaymentRow("Rent month", state.currentRentMonth)
            PaymentRow("Method", state.selectedMethod.displayName)
            HorizontalDivider(color = SurfaceBorder, modifier = Modifier.padding(vertical = 8.dp))
            PaymentRow("Rent", Formatters.currency(state.outstandingAmount))
            if (state.fineAmount > 0) {
                PaymentRow("Late fine", Formatters.currency(state.fineAmount), valueColor = RedLight)
            }
            PaymentRow("Total", Formatters.currency(state.totalPayable), valueColor = accent)
        }

        Spacer(Modifier.height(24.dp))
        GradientButton(text = primaryLabel, onClick = onPrimary, modifier = Modifier.fillMaxWidth())
        if (secondaryLabel != null && onSecondary != null) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onSecondary,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, SurfaceBorder)
            ) {
                Text(secondaryLabel, color = TextSecondary)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ---- Local validation helpers ----

private fun placeholderVpaFor(method: PaymentMethod): String = when (method) {
    PaymentMethod.GOOGLE_PAY -> "name@okaxis"
    PaymentMethod.PHONEPE -> "name@ybl"
    PaymentMethod.PAYTM -> "name@paytm"
    else -> "name@upi"
}

private fun formatCardNumber(digits: String): String =
    digits.chunked(4).joinToString(" ")

private fun formatExpiry(input: String): String {
    val digits = input.filter(Char::isDigit).take(4)
    return when {
        digits.length <= 2 -> digits
        else -> digits.substring(0, 2) + "/" + digits.substring(2)
    }
}

private fun isExpiryValid(expiry: String): Boolean {
    val digits = expiry.filter(Char::isDigit)
    if (digits.length != 4) return false
    val month = digits.substring(0, 2).toIntOrNull() ?: return false
    val year = digits.substring(2, 4).toIntOrNull() ?: return false
    if (month !in 1..12) return false

    val calendar = java.util.Calendar.getInstance()
    val currentYear = calendar.get(java.util.Calendar.YEAR) % 100
    val currentMonth = calendar.get(java.util.Calendar.MONTH) + 1
    return year > currentYear || (year == currentYear && month >= currentMonth)
}

/** Standard checksum every card issuer uses; catches typos before "submitting". */
private fun passesLuhn(digits: String): Boolean {
    var sum = 0
    var double = false
    for (i in digits.indices.reversed()) {
        var d = digits[i] - '0'
        if (double) {
            d *= 2
            if (d > 9) d -= 9
        }
        sum += d
        double = !double
    }
    return sum % 10 == 0
}

private fun cardBrandOf(digits: String): String? = when {
    digits.startsWith("4") -> "Visa"
    digits.length >= 2 && digits.substring(0, 2).toIntOrNull() in 51..55 -> "Mastercard"
    digits.startsWith("34") || digits.startsWith("37") -> "American Express"
    digits.startsWith("60") || digits.startsWith("65") || digits.startsWith("81") -> "RuPay"
    else -> null
}

private fun cardErrorMessage(
    numberValid: Boolean,
    nameValid: Boolean,
    expiryValid: Boolean,
    cvvValid: Boolean,
    numberEmpty: Boolean
): String = when {
    numberEmpty -> "Enter your card number"
    !numberValid -> "That card number doesn't look right"
    !nameValid -> "Enter the name printed on the card"
    !expiryValid -> "Enter a valid, unexpired MM/YY"
    !cvvValid -> "CVV must be 3 or 4 digits"
    else -> ""
}
