package com.example.rentalhub.domain.usecase

import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentMethod
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.repository.PaymentRepository
import kotlinx.coroutines.delay
import java.util.UUID
import javax.inject.Inject

class ProcessPaymentUseCase @Inject constructor(
    private val paymentRepository: PaymentRepository,
    private val notifyRentPaymentUseCase: NotifyRentPaymentUseCase
) {
    suspend operator fun invoke(
        rentalMappingId: Long,
        rentAmount: Double,
        fineAmount: Double,
        method: PaymentMethod,
        rentMonth: String
    ): Result<Payment> {
        // Simulate network delay
        delay(2000)

        // 90% success rate simulation
        val isSuccess = Math.random() < 0.9

        val payment = Payment(
            transactionId = "TXN" + UUID.randomUUID().toString().substring(0, 8).uppercase(),
            rentalMappingId = rentalMappingId,
            paymentDate = System.currentTimeMillis(),
            rentMonth = rentMonth,
            rentAmount = rentAmount,
            fineAmount = fineAmount,
            totalPaid = rentAmount + fineAmount,
            paymentMethod = method,
            status = if (isSuccess) PaymentStatus.SUCCESS else PaymentStatus.FAILED,
            createdAt = System.currentTimeMillis()
        )

        val id = paymentRepository.insert(payment)
        val savedPayment = payment.copy(id = id)

        return if (isSuccess) {
            notifyRentPaymentUseCase(savedPayment)
            Result.success(savedPayment)
        } else {
            Result.failure(Exception("Payment processing failed. Please try again."))
        }
    }
}
