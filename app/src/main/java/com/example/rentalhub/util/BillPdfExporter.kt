package com.example.rentalhub.util

import android.content.Context
import android.content.Intent
import com.example.rentalhub.domain.model.Bill
import com.example.rentalhub.domain.model.BillStatus
import com.example.rentalhub.util.pdf.DocumentShare
import com.example.rentalhub.util.pdf.PdfDocumentBuilder
import java.io.File

object BillPdfExporter {

    fun sharePdf(context: Context, bill: Bill): Intent? {
        val file = createPdfFile(context, bill) ?: return null
        return DocumentShare.shareIntent(
            context = context,
            file = file,
            subject = "Bill ${bill.billNumber}",
            body = billSummaryText(bill)
        )
    }

    fun viewIntent(context: Context, bill: Bill): Intent? {
        val file = createPdfFile(context, bill) ?: return null
        return DocumentShare.viewIntent(context, file)
    }

    fun saveToDownloads(context: Context, bill: Bill): String? {
        val file = createPdfFile(context, bill) ?: return null
        return DocumentShare.saveToDownloads(context, file, "${bill.billNumber}.pdf")
    }

    fun createPdfFile(context: Context, bill: Bill): File? = runCatching {
        val builder = PdfDocumentBuilder()
        builder.footer("RentalHub • Computer generated bill, no signature required.")
        builder.header(
            title = "Monthly Rent Bill",
            subtitle = "RentalHub — Rental House & Shop Management",
            documentRef = bill.billNumber
        )

        val overdue = bill.status == BillStatus.UNPAID && System.currentTimeMillis() > bill.dueDate
        builder.statusPill(
            text = when {
                bill.status == BillStatus.PAID -> "Paid"
                overdue -> "Overdue"
                else -> "Unpaid"
            },
            color = when {
                bill.status == BillStatus.PAID -> PdfDocumentBuilder.SUCCESS_GREEN
                overdue -> PdfDocumentBuilder.DANGER_RED
                else -> PdfDocumentBuilder.WARNING_AMBER
            }
        )

        builder.sectionTitle("Bill Details")
        builder.keyValueGrid(
            listOf(
                "Billing Month" to Formatters.monthKeyToLabel(bill.billingMonth),
                "Bill Date" to Formatters.date(bill.billDate),
                "Due Date" to Formatters.date(bill.dueDate),
                "Bill Number" to bill.billNumber
            )
        )

        builder.sectionTitle("Tenant & Property")
        builder.keyValueGrid(
            listOf(
                "Tenant" to bill.tenantName,
                "Property" to bill.propertyDisplay
            )
        )

        builder.sectionTitle("Charges")
        builder.table(
            headers = listOf("Description", "Amount"),
            rows = buildList {
                add(listOf("Monthly rent", Formatters.currency(bill.rentAmount)))
                if (bill.electricityCharge > 0) add(listOf("Electricity (EB)", Formatters.currency(bill.electricityCharge)))
                if (bill.waterCharge > 0) add(listOf("Water", Formatters.currency(bill.waterCharge)))
                if (bill.maintenanceCharge > 0) add(listOf("Maintenance", Formatters.currency(bill.maintenanceCharge)))
                if (bill.otherCharges > 0) add(listOf("Other charges", Formatters.currency(bill.otherCharges)))
            },
            weights = listOf(0.72f, 0.28f),
            alignEnd = setOf(1)
        )

        builder.totalStrip(
            label = "Total Amount Due",
            value = Formatters.currency(bill.totalAmount),
            color = if (bill.status == BillStatus.PAID) {
                PdfDocumentBuilder.SUCCESS_GREEN
            } else {
                PdfDocumentBuilder.BRAND_TEAL
            }
        )

        builder.paragraph(
            "Please settle this bill on or before ${Formatters.date(bill.dueDate)}. " +
                "Late payments attract a per-day fine as agreed in your rental terms."
        )

        val dir = File(context.cacheDir, "bills").apply { mkdirs() }
        builder.writeTo(File(dir, "${bill.billNumber}.pdf"))
    }.getOrNull()

    fun billSummaryText(bill: Bill): String = buildString {
        appendLine("Bill Number: ${bill.billNumber}")
        appendLine("Billing Month: ${Formatters.monthKeyToLabel(bill.billingMonth)}")
        appendLine("Bill Date: ${Formatters.date(bill.billDate)}")
        appendLine("Due Date: ${Formatters.date(bill.dueDate)}")
        appendLine("Tenant: ${bill.tenantName}")
        appendLine("Property: ${bill.propertyDisplay}")
        appendLine("Rent: ${Formatters.currency(bill.rentAmount)}")
        if (bill.electricityCharge > 0) appendLine("Electricity: ${Formatters.currency(bill.electricityCharge)}")
        if (bill.waterCharge > 0) appendLine("Water: ${Formatters.currency(bill.waterCharge)}")
        if (bill.maintenanceCharge > 0) appendLine("Maintenance: ${Formatters.currency(bill.maintenanceCharge)}")
        if (bill.otherCharges > 0) appendLine("Other: ${Formatters.currency(bill.otherCharges)}")
        appendLine("Total: ${Formatters.currency(bill.totalAmount)}")
        append("Status: ${bill.status.name}")
    }
}
