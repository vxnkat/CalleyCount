package com.vxnkat.calleycount.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.vxnkat.calleycount.R

private val LightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF2F63F2),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE1EAFF),
    onPrimaryContainer = Color(0xFF0B2A78),
    secondary = Color(0xFF7A5CFF),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEAE3FF),
    onSecondaryContainer = Color(0xFF2A1A78),
    background = Color(0xFFF3F6FF),
    onBackground = Color(0xFF0F1426),
    surface = Color.White,
    onSurface = Color(0xFF0F1426),
    surfaceVariant = Color(0xFFE9EEFB),
    onSurfaceVariant = Color(0xFF5F6A86),
    outline = Color(0xFF8D97B3),
    outlineVariant = Color(0xFFDDE4F5),
    error = Color(0xFFD93F45),
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFEFF3FD),
    surfaceContainerHighest = Color(0xFFE9EEFB),
)

private val DarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFF4F86FF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF16295C),
    onPrimaryContainer = Color(0xFFD9E4FF),
    secondary = Color(0xFF8B6CFF),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2A2060),
    onSecondaryContainer = Color(0xFFE6DDFF),
    background = Color(0xFF070A12),
    onBackground = Color(0xFFF2F5FF),
    surface = Color(0xFF0F1422),
    onSurface = Color(0xFFF2F5FF),
    surfaceVariant = Color(0xFF1A2236),
    onSurfaceVariant = Color(0xFF8E98B5),
    outline = Color(0xFF5B6685),
    outlineVariant = Color(0xFF232C44),
    error = Color(0xFFFF6369),
    surfaceContainerLow = Color(0xFF0F1422),
    surfaceContainer = Color(0xFF0F1422),
    surfaceContainerHigh = Color(0xFF151C2E),
    surfaceContainerHighest = Color(0xFF1A2236),
)

/** 0 = system, 1 = light, 2 = dark */
fun isDarkMode(mode: Int, systemDark: Boolean): Boolean = when (mode) {
    1 -> false
    2 -> true
    else -> systemDark
}

fun themeName(mode: Int): String = when (mode) {
    1 -> "Light"
    2 -> "Dark"
    else -> "System"
}

val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
)

private fun style(weight: FontWeight, size: Int, line: Int, spacing: Float = 0f) =
    TextStyle(fontFamily = Poppins, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp, letterSpacing = spacing.sp)

private val AppTypography = Typography(
    displaySmall = style(FontWeight.SemiBold, 30, 36, -0.4f),
    headlineLarge = style(FontWeight.Bold, 40, 46, -0.6f),
    headlineMedium = style(FontWeight.SemiBold, 24, 30, -0.2f),
    headlineSmall = style(FontWeight.SemiBold, 20, 26),
    titleLarge = style(FontWeight.SemiBold, 19, 25),
    titleMedium = style(FontWeight.Medium, 15, 21),
    titleSmall = style(FontWeight.Medium, 14, 20),
    bodyLarge = style(FontWeight.Normal, 15, 22),
    bodyMedium = style(FontWeight.Normal, 14, 20),
    bodySmall = style(FontWeight.Normal, 12, 17),
    labelLarge = style(FontWeight.Medium, 15, 20),
    labelMedium = style(FontWeight.Medium, 13, 18),
    labelSmall = style(FontWeight.Medium, 11, 14, 0.4f),
)

@Composable
fun CalleyTheme(mode: Int, systemDark: Boolean, content: @Composable () -> Unit) {
    val dark = isDarkMode(mode, systemDark)
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, typography = AppTypography) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
            content = content,
        )
    }
}

@Composable
fun isDarkBg(): Boolean = MaterialTheme.colorScheme.background.red < 0.5f
