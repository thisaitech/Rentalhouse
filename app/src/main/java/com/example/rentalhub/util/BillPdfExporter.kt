package com.example.rentalhub.util

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.rentalhub.domain.model.Bill
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BillPdfExporter {
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    fun sharePdf(context: Context, bill: Bill): Intent? {
        val file = createPdfFile(context, bill) ?: return null
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Bill ${bill.billNumber}")
            putExtra(Intent.EXTRA_TEXT, billSummaryText(bill))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun createPdfFile(context: Context, bill: Bill): File? {
        return runCatching {
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas
            val titlePaint = Paint().apply {
                textSize = 20f
                isFakeBoldText = true
            }
            val labelPaint = Paint().apply {
                textSize = 12f
                isFakeBoldText = true
            }
            val valuePaint = Paint().apply { textSize = 12f }

            var y = 48f
            canvas.drawText("RentalHub Monthly Bill", 40f, y, titlePaint)
            y += 28f
            listOf(
                "Bill Number" to bill.billNumber,
                "Bill Date" to dateFormat.format(Date(bill.billDate)),
                "Due Date" to dateFormat.format(Date(bill.dueDate)),
                "Tenant" to bill.tenantName,
                "Property" to bill.propertyDisplay,
                "Rent Amount" to "₹${"%.2f".format(bill.rentAmount)}",
                "Electricity Charge" to "₹${"%.2f".format(bill.electricityCharge)}",
                "Water Charge" to "₹${"%.2f".format(bill.waterCharge)}",
                "Maintenance Charge" to "₹${"%.2f".format(bill.maintenanceCharge)}",
                "Other Charges" to "₹${"%.2f".format(bill.otherCharges)}",
                "Total Amount" to "₹${"%.2f".format(bill.totalAmount)}",
                "Payment Status" to bill.status.name
            ).forEach { (label, value) ->
                canvas.drawText("$label:", 40f, y, labelPaint)
                canvas.drawText(value, 220f, y, valuePaint)
                y += 22f
            }

            document.finishPage(page)

            val dir = File(context.cacheDir, "bills").apply { mkdirs() }
            val file = File(dir, "${bill.billNumber}.pdf")
            FileOutputStream(file).use { document.writeTo(it) }
            document.close()
            file
        }.getOrNull()
    }

    fun billSummaryText(bill: Bill): String = buildString {
        appendLine("Bill Number: ${bill.billNumber}")
        appendLine("Bill Date: ${dateFormat.format(Date(bill.billDate))}")
        appendLine("Due Date: ${dateFormat.format(Date(bill.dueDate))}")
        appendLine("Tenant: ${bill.tenantName}")
        appendLine("Property: ${bill.propertyDisplay}")
        appendLine("Rent: ₹${"%.2f".format(bill.rentAmount)}")
        appendLine("Electricity: ₹${"%.2f".format(bill.electricityCharge)}")
        appendLine("Water: ₹${"%.2f".format(bill.waterCharge)}")
        appendLine("Maintenance: ₹${"%.2f".format(bill.maintenanceCharge)}")
        appendLine("Other: ₹${"%.2f".format(bill.otherCharges)}")
        appendLine("Total: ₹${"%.2f".format(bill.totalAmount)}")
        append("Status: ${bill.status.name}")
    }
}
