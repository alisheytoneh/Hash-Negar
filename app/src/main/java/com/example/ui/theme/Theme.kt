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

private val DarkColorScheme = darkColorScheme(
  primary = AmberGold,
  onPrimary = Color(0xFF1C1100),
  primaryContainer = AmberGoldContainer,
  onPrimaryContainer = OnAmberGoldContainer,
  secondary = TealCipher,
  onSecondary = Color(0xFF00201C),
  secondaryContainer = TealCipherContainer,
  onSecondaryContainer = OnTealCipherContainer,
  tertiary = SkyInfo,
  onTertiary = Color(0xFF001F2E),
  background = MidnightBg,
  onBackground = Color(0xFFEAF0F8),
  surface = MidnightSurface,
  onSurface = Color(0xFFEAF0F8),
  surfaceVariant = MidnightSurfaceHigh,
  onSurfaceVariant = Color(0xFF9FB0C7),
  surfaceContainerHigh = MidnightSurfaceHigh,
  surfaceContainerHighest = MidnightSurfaceHighest,
  outline = MidnightOutline,
  outlineVariant = Color(0xFF1F304A),
  error = RoseAlert,
  onError = Color(0xFF2B050D),
)

private val LightColorScheme = lightColorScheme(
  primary = DeepTurquoise,
  onPrimary = Color.White,
  primaryContainer = DeepTurquoiseContainer,
  onPrimaryContainer = Color(0xFF042F2E),
  secondary = DeepAmber,
  onSecondary = Color.White,
  secondaryContainer = DeepAmberContainer,
  onSecondaryContainer = Color(0xFF451A03),
  tertiary = Color(0xFF0284C7),
  onTertiary = Color.White,
  background = ParchmentBg,
  onBackground = InkDark,
  surface = ParchmentSurface,
  onSurface = InkDark,
  surfaceVariant = ParchmentSurfaceHigh,
  onSurfaceVariant = InkMuted,
  surfaceContainerHigh = ParchmentSurfaceHigh,
  surfaceContainerHighest = Color(0xFFE2DDD1),
  outline = ParchmentOutline,
  outlineVariant = Color(0xFFE6E0D3),
  error = Color(0xFFBE123C),
  onError = Color.White,
)

private val AppShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
)

@Composable
fun HashNegarTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
