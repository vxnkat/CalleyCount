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
    primary = Color(0xFF6D3DF2),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE9E1FF),
    onPrimaryContainer = Color(0xFF2A0F73),
    secondary = Color(0xFF2B8CFF),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCEBFF),
    onSecondaryContainer = Color(0xFF0B3A70),
    background = Color(0xFFF7F5FD),
    onBackground = Color(0xFF15121F),
    surface = Color.White,
    onSurface = Color(0xFF15121F),
    surfaceVariant = Color(0xFFEEE9FA),
    onSurfaceVariant = Color(0xFF6B6683),
    outline = Color(0xFF9893B0),
    outlineVariant = Color(0xFFE5E0F4),
    error = Color(0xFFD93F45),
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFF3EFFC),
    surfaceContainerHighest = Color(0xFFEEE9FA),
)

private val DarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFF9D75FF),
    onPrimary = Color(0xFF1B0B45),
    primaryContainer = Color(0xFF2E2260),
    onPrimaryContainer = Color(0xFFE6DDFF),
    secondary = Color(0xFF3DB5FF),
    onSecondary = Color(0xFF00263D),
    secondaryContainer = Color(0xFF123B57),
    onSecondaryContainer = Color(0xFFCFEAFF),
    background = Color(0xFF0C0C10),
    onBackground = Color(0xFFF1EFF7),
    surface = Color(0xFF17171D),
    onSurface = Color(0xFFF1EFF7),
    surfaceVariant = Color(0xFF24242D),
    onSurfaceVariant = Color(0xFF9692AB),
    outline = Color(0xFF6C6883),
    outlineVariant = Color(0xFF2B2A36),
    error = Color(0xFFFF6369),
    surfaceContainerLow = Color(0xFF17171D),
    surfaceContainer = Color(0xFF17171D),
    surfaceContainerHigh = Color(0xFF1F1F27),
    surfaceContainerHighest = Color(0xFF24242D),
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
