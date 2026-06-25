package com.example.rentalhub.ui.admin.payment



import androidx.compose.foundation.layout.*

import androidx.compose.foundation.lazy.LazyColumn

import androidx.compose.foundation.lazy.items

import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.filled.Add

import androidx.compose.material.icons.outlined.ReceiptLong

import androidx.compose.material3.*

import androidx.compose.runtime.Composable

import androidx.compose.runtime.collectAsState

import androidx.compose.runtime.getValue

import androidx.compose.ui.Modifier

import androidx.hilt.navigation.compose.hiltViewModel

import com.example.rentalhub.theme.*

import com.example.rentalhub.ui.components.AppBackTopBar

import com.example.rentalhub.ui.components.EmptyStateView

import com.example.rentalhub.ui.components.PaymentCard

import com.example.rentalhub.ui.theme.UiDimens



@OptIn(ExperimentalMaterial3Api::class)

@Composable

fun PaymentListScreen(

    onNavigateToDetail: (Long) -> Unit,

    onAddPayment: () -> Unit,

    onBack: () -> Unit,

    viewModel: PaymentViewModel = hiltViewModel()

) {

    val payments by viewModel.payments.collectAsState()



    Scaffold(

        topBar = {

            AppBackTopBar(title = "Payments", onBack = onBack)

        },

        floatingActionButton = {

            FloatingActionButton(

                onClick = onAddPayment,

                containerColor = Teal,

                contentColor = TextOnGradient,

                shape = MaterialTheme.shapes.large

            ) {

                Icon(Icons.Default.Add, contentDescription = "Add Payment")

            }

        },

        containerColor = DarkNavy

    ) { paddingValues ->

        if (payments.isEmpty()) {

            EmptyStateView(

                icon = Icons.Outlined.ReceiptLong,

                title = "No Payments Yet",

                description = "Record your first payment using the + button below",

                modifier = Modifier.padding(paddingValues)

            )

        } else {

            LazyColumn(

                modifier = Modifier

                    .fillMaxSize()

                    .padding(paddingValues)

                    .padding(horizontal = UiDimens.screenHorizontal, vertical = UiDimens.screenVertical),

                verticalArrangement = Arrangement.spacedBy(UiDimens.itemSpacing)

            ) {

                items(payments) { payment ->

                    PaymentCard(

                        tenantName = "Tenant ID: ${payment.rentalMappingId}",

                        amount = payment.totalPaid,

                        paymentDate = payment.paymentDate,

                        status = payment.status.name,

                        rentMonth = payment.rentMonth,

                        onClick = { onNavigateToDetail(payment.id) }

                    )

                }

            }

        }

    }

}

