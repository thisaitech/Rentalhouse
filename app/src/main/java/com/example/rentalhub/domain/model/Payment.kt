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

    fun displayName(): String = when (this) {
        SUCCESS -> "Success"
        FAILED -> "Failed"
        PENDING -> "Pending"
    }

    companion object {
        fun fromString(value: String): PaymentStatus {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: PENDING
        }
    }
}

/**
 * Channel families used to group payment methods in the checkout UI.
 */
enum class PaymentChannel(val displayName: String) {
    UPI("UPI"),
    CARD("Cards"),
    NET_BANKING("Net Banking"),
    OFFLINE("Offline")
}

/**
 * Enum representing the method used for a payment.
 *
 * Ordinal order is the order shown in the customer checkout screen.
 */
enum class PaymentMethod(
    val displayName: String,
    val channel: PaymentChannel,
    val isOnline: Boolean
) {
    UPI("UPI", PaymentChannel.UPI, true),
    GOOGLE_PAY("Google Pay", PaymentChannel.UPI, true),
    PHONEPE("PhonePe", PaymentChannel.UPI, true),
    PAYTM("Paytm", PaymentChannel.UPI, true),
    DEBIT_CARD("Debit Card", PaymentChannel.CARD, true),
    CREDIT_CARD("Credit Card", PaymentChannel.CARD, true),
    NET_BANKING("Net Banking", PaymentChannel.NET_BANKING, true),
    BANK_TRANSFER("Bank Transfer", PaymentChannel.OFFLINE, false),
    CASH("Cash", PaymentChannel.OFFLINE, false),
    CHEQUE("Cheque", PaymentChannel.OFFLINE, false),
    OTHER("Other", PaymentChannel.OFFLINE, false);

    companion object {
        fun fromString(value: String): PaymentMethod {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) }
                ?: legacyAliases[value.uppercase()]
                ?: CASH
        }

        /**
         * Older builds persisted a handful of free-text method names before the enum
         * covered every SRS channel. Map them so historic payments still read correctly.
         */
        private val legacyAliases = mapOf(
            "CARD" to DEBIT_CARD,
            "NETBANKING" to NET_BANKING,
            "GPAY" to GOOGLE_PAY,
            "GOOGLEPAY" to GOOGLE_PAY,
            "PHONE_PE" to PHONEPE
        )

        fun onlineMethods(): List<PaymentMethod> = entries.filter { it.isOnline }

        fun offlineMethods(): List<PaymentMethod> = entries.filter { !it.isOnline }
    }
}
