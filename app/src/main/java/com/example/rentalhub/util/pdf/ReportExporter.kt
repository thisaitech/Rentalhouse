package com.example.rentalhub.util.pdf

import android.content.Context
import com.example.rentalhub.domain.model.ReportType
import com.example.rentalhub.domain.model.ReportsSnapshot
import com.example.rentalhub.util.Formatters
import java.io.File

/**
 * Renders a [ReportsSnapshot] as either a branded PDF or a CSV file.
 *
 * [ReportType.OVERVIEW] exports every section; any other type exports just that one,
 * so owners can share a single focused report.
 */
object ReportExporter {

    fun createPdf(context: Context, snapshot: ReportsSnapshot, type: ReportType): File? = runCatching {
        val builder = PdfDocumentBuilder()
        builder.footer("RentalHub • Generated ${Formatters.dateTime(snapshot.generatedAt)}")
        builder.header(
            title = type.title,
            subtitle = "RentalHub — Rental House & Shop Management",
            documentRef = snapshot.range.label
        )

        val sections = if (type == ReportType.OVERVIEW) exportableSections else listOf(type)
        if (type == ReportType.OVERVIEW) writeSummary(builder, snapshot)
        sections.forEach { section -> writeSection(builder, snapshot, section) }

        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        builder.writeTo(File(dir, fileName(type, "pdf")))
    }.getOrNull()

    fun createCsv(context: Context, snapshot: ReportsSnapshot, type: ReportType): File? = runCatching {
        val sections = if (type == ReportType.OVERVIEW) exportableSections else listOf(type)
        val text = buildString {
            appendLine("RentalHub ${type.title}")
            appendLine("Period,${escape(snapshot.range.label)}")
            appendLine("Generated,${escape(Formatters.dateTime(snapshot.generatedAt))}")
            appendLine()
            sections.forEach { section ->
                val table = tableFor(snapshot, section) ?: return@forEach
                appendLine(section.title)
                appendLine(table.headers.joinToString(",") { escape(it) })
                table.rows.forEach { row -> appendLine(row.joinToString(",") { escape(it) }) }
                appendLine()
            }
        }
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        File(dir, fileName(type, "csv")).apply { writeText(text) }
    }.getOrNull()

    fun fileName(type: ReportType, extension: String): String =
        "RentalHub-${type.name.lowercase().replace('_', '-')}-${Formatters.fileTimestamp()}.$extension"

    private val exportableSections = listOf(
        ReportType.COLLECTIONS_DAILY,
        ReportType.COLLECTIONS_MONTHLY,
        ReportType.DUE,
        ReportType.OUTSTANDING,
        ReportType.FINE,
        ReportType.PROPERTY,
        ReportType.OCCUPANCY,
        ReportType.CUSTOMER
    )

    private fun writeSummary(builder: PdfDocumentBuilder, snapshot: ReportsSnapshot) {
        val f = snapshot.financial
        builder.sectionTitle("Financial Summary — ${snapshot.range.label}")
        builder.keyValueGrid(
            listOf(
                "Rent Collected" to Formatters.currency(f.rentCollected),
                "Fine Collected" to Formatters.currency(f.fineCollected),
                "Total Collected" to Formatters.currency(f.totalCollected),
                "Transactions" to "${f.transactionCount} (${f.successCount} success)",
                "Rent Outstanding" to Formatters.currency(f.rentOutstanding),
                "Fine Outstanding" to Formatters.currency(f.fineOutstanding)
            )
        )
        builder.totalStrip("Total Outstanding", Formatters.currency(f.totalOutstanding), PdfDocumentBuilder.DANGER_RED)
    }

    private fun writeSection(builder: PdfDocumentBuilder, snapshot: ReportsSnapshot, type: ReportType) {
        val table = tableFor(snapshot, type) ?: return
        builder.sectionTitle(type.title)
        if (table.rows.isEmpty()) {
            builder.paragraph("No records for this period.")
            builder.spacer()
            return
        }
        builder.table(
            headers = table.headers,
            rows = table.rows,
            weights = table.weights,
            alignEnd = table.alignEnd
        )
    }

    private data class ReportTable(
        val headers: List<String>,
        val rows: List<List<String>>,
        val weights: List<Float>,
        val alignEnd: Set<Int> = emptySet()
    )

