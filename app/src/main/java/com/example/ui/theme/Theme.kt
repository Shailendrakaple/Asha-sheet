package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val UnifiedMedicalColorScheme = lightColorScheme(
    primary = LightMedicalTealPrimary,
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
    outlineVariant = LightMedicalBorder.copy(alpha = 0.7f),
    error = MedicalRedError,
    errorContainer = MedicalRedContainer,
    onErrorContainer = MedicalRedOnContainer,
)

val MedicalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AshaSheetTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = UnifiedMedicalColorScheme,
        typography = AppTypography,
        shapes = MedicalShapes,
        content = content,
    )
}
