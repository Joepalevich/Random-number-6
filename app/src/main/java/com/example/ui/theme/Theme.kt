package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val Random6DarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = OnElectricCyan,
    primaryContainer = ElectricCyanContainer,
    onPrimaryContainer = ElectricCyan,
    secondary = NeonPurple,
    onSecondary = OnNeonPurple,
    secondaryContainer = NeonPurpleContainer,
    onSecondaryContainer = NeonPurpleBright,
    tertiary = CyberGreen,
    onTertiary = VaultBlack,
    background = VaultBlack,
    onBackground = TextPrimary,
    surface = VaultSurface,
    onSurface = TextPrimary,
    surfaceVariant = VaultSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = VaultBlack,
    surfaceContainerLow = VaultSurface,
    surfaceContainer = VaultSurfaceElevated,
    surfaceContainerHigh = VaultSurfaceHigh,
    outline = VaultBorder,
    outlineVariant = VaultBorder.copy(alpha = 0.5f),
    error = CyberRed,
    onError = TextPrimary
)

val Random6Shapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun Random6Theme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = Random6DarkColorScheme,
        typography = Random6Typography,
        shapes = Random6Shapes,
        content = content
    )
}
