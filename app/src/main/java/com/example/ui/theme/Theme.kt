package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val MuribaLightColorScheme = lightColorScheme(
    primary = ElectricBlue,
    onPrimary = PureWhite,
    primaryContainer = SkyBlueTint,
    onPrimaryContainer = DeepRoyalBlue,
    secondary = ObsidianBlack,
    onSecondary = PureWhite,
    secondaryContainer = CoolSlateSurface,
    onSecondaryContainer = ObsidianBlack,
    tertiary = CobaltBlue,
    onTertiary = PureWhite,
    background = SoftAlabaster,
    onBackground = ObsidianBlack,
    surface = PureWhite,
    onSurface = ObsidianBlack,
    surfaceVariant = CoolSlateSurface,
    onSurfaceVariant = SlateMuted,
    outline = SubtleBorderLight,
    outlineVariant = Color(0xFFCBD5E1),
    error = RejectedCrimson,
    onError = PureWhite,
    errorContainer = RejectedCrimsonBg,
    onErrorContainer = RejectedCrimson
)

private val MuribaDarkColorScheme = darkColorScheme(
    primary = BrightAzure,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepRoyalBlue,
    onPrimaryContainer = PureWhite,
    secondary = PureWhite,
    onSecondary = ObsidianBlack,
    secondaryContainer = Color(0xFF1B2336),
    onSecondaryContainer = PureWhite,
    tertiary = ElectricBlue,
    onTertiary = PureWhite,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = CharcoalInk,
    onSurface = PureWhite,
    surfaceVariant = Color(0xFF1D263B),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF28344E),
    outlineVariant = Color(0xFF1E293B),
    error = Color(0xFFF87171),
    onError = ObsidianBlack,
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFECACA)
)

val MuribaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MuribaMarketTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MuribaDarkColorScheme else MuribaLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MuribaTypography,
        shapes = MuribaShapes,
        content = content
    )
}
