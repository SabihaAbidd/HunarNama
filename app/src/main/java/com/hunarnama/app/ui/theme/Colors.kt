package com.hunarnama.app.ui.theme

import androidx.compose.ui.graphics.Color

// ── Hunar Nama brand palette ──────────────────────────────────────────────────
// Jungle ink + haldi gold + kitab cream — the colors of a handwritten record

object HunarNamaColors {

    // Primary — deep forest green, the cover of the nama
    val JungleInk         = Color(0xFF1A3A2A)
    val JungleInkLight    = Color(0xFF2C5C42)
    val JungleInkDark     = Color(0xFF0F2418)

    // Accent — haldi (turmeric) gold, craft and value
    val HaldiGold         = Color(0xFFC17D2A)
    val HaldiGoldLight    = Color(0xFFE09A45)
    val HaldiGoldDark     = Color(0xFF8F5C1A)

    // Background — kitab (book) cream, warm aged paper
    val KitabCream        = Color(0xFFFAF6EF)
    val KitabCreamDark    = Color(0xFFF0E8D8)

    // Onboarding — fresh lime, the energy of a new beginning
    val OnboardingLime      = Color(0xFFD7F24C)
    val OnboardingLimeDark  = Color(0xFFC3DE3E)
    val OnboardingLimeLight = Color(0xFFF0F6D9)

    // Semantic — match/success
    val GrowthGreen       = Color(0xFF2C6E49)
    val GrowthGreenLight  = Color(0xFFE8F5EE)

    // Semantic — gap/alert
    val GapRed            = Color(0xFFB33A2A)
    val GapRedLight       = Color(0xFFFAECE9)

    // Semantic — warning/rate gap
    val WarnAmber         = Color(0xFFBA7517)
    val WarnAmberLight    = Color(0xFFFDF0DC)

    // Neutrals
    val Charcoal          = Color(0xFF2C2C2A)
    val MidGray           = Color(0xFF6B6B68)
    val LightGray         = Color(0xFFD3D1C7)
    val White             = Color(0xFFFFFFFF)
    val CardSurface       = Color(0xFFFFFDF8)    // slightly warm white for cards

    // Gap severity colors
    fun gapColor(severity: String): Color = when (severity.uppercase()) {
        "CRITICAL" -> GapRed
        "HIGH"     -> Color(0xFFD4500A)
        "MODERATE" -> WarnAmber
        "LOW"      -> Color(0xFF639922)
        else       -> GrowthGreen
    }

    fun gapColorLight(severity: String): Color = when (severity.uppercase()) {
        "CRITICAL" -> GapRedLight
        "HIGH"     -> Color(0xFFFDF0E8)
        "MODERATE" -> WarnAmberLight
        "LOW"      -> Color(0xFFEAF3DE)
        else       -> GrowthGreenLight
    }
}
