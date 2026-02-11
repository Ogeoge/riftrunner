package com.riftrunner.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Set of Material typography styles to start with
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
)

// Bespoke color palette for RiftRunner
private val RiftNavy = Color(0xFF0D47A1)
private val RiftAmber = Color(0xFFFF8F00)
private val RiftTeal = Color(0xFF00796B)
private val RiftOffWhite = Color(0xFFFAFAFA)
private val RiftCharcoal = Color(0xFF212121)

private val RiftLightBlue = Color(0xFF64B5F6)
private val RiftLightAmber = Color(0xFFFFCA28)
private val RiftLightTeal = Color(0xFF4DB6AC)

private val DarkColorScheme = darkColorScheme(
    primary = RiftLightBlue,
    secondary = RiftLightAmber,
    tertiary = RiftLightTeal,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = RiftOffWhite,
    onSurface = RiftOffWhite
)

private val LightColorScheme = lightColorScheme(
    primary = RiftNavy,
    secondary = RiftAmber,
    tertiary = RiftTeal,
    background = RiftOffWhite,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Color.White,
    onBackground = RiftCharcoal,
    onSurface = RiftCharcoal
)

@Composable
fun RiftRunnerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+ but we use a bespoke theme.
    // Set to false to ensure brand colors are used.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            // isAppearanceLightStatusBars = true -> dark icons
            // isAppearanceLightStatusBars = false -> light icons
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography, // Assumes Typography is defined in Type.kt
        content = content
    )
}
