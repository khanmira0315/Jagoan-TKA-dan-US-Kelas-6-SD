package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Playful Sunlit Arcade-Scholar Palette
val CobaltPrimary = Color(0xFF2563EB)
val CobaltDark = Color(0xFF1D4ED8)
val CobaltContainer = Color(0xFFDBEAFE)
val OnCobaltContainer = Color(0xFF1E3A8A)

val MarigoldGold = Color(0xFFF59E0B)
val MarigoldDark = Color(0xFFD97706)
val MarigoldContainer = Color(0xFFFEF3C7)
val OnMarigoldContainer = Color(0xFF78350F)

val EmeraldWin = Color(0xFF10B981)
val EmeraldDark = Color(0xFF059669)
val EmeraldContainer = Color(0xFFD1FAE5)
val OnEmeraldContainer = Color(0xFF065F46)

val CoralDanger = Color(0xFFF43F5E)
val CoralDark = Color(0xFFE11D48)
val CoralContainer = Color(0xFFFFE4E6)
val OnCoralContainer = Color(0xFF881337)

// Warm Cream Light Surfaces
val SunlitBg = Color(0xFFFFF9F0)
val WarmSurface = Color(0xFFFFFFFF)
val WarmSurfaceVariant = Color(0xFFF4ECE0)
val WarmOutline = Color(0xFFE5DAC9)
val InkDark = Color(0xFF1E293B)
val InkMuted = Color(0xFF64748B)

// Cozy Indigo Night Dark Surfaces
val NightBg = Color(0xFF12182B)
val NightSurface = Color(0xFF1B233D)
val NightSurfaceVariant = Color(0xFF253052)
val NightOutline = Color(0xFF34426D)
val NightInk = Color(0xFFF1F5F9)
val NightInkMuted = Color(0xFF94A3B8)

// Distinct Subject Colors
val SubjectBahasa = Color(0xFF2563EB)
val SubjectMath = Color(0xFFEA580C)
val SubjectIpas = Color(0xFF059669)
val SubjectPancasila = Color(0xFFDC2626)
val SubjectEnglish = Color(0xFF0D9488)
val SubjectPjok = Color(0xFF0284C7)
val SubjectSeni = Color(0xFFC026D3)
val SubjectMulok = Color(0xFF4F46E5)

fun subjectColor(name: String): Color = when (name) {
    "Bahasa Indonesia" -> SubjectBahasa
    "Matematika" -> SubjectMath
    "IPAS" -> SubjectIpas
    "Pendidikan Pancasila" -> SubjectPancasila
    "Bahasa Inggris" -> SubjectEnglish
    "PJOK" -> SubjectPjok
    "Seni Budaya" -> SubjectSeni
    "Muatan Lokal" -> SubjectMulok
    else -> CobaltPrimary
}

fun subjectDarkColor(name: String): Color = when (name) {
    "Bahasa Indonesia" -> Color(0xFF1D4ED8)
    "Matematika" -> Color(0xFFC2410C)
    "IPAS" -> Color(0xFF047857)
    "Pendidikan Pancasila" -> Color(0xFFB91C1C)
    "Bahasa Inggris" -> Color(0xFF0F766E)
    "PJOK" -> Color(0xFF0369A1)
    "Seni Budaya" -> Color(0xFFA21CAF)
    "Muatan Lokal" -> Color(0xFF3730A3)
    else -> CobaltDark
}

fun difficultyColor(difficulty: String): Color = when (difficulty.lowercase()) {
    "mudah" -> EmeraldDark
    "sedang" -> MarigoldDark
    "sulit" -> CoralDark
    else -> CobaltPrimary
}
