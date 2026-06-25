package com.example.rentalhub.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val RentalHubDarkColorScheme = darkColorScheme(
    primary = Teal,
    onPrimary = TextOnGradient,
    primaryContainer = TealDark,
    onPrimaryContainer = TealLight,

    secondary = Purple,
    onSecondary = TextOnGradient,
    secondaryContainer = Purple,
    onSecondaryContainer = PurpleLight,

    tertiary = Amber,
    onTertiary = DarkNavy,
    tertiaryContainer = Amber,
    onTertiaryContainer = AmberLight,

    error = Red,
    onError = TextOnGradient,
    errorContainer = Red,
    onErrorContainer = RedLight,

    background = DarkNavy,
    onBackground = TextPrimary,

    surface = SurfaceElevated,
    onSurface = TextPrimary,
    surfaceVariant = Slate,
    onSurfaceVariant = TextSecondary,

    outline = SurfaceBorder,
    outlineVariant = SlateLight,

    inverseSurface = TextPrimary,
    inverseOnSurface = DarkNavy,
    inversePrimary = TealDark,

    surfaceTint = Teal,
    scrim = Color(0x99000000)
)

@Composable
fun RentalHubTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = RentalHubDarkColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = Color.Transparent.toArgb()
                window.navigationBarColor = DarkNavy.toArgb()
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
