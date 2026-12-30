package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val AdzaniLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldMidnight,
    secondary = GoldAccent,
    onSecondary = Color(0xFF231900),
    secondaryContainer = GoldLight,
    onSecondaryContainer = Color(0xFF2D2000),
    tertiary = EmeraldMidnight,
    onTertiary = Color.White,
    background = SandstoneBg,
    onBackground = InkDark,
    surface = IvorySurface,
    onSurface = InkDark,
    surfaceVariant = WarmVariant,
    onSurfaceVariant = InkMuted,
    outline = OutlineStone,
)

private val AdzaniDarkColorScheme = darkColorScheme(
    primary = Color(0xFF53C9AB),
    onPrimary = Color(0xFF00291F),
    primaryContainer = Color(0xFF0F4C3F),
    onPrimaryContainer = EmeraldSoft,
    secondary = GoldLight,
    onSecondary = Color(0xFF2A1D00),
    secondaryContainer = Color(0xFF544010),
    onSecondaryContainer = GoldLight,
    tertiary = Color(0xFF8FDAC4),
    onTertiary = Color(0xFF00281F),
    background = DarkBg,
    onBackground = IvoryText,
    surface = DarkSurface,
    onSurface = IvoryText,
    surfaceVariant = DarkSurfaceVar,
    onSurfaceVariant = MutedTextDark,
    outline = DarkOutline,
)

val SakinahShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SakinahTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> AdzaniDarkColorScheme
        else -> AdzaniLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SakinahTypography,
        shapes = SakinahShapes,
        content = content,
    )
}
