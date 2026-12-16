package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = DeepCypress,
  onPrimary = Color.White,
  primaryContainer = CypressContainer,
  onPrimaryContainer = Color(0xFF0E2B1E),
  secondary = BurnishedGold,
  onSecondary = Color.White,
  secondaryContainer = GoldContainer,
  onSecondaryContainer = Color(0xFF3A2504),
  tertiary = TerracottaClay,
  onTertiary = Color.White,
  tertiaryContainer = ClayContainer,
  onTertiaryContainer = Color(0xFF3B120C),
  background = IvoryParchment,
  onBackground = EspressoInk,
  surface = SoftCream,
  onSurface = EspressoInk,
  surfaceVariant = WarmPaper,
  onSurfaceVariant = MutedSepia,
  surfaceContainerLowest = SoftCream,
  surfaceContainerLow = WarmPaper,
  surfaceContainer = LinenSand,
  outline = WarmOutline,
)

private val DarkColorScheme = darkColorScheme(
  primary = SageOlive,
  onPrimary = Color(0xFF0C261A),
  primaryContainer = DarkCypressContainer,
  onPrimaryContainer = Color(0xFFBDE3CD),
  secondary = CandlelightGold,
  onSecondary = Color(0xFF2D2004),
  secondaryContainer = DarkGoldContainer,
  onSecondaryContainer = Color(0xFFFFE1A3),
  tertiary = RoseClay,
  onTertiary = Color(0xFF38130E),
  tertiaryContainer = DarkClayContainer,
  onTertiaryContainer = Color(0xFFFFDAD3),
  background = ObsidianVelvet,
  onBackground = ParchmentInk,
  surface = WarmCharcoal,
  onSurface = ParchmentInk,
  surfaceVariant = ElevatedBronze,
  onSurfaceVariant = WarmStone,
  surfaceContainerLowest = ObsidianVelvet,
  surfaceContainerLow = WarmCharcoal,
  surfaceContainer = AgedTaupe,
  outline = DarkOutline,
)

private val SelahShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SelahBibleTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = SelahTypography,
    shapes = SelahShapes,
    content = content,
  )
}
