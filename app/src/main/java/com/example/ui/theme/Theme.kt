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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Immutable
data class ShopKartAccentColors(
    val dealGreen: Color,
    val dealGreenContainer: Color,
    val flashOrange: Color,
    val flashOrangeContainer: Color,
    val marigold: Color,
    val marigoldContainer: Color,
    val onMarigold: Color
)

val LocalShopKartAccents = staticCompositionLocalOf {
    ShopKartAccentColors(
        dealGreen = DealGreen,
        dealGreenContainer = DealGreenContainer,
        flashOrange = FlashOrange,
        flashOrangeContainer = FlashOrangeContainer,
        marigold = MarigoldSecondary,
        marigoldContainer = MarigoldContainer,
        onMarigold = OnMarigoldContainer
    )
}

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = OnCobaltContainer,
    secondary = MarigoldSecondary,
    onSecondary = OnMarigoldContainer,
    secondaryContainer = MarigoldContainer,
    onSecondaryContainer = OnMarigoldContainer,
    tertiary = FlashOrange,
    onTertiary = Color.White,
    tertiaryContainer = FlashOrangeContainer,
    onTertiaryContainer = OnFlashOrangeContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = Color(0xFFF9FAFD),
    surfaceContainer = LightSurfaceVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF041D52),
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = Color(0xFF332600),
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = Color(0xFF3E1200),
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = Color(0xFFFFDBCC),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceVariant
)

val ShopKartShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun ShopKartTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val accents = if (darkTheme) {
        ShopKartAccentColors(
            dealGreen = Color(0xFF34D382),
            dealGreenContainer = Color(0xFF0A3A22),
            flashOrange = Color(0xFFFF8A50),
            flashOrangeContainer = Color(0xFF4D1E06),
            marigold = Color(0xFFFFD54F),
            marigoldContainer = Color(0xFF453400),
            onMarigold = Color(0xFF2B2000)
        )
    } else {
        ShopKartAccentColors(
            dealGreen = DealGreen,
            dealGreenContainer = DealGreenContainer,
            flashOrange = FlashOrange,
            flashOrangeContainer = FlashOrangeContainer,
            marigold = MarigoldSecondary,
            marigoldContainer = MarigoldContainer,
            onMarigold = OnMarigoldContainer
        )
    }

    CompositionLocalProvider(LocalShopKartAccents provides accents) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ShopKartTypography,
            shapes = ShopKartShapes,
            content = content
        )
    }
}
