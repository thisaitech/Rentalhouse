package com.example.rentalhub.domain.model

enum class RentAlertType {
    OVERDUE,
    UPCOMING
}

data class RentDueAlert(
    val rentalMappingId: Long,
    val tenantName: String,
    val propertyName: String,
    val rentMonth: String,
    val rentMonthLabel: String,
    val amountDue: Double,
    val lateFineAmount: Double = 0.0,
    val dueDateMillis: Long,
    val type: RentAlertType,
    val daysOverdue: Int = 0,
    val daysUntilDue: Int = 0,
    val unpaidMonths: Int = 1
)
