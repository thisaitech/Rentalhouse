package com.example.rentalhub.domain.usecase

import com.example.rentalhub.domain.model.AdminNotification
import com.example.rentalhub.domain.model.AdminNotificationType
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.repository.AdminNotificationRepository
import com.example.rentalhub.domain.repository.RentalRepository
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

class NotifyRentPaymentUseCase @Inject constructor(
    private val adminNotificationRepository: AdminNotificationRepository,
    private val rentalRepository: RentalRepository
) {
    private val monthLabelFormat = SimpleDateFormat("MMM yyyy", Locale.getDefault())
    private val monthKeyFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())

    suspend operator fun invoke(payment: Payment) {
        if (payment.status != PaymentStatus.SUCCESS) return

        val rental = rentalRepository.getByIdSync(payment.rentalMappingId)
        val tenantName = rental?.customerName ?: "Tenant #${payment.rentalMappingId}"
        val monthLabel = runCatching {
            monthKeyFormat.parse(payment.rentMonth)?.let { monthLabelFormat.format(it) }
        }.getOrNull() ?: payment.rentMonth

        adminNotificationRepository.insert(
            AdminNotification(
                type = AdminNotificationType.RENT_PAYMENT,
                title = "Rent Payment Received",
                message = "$tenantName has successfully paid the rent for $monthLabel.",
                dedupeKey = "RENT_PAYMENT_${payment.transactionId}",
                referenceId = payment.id
            )
        )
    }
}
