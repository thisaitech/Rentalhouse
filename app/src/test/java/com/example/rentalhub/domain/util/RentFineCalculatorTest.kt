package com.example.rentalhub.domain.util

import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentMethod
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.model.RentalMapping
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

/** SRS §8: fine = late days x fine per day, counted only after the grace period. */
class RentFineCalculatorTest {

    private fun dayOf(year: Int, month: Int, day: Int): Calendar =
        Calendar.getInstance().apply {
            set(year, month, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

    @Test
    fun `no late days before the due date`() {
        val lateDays = RentFineCalculator.lateDaysForMonth(
            year = 2026,
            month = Calendar.MARCH,
            dueDay = 5,
            gracePeriodDays = 0,
            now = dayOf(2026, Calendar.MARCH, 3)
        )
        assertEquals(0, lateDays)
    }

    @Test
    fun `no late days on the due date itself`() {
        val lateDays = RentFineCalculator.lateDaysForMonth(
            year = 2026,
            month = Calendar.MARCH,
            dueDay = 5,
            gracePeriodDays = 0,
            now = dayOf(2026, Calendar.MARCH, 5)
        )
        assertEquals(0, lateDays)
    }

    @Test
    fun `first late day is the day after the due date`() {
        val lateDays = RentFineCalculator.lateDaysForMonth(
            year = 2026,
            month = Calendar.MARCH,
            dueDay = 5,
            gracePeriodDays = 0,
            now = dayOf(2026, Calendar.MARCH, 6)
        )
        assertEquals(1, lateDays)
    }

    @Test
    fun `grace period pushes the first late day back`() {
        val lateDays = RentFineCalculator.lateDaysForMonth(
            year = 2026,
            month = Calendar.MARCH,
            dueDay = 5,
            gracePeriodDays = 3,
            now = dayOf(2026, Calendar.MARCH, 9)
        )
        assertEquals(1, lateDays)
    }

    @Test
    fun `due day clamps to the last day of a short month`() {
        val lateDays = RentFineCalculator.lateDaysForMonth(
            year = 2026,
            month = Calendar.FEBRUARY,
            dueDay = 31,
            gracePeriodDays = 0,
            now = dayOf(2026, Calendar.MARCH, 1)
        )
        assertEquals(1, lateDays)
    }

    @Test
    fun `unpaid months accumulate fines and paid months are skipped`() {
        val rental = RentalMapping(
            id = 1,
            customerId = 1,
            propertyIdRef = 1,
            rentStartDate = dayOf(2026, Calendar.JANUARY, 1).timeInMillis,
            monthlyRent = 10_000.0,
            dueDay = 5,
            gracePeriodDays = 0,
            finePerDay = 50.0
        )
        val payments = listOf(
            payment(rentalId = 1, month = "2026-01", status = PaymentStatus.SUCCESS),
            payment(rentalId = 1, month = "2026-02", status = PaymentStatus.FAILED)
        )

        // On 10 Mar: Jan is paid, Feb is 33 days late, Mar is 5 days late.
        val fine = RentFineCalculator.calculateTotalFine(
            rental = rental,
            payments = payments,
            now = dayOf(2026, Calendar.MARCH, 10)
        )

        val februaryLateDays = 33
        val marchLateDays = 5
        assertEquals((februaryLateDays + marchLateDays) * 50.0, fine, 0.001)
    }

    @Test
    fun `inactive lease accrues no fine`() {
        val rental = RentalMapping(
            id = 2,
            customerId = 1,
            propertyIdRef = 1,
            rentStartDate = dayOf(2025, Calendar.JANUARY, 1).timeInMillis,
            monthlyRent = 10_000.0,
            finePerDay = 50.0,
            isActive = false
        )
        val fine = RentFineCalculator.calculateTotalFine(
            rental = rental,
            payments = emptyList(),
            now = dayOf(2026, Calendar.MARCH, 10)
        )
        assertEquals(0.0, fine, 0.001)
    }

    private fun payment(rentalId: Long, month: String, status: PaymentStatus) = Payment(
        id = 0,
        rentalMappingId = rentalId,
        transactionId = "TXN-$month",
        paymentDate = System.currentTimeMillis(),
        rentMonth = month,
        rentAmount = 10_000.0,
        fineAmount = 0.0,
        totalPaid = 10_000.0,
        paymentMethod = PaymentMethod.UPI,
        status = status
    )
}
