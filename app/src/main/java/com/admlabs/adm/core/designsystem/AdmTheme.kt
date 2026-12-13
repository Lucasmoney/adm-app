package com.admlabs.adm.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Official ADM Visual Identity Tokens — directly mapped from REFERENCE_OFFICIAL.jpg.
 */
object AdmColors {
    val BgDeep = Color(0xFF08051C)
    val BgCanvas = Color(0xFF100B2C)
    val Card = Color(0xFF171039)
    val SurfaceElevated = Color(0xFF21134A)
    val BorderDefault = Color(0xFF3B2E7A)
    val BorderGlow = Color(0xFF6B42E8)

    val PurplePrimary = Color(0xFF792CFF)
    val PurpleGlow = Color(0xFFA84AFF)
    val Blue = Color(0xFF287DFA)
    val Cyan = Color(0xFF35C7F5)
    val Gold = Color(0xFFFFC447)
    val GoldDark = Color(0xFFD98A1C)
    val Pink = Color(0xFFE85ACB)
    val Green = Color(0xFF36D99A)
    val Red = Color(0xFFF35A70)

    val TextPrimary = Color(0xFFF8F6FF)
    val TextSecondary = Color(0xFFB5AECF)
    val TextMuted = Color(0xFF8C84B3)

    val PrimaryGradient = Brush.horizontalGradient(listOf(PurplePrimary, PurpleGlow))
    val VerticalHeroGradient = Brush.verticalGradient(listOf(Color(0xFF261658), Color(0xFF140D33)))
    val GoldGradient = Brush.horizontalGradient(listOf(Color(0xFFFFD15C), Color(0xFFF5A623)))
    val XpGradient = Brush.horizontalGradient(listOf(Color(0xFFFFC447), Color(0xFFFFE07D)))
    val CyanGradient = Brush.horizontalGradient(listOf(Blue, Cyan))
    val SpecialBannerGradient = Brush.horizontalGradient(listOf(Color(0xFF2B145C), Color(0xFF471B7A)))
    val CanvasGradient = Brush.verticalGradient(listOf(BgDeep, BgCanvas, BgDeep))
}

private val AdmDarkScheme = darkColorScheme(
    primary = AdmColors.PurplePrimary,
    onPrimary = AdmColors.TextPrimary,
    secondary = AdmColors.Cyan,
    onSecondary = AdmColors.BgDeep,
    tertiary = AdmColors.Gold,
    onTertiary = AdmColors.BgDeep,
    background = AdmColors.BgDeep,
    onBackground = AdmColors.TextPrimary,
    surface = AdmColors.Card,
    onSurface = AdmColors.TextPrimary,
    surfaceVariant = AdmColors.SurfaceElevated,
    onSurfaceVariant = AdmColors.TextSecondary,
    error = AdmColors.Red,
    onError = AdmColors.TextPrimary,
    outline = AdmColors.BorderDefault
)

val AdmTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Black,
        fontSize = 36.sp,
        letterSpacing = 3.sp,
        color = AdmColors.TextPrimary
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        color = AdmColors.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        color = AdmColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 23.sp,
        color = AdmColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = AdmColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = AdmColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        color = AdmColors.TextSecondary
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        color = AdmColors.TextMuted
    )
)

@Composable
fun AdmTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AdmDarkScheme,
        typography = AdmTypography,
        content = content
    )
}
