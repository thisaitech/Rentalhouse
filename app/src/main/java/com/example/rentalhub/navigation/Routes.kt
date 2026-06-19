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
data object PropertyListRoute

@Serializable
data class PropertyDetailRoute(val propertyId: Long)

@Serializable
data class AddEditPropertyRoute(val propertyId: Long? = null)

@Serializable
data object CustomerListRoute

@Serializable
data class CustomerDetailRoute(val customerId: Long)

@Serializable
data class AddEditCustomerRoute(val customerId: Long? = null)

@Serializable
data object RentalMappingListRoute

@Serializable
data class AddEditRentalRoute(val mappingId: Long? = null)

@Serializable
data object UtilityManagementRoute

@Serializable
data object PaymentListRoute

@Serializable
data class PaymentDetailRoute(val paymentId: Long)

@Serializable
data object ReportsRoute

// Customer Routes
@Serializable
data object CustomerDashboardRoute

@Serializable
data object CustomerUtilityRoute

@Serializable
data object CustomerPaymentRoute

@Serializable
data object PaymentGatewayRoute

@Serializable
data object PaymentHistoryRoute

@Serializable
data class ReceiptRoute(val paymentId: Long)
