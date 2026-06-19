package com.example.rentalhub.domain.model

/**
 * Domain model representing a rent payment transaction.
 */
data class Payment(
    val id: Long = 0,
    val transactionId: String,
    val rentalMappingId: Long,
    val paymentDate: Long,
    val rentMonth: String, // YYYY-MM format
    val rentAmount: Double,
    val fineAmount: Double = 0.0,
    val totalPaid: Double,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val status: PaymentStatus = PaymentStatus.SUCCESS,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Enum representing the status of a payment.
 */
enum class PaymentStatus {
    SUCCESS,
    FAILED,
    PENDING;

    companion object {
        fun fromString(value: String): PaymentStatus {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: PENDING
        }
    }
}

/**
 * Enum representing the method used for a payment.
 */
enum class PaymentMethod {
    CASH,
    UPI,
    BANK_TRANSFER,
    CHEQUE,
    CARD,
    OTHER;

    companion object {
        fun fromString(value: String): PaymentMethod {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: CASH
        }
    }
}
