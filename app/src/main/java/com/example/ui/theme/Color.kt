package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.model.NoteColor

val PaperLightBackground = Color(0xFFFAF9F6)
val PaperLightSurface = Color(0xFFFFFFFF)
val PaperLightSurfaceVariant = Color(0xFFF1EFE9)
val InkLightPrimary = Color(0xFF181A20)
val InkLightSecondary = Color(0xFF5D6370)
val OutlineLight = Color(0xFFE0DDD4)

val PaperDarkBackground = Color(0xFF121316)
val PaperDarkSurface = Color(0xFF1B1D23)
val PaperDarkSurfaceVariant = Color(0xFF252830)
val InkDarkPrimary = Color(0xFFF2F3F7)
val InkDarkSecondary = Color(0xFFA9B0BE)
val OutlineDark = Color(0xFF323640)

val IndigoAccent = Color(0xFF3E54AC)
val IndigoAccentContainer = Color(0xFFE1E6FF)
val IndigoAccentDark = Color(0xFF9FB0FF)
val IndigoAccentDarkContainer = Color(0xFF243578)

val MintAccent = Color(0xFF2B7A5B)
val MintAccentDark = Color(0xFF7FD4B0)
val AmberAccent = Color(0xFFB26A00)
val AmberAccentDark = Color(0xFFF5B85D)
val CoralError = Color(0xFFC94A4A)
val CoralErrorDark = Color(0xFFFF8E87)

data class NotePaletteColors(
  val container: Color,
  val border: Color,
  val swatch: Color,
)

fun NoteColor.resolvePalette(darkTheme: Boolean): NotePaletteColors =
  when (this) {
    NoteColor.NEUTRAL ->
      NotePaletteColors(
        container = if (darkTheme) Color(0xFF1E2027) else Color(0xFFFFFFFF),
        border = if (darkTheme) Color(0xFF323642) else Color(0xFFE3E0D7),
        swatch = if (darkTheme) Color(0xFF3A3E4A) else Color(0xFFF2F0EA),
      )
    NoteColor.MINT ->
      NotePaletteColors(
        container = if (darkTheme) Color(0xFF172E23) else Color(0xFFE7F6ED),
        border = if (darkTheme) Color(0xFF29523E) else Color(0xFFB7E0C7),
        swatch = Color(0xFF7DD3A2),
      )
    NoteColor.AMBER ->
      NotePaletteColors(
        container = if (darkTheme) Color(0xFF312714) else Color(0xFFFFF4DA),
        border = if (darkTheme) Color(0xFF5A4823) else Color(0xFFF1D493),
        swatch = Color(0xFFF4C55D),
      )
    NoteColor.SKY ->
      NotePaletteColors(
        container = if (darkTheme) Color(0xFF162739) else Color(0xFFE8F2FF),
        border = if (darkTheme) Color(0xFF2A486A) else Color(0xFFBCD7FA),
        swatch = Color(0xFF7EB6F7),
      )
    NoteColor.LAVENDER ->
      NotePaletteColors(
        container = if (darkTheme) Color(0xFF251E38) else Color(0xFFF1ECFF),
        border = if (darkTheme) Color(0xFF453768) else Color(0xFFD3C3FA),
        swatch = Color(0xFFB498F6),
      )
    NoteColor.CORAL ->
      NotePaletteColors(
        container = if (darkTheme) Color(0xFF361E20) else Color(0xFFFFECEB),
        border = if (darkTheme) Color(0xFF633639) else Color(0xFFF6C2BE),
        swatch = Color(0xFFF18F89),
      )
  }
