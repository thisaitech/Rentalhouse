package com.example.rentalhub.domain.usecase

import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.model.RentAlertType
import com.example.rentalhub.domain.model.RentDueAlert
import com.example.rentalhub.domain.model.RentalMapping
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.repository.RentalRepository
import com.example.rentalhub.domain.util.RentFineCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

class GetRentDueAlertsUseCase @Inject constructor(
    private val rentalRepository: RentalRepository,
    private val paymentRepository: PaymentRepository
) {
    private val monthKeyFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
    private val monthLabelFormat = SimpleDateFormat("MMM yyyy", Locale.getDefault())

    operator fun invoke(upcomingWindowDays: Int = 7): Flow<Pair<List<RentDueAlert>, List<RentDueAlert>>> {
        return combine(
            rentalRepository.getActiveWithDetails(),
            paymentRepository.getAll()
        ) { rentals, payments ->
            val alerts = rentals.mapNotNull { rental ->
                buildAlertForRental(rental, payments, upcomingWindowDays)
            }

            val overdue = alerts
                .filter { it.type == RentAlertType.OVERDUE }
                .sortedByDescending { it.daysOverdue }
            val upcoming = alerts
                .filter { it.type == RentAlertType.UPCOMING }
                .sortedBy { it.daysUntilDue }

            overdue to upcoming
        }
    }

    private fun buildAlertForRental(
        rental: RentalMapping,
        payments: List<com.example.rentalhub.domain.model.Payment>,
        upcomingWindowDays: Int
    ): RentDueAlert? {
        val now = RentFineCalculator.startOfDay(Calendar.getInstance())
        val paidMonths = payments
            .filter { it.rentalMappingId == rental.id && it.status == PaymentStatus.SUCCESS }
            .map { it.rentMonth }
            .toSet()

        val startCal = Calendar.getInstance().apply { timeInMillis = rental.rentStartDate }
        val monthCursor = Calendar.getInstance().apply {
            set(Calendar.YEAR, startCal.get(Calendar.YEAR))
            set(Calendar.MONTH, startCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, 1)
            clearTime()
        }

        var unpaidMonths = 0
        var earliestUnpaid: Calendar? = null

        while (isSameOrBeforeMonth(monthCursor, now)) {
            val monthKey = monthKeyFormat.format(monthCursor.time)
            if (!paidMonths.contains(monthKey)) {
                unpaidMonths++
                if (earliestUnpaid == null) {
                    earliestUnpaid = monthCursor.clone() as Calendar
                }
            }
            monthCursor.add(Calendar.MONTH, 1)
        }

        val unpaidMonth = earliestUnpaid ?: return null

        val dueCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, unpaidMonth.get(Calendar.YEAR))
            set(Calendar.MONTH, unpaidMonth.get(Calendar.MONTH))
            set(
                Calendar.DAY_OF_MONTH,
                minOf(rental.dueDay, getActualMaximum(Calendar.DAY_OF_MONTH))
            )
            clearTime()
        }

        val lateStartCal = dueCal.clone() as Calendar
        lateStartCal.add(Calendar.DAY_OF_MONTH, 1 + rental.gracePeriodDays)

        val tenantName = rental.customerName ?: "Tenant #${rental.customerId}"
        val propertyName = rental.propertyName ?: "Property"
        val rentMonth = monthKeyFormat.format(unpaidMonth.time)
        val rentMonthLabel = monthLabelFormat.format(unpaidMonth.time)
        val amountDue = unpaidMonths * rental.monthlyRent
        val lateFine = RentFineCalculator.calculateTotalFine(rental, payments, now)

        return if (!now.before(lateStartCal)) {
            val daysOverdue = RentFineCalculator.lateDaysForMonth(
                unpaidMonth.get(Calendar.YEAR),
                unpaidMonth.get(Calendar.MONTH),
                rental.dueDay,
                rental.gracePeriodDays,
                now
            )
            RentDueAlert(
                rentalMappingId = rental.id,
                tenantName = tenantName,
                propertyName = propertyName,
                rentMonth = rentMonth,
                rentMonthLabel = rentMonthLabel,
                amountDue = amountDue,
                lateFineAmount = lateFine,
                dueDateMillis = dueCal.timeInMillis,
                type = RentAlertType.OVERDUE,
                daysOverdue = daysOverdue,
                unpaidMonths = unpaidMonths
            )
        } else {
            val daysUntilDue = daysBetween(now, dueCal)
            if (daysUntilDue <= upcomingWindowDays) {
                RentDueAlert(
                    rentalMappingId = rental.id,
                    tenantName = tenantName,
                    propertyName = propertyName,
                    rentMonth = rentMonth,
                    rentMonthLabel = rentMonthLabel,
                    amountDue = amountDue,
                    dueDateMillis = dueCal.timeInMillis,
                    type = RentAlertType.UPCOMING,
                    daysUntilDue = daysUntilDue,
                    unpaidMonths = unpaidMonths
                )
            } else {
                null
            }
        }
    }

    private fun isSameOrBeforeMonth(first: Calendar, second: Calendar): Boolean {
        return first.get(Calendar.YEAR) < second.get(Calendar.YEAR) ||
            (first.get(Calendar.YEAR) == second.get(Calendar.YEAR) &&
                first.get(Calendar.MONTH) <= second.get(Calendar.MONTH))
    }

    private fun daysBetween(from: Calendar, to: Calendar): Int {
        val diffMs = to.timeInMillis - from.timeInMillis
        return (diffMs / (1000 * 60 * 60 * 24)).toInt().coerceAtLeast(0)
    }

    private fun Calendar.clearTime() {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
}
