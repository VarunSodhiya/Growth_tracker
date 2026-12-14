package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Light Theme Tokens — Editorial Organic Focus
val LightBackground = Color(0xFFF7F5F0)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFECE8DF)
val LightPrimary = Color(0xFF0E6B4F)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFD2F3E4)
val LightOnPrimaryContainer = Color(0xFF053827)
val LightSecondary = Color(0xFFD97706)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFFEF3C7)
val LightOnSecondaryContainer = Color(0xFF78350F)
val LightTertiary = Color(0xFFC84B31)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFFDE4DF)
val LightOnTertiaryContainer = Color(0xFF6E1F10)
val LightOnBackground = Color(0xFF171C19)
val LightOnSurface = Color(0xFF171C19)
val LightOnSurfaceVariant = Color(0xFF5B645E)
val LightOutline = Color(0xFFD5CFC4)
val LightOutlineVariant = Color(0xFFE6E1D8)
val LightError = Color(0xFFBA1A1A)
val LightErrorContainer = Color(0xFFFFDAD6)
val LightOnErrorContainer = Color(0xFF410002)

// Dark Theme Tokens — Obsidian Pine
val DarkBackground = Color(0xFF0E1311)
val DarkSurface = Color(0xFF161E1A)
val DarkSurfaceVariant = Color(0xFF202B25)
val DarkPrimary = Color(0xFF4ADE9F)
val DarkOnPrimary = Color(0xFF052E1E)
val DarkPrimaryContainer = Color(0xFF114231)
val DarkOnPrimaryContainer = Color(0xFFB7F7D8)
val DarkSecondary = Color(0xFFFBBF24)
val DarkOnSecondary = Color(0xFF3F2300)
val DarkSecondaryContainer = Color(0xFF4A3107)
val DarkOnSecondaryContainer = Color(0xFFFDE68A)
val DarkTertiary = Color(0xFFF28472)
val DarkOnTertiary = Color(0xFF4F1307)
val DarkTertiaryContainer = Color(0xFF5A2218)
val DarkOnTertiaryContainer = Color(0xFFFFDAD3)
val DarkOnBackground = Color(0xFFEEF2EE)
val DarkOnSurface = Color(0xFFEEF2EE)
val DarkOnSurfaceVariant = Color(0xFFA3AFA8)
val DarkOutline = Color(0xFF323F38)
val DarkOutlineVariant = Color(0xFF25302A)
val DarkError = Color(0xFFFFB4AB)
val DarkErrorContainer = Color(0xFF93000A)
val DarkOnErrorContainer = Color(0xFFFFDAD6)

data class HabitAccent(
  val name: String,
  val lightColor: Color,
  val darkColor: Color,
)

val HabitAccentPalette =
  listOf(
    HabitAccent("Emerald", Color(0xFF0E6B4F), Color(0xFF4ADE9F)),
    HabitAccent("Amber", Color(0xFFD97706), Color(0xFFFBBF24)),
    HabitAccent("Teal", Color(0xFF0F766E), Color(0xFF2DD4BF)),
    HabitAccent("Coral", Color(0xFFC84B31), Color(0xFFF28472)),
    HabitAccent("Indigo", Color(0xFF3B5BDB), Color(0xFF818CF8)),
    HabitAccent("Plum", Color(0xFF9D174D), Color(0xFFF472B6)),
  )

fun habitAccentColor(index: Int, isDark: Boolean): Color {
  val safe = HabitAccentPalette[index.coerceIn(0, HabitAccentPalette.lastIndex)]
  return if (isDark) safe.darkColor else safe.lightColor
}