    private fun tableFor(snapshot: ReportsSnapshot, type: ReportType): ReportTable? = when (type) {
        ReportType.OVERVIEW -> null

        ReportType.COLLECTIONS_DAILY -> ReportTable(
            headers = listOf("Date", "Txns", "Rent", "Fine", "Total"),
            rows = snapshot.dailyCollections.map {
                listOf(
                    Formatters.date(it.periodStart),
                    it.transactions.toString(),
                    Formatters.amount(it.rentCollected),
                    Formatters.amount(it.fineCollected),
                    Formatters.amount(it.total)
                )
            },
            weights = listOf(0.28f, 0.12f, 0.2f, 0.2f, 0.2f),
            alignEnd = setOf(1, 2, 3, 4)
        )

        ReportType.COLLECTIONS_MONTHLY -> ReportTable(
            headers = listOf("Month", "Txns", "Rent", "Fine", "Total"),
            rows = snapshot.monthlyCollections.map {
                listOf(
                    it.label,
                    it.transactions.toString(),
                    Formatters.amount(it.rentCollected),
                    Formatters.amount(it.fineCollected),
                    Formatters.amount(it.total)
                )
            },
            weights = listOf(0.28f, 0.12f, 0.2f, 0.2f, 0.2f),
            alignEnd = setOf(1, 2, 3, 4)
        )

        ReportType.DUE -> ReportTable(
            headers = listOf("Tenant", "Property", "Due Month", "Due Date", "Days Late", "Amount"),
            rows = snapshot.dues.map {
                listOf(
                    it.tenantName,
                    it.propertyName,
                    it.rentMonthLabel,
                    if (it.dueDate > 0) Formatters.date(it.dueDate) else "—",
                    it.daysOverdue.toString(),
                    Formatters.amount(it.amountDue)
                )
            },
            weights = listOf(0.2f, 0.22f, 0.15f, 0.16f, 0.11f, 0.16f),
            alignEnd = setOf(4, 5)
        )

        ReportType.OUTSTANDING -> ReportTable(
            headers = listOf("Tenant", "Property", "Months", "Rent Due", "Fine Due", "Total"),
            rows = snapshot.outstanding.map {
                listOf(
                    it.tenantName,
                    it.propertyName,
                    it.unpaidMonths.toString(),
                    Formatters.amount(it.rentOutstanding),
                    Formatters.amount(it.fineOutstanding),
                    Formatters.amount(it.total)
                )
            },
            weights = listOf(0.22f, 0.24f, 0.1f, 0.15f, 0.14f, 0.15f),
            alignEnd = setOf(2, 3, 4, 5)
        )

        ReportType.FINE -> ReportTable(
            headers = listOf("Tenant", "Property", "Fine/Day", "Days Late", "Collected", "Pending"),
            rows = snapshot.fines.map {
                listOf(
                    it.tenantName,
                    it.propertyName,
                    Formatters.amount(it.finePerDay),
                    it.overdueDays.toString(),
                    Formatters.amount(it.fineCollected),
                    Formatters.amount(it.fineOutstanding)
                )
            },
            weights = listOf(0.22f, 0.24f, 0.14f, 0.12f, 0.14f, 0.14f),
            alignEnd = setOf(2, 3, 4, 5)
        )

        ReportType.PROPERTY -> ReportTable(
            headers = listOf("Ref", "Name", "Type", "Status", "Rent", "Tenant"),
            rows = snapshot.properties.map {
                listOf(
                    it.propertyRef,
                    it.name,
                    it.type.displayName(),
                    it.status.name,
                    Formatters.amount(it.monthlyRent),
                    it.tenantName ?: "—"
                )
            },
            weights = listOf(0.13f, 0.24f, 0.14f, 0.14f, 0.15f, 0.2f),
            alignEnd = setOf(4)
        )

        ReportType.OCCUPANCY -> ReportTable(
            headers = listOf("Type", "Total", "Occupied", "Vacant", "Occupancy"),
            rows = snapshot.occupancy.byType.map {
                listOf(
                    it.type.displayName(),
                    it.total.toString(),
                    it.occupied.toString(),
                    it.vacant.toString(),
                    "${it.occupancyRate}%"
                )
            } + listOf(
                listOf(
                    "ALL",
                    snapshot.occupancy.total.toString(),
                    snapshot.occupancy.occupied.toString(),
                    snapshot.occupancy.vacant.toString(),
                    "${snapshot.occupancy.occupancyRate}%"
                )
            ),
            weights = listOf(0.3f, 0.17f, 0.18f, 0.17f, 0.18f),
            alignEnd = setOf(1, 2, 3, 4)
        )

        ReportType.CUSTOMER -> ReportTable(
            headers = listOf("Tenant", "Mobile", "Property", "Rent", "Paid", "Outstanding"),
            rows = snapshot.customers.map {
                listOf(
                    it.name,
                    it.mobile,
                    it.propertyName,
                    Formatters.amount(it.monthlyRent),
                    Formatters.amount(it.totalPaid),
                    Formatters.amount(it.outstanding + it.fineOutstanding)
                )
            },
            weights = listOf(0.2f, 0.16f, 0.22f, 0.14f, 0.14f, 0.14f),
            alignEnd = setOf(3, 4, 5)
        )
    }

    private fun escape(value: String): String =
        if (value.contains(',') || value.contains('"') || value.contains('\n')) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }

    fun summaryText(snapshot: ReportsSnapshot, type: ReportType): String = buildString {
        appendLine("RentalHub — ${type.title}")
        appendLine("Period: ${snapshot.range.label}")
        appendLine("Collected: ${Formatters.currency(snapshot.financial.totalCollected)}")
        append("Outstanding: ${Formatters.currency(snapshot.financial.totalOutstanding)}")
    }
}
