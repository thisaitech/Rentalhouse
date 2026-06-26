package com.example.rentalhub.domain.model

enum class BillStatus {
    PAID,
    UNPAID;

    companion object {
        fun fromString(value: String): BillStatus {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: UNPAID
        }
    }
}

data class Bill(
    val id: Long = 0,
    val billNumber: String,
    val billDate: Long,
    val dueDate: Long,
    val billingMonth: String,
    val rentalMappingId: Long,
    val tenantName: String,
    val propertyName: String,
    val propertyRef: String,
    val rentAmount: Double,
    val electricityCharge: Double = 0.0,
    val waterCharge: Double = 0.0,
    val maintenanceCharge: Double = 0.0,
    val otherCharges: Double = 0.0,
    val totalAmount: Double,
    val status: BillStatus = BillStatus.UNPAID,
    val sentAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val propertyDisplay: String
        get() = if (propertyRef.isNotBlank()) "$propertyName / $propertyRef" else propertyName
}
