package com.example.rentalhub.domain.usecase

import com.example.rentalhub.domain.model.CollectionBucket
import com.example.rentalhub.domain.model.CustomerReportRow
import com.example.rentalhub.domain.model.DueReportRow
import com.example.rentalhub.domain.model.FinancialSummary
import com.example.rentalhub.domain.model.FineReportRow
import com.example.rentalhub.domain.model.OccupancyReport
import com.example.rentalhub.domain.model.OutstandingReportRow
import com.example.rentalhub.domain.model.Payment
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.model.Property
import com.example.rentalhub.domain.model.PropertyReportRow
import com.example.rentalhub.domain.model.PropertyStatus
import com.example.rentalhub.domain.model.PropertyType
import com.example.rentalhub.domain.model.RentalMapping
import com.example.rentalhub.domain.model.ReportPeriod
import com.example.rentalhub.domain.model.ReportsSnapshot
import com.example.rentalhub.domain.model.TypeOccupancy
import com.example.rentalhub.domain.repository.CustomerRepository
import com.example.rentalhub.domain.repository.PaymentRepository
import com.example.rentalhub.domain.repository.PropertyRepository
import com.example.rentalhub.domain.repository.RentalRepository
import com.example.rentalhub.domain.repository.UtilityRepository
import com.example.rentalhub.domain.util.RentFineCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * Aggregates every report required by SRS §14 into a single snapshot so the UI and
 * the PDF/CSV exporters always agree on the numbers.
 */
