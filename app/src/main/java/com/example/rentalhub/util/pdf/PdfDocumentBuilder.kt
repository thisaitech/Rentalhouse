package com.example.rentalhub.util.pdf

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream

/**
 * Small layout engine over [PdfDocument] so bills, receipts and reports share one
 * visual language: branded header band, key/value blocks, tables and a total strip.
 *
 * All coordinates are A4 points (595 x 842).
 */
class PdfDocumentBuilder(
    private val brandColor: Int = BRAND_TEAL,
    private val accentColor: Int = BRAND_NAVY
) {
    private val document = PdfDocument()
    private var page: PdfDocument.Page? = null
    private var canvas: Canvas? = null
    private var pageNumber = 0
    private var cursorY = 0f

    private val titlePaint = paint(22f, Typeface.BOLD, Color.WHITE)
    private val subtitlePaint = paint(11f, Typeface.NORMAL, 0xFFD7F5F0.toInt())
    private val sectionPaint = paint(12.5f, Typeface.BOLD, accentColor)
    private val labelPaint = paint(10f, Typeface.NORMAL, GREY_600)
    private val valuePaint = paint(11f, Typeface.BOLD, GREY_900)
    private val bodyPaint = paint(10.5f, Typeface.NORMAL, GREY_800)
    private val tableHeaderPaint = paint(9.5f, Typeface.BOLD, Color.WHITE)
    private val footerPaint = paint(8.5f, Typeface.NORMAL, GREY_500)
    private val totalLabelPaint = paint(13f, Typeface.BOLD, Color.WHITE)
    private val totalValuePaint = paint(17f, Typeface.BOLD, Color.WHITE)
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = GREY_200
        strokeWidth = 0.8f
    }

    val contentWidth: Float get() = PAGE_WIDTH - MARGIN * 2

    /** Starts a new page; called automatically by [header] and on overflow. */
    fun newPage() {
        finishPage()
        pageNumber++
        val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNumber).create()
        page = document.startPage(info)
        canvas = page!!.canvas
        cursorY = MARGIN
    }

    private fun requireCanvas(): Canvas = canvas ?: run { newPage(); canvas!! }

    /** Reserves [needed] points; breaks to a new page when the footer zone would be hit. */
    private fun ensureSpace(needed: Float) {
        if (cursorY + needed > PAGE_HEIGHT - FOOTER_ZONE) newPage()
    }

    fun header(title: String, subtitle: String, documentRef: String? = null) {
        if (page == null) newPage()
        val c = requireCanvas()
        fillPaint.color = brandColor
        c.drawRect(0f, 0f, PAGE_WIDTH, HEADER_HEIGHT, fillPaint)

        // Subtle darker strip at the bottom of the band for depth.
        fillPaint.color = darken(brandColor, 0.82f)
        c.drawRect(0f, HEADER_HEIGHT - 5f, PAGE_WIDTH, HEADER_HEIGHT, fillPaint)

        c.drawText(title, MARGIN, 42f, titlePaint)
        c.drawText(subtitle, MARGIN, 62f, subtitlePaint)

        if (documentRef != null) {
            val refPaint = paint(11f, Typeface.BOLD, Color.WHITE).apply {
                textAlign = Paint.Align.RIGHT
            }
            c.drawText(documentRef, PAGE_WIDTH - MARGIN, 42f, refPaint)
        }
        cursorY = HEADER_HEIGHT + 26f
    }

    fun sectionTitle(text: String) {
        ensureSpace(30f)
        val c = requireCanvas()
        c.drawText(text.uppercase(), MARGIN, cursorY, sectionPaint)
        cursorY += 6f
        fillPaint.color = brandColor
        c.drawRect(MARGIN, cursorY, MARGIN + 34f, cursorY + 2.5f, fillPaint)
        cursorY += 18f
    }

    /** Two-column grid of label/value pairs — used for bill and receipt metadata. */
    fun keyValueGrid(entries: List<Pair<String, String>>, columns: Int = 2) {
        val colWidth = contentWidth / columns
        var index = 0
        while (index < entries.size) {
            ensureSpace(34f)
            val c = requireCanvas()
            for (col in 0 until columns) {
                val entry = entries.getOrNull(index + col) ?: continue
                val x = MARGIN + col * colWidth
                c.drawText(entry.first.uppercase(), x, cursorY, labelPaint)
                c.drawText(ellipsize(entry.second, valuePaint, colWidth - 12f), x, cursorY + 14f, valuePaint)
            }
            cursorY += 34f
            index += columns
        }
        cursorY += 4f
    }

    /**
     * Renders a table. [weights] must sum to 1 and [alignEnd] marks right-aligned
     * (numeric) columns.
     */
    fun table(
        headers: List<String>,
        rows: List<List<String>>,
        weights: List<Float>,
        alignEnd: Set<Int> = emptySet()
    ) {
        if (headers.isEmpty()) return
        drawTableHeader(headers, weights)
        rows.forEachIndexed { rowIndex, row ->
            if (cursorY + ROW_HEIGHT > PAGE_HEIGHT - FOOTER_ZONE) {
                newPage()
                drawTableHeader(headers, weights)
            }
            val c = requireCanvas()
            if (rowIndex % 2 == 1) {
                fillPaint.color = GREY_050
                c.drawRect(MARGIN, cursorY, PAGE_WIDTH - MARGIN, cursorY + ROW_HEIGHT, fillPaint)
            }
            var x = MARGIN
            row.forEachIndexed { colIndex, cell ->
                val w = contentWidth * (weights.getOrNull(colIndex) ?: 0f)
                val textPaint = Paint(bodyPaint)
                if (colIndex in alignEnd) {
                    textPaint.textAlign = Paint.Align.RIGHT
                    c.drawText(ellipsize(cell, textPaint, w - 10f), x + w - 6f, cursorY + 14f, textPaint)
                } else {
                    c.drawText(ellipsize(cell, textPaint, w - 10f), x + 6f, cursorY + 14f, textPaint)
                }
                x += w
            }
            cursorY += ROW_HEIGHT
            c.drawLine(MARGIN, cursorY, PAGE_WIDTH - MARGIN, cursorY, linePaint)
        }
        cursorY += 14f
    }

    private fun drawTableHeader(headers: List<String>, weights: List<Float>) {
        ensureSpace(ROW_HEIGHT * 2)
        val c = requireCanvas()
        fillPaint.color = accentColor
        c.drawRoundRect(
            RectF(MARGIN, cursorY, PAGE_WIDTH - MARGIN, cursorY + ROW_HEIGHT),
            3f, 3f, fillPaint
        )
        var x = MARGIN
        headers.forEachIndexed { index, header ->
            val w = contentWidth * (weights.getOrNull(index) ?: 0f)
            c.drawText(header.uppercase(), x + 6f, cursorY + 14f, tableHeaderPaint)
            x += w
        }
        cursorY += ROW_HEIGHT
    }

    /** Right-aligned label/amount line, used for charge breakdowns. */
    fun amountLine(label: String, value: String, emphasise: Boolean = false) {
        ensureSpace(22f)
        val c = requireCanvas()
        val lPaint = if (emphasise) paint(11f, Typeface.BOLD, GREY_900) else bodyPaint
        val vPaint = Paint(if (emphasise) valuePaint else bodyPaint).apply {
            textAlign = Paint.Align.RIGHT
        }
        c.drawText(label, MARGIN + contentWidth * 0.45f, cursorY + 12f, lPaint)
        c.drawText(value, PAGE_WIDTH - MARGIN - 6f, cursorY + 12f, vPaint)
        cursorY += 20f
    }

    /** Filled strip that closes a document with the headline amount. */
    fun totalStrip(label: String, value: String, color: Int = brandColor) {
        ensureSpace(52f)
        val c = requireCanvas()
        fillPaint.color = color
        c.drawRoundRect(
            RectF(MARGIN, cursorY, PAGE_WIDTH - MARGIN, cursorY + 44f),
            6f, 6f, fillPaint
        )
        c.drawText(label, MARGIN + 16f, cursorY + 28f, totalLabelPaint)
        val vPaint = Paint(totalValuePaint).apply { textAlign = Paint.Align.RIGHT }
        c.drawText(value, PAGE_WIDTH - MARGIN - 16f, cursorY + 29f, vPaint)
        cursorY += 60f
    }

    /** Rounded status pill, e.g. PAID / SUCCESS / OVERDUE. */
    fun statusPill(text: String, color: Int) {
        ensureSpace(34f)
        val c = requireCanvas()
        val pillPaint = paint(10f, Typeface.BOLD, color)
        val width = pillPaint.measureText(text.uppercase()) + 24f
        fillPaint.color = withAlpha(color, 30)
        c.drawRoundRect(RectF(MARGIN, cursorY, MARGIN + width, cursorY + 22f), 11f, 11f, fillPaint)
        c.drawText(text.uppercase(), MARGIN + 12f, cursorY + 15f, pillPaint)
        cursorY += 34f
    }

    fun paragraph(text: String) {
        val words = text.split(" ")
        var line = StringBuilder()
        val maxWidth = contentWidth
        words.forEach { word ->
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (bodyPaint.measureText(candidate) > maxWidth) {
                drawLineOfText(line.toString())
                line = StringBuilder(word)
            } else {
                line = StringBuilder(candidate)
            }
        }
        if (line.isNotEmpty()) drawLineOfText(line.toString())
        cursorY += 6f
    }

    private fun drawLineOfText(text: String) {
        ensureSpace(16f)
        requireCanvas().drawText(text, MARGIN, cursorY + 10f, bodyPaint)
        cursorY += 15f
    }

    fun divider() {
        ensureSpace(14f)
        requireCanvas().drawLine(MARGIN, cursorY, PAGE_WIDTH - MARGIN, cursorY, linePaint)
        cursorY += 14f
    }

    fun spacer(height: Float = 10f) {
        cursorY += height
    }

    /**
     * Sets the note stamped at the bottom of every page. Must be called before any
     * content is added, because each page draws its footer as it is finished.
     */
    fun footer(note: String) {
        footerText = note
    }

    fun writeTo(file: File): File {
        finishPage()
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()
        return file
    }

    private var footerText: String = ""

    private fun finishPage() {
        val current = page ?: return
        val c = current.canvas
        c.drawLine(MARGIN, PAGE_HEIGHT - 46f, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 46f, linePaint)
        if (footerText.isNotEmpty()) {
            c.drawText(footerText, MARGIN, PAGE_HEIGHT - 30f, footerPaint)
        }
        val pagePaint = Paint(footerPaint).apply { textAlign = Paint.Align.RIGHT }
        c.drawText("Page $pageNumber", PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 30f, pagePaint)
        document.finishPage(current)
        page = null
        canvas = null
    }

    private fun paint(size: Float, style: Int, colorValue: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size
        typeface = Typeface.create(Typeface.SANS_SERIF, style)
        color = colorValue
    }

    private fun ellipsize(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var cut = text
        while (cut.isNotEmpty() && paint.measureText("$cut…") > maxWidth) {
            cut = cut.dropLast(1)
        }
        return "$cut…"
    }

    companion object {
        const val PAGE_WIDTH = 595f
        const val PAGE_HEIGHT = 842f
        const val MARGIN = 40f
        private const val HEADER_HEIGHT = 86f
        private const val FOOTER_ZONE = 64f
        private const val ROW_HEIGHT = 20f

        val BRAND_TEAL = 0xFF14B8A6.toInt()
        val BRAND_NAVY = 0xFF0B1220.toInt()
        val SUCCESS_GREEN = 0xFF16A34A.toInt()
        val WARNING_AMBER = 0xFFD97706.toInt()
        val DANGER_RED = 0xFFDC2626.toInt()

        private val GREY_050 = 0xFFF6F8FA.toInt()
        private val GREY_200 = 0xFFE2E8F0.toInt()
        private val GREY_500 = 0xFF94A3B8.toInt()
        private val GREY_600 = 0xFF64748B.toInt()
        private val GREY_800 = 0xFF334155.toInt()
        private val GREY_900 = 0xFF0F172A.toInt()

        private fun darken(color: Int, factor: Float): Int = Color.rgb(
            (Color.red(color) * factor).toInt().coerceIn(0, 255),
            (Color.green(color) * factor).toInt().coerceIn(0, 255),
            (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        )

        private fun withAlpha(color: Int, alpha: Int): Int =
            Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }
}
