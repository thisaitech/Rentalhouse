package com.example.rentalhub.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe navigation route definitions for the entire app.
 */

// Auth Routes
@Serializable
data object SplashRoute

@Serializable
data object LoginRoute

// Admin Routes
@Serializable
data object AdminDashboardRoute

@Serializable
data class PropertyListRoute(val statusFilter: String = "ALL", val typeFilter: String = "ALL")

@Serializable
data class PropertyDetailRoute(val propertyId: Long)

@Serializable
data class AddEditPropertyRoute(val propertyId: Long = -1L, val prefillType: String = "HOUSE")

@Serializable
data object CustomerListRoute

@Serializable
data class CustomerDetailRoute(val customerId: Long)

@Serializable
data class AddEditCustomerRoute(val customerId: Long = -1L)

@Serializable
data object RentalMappingListRoute

@Serializable
data class AddEditRentalRoute(val mappingId: Long = -1L, val prefillCustomerId: Long = -1L, val prefillPropertyId: Long = -1L)

@Serializable
data object UtilityManagementRoute

@Serializable
data object AddUtilityRoute

@Serializable
data object PaymentListRoute

@Serializable
data object BillListRoute

@Serializable
data class BillDetailRoute(val billId: Long)

@Serializable
data class PaymentDetailRoute(val paymentId: Long)

@Serializable
object AddPaymentRoute

@Serializable
data class AdminProfileRoute(val userId: Long)

@Serializable
data object ReportsRoute

@Serializable
data object AdminNotificationsRoute

// Customer Routes
@Serializable
data object CustomerDashboardRoute

@Serializable
data object CustomerUtilityRoute

@Serializable
data object CustomerPaymentRoute

@Serializable
data class PaymentGatewayRoute(val method: String)

@Serializable
data object PaymentHistoryRoute

@Serializable
data class ReceiptRoute(val paymentId: Long)

@Serializable
data class CustomerProfileRoute(val customerId: Long)
