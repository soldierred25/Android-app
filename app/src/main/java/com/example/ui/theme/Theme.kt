package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = IndigoAccent,
  onPrimary = Color.White,
  primaryContainer = IndigoAccentContainer,
  onPrimaryContainer = Color(0xFF142159),
  secondary = MintAccent,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFD6EFE3),
  onSecondaryContainer = Color(0xFF0E3827),
  tertiary = AmberAccent,
  background = PaperLightBackground,
  onBackground = InkLightPrimary,
  surface = PaperLightSurface,
  onSurface = InkLightPrimary,
  surfaceVariant = PaperLightSurfaceVariant,
  onSurfaceVariant = InkLightSecondary,
  outline = OutlineLight,
  error = CoralError,
  onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
  primary = IndigoAccentDark,
  onPrimary = Color(0xFF101D52),
  primaryContainer = IndigoAccentDarkContainer,
  onPrimaryContainer = Color(0xFFDDE3FF),
  secondary = MintAccentDark,
  onSecondary = Color(0xFF093826),
  secondaryContainer = Color(0xFF1A4735),
  onSecondaryContainer = Color(0xFFBDF2DA),
  tertiary = AmberAccentDark,
  background = PaperDarkBackground,
  onBackground = InkDarkPrimary,
  surface = PaperDarkSurface,
  onSurface = InkDarkPrimary,
  surfaceVariant = PaperDarkSurfaceVariant,
  onSurfaceVariant = InkDarkSecondary,
  outline = OutlineDark,
  error = CoralErrorDark,
  onError = Color(0xFF471212),
)

private val BargehShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

val LocalIsDarkTheme = staticCompositionLocalOf { false }

@Composable
fun BargehTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = BargehTypography,
      shapes = BargehShapes,
      content = content,
    )
  }
}
