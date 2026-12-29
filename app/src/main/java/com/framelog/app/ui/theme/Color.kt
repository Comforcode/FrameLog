package com.framelog.app.ui.theme

import androidx.compose.ui.graphics.Color

// Deep dark obsidian canvas (p1, p4, p6, p7, p9)
val VoidBlack = Color(0xFF0B0B0E)
val SurfaceDark = Color(0xFF141419)
val CardDark = Color(0xFF1C1C23)
val CardElevated = Color(0xFF24242E)
val BorderSubtle = Color(0xFF2D2D3A)

// Text hierarchy
val TextPrimary = Color(0xFFF5F5F7)
val TextSecondary = Color(0xFFA0A0B2)
val TextMuted = Color(0xFF68687A)

// Signature aura & neon-pastel accents (p2, p5, p6, p7, p9)
val AuraLime = Color(0xFFC8F560)
val AuraMint = Color(0xFF9FF0B1)
val AuraCoral = Color(0xFFFF8A5B)
val AuraPink = Color(0xFFF49AC2)
val AuraCyan = Color(0xFF6CE5FF)
val AuraViolet = Color(0xFFA98BFF)
val AuraGold = Color(0xFFFFD166)

val AccentPalette = listOf(
    AuraLime,
    AuraCoral,
    AuraPink,
    AuraCyan,
    AuraViolet,
    AuraMint
)

fun accentForIndex(index: Int): Color =
    AccentPalette[(index and 0x7FFFFFFF) % AccentPalette.size]
