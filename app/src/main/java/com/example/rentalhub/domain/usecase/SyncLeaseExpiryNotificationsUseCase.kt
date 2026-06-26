package com.example.rentalhub.domain.usecase

import com.example.rentalhub.domain.model.AdminNotification
import com.example.rentalhub.domain.model.AdminNotificationType
import com.example.rentalhub.domain.repository.AdminNotificationRepository
import com.example.rentalhub.domain.repository.RentalRepository
import kotlinx.coroutines.flow.firstOrNull
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class SyncLeaseExpiryNotificationsUseCase @Inject constructor(
    private val rentalRepository: RentalRepository,
    private val adminNotificationRepository: AdminNotificationRepository
) {
    private val reminderDays = listOf(30, 15, 7)

    suspend operator fun invoke() {
        val rentals = rentalRepository.getActiveWithDetails().firstOrNull().orEmpty()
        val now = startOfDay(Calendar.getInstance())

        for (rental in rentals) {
            val endDateMs = rental.leaseEndDate ?: defaultLeaseEndDate(rental.rentStartDate)
            val endCal = startOfDay(Calendar.getInstance().apply { timeInMillis = endDateMs })
            if (!endCal.after(now)) continue

            val daysRemaining = daysBetween(now, endCal)
            val tenantName = rental.customerName ?: "Tenant #${rental.customerId}"
            val propertyName = rental.propertyName ?: "Property"

            for (threshold in reminderDays) {
                if (daysRemaining > threshold) continue

                val message = when {
                    daysRemaining <= 0 -> "Lease for $tenantName at $propertyName has expired."
                    daysRemaining == 1 -> "Lease for $tenantName at $propertyName will expire in 1 day."
                    else -> "Lease for $tenantName at $propertyName will expire in $daysRemaining days."
                }

                val dedupeKey = "LEASE_EXPIRY_${rental.id}_$threshold"
                adminNotificationRepository.insert(
                    AdminNotification(
                        type = AdminNotificationType.LEASE_EXPIRY,
                        title = "Lease Expiring Soon",
                        message = message,
                        dedupeKey = dedupeKey,
                        referenceId = rental.id
                    )
                )
            }
        }
    }

    private fun defaultLeaseEndDate(rentStartDate: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = rentStartDate
            add(Calendar.YEAR, 1)
        }.timeInMillis
    }

    private fun startOfDay(calendar: Calendar): Calendar {
        return (calendar.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    private fun daysBetween(from: Calendar, to: Calendar): Int {
        val diffMs = to.timeInMillis - from.timeInMillis
        return TimeUnit.MILLISECONDS.toDays(diffMs).toInt().coerceAtLeast(0)
    }
}
