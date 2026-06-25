package com.example.rentalhub.ui.util

fun filterTenDigitMobile(input: String): String =
    input.filter { it.isDigit() }.take(10)

fun isValidTenDigitMobile(mobile: String): Boolean =
    mobile.length == 10 && mobile.all { it.isDigit() }
