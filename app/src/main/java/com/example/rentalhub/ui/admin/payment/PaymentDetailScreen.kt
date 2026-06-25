package com.example.rentalhub.ui.admin.payment



import androidx.compose.foundation.layout.*

import androidx.compose.material3.*

import androidx.compose.runtime.Composable

import androidx.compose.runtime.LaunchedEffect

import androidx.compose.runtime.collectAsState

import androidx.compose.runtime.getValue

import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.unit.dp

import androidx.hilt.navigation.compose.hiltViewModel

import com.example.rentalhub.theme.*

import com.example.rentalhub.ui.components.AppBackTopBar

import com.example.rentalhub.ui.components.StatusBadge

import com.example.rentalhub.ui.theme.SlideUpFadeIn

import com.example.rentalhub.ui.theme.UiDimens

import java.text.SimpleDateFormat

import java.util.*



@OptIn(ExperimentalMaterial3Api::class)

@Composable

fun PaymentDetailScreen(

    paymentId: Long,

    onNavigateBack: () -> Unit,

    viewModel: PaymentViewModel = hiltViewModel()

) {

    LaunchedEffect(paymentId) {

        viewModel.loadPayment(paymentId)

    }



    val payment by viewModel.selectedPayment.collectAsState()



    Scaffold(

        topBar = {

            AppBackTopBar(title = "Payment Details", onBack = onNavigateBack)

        },

        containerColor = DarkNavy

    ) { paddingValues ->

        payment?.let { pay ->

            val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

            val dateString = dateFormat.format(Date(pay.paymentDate))



            Column(

                modifier = Modifier

                    .fillMaxSize()

                    .padding(paddingValues)

                    .padding(horizontal = UiDimens.screenHorizontal, vertical = UiDimens.screenVertical)

            ) {

                SlideUpFadeIn(index = 0) {

                    Card(

                        modifier = Modifier.fillMaxWidth(),

                        shape = CardShape,

                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),

                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)

                    ) {

                        Column(modifier = Modifier.padding(UiDimens.cardPadding)) {

                            Text(

                                "Transaction ID: ${pay.transactionId}",

                                style = MaterialTheme.typography.bodyMedium,

                                color = TextMuted

                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(

                                modifier = Modifier.fillMaxWidth(),

                                horizontalArrangement = Arrangement.SpaceBetween,

                                verticalAlignment = Alignment.CenterVertically

                            ) {

                                Text(

                                    "Total Paid",

                                    style = MaterialTheme.typography.titleMedium,

                                    color = TextPrimary,

                                    fontWeight = FontWeight.SemiBold

                                )

                                Text(

                                    "₹${pay.totalPaid}",

                                    style = MaterialTheme.typography.headlineSmall,

                                    color = Teal,

                                    fontWeight = FontWeight.Bold

                                )

                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(

                                modifier = Modifier.fillMaxWidth(),

                                horizontalArrangement = Arrangement.SpaceBetween,

                                verticalAlignment = Alignment.CenterVertically

                            ) {

                                Text("Status", style = MaterialTheme.typography.titleMedium, color = TextPrimary)

                                val statusColor = when (pay.status.name) {

                                    "SUCCESS" -> Green

                                    "FAILED" -> Red

                                    "PENDING" -> Amber

                                    else -> SlateLight

                                }

                                StatusBadge(text = pay.status.name, color = statusColor)

                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            HorizontalDivider(color = SurfaceBorder)

                            Spacer(modifier = Modifier.height(16.dp))



                            DetailRow(label = "Payment Method", value = pay.paymentMethod.name)

                            DetailRow(label = "Rent Month", value = pay.rentMonth)

                            DetailRow(label = "Date", value = dateString)

                            DetailRow(label = "Rent Amount", value = "₹${pay.rentAmount}")

                            DetailRow(label = "Fine Amount", value = "₹${pay.fineAmount}")

                        }

                    }

                }

            }

        } ?: run {

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {

                CircularProgressIndicator(color = Teal)

            }

        }

    }

}



@Composable

fun DetailRow(label: String, value: String) {

    Row(

        modifier = Modifier

            .fillMaxWidth()

            .padding(vertical = 8.dp),

        horizontalArrangement = Arrangement.SpaceBetween

    ) {

        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextMuted)

        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Medium)

    }

}

