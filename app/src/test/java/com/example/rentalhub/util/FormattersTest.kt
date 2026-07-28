package com.example.rentalhub.util

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Indian digit grouping is hand-rolled because DecimalFormat only supports a single
 * group size, so the boundary cases are worth pinning down.
 */
class FormattersTest {

    @Test
    fun `groups the last three digits then pairs, not western thousands`() {
        assertEquals("₹12,34,567.89", Formatters.currency(1234567.89))
    }

    @Test
    fun `amounts under a thousand are not grouped`() {
        assertEquals("₹999.00", Formatters.currency(999.0))
        assertEquals("₹0.00", Formatters.currency(0.0))
    }

    @Test
    fun `first separator appears at one thousand`() {
        assertEquals("₹1,000.00", Formatters.currency(1000.0))
        assertEquals("₹1,00,000.00", Formatters.currency(100000.0))
        assertEquals("₹1,00,00,000.00", Formatters.currency(10000000.0))
    }

    @Test
    fun `negative amounts keep the sign outside the digits`() {
        assertEquals("₹-1,20,000.00", Formatters.currency(-120000.0))
    }

    @Test
    fun `compact currency drops the paise`() {
        assertEquals("₹12,34,568", Formatters.currencyCompact(1234567.89))
    }

    @Test
    fun `short currency uses lakh and crore`() {
        assertEquals("₹12.5K", Formatters.currencyShort(12500.0))
        assertEquals("₹1.20L", Formatters.currencyShort(120000.0))
        assertEquals("₹2.40Cr", Formatters.currencyShort(24000000.0))
    }

    @Test
    fun `aadhaar is masked except the last four digits`() {
        assertEquals("XXXX XXXX 1234", Formatters.maskTail("1234 5678 1234"))
    }
}
