package com.example.rentalhub.domain.model

/**
 * Domain model representing a rental mapping between a customer and a property.
 */
data class RentalMapping(
    val id: Long = 0,
    val customerId: Long,
    val propertyIdRef: Long,
    val rentStartDate: Long,
    val monthlyRent: Double,
    val dueDay: Int = 31, // end of month (clamped to last day of each month)
    val gracePeriodDays: Int = 0,
    val finePerDay: Double = 50.0,
    val depositAmount: Double = 0.0,
    val isActive: Boolean = true,
    val leaseEndDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    // Optional joined fields for display convenience
    val customerName: String? = null,
    val customerMobile: String? = null,
    val propertyName: String? = null,
    val propertyAddress: String? = null,
    val propertyType: PropertyType? = null
)
