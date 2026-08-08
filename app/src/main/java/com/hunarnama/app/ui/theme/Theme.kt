package com.hunarnama.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val HunarNamaColorScheme = lightColorScheme(
    primary          = HunarNamaColors.JungleInk,
    onPrimary        = HunarNamaColors.KitabCream,
    primaryContainer = HunarNamaColors.JungleInkLight,

    secondary        = HunarNamaColors.HaldiGold,
    onSecondary      = HunarNamaColors.White,
    secondaryContainer = HunarNamaColors.WarnAmberLight,

    tertiary         = HunarNamaColors.GrowthGreen,
    onTertiary       = HunarNamaColors.White,

    background       = HunarNamaColors.KitabCream,
    onBackground     = HunarNamaColors.Charcoal,

    surface          = HunarNamaColors.CardSurface,
    onSurface        = HunarNamaColors.Charcoal,
    surfaceVariant   = HunarNamaColors.KitabCreamDark,

    error            = HunarNamaColors.GapRed,
    onError          = HunarNamaColors.White,

    outline          = HunarNamaColors.LightGray,
    outlineVariant   = HunarNamaColors.KitabCreamDark
)

val HunarNamaTypography = Typography(
    // Large display — product name
    displayLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        color = HunarNamaColors.JungleInk
    ),
    // Screen titles
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        color = HunarNamaColors.JungleInk
    ),
    // Card titles
    titleLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        color = HunarNamaColors.Charcoal
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        color = HunarNamaColors.Charcoal
    ),
    // Body text
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = HunarNamaColors.Charcoal,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = HunarNamaColors.MidGray,
        lineHeight = 20.sp
    ),
    // Urdu text — slightly larger for readability
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        color = HunarNamaColors.MidGray
    ),
    // Labels
    labelLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        color = HunarNamaColors.Charcoal
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        color = HunarNamaColors.MidGray
    )
)

@Composable
fun HunarNamaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HunarNamaColorScheme,
        typography = HunarNamaTypography,
        content = content
    )
}