class BuildReportsSnapshotUseCase @Inject constructor(
    private val paymentRepository: PaymentRepository,
    private val propertyRepository: PropertyRepository,
    private val rentalRepository: RentalRepository,
    private val customerRepository: CustomerRepository,
    private val utilityRepository: UtilityRepository
) {
    private val monthKeyFormat = SimpleDateFormat("yyyy-MM", Locale.US)
    private val monthLabelFormat = SimpleDateFormat("MMM yyyy", Locale.getDefault())
    private val dayKeyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val dayLabelFormat = SimpleDateFormat("dd MMM", Locale.getDefault())

    operator fun invoke(period: ReportPeriod): Flow<ReportsSnapshot> = combine(
        paymentRepository.getAll(),
        propertyRepository.getAll(),
        rentalRepository.getAllWithDetails(),
        customerRepository.getAll(),
        utilityRepository.getAllEbUtilities()
    ) { payments, properties, rentals, customers, ebUtilities ->
        Aggregation(payments, properties, rentals, customers, ebUtilities)
    }.combine(utilityRepository.getAllWaterUtilities()) { aggregation, waterUtilities ->
        build(period, aggregation, waterUtilities)
    }

    private data class Aggregation(
        val payments: List<Payment>,
        val properties: List<Property>,
        val rentals: List<RentalMapping>,
        val customers: List<com.example.rentalhub.domain.model.Customer>,
        val ebUtilities: List<com.example.rentalhub.domain.model.EbUtility>
    )

    private fun build(
        period: ReportPeriod,
        data: Aggregation,
        waterUtilities: List<com.example.rentalhub.domain.model.WaterUtility>
    ): ReportsSnapshot {
        val range = period.range()
        val now = RentFineCalculator.startOfDay(Calendar.getInstance())

        val inRange = data.payments.filter { it.paymentDate in range }
        val successful = inRange.filter { it.status == PaymentStatus.SUCCESS }

        // ---- Outstanding & fines, computed per active lease ----
        val ledger = data.rentals.map { rental ->
            LeaseLedger(rental, data.payments.filter { it.rentalMappingId == rental.id }, now)
        }
        val activeLedger = ledger.filter { it.rental.isActive }

        val financial = FinancialSummary(
            rentCollected = successful.sumOf { it.rentAmount },
            fineCollected = successful.sumOf { it.fineAmount },
            totalCollected = successful.sumOf { it.totalPaid },
            transactionCount = inRange.size,
            successCount = successful.size,
            pendingCount = inRange.count { it.status == PaymentStatus.PENDING },
            failedCount = inRange.count { it.status == PaymentStatus.FAILED },
            rentOutstanding = activeLedger.sumOf { it.rentOutstanding },
            fineOutstanding = activeLedger.sumOf { it.fineOutstanding }
        )

        // ---- Property report ----
        val tenantByProperty = data.rentals
            .filter { it.isActive }
            .associateBy({ it.propertyIdRef }, { it.customerName ?: "Tenant #${it.customerId}" })
        val ebByProperty = data.ebUtilities.associateBy { it.propertyIdRef }
        val waterByProperty = waterUtilities.associateBy { it.propertyIdRef }

        val propertyRows = data.properties
            .sortedBy { it.name.lowercase() }
            .map { property ->
                PropertyReportRow(
                    propertyRef = property.propertyId.ifBlank { "#${property.id}" },
                    name = property.name,
                    type = property.type,
                    status = property.status,
                    monthlyRent = property.monthlyRent,
                    securityDeposit = property.securityDeposit,
                    tenantName = tenantByProperty[property.id],
                    ebServiceNumber = ebByProperty[property.id]?.ebServiceNumber,
                    waterConnectionNumber = waterByProperty[property.id]?.waterConnectionNumber
                )
            }

        // ---- Occupancy report ----
        val occupancy = OccupancyReport(
            total = data.properties.size,
            occupied = data.properties.count { it.status == PropertyStatus.OCCUPIED },
            vacant = data.properties.count { it.status == PropertyStatus.VACANT },
            maintenance = data.properties.count { it.status == PropertyStatus.MAINTENANCE },
            byType = PropertyType.entries.map { type ->
                val ofType = data.properties.filter { it.type == type }
                TypeOccupancy(
                    type = type,
                    total = ofType.size,
                    occupied = ofType.count { it.status == PropertyStatus.OCCUPIED },
                    vacant = ofType.count { it.status == PropertyStatus.VACANT }
                )
            }.filter { it.total > 0 },
            potentialMonthlyRent = data.properties.sumOf { it.monthlyRent },
            realisedMonthlyRent = data.rentals.filter { it.isActive }.sumOf { it.monthlyRent }
        )

        // ---- Customer report ----
        val ledgerByCustomer = ledger.groupBy { it.rental.customerId }
        val customerRows = data.customers
            .sortedBy { it.name.lowercase() }
            .map { customer ->
                val leases = ledgerByCustomer[customer.id].orEmpty()
                val active = leases.filter { it.rental.isActive }
                CustomerReportRow(
                    customerId = customer.id,
                    name = customer.name,
                    mobile = customer.mobile,
                    propertyName = active.firstOrNull()?.rental?.propertyName
                        ?: leases.firstOrNull()?.rental?.propertyName
                        ?: "—",
                    monthlyRent = active.sumOf { it.rental.monthlyRent },
                    totalPaid = leases.sumOf { it.totalPaid },
                    outstanding = active.sumOf { it.rentOutstanding },
                    fineOutstanding = active.sumOf { it.fineOutstanding },
                    unpaidMonths = active.sumOf { it.unpaidMonths },
                    isActive = active.isNotEmpty()
                )
            }

        // ---- Collection buckets ----
        val dailyCollections = successful
            .groupBy { dayKeyFormat.format(Date(it.paymentDate)) }
            .map { (key, group) ->
                CollectionBucket(
                    key = key,
                    label = dayLabelFormat.format(Date(group.first().paymentDate)),
                    periodStart = group.minOf { it.paymentDate },
                    transactions = group.size,
                    rentCollected = group.sumOf { it.rentAmount },
                    fineCollected = group.sumOf { it.fineAmount }
                )
            }
            .sortedByDescending { it.periodStart }

        // Monthly collections always span the last 12 months so the trend is readable
        // regardless of the selected period.
        val monthlyCollections = data.payments
            .filter { it.status == PaymentStatus.SUCCESS }
            .groupBy { monthKeyFormat.format(Date(it.paymentDate)) }
            .map { (key, group) ->
                CollectionBucket(
                    key = key,
                    label = monthLabelFormat.format(Date(group.first().paymentDate)),
                    periodStart = group.minOf { it.paymentDate },
                    transactions = group.size,
                    rentCollected = group.sumOf { it.rentAmount },
                    fineCollected = group.sumOf { it.fineAmount }
                )
            }
            .sortedByDescending { it.periodStart }
            .take(12)

        // ---- Due / outstanding / fine reports ----
        val dues = activeLedger
            .filter { it.unpaidMonths > 0 }
            .map { lease ->
                DueReportRow(
                    tenantName = lease.tenantName,
                    propertyName = lease.propertyName,
                    rentMonthLabel = lease.earliestUnpaidMonthLabel ?: "—",
                    amountDue = lease.rentOutstanding,
                    dueDate = lease.earliestDueDate ?: 0L,
                    daysOverdue = lease.daysOverdue,
                    fineAccrued = lease.fineOutstanding,
                    isOverdue = lease.daysOverdue > 0
                )
            }
            .sortedByDescending { it.daysOverdue }

        val outstanding = activeLedger
            .filter { it.rentOutstanding > 0 || it.fineOutstanding > 0 }
            .map { lease ->
                OutstandingReportRow(
                    tenantName = lease.tenantName,
                    propertyName = lease.propertyName,
                    unpaidMonths = lease.unpaidMonths,
                    rentOutstanding = lease.rentOutstanding,
                    fineOutstanding = lease.fineOutstanding
                )
            }
            .sortedByDescending { it.total }

        val fineCollectedByLease = successful.groupBy { it.rentalMappingId }
        val fines = ledger
            .map { lease ->
                FineReportRow(
                    tenantName = lease.tenantName,
                    propertyName = lease.propertyName,
                    finePerDay = lease.rental.finePerDay,
                    fineCollected = fineCollectedByLease[lease.rental.id]?.sumOf { it.fineAmount } ?: 0.0,
                    fineOutstanding = lease.fineOutstanding,
                    overdueDays = lease.daysOverdue
                )
            }
            .filter { it.fineCollected > 0 || it.fineOutstanding > 0 }
            .sortedByDescending { it.fineCollected + it.fineOutstanding }

        return ReportsSnapshot(
            range = range,
            financial = financial,
            properties = propertyRows,
            occupancy = occupancy,
            customers = customerRows,
            dailyCollections = dailyCollections,
            monthlyCollections = monthlyCollections,
            dues = dues,
            fines = fines,
            outstanding = outstanding
        )
    }

    /**
     * Per-lease rollup of unpaid months, outstanding rent and accrued fine.
     * Mirrors the rules used by the tenant dashboard so both agree.
     */
    private inner class LeaseLedger(
        val rental: RentalMapping,
        payments: List<Payment>,
        now: Calendar
    ) {
        val tenantName: String = rental.customerName ?: "Tenant #${rental.customerId}"
        val propertyName: String = rental.propertyName ?: "Property #${rental.propertyIdRef}"
        val totalPaid: Double = payments.filter { it.status == PaymentStatus.SUCCESS }.sumOf { it.totalPaid }

        var unpaidMonths: Int = 0
            private set
        var earliestUnpaidMonthLabel: String? = null
            private set
        var earliestDueDate: Long? = null
            private set
        var daysOverdue: Int = 0
            private set

        init {
            val paidMonths = payments
                .filter { it.status == PaymentStatus.SUCCESS }
                .map { it.rentMonth }
                .toSet()

            val startCal = Calendar.getInstance().apply { timeInMillis = rental.rentStartDate }
            val cursor = Calendar.getInstance().apply {
                set(Calendar.YEAR, startCal.get(Calendar.YEAR))
                set(Calendar.MONTH, startCal.get(Calendar.MONTH))
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }

            var earliest: Calendar? = null
            while (isSameOrBeforeMonth(cursor, now)) {
                if (!paidMonths.contains(monthKeyFormat.format(cursor.time))) {
                    unpaidMonths++
                    if (earliest == null) earliest = cursor.clone() as Calendar
                }
                cursor.add(Calendar.MONTH, 1)
            }

            earliest?.let { month ->
                earliestUnpaidMonthLabel = monthLabelFormat.format(month.time)
                val dueCal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, month.get(Calendar.YEAR))
                    set(Calendar.MONTH, month.get(Calendar.MONTH))
                    set(Calendar.DAY_OF_MONTH, minOf(rental.dueDay, getActualMaximum(Calendar.DAY_OF_MONTH)))
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }
                earliestDueDate = dueCal.timeInMillis
                daysOverdue = RentFineCalculator.lateDaysForMonth(
                    month.get(Calendar.YEAR),
                    month.get(Calendar.MONTH),
                    rental.dueDay,
                    rental.gracePeriodDays,
                    now
                )
            }
        }

        val rentOutstanding: Double = unpaidMonths * rental.monthlyRent
        val fineOutstanding: Double = RentFineCalculator.calculateTotalFine(rental, payments, now)

        private fun isSameOrBeforeMonth(first: Calendar, second: Calendar): Boolean =
            first.get(Calendar.YEAR) < second.get(Calendar.YEAR) ||
                (first.get(Calendar.YEAR) == second.get(Calendar.YEAR) &&
                    first.get(Calendar.MONTH) <= second.get(Calendar.MONTH))
    }
}
