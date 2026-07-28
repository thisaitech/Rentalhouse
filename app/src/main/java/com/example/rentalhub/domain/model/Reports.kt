package com.example.rentalhub.domain.model

import java.util.Calendar

/**
 * Report domain models backing SRS §14 (Property, Occupancy, Customer, Daily
 * Collections, Monthly Collections, Due, Fine and Outstanding reports).
 */

enum class ReportType(val title: String, val shortTitle: String) {
    OVERVIEW("Overview", "Overview"),
    COLLECTIONS_DAILY("Daily Collections", "Daily"),
    COLLECTIONS_MONTHLY("Monthly Collections", "Monthly"),
    DUE("Due Report", "Due"),
    OUTSTANDING("Outstanding Report", "Outstanding"),
    FINE("Fine Report", "Fines"),
    PROPERTY("Property Report", "Property"),
    OCCUPANCY("Occupancy Report", "Occupancy"),
    CUSTOMER("Customer Report", "Customers")
}

enum class ReportPeriod(val label: String) {
    TODAY("Today"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    LAST_MONTH("Last Month"),
    THIS_YEAR("This Year"),
    ALL_TIME("All Time");

    /** Resolves the period into an absolute millisecond range. */
    fun range(now: Long = System.currentTimeMillis()): ReportRange {
        val cal = Calendar.getInstance().apply { timeInMillis = now }
        fun startOfDay(c: Calendar) = (c.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        return when (this) {
            TODAY -> {
                val start = startOfDay(cal).timeInMillis
                ReportRange(start, start + DAY_MS - 1, label)
            }
            THIS_WEEK -> {
                val c = startOfDay(cal)
                c.set(Calendar.DAY_OF_WEEK, c.firstDayOfWeek)
                ReportRange(c.timeInMillis, c.timeInMillis + 7 * DAY_MS - 1, label)
            }
            THIS_MONTH -> {
                val c = startOfDay(cal).apply { set(Calendar.DAY_OF_MONTH, 1) }
                val end = (c.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
                ReportRange(c.timeInMillis, end.timeInMillis - 1, label)
            }
            LAST_MONTH -> {
                val c = startOfDay(cal).apply { set(Calendar.DAY_OF_MONTH, 1); add(Calendar.MONTH, -1) }
                val end = (c.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
                ReportRange(c.timeInMillis, end.timeInMillis - 1, label)
            }
            THIS_YEAR -> {
                val c = startOfDay(cal).apply { set(Calendar.DAY_OF_YEAR, 1) }
                val end = (c.clone() as Calendar).apply { add(Calendar.YEAR, 1) }
                ReportRange(c.timeInMillis, end.timeInMillis - 1, label)
            }
            ALL_TIME -> ReportRange(0L, Long.MAX_VALUE, label)
        }
    }

    private companion object {
        const val DAY_MS = 86_400_000L
    }
}

data class ReportRange(val start: Long, val end: Long, val label: String) {
    operator fun contains(millis: Long): Boolean = millis in start..end
}

/** Headline numbers shown at the top of the reports screen. */
data class FinancialSummary(
    val rentCollected: Double = 0.0,
    val fineCollected: Double = 0.0,
    val totalCollected: Double = 0.0,
    val transactionCount: Int = 0,
    val successCount: Int = 0,
    val pendingCount: Int = 0,
    val failedCount: Int = 0,
    val rentOutstanding: Double = 0.0,
    val fineOutstanding: Double = 0.0
) {
    val totalOutstanding: Double get() = rentOutstanding + fineOutstanding
}

data class PropertyReportRow(
    val propertyRef: String,
    val name: String,
    val type: PropertyType,
    val status: PropertyStatus,
    val monthlyRent: Double,
    val securityDeposit: Double,
    val tenantName: String?,
    val ebServiceNumber: String?,
    val waterConnectionNumber: String?
)

data class TypeOccupancy(
    val type: PropertyType,
    val total: Int,
    val occupied: Int,
    val vacant: Int
) {
    val occupancyRate: Int get() = if (total == 0) 0 else occupied * 100 / total
}

data class OccupancyReport(
    val total: Int = 0,
    val occupied: Int = 0,
    val vacant: Int = 0,
    val maintenance: Int = 0,
    val byType: List<TypeOccupancy> = emptyList(),
    val potentialMonthlyRent: Double = 0.0,
    val realisedMonthlyRent: Double = 0.0
) {
    val occupancyRate: Int get() = if (total == 0) 0 else occupied * 100 / total
    val vacancyLoss: Double get() = (potentialMonthlyRent - realisedMonthlyRent).coerceAtLeast(0.0)
}

data class CustomerReportRow(
    val customerId: Long,
    val name: String,
    val mobile: String,
    val propertyName: String,
    val monthlyRent: Double,
    val totalPaid: Double,
    val outstanding: Double,
    val fineOutstanding: Double,
    val unpaidMonths: Int,
    val isActive: Boolean
)

data class CollectionBucket(
    val key: String,
    val label: String,
    val periodStart: Long,
    val transactions: Int,
    val rentCollected: Double,
    val fineCollected: Double
) {
    val total: Double get() = rentCollected + fineCollected
}

data class DueReportRow(
    val tenantName: String,
    val propertyName: String,
    val rentMonthLabel: String,
    val amountDue: Double,
    val dueDate: Long,
    val daysOverdue: Int,
    val fineAccrued: Double,
    val isOverdue: Boolean
)

data class FineReportRow(
    val tenantName: String,
    val propertyName: String,
    val finePerDay: Double,
    val fineCollected: Double,
    val fineOutstanding: Double,
    val overdueDays: Int
)

data class OutstandingReportRow(
    val tenantName: String,
    val propertyName: String,
    val unpaidMonths: Int,
    val rentOutstanding: Double,
    val fineOutstanding: Double
) {
    val total: Double get() = rentOutstanding + fineOutstanding
}

/** Everything the reports screen and the exported PDF/CSV need, for one period. */
data class ReportsSnapshot(
    val range: ReportRange = ReportPeriod.THIS_MONTH.range(),
    val generatedAt: Long = System.currentTimeMillis(),
    val financial: FinancialSummary = FinancialSummary(),
    val properties: List<PropertyReportRow> = emptyList(),
    val occupancy: OccupancyReport = OccupancyReport(),
    val customers: List<CustomerReportRow> = emptyList(),
    val dailyCollections: List<CollectionBucket> = emptyList(),
    val monthlyCollections: List<CollectionBucket> = emptyList(),
    val dues: List<DueReportRow> = emptyList(),
    val fines: List<FineReportRow> = emptyList(),
    val outstanding: List<OutstandingReportRow> = emptyList()
)
