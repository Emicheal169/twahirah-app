package com.twahirah.center.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TwahirahColorScheme = lightColorScheme(
    primary = EmeraldBrand,
    onPrimary = SurfaceWhite,
    primaryContainer = EmeraldWash,
    onPrimaryContainer = EmeraldBrand,
    secondary = OrangeBrand,
    onSecondary = SurfaceWhite,
    secondaryContainer = OrangeWash,
    onSecondaryContainer = OrangeDeep,
    tertiary = OrangeDeep,
    onTertiary = SurfaceWhite,
    background = CanvasBg,
    onBackground = Ink,
    surface = SurfaceWhite,
    onSurface = Ink,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkMuted,
    outline = InputBorder,
    outlineVariant = Hairline,
    error = ErrorAccent,
    onError = SurfaceWhite,
    errorContainer = ErrorBg,
    onErrorContainer = ErrorText
)

val TwahirahShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun TwahirahTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TwahirahColorScheme,
        typography = TwahirahTypography,
        shapes = TwahirahShapes,
        content = content
    )
}
