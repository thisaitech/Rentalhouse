package com.example.rentalhub.ui.util

fun filterTenDigitMobile(input: String): String =
    input.filter { it.isDigit() }.take(10)

fun isValidTenDigitMobile(mobile: String): Boolean =
    mobile.length == 10 && mobile.all { it.isDigit() }

/** Aadhaar / ID field — letters and digits allowed (spaces and punctuation stripped). */
fun filterAadhaar(input: String): String =
    input.filter { it.isLetterOrDigit() }.take(16)

fun isValidAadhaar(aadhaar: String): Boolean {
    if (aadhaar.isBlank()) return true
    return aadhaar.length in 8..16 && aadhaar.all { it.isLetterOrDigit() }
}

@Deprecated("Use filterAadhaar", ReplaceWith("filterAadhaar(input)"))
fun filterTwelveDigitAadhaar(input: String): String = filterAadhaar(input)

@Deprecated("Use isValidAadhaar", ReplaceWith("isValidAadhaar(aadhaar)"))
fun isValidTwelveDigitAadhaar(aadhaar: String): Boolean = isValidAadhaar(aadhaar)
