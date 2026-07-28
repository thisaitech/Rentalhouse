package com.example.rentalhub.domain.model

/**
 * Domain model aggregating dashboard statistics for the admin overview.
 */
data class DashboardStats(
    val totalProperties: Int = 0,
    val totalHouses: Int = 0,
    val totalShops: Int = 0,
    val occupied: Int = 0,
    val vacant: Int = 0,
    val maintenance: Int = 0,
    val totalCustomers: Int = 0,
    val activeRentals: Int = 0,
    val monthlyCollections: Double = 0.0,
    val dueAmounts: Double = 0.0,
    val fineCollections: Double = 0.0,
    val overdueAccounts: Int = 0
)
