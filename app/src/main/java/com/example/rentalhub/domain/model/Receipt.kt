package com.example.rentalhub.domain.model

/**
 * Domain model representing a payment receipt.
 */
data class Receipt(
    val receiptId: String,
    val transactionId: String,
    val customerName: String,
    val customerMobile: String,
    val propertyName: String,
    val propertyAddress: String,
    val rentMonth: String,
    val rentAmount: Double,
    val fineAmount: Double,
    val totalPaid: Double,
    val paymentMethod: PaymentMethod,
    val paymentDate: Long,
    val generatedAt: Long = System.currentTimeMillis()
)
