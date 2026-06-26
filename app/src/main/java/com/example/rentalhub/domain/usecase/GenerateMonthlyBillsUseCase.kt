package com.example.rentalhub.domain.usecase

import com.example.rentalhub.domain.model.Bill
import com.example.rentalhub.domain.model.BillStatus
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.repository.BillRepository
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.repository.PropertyRepository
import com.example.rentalhub.domain.repository.RentalRepository
import com.example.rentalhub.util.BillNotificationHelper
import kotlinx.coroutines.flow.firstOrNull
import java.util.Calendar
import javax.inject.Inject

class GenerateMonthlyBillsUseCase @Inject constructor(
    private val rentalRepository: RentalRepository,
    private val propertyRepository: PropertyRepository,
    private val paymentRepository: PaymentRepository,
    private val billRepository: BillRepository,
    private val billNotificationHelper: BillNotificationHelper
) {
    data class Result(
        val createdCount: Int,
        val billingMonth: String,
        val notificationsSent: Int
    )

    suspend operator fun invoke(
        targetMonth: Calendar = Calendar.getInstance(),
        sendNotifications: Boolean = true,
        forceRegenerate: Boolean = false
    ): Result {
        val monthCal = (targetMonth.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            clearTimeFields()
        }
        val billingMonth = formatMonthKey(monthCal)
        val billDate = monthCal.timeInMillis
        val activeRentals = rentalRepository.getActiveWithDetails().firstOrNull().orEmpty()
        var sequence = billRepository.countByBillingMonth(billingMonth)
        var createdCount = 0
        var notificationsSent = 0

        for (rental in activeRentals) {
            if (!forceRegenerate && billRepository.getByRentalAndMonth(rental.id, billingMonth) != null) {
                continue
            }

            val property = propertyRepository.getByIdSync(rental.propertyIdRef)
            val propertyRef = property?.propertyId.orEmpty()
            val dueDate = dueDateForMonth(monthCal, rental.dueDay)
            val payment = paymentRepository.getByRentalMappingAndMonth(rental.id, billingMonth).firstOrNull()
            val isPaid = payment?.status == PaymentStatus.SUCCESS

            sequence += 1
            val bill = Bill(
                billNumber = buildBillNumber(monthCal, sequence),
                billDate = billDate,
                dueDate = dueDate,
                billingMonth = billingMonth,
                rentalMappingId = rental.id,
                tenantName = rental.customerName.orEmpty().ifBlank { "Tenant #${rental.customerId}" },
                propertyName = rental.propertyName.orEmpty().ifBlank { "Property #${rental.propertyIdRef}" },
                propertyRef = propertyRef,
                rentAmount = rental.monthlyRent,
                totalAmount = rental.monthlyRent,
                status = if (isPaid) BillStatus.PAID else BillStatus.UNPAID
            )

            billRepository.insert(bill)
            createdCount += 1

            if (sendNotifications && bill.status == BillStatus.UNPAID) {
                billNotificationHelper.notifyTenantBill(bill)
                notificationsSent += 1
            }
        }

        if (createdCount > 0 && sendNotifications) {
            billNotificationHelper.notifyAdminBillsGenerated(createdCount, billingMonth)
        }

        return Result(createdCount, billingMonth, notificationsSent)
    }

    suspend fun invokeIfFirstOfMonth(sendNotifications: Boolean = true): Result? {
        val today = Calendar.getInstance()
        if (today.get(Calendar.DAY_OF_MONTH) != 1) return null
        return invoke(targetMonth = today, sendNotifications = sendNotifications)
    }

    private fun buildBillNumber(monthCal: Calendar, sequence: Int): String {
        val year = monthCal.get(Calendar.YEAR)
        val month = monthCal.get(Calendar.MONTH) + 1
        return "BILL-$year${month.toString().padStart(2, '0')}-${sequence.toString().padStart(3, '0')}"
    }

    private fun dueDateForMonth(monthCal: Calendar, dueDay: Int): Long {
        val dueCal = (monthCal.clone() as Calendar).apply {
            set(
                Calendar.DAY_OF_MONTH,
                minOf(dueDay, getActualMaximum(Calendar.DAY_OF_MONTH))
            )
        }
        return dueCal.timeInMillis
    }

    private fun formatMonthKey(cal: Calendar): String {
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        return "$year-${month.toString().padStart(2, '0')}"
    }

    private fun Calendar.clearTimeFields() {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
}
