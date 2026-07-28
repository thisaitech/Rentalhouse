package com.example.rentalhub.util.pdf

import android.content.Context
import com.example.rentalhub.domain.model.PaymentStatus
import com.example.rentalhub.domain.model.Receipt
import com.example.rentalhub.util.Formatters
import java.io.File

/**
 * Builds the tenant-facing payment receipt PDF required by SRS §13.
 */
object ReceiptPdfExporter {

    fun fileName(receipt: Receipt): String = "${receipt.receiptId}.pdf"

    fun createPdf(context: Context, receipt: Receipt, status: PaymentStatus): File? = runCatching {
        val builder = PdfDocumentBuilder()
        builder.footer("RentalHub • Computer generated receipt, no signature required.")
        builder.header(
            title = "Payment Receipt",
            subtitle = "RentalHub — Rental House & Shop Management",
            documentRef = receipt.receiptId
        )

        builder.statusPill(
            text = "Payment ${status.displayName()}",
            color = when (status) {
                PaymentStatus.SUCCESS -> PdfDocumentBuilder.SUCCESS_GREEN
                PaymentStatus.PENDING -> PdfDocumentBuilder.WARNING_AMBER
                PaymentStatus.FAILED -> PdfDocumentBuilder.DANGER_RED
            }
        )

        builder.sectionTitle("Transaction")
        builder.keyValueGrid(
            listOf(
                "Transaction ID" to receipt.transactionId,
                "Payment Date" to Formatters.dateTime(receipt.paymentDate),
                "Rent Month" to Formatters.monthKeyToLabel(receipt.rentMonth),
                "Payment Method" to receipt.paymentMethod.displayName
            )
        )

        builder.sectionTitle("Tenant")
        builder.keyValueGrid(
            listOf(
                "Name" to receipt.customerName,
                "Mobile" to receipt.customerMobile
            )
        )

        builder.sectionTitle("Property")
        builder.keyValueGrid(
            listOf(
                "Property" to receipt.propertyName,
                "Address" to receipt.propertyAddress
            )
        )

        builder.sectionTitle("Amount Breakdown")
        builder.table(
            headers = listOf("Description", "Amount"),
            rows = buildList {
                add(listOf("Rent for ${Formatters.monthKeyToLabel(receipt.rentMonth)}", Formatters.currency(receipt.rentAmount)))
                if (receipt.fineAmount > 0) {
                    add(listOf("Late payment fine", Formatters.currency(receipt.fineAmount)))
                }
            },
            weights = listOf(0.72f, 0.28f),
            alignEnd = setOf(1)
        )

        builder.totalStrip(
            label = "Total Paid",
            value = Formatters.currency(receipt.totalPaid),
            color = if (status == PaymentStatus.SUCCESS) {
                PdfDocumentBuilder.SUCCESS_GREEN
            } else {
                PdfDocumentBuilder.WARNING_AMBER
            }
        )

        builder.paragraph(
            "This receipt confirms the amount recorded against the tenant's rental account. " +
                "Generated on ${Formatters.dateTime(receipt.generatedAt)}."
        )

        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        builder.writeTo(File(dir, fileName(receipt)))
    }.getOrNull()

    fun summaryText(receipt: Receipt): String = buildString {
        appendLine("Receipt: ${receipt.receiptId}")
        appendLine("Transaction: ${receipt.transactionId}")
        appendLine("Tenant: ${receipt.customerName}")
        appendLine("Property: ${receipt.propertyName}")
        appendLine("Rent Month: ${Formatters.monthKeyToLabel(receipt.rentMonth)}")
        appendLine("Rent: ${Formatters.currency(receipt.rentAmount)}")
        if (receipt.fineAmount > 0) appendLine("Late Fine: ${Formatters.currency(receipt.fineAmount)}")
        appendLine("Total Paid: ${Formatters.currency(receipt.totalPaid)}")
        append("Paid on ${Formatters.dateTime(receipt.paymentDate)} via ${receipt.paymentMethod.displayName}")
    }
}
