package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkMedicalSlateColorScheme = darkColorScheme(
    primary = MedicalCyanPrimary,
    onPrimary = MedicalCyanOnPrimary,
    primaryContainer = MedicalCyanContainer,
    onPrimaryContainer = MedicalCyanOnContainer,
    secondary = MedicalNavySecondary,
    onSecondary = MedicalNavyOnSecondary,
    secondaryContainer = MedicalNavySecondaryContainer,
    onSecondaryContainer = MedicalNavyOnSecondaryContainer,
    tertiary = MedicalAmberTertiary,
    onTertiary = MedicalAmberOnContainer,
    tertiaryContainer = MedicalAmberContainer,
    onTertiaryContainer = MedicalAmberOnContainer,
    background = MedicalNavyBase,
    onBackground = MedicalTextPrimary,
    surface = MedicalNavySurface,
    onSurface = MedicalTextPrimary,
    surfaceVariant = MedicalSlateSurfaceVariant,
    onSurfaceVariant = MedicalTextSecondary,
    outline = MedicalSlateBorder,
    outlineVariant = MedicalSlateBorderVariant,
    error = MedicalRedError,
    errorContainer = MedicalRedContainer,
    onErrorContainer = MedicalRedOnContainer,
)

private val LightMedicalSlateColorScheme = lightColorScheme(
    primary = LightMedicalNavyPrimary,
    onPrimary = LightMedicalOnPrimary,
    primaryContainer = LightMedicalPrimaryContainer,
    onPrimaryContainer = LightMedicalOnPrimaryContainer,
    secondary = LightMedicalTextSecondary,
    onSecondary = LightMedicalSurface,
    secondaryContainer = LightMedicalSurfaceVariant,
    onSecondaryContainer = LightMedicalTextPrimary,
    tertiary = MedicalAmberTertiary,
    onTertiary = MedicalAmberOnContainer,
    tertiaryContainer = MedicalAmberContainer,
    onTertiaryContainer = MedicalAmberOnContainer,
    background = LightMedicalSlateBase,
    onBackground = LightMedicalTextPrimary,
    surface = LightMedicalSurface,
    onSurface = LightMedicalTextPrimary,
    surfaceVariant = LightMedicalSurfaceVariant,
    onSurfaceVariant = LightMedicalTextSecondary,
    outline = LightMedicalBorder,
    outlineVariant = LightMedicalBorder.copy(alpha = 0.5f),
    error = MedicalRedError,
    errorContainer = MedicalRedContainer,
    onErrorContainer = MedicalRedOnContainer,
)

val MedicalShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun AshaSheetTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemDark
    }
    val colorScheme = if (isDark) DarkMedicalSlateColorScheme else LightMedicalSlateColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = MedicalShapes,
        content = content,
    )
}
