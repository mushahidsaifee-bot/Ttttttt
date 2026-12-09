package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MasjidLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = EmeraldSecondary,
    onSecondary = Color.White,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = RichGold,
    onTertiary = Color.White,
    tertiaryContainer = SoftGold,
    onTertiaryContainer = OnGoldContainer,
    background = WarmIvoryBackground,
    onBackground = TextPrimary,
    surface = PureWhiteSurface,
    onSurface = TextPrimary,
    surfaceVariant = SoftBeigeSurface,
    onSurfaceVariant = TextSecondary,
    outline = SubtleOutline,
    outlineVariant = Color(0xFFE7E5DC),
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = ErrorCrimson
)

val MasjidShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/**
 * Light-only theme per Masjid-e-Ahlebaith design specification.
 * Dark theme and dynamic system switching are intentionally disabled.
 */
@Composable
fun MasjidAhlebaithTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MasjidLightColorScheme,
        typography = MasjidTypography,
        shapes = MasjidShapes,
        content = content
    )
}
