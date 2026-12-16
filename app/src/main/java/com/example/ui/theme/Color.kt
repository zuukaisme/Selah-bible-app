package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Warm Sacred Editorial Palette — Light
val IvoryParchment = Color(0xFFFAF7F0)
val SoftCream = Color(0xFFFFFFFF)
val WarmPaper = Color(0xFFF3EDE1)
val LinenSand = Color(0xFFE9E1D2)
val DeepCypress = Color(0xFF2D4F3E)
val CypressContainer = Color(0xFFD6E6DC)
val BurnishedGold = Color(0xFFB37D1E)
val GoldContainer = Color(0xFFF6E7C8)
val TerracottaClay = Color(0xFF9C4A3B)
val ClayContainer = Color(0xFFF6DDD8)
val EspressoInk = Color(0xFF1F1C18)
val MutedSepia = Color(0xFF5F584D)
val WarmOutline = Color(0xFFD3C9B8)

// Warm Sacred Editorial Palette — Dark
val ObsidianVelvet = Color(0xFF12110E)
val WarmCharcoal = Color(0xFF1C1A16)
val ElevatedBronze = Color(0xFF26231D)
val AgedTaupe = Color(0xFF332E27)
val SageOlive = Color(0xFF8CC0A3)
val DarkCypressContainer = Color(0xFF1D382B)
val CandlelightGold = Color(0xFFE5BA63)
val DarkGoldContainer = Color(0xFF423212)
val RoseClay = Color(0xFFDF8A7B)
val DarkClayContainer = Color(0xFF4A231C)
val ParchmentInk = Color(0xFFF3EDE2)
val WarmStone = Color(0xFFB6ADA0)
val DarkOutline = Color(0xFF474137)

// Verse Highlight Ink Colors
enum class HighlightPalette(
  val id: String,
  val label: String,
  val lightBg: Color,
  val darkBg: Color,
  val swatch: Color,
) {
  GOLD("GOLD", "Amber Gold", Color(0xFFFBE7B2), Color(0xFF534014), Color(0xFFD99B26)),
  OLIVE("OLIVE", "Sage Olive", Color(0xFFD9ECDD), Color(0xFF1E402B), Color(0xFF4A8B63)),
  SKY("SKY", "Morning Sky", Color(0xFFD8EAF7), Color(0xFF1A3A4F), Color(0xFF488BB8)),
  ROSE("ROSE", "Rose Clay", Color(0xFFF7DCD9), Color(0xFF4E2623), Color(0xFFC2645B)),
  LAVENDER("LAVENDER", "Dusk Violet", Color(0xFFE7DDF7), Color(0xFF35284D), Color(0xFF8468B8));

  companion object {
    fun fromId(id: String?): HighlightPalette? = entries.firstOrNull { it.id == id }
  }
}
