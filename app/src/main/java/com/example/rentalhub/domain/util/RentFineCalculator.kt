package com.example.rentalhub.domain.util

import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.model.RentalMapping
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object RentRules {
    /** Last day of the month (31 clamps to 28/29/30 automatically). */
    const val DEFAULT_DUE_DAY = 31
    const val DEFAULT_GRACE_PERIOD_DAYS = 0
    const val DEFAULT_FINE_PER_DAY = 50.0
}

object RentFineCalculator {

    private val monthKeyFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())

    fun lateDaysForMonth(
        year: Int,
        month: Int,
        dueDay: Int,
        gracePeriodDays: Int = RentRules.DEFAULT_GRACE_PERIOD_DAYS,
        now: Calendar = startOfDay(Calendar.getInstance())
    ): Int {
        val dueCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(
                Calendar.DAY_OF_MONTH,
                minOf(dueDay, getActualMaximum(Calendar.DAY_OF_MONTH))
            )
            clearTime()
        }
        val lateStart = dueCal.clone() as Calendar
        lateStart.add(Calendar.DAY_OF_MONTH, 1 + gracePeriodDays)

        if (now.before(lateStart)) return 0
        return daysBetween(lateStart, now) + 1
    }

    fun calculateTotalFine(
        rental: RentalMapping,
        payments: List<Payment>,
        now: Calendar = startOfDay(Calendar.getInstance())
    ): Double {
        if (!rental.isActive) return 0.0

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

        var totalFine = 0.0
        while (isSameOrBeforeMonth(monthCursor, now)) {
            val monthKey = monthKeyFormat.format(monthCursor.time)
            if (!paidMonths.contains(monthKey)) {
                var lateDays = lateDaysForMonth(
                    monthCursor.get(Calendar.YEAR),
                    monthCursor.get(Calendar.MONTH),
                    rental.dueDay,
                    rental.gracePeriodDays,
                    now
                )
                // Never accrue fine for days before the tenant actually started the lease.
                if (monthCursor.get(Calendar.YEAR) == startCal.get(Calendar.YEAR) &&
                    monthCursor.get(Calendar.MONTH) == startCal.get(Calendar.MONTH)
                ) {
                    val leaseStartDay = startOfDay(
                        Calendar.getInstance().apply { timeInMillis = rental.rentStartDate }
                    )
                    val dueCal = Calendar.getInstance().apply {
                        set(Calendar.YEAR, monthCursor.get(Calendar.YEAR))
                        set(Calendar.MONTH, monthCursor.get(Calendar.MONTH))
                        set(
                            Calendar.DAY_OF_MONTH,
                            minOf(rental.dueDay, getActualMaximum(Calendar.DAY_OF_MONTH))
                        )
                        clearTime()
                    }
                    val lateStart = dueCal.clone() as Calendar
                    lateStart.add(Calendar.DAY_OF_MONTH, 1 + rental.gracePeriodDays)
                    if (leaseStartDay.after(lateStart)) {
                        // Occupancy began after the normal late window — fine from day after move-in.
                        lateDays = if (!now.after(leaseStartDay)) {
                            0
                        } else {
                            daysBetween(leaseStartDay, now)
                        }
                    }
                }
                totalFine += lateDays * rental.finePerDay
            }
            monthCursor.add(Calendar.MONTH, 1)
        }
        return totalFine
    }

    fun isMonthOverdue(
        year: Int,
        month: Int,
        dueDay: Int,
        gracePeriodDays: Int = RentRules.DEFAULT_GRACE_PERIOD_DAYS,
        now: Calendar = startOfDay(Calendar.getInstance())
    ): Boolean {
        return lateDaysForMonth(year, month, dueDay, gracePeriodDays, now) > 0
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

    fun startOfDay(calendar: Calendar): Calendar {
        return (calendar.clone() as Calendar).apply { clearTime() }
    }

    private fun Calendar.clearTime() {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
}
