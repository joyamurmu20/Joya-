package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CreatorMateDarkColorScheme = darkColorScheme(
    primary = PurplePrimary,
    onPrimary = OnPurplePrimary,
    primaryContainer = PurpleContainer,
    onPrimaryContainer = OnPurpleContainer,
    secondary = OrchidSecondary,
    onSecondary = OnPurplePrimary,
    secondaryContainer = OrchidContainer,
    onSecondaryContainer = OnOrchidContainer,
    tertiary = IndigoTertiary,
    onTertiary = NavyVoid,
    tertiaryContainer = IndigoContainer,
    onTertiaryContainer = OnIndigoContainer,
    background = NavyVoid,
    onBackground = TextPrimary,
    surface = NavyBase,
    onSurface = TextPrimary,
    surfaceVariant = NavySurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = NavyVoid,
    surfaceContainerLow = NavyBase,
    surfaceContainer = NavySurface,
    surfaceContainerHigh = NavySurfaceElevated,
    surfaceContainerHighest = NavySurfaceHighest,
    outline = NavyBorder,
    outlineVariant = NavyBorderSubtle,
    error = ErrorCoral,
    onError = NavyVoid,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer
)

val CreatorMateShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CreatorMateTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CreatorMateDarkColorScheme,
        typography = AppTypography,
        shapes = CreatorMateShapes,
        content = content
    )
}
