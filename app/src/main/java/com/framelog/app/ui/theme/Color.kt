package com.framelog.app.ui.theme

import androidx.compose.ui.graphics.Color

// Pure OLED obsidian canvas (Nano Banana Boards 1 & 2)
val VoidBlack = Color(0xFF08080A)
val StarAssetBg = Color(0xFF09090B)
val SurfaceDark = Color(0xFF121216)
val CardDark = Color(0xFF15151A)
val CardElevated = Color(0xFF1F1F27)
val BorderSubtle = Color(0xFF282833)

// Text hierarchy
val TextPrimary = Color(0xFFF6F6F8)
val TextSecondary = Color(0xFFA2A2B4)
val TextMuted = Color(0xFF666678)
val InkDark = Color(0xFF0B0B0E)

// Signature p6 Pastel Bento & p2/p7 Neon Accents
val BentoMint = Color(0xFFA6EEA2)
val BentoLilac = Color(0xFFEFA9DF)
val BentoCream = Color(0xFFEAEAF0)

val AuraLime = Color(0xFFE2F868)
val AuraMint = Color(0xFF9FF0B1)
val AuraCoral = Color(0xFFFF8A4C)
val CoralCapsule = Color(0xFFF58D8E)
val AuraPink = Color(0xFFFF4DB8)
val AuraCyan = Color(0xFF6CE5FF)
val AuraViolet = Color(0xFF6B66FF)
val AuraGold = Color(0xFFFFD166)

val AccentPalette = listOf(
    AuraLime,
    AuraCoral,
    AuraPink,
    AuraCyan,
    AuraViolet,
    BentoMint
)

fun accentForIndex(index: Int): Color =
    AccentPalette[(index and 0x7FFFFFFF) % AccentPalette.size]
