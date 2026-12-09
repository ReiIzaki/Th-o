package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AtelierCreamColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = OnTerracotta,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = ChampagneSecondary,
    onSecondary = OnChampagne,
    secondaryContainer = ChampagneContainer,
    onSecondaryContainer = OnChampagneContainer,
    tertiary = SageTertiary,
    onTertiary = OnSage,
    tertiaryContainer = SageContainer,
    onTertiaryContainer = OnSageContainer,
    background = AtelierBackgroundLight,
    onBackground = InkDark,
    surface = AtelierSurfaceLight,
    onSurface = InkDark,
    surfaceVariant = AtelierSurfaceVariantLight,
    onSurfaceVariant = InkMuted,
    outline = AtelierOutlineLight,
    outlineVariant = AtelierOutlineLight.copy(alpha = 0.65f)
)

val AtelierShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun Atelier3DTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AtelierCreamColorScheme,
        typography = AtelierTypography,
        shapes = AtelierShapes,
        content = content
    )
}
