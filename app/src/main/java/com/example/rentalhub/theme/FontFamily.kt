package com.example.rentalhub.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.example.rentalhub.R

private val poppinsFontName = GoogleFont("Poppins")

private val poppinsFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val PoppinsFontFamily = FontFamily(
    Font(googleFont = poppinsFontName, fontProvider = poppinsFontProvider, weight = FontWeight.Normal),
    Font(googleFont = poppinsFontName, fontProvider = poppinsFontProvider, weight = FontWeight.Medium),
    Font(googleFont = poppinsFontName, fontProvider = poppinsFontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = poppinsFontName, fontProvider = poppinsFontProvider, weight = FontWeight.Bold)
)
