package com.example.rentalhub.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * Currency, date and number formatting shared across the whole app so that every
 * screen, PDF and report renders amounts identically.
 */
object Formatters {

    private val INDIA = Locale("en", "IN")

    private val dayMonthYear = SimpleDateFormat("dd MMM yyyy", INDIA)
    private val dayMonthYearTime = SimpleDateFormat("dd MMM yyyy, hh:mm a", INDIA)
    private val monthYear = SimpleDateFormat("MMM yyyy", INDIA)
    private val monthKey = SimpleDateFormat("yyyy-MM", Locale.US)
    private val dayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val fileStamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US)

    /**
     * Indian digit grouping: three digits closest to the decimal point, then pairs
     * (1234567.8 -> "12,34,567.80"). DecimalFormat only supports one group size,
     * so the separators are inserted by hand.
     */
    private fun groupIndian(value: Double, decimals: Int): String {
        val negative = value < 0
        val fixed = String.format(Locale.US, "%.${decimals}f", abs(value))
        val whole = fixed.substringBefore('.')
        val fraction = fixed.substringAfter('.', "")

        val grouped = if (whole.length <= 3) {
            whole
        } else {
            val head = whole.dropLast(3)
            val tail = whole.takeLast(3)
            val headGrouped = head.reversed().chunked(2).joinToString(",").reversed()
            "$headGrouped,$tail"
        }
        return buildString {
            if (negative) append('-')
            append(grouped)
            if (fraction.isNotEmpty()) append('.').append(fraction)
        }
    }

    /** "₹12,34,567.89" */
    fun currency(amount: Double): String = "₹" + groupIndian(amount, 2)

    /** "₹12,34,567" — for dashboard tiles where paise are noise. */
    fun currencyCompact(amount: Double): String = "₹" + groupIndian(amount, 0)

    /** Currency without the symbol, for CSV columns and PDF tables. */
    fun amount(value: Double): String = groupIndian(value, 2)

    /** "₹12.5K" / "₹1.2L" / "₹2.4Cr" for tight stat cards. */
    fun currencyShort(amount: Double): String {
        val sign = if (amount < 0) "-" else ""
        val v = abs(amount)
        return when {
            v >= 1_00_00_000 -> "$sign₹%.2fCr".format(v / 1_00_00_000)
            v >= 1_00_000 -> "$sign₹%.2fL".format(v / 1_00_000)
            v >= 1_000 -> "$sign₹%.1fK".format(v / 1_000)
            else -> sign + "₹" + groupIndian(v, 0)
        }
    }

    fun date(millis: Long): String = dayMonthYear.format(Date(millis))

    fun dateTime(millis: Long): String = dayMonthYearTime.format(Date(millis))

    fun monthLabel(millis: Long): String = monthYear.format(Date(millis))

    /** Converts a stored "yyyy-MM" key into a readable "Mar 2026". */
    fun monthKeyToLabel(key: String): String = runCatching {
        monthKey.parse(key)?.let { monthYear.format(it) }
    }.getOrNull() ?: key

    fun monthKeyOf(millis: Long): String = monthKey.format(Date(millis))

    fun dayKeyOf(millis: Long): String = dayKey.format(Date(millis))

    fun fileTimestamp(millis: Long = System.currentTimeMillis()): String = fileStamp.format(Date(millis))

    /** "Today", "Yesterday", "3 days ago", else the full date. */
    fun relativeDay(millis: Long): String {
        val days = daysBetween(millis, System.currentTimeMillis())
        return when {
            days == 0 -> "Today"
            days == 1 -> "Yesterday"
            days in 2..6 -> "$days days ago"
            else -> date(millis)
        }
    }

    /** Whole calendar days from [from] to [to], ignoring time of day. */
    fun daysBetween(from: Long, to: Long): Int {
        val a = startOfDay(from)
        val b = startOfDay(to)
        return ((b - a) / 86_400_000L).toInt()
    }

    fun startOfDay(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun endOfDay(millis: Long): Long = startOfDay(millis) + 86_400_000L - 1

    fun startOfMonth(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = startOfDay(millis)
        set(Calendar.DAY_OF_MONTH, 1)
    }.timeInMillis

    fun endOfMonth(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = startOfMonth(millis)
        add(Calendar.MONTH, 1)
    }.timeInMillis - 1

    fun startOfYear(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = startOfDay(millis)
        set(Calendar.DAY_OF_YEAR, 1)
    }.timeInMillis

    /** Masks all but the last 4 characters, e.g. Aadhaar "XXXX XXXX 1234". */
    fun maskTail(value: String, visible: Int = 4): String {
        val digits = value.filter { !it.isWhitespace() }
        if (digits.length <= visible) return digits
        val masked = "X".repeat(digits.length - visible) + digits.takeLast(visible)
        return masked.chunked(4).joinToString(" ")
    }

    fun percent(part: Int, total: Int): String =
        if (total <= 0) "0%" else "${part * 100 / total}%"
}
