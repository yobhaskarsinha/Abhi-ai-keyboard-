package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class AbhiColors(
  val background: Color,
  val surface: Color,
  val surfaceSubtle: Color,
  val surfaceElevated: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val textTertiary: Color,
  val border: Color,
  val purple: Color,
  val purpleSoft: Color,
  val blue: Color,
  val blueSoft: Color,
  val success: Color,
  val successSoft: Color,
  val warning: Color,
  val warningSoft: Color,
  val error: Color,
  val errorSoft: Color,
  val isDark: Boolean,
)

private val LightAbhiColors =
  AbhiColors(
    background = LightBackground,
    surface = LightSurface,
    surfaceSubtle = LightSurfaceSubtle,
    surfaceElevated = LightSurfaceElevated,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textTertiary = LightTextTertiary,
    border = LightBorder,
    purple = BrandPurple,
    purpleSoft = BrandPurpleSoft,
    blue = BrandBlue,
    blueSoft = BrandBlueSoft,
    success = SemanticSuccess,
    successSoft = SemanticSuccessSoft,
    warning = SemanticWarning,
    warningSoft = SemanticWarningSoft,
    error = SemanticError,
    errorSoft = SemanticErrorSoft,
    isDark = false,
  )

private val DarkAbhiColors =
  AbhiColors(
    background = DarkBackground,
    surface = DarkSurface,
    surfaceSubtle = DarkSurfaceSubtle,
    surfaceElevated = DarkSurfaceElevated,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textTertiary = DarkTextTertiary,
    border = DarkBorder,
    purple = DarkPurple,
    purpleSoft = DarkPurpleSoft,
    blue = DarkBlue,
    blueSoft = DarkBlueSoft,
    success = DarkSuccess,
    successSoft = DarkSuccessSoft,
    warning = DarkWarning,
    warningSoft = DarkWarningSoft,
    error = DarkError,
    errorSoft = DarkErrorSoft,
    isDark = true,
  )

val LocalAbhiColors = staticCompositionLocalOf { LightAbhiColors }

private val LightColorScheme =
  lightColorScheme(
    primary = BrandPurple,
    onPrimary = Color.White,
    primaryContainer = BrandPurpleSoft,
    onPrimaryContainer = LightTextPrimary,
    secondary = BrandBlue,
    onSecondary = Color.White,
    secondaryContainer = BrandBlueSoft,
    onSecondaryContainer = LightTextPrimary,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceSubtle,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    error = SemanticError,
    onError = Color.White,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkPurple,
    onPrimary = Color(0xFF111116),
    primaryContainer = DarkPurpleSoft,
    onPrimaryContainer = DarkTextPrimary,
    secondary = DarkBlue,
    onSecondary = Color(0xFF111116),
    secondaryContainer = DarkBlueSoft,
    onSecondaryContainer = DarkTextPrimary,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceSubtle,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    error = DarkError,
    onError = Color(0xFF111116),
  )

val AbhiShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

object AbhiTheme {
  val colors: AbhiColors
    @Composable get() = LocalAbhiColors.current
}

@Composable
fun AbhiKeyboardTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val abhiColors = if (darkTheme) DarkAbhiColors else LightAbhiColors
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  CompositionLocalProvider(LocalAbhiColors provides abhiColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = AbhiShapes,
      content = content,
    )
  }
}
