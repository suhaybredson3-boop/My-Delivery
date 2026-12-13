package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.example.data.model.ThemeMode

private val MyDeliveryLightColorScheme = lightColorScheme(
    primary = BrandGreen,
    onPrimary = BrandWhite,
    primaryContainer = BrandGreenSoft,
    onPrimaryContainer = BrandGreenDeep,
    secondary = BrandGreenDark,
    onSecondary = BrandWhite,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = LightOnSurface,
    tertiary = BrandGreenLight,
    onTertiary = BrandWhite,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = BrandWhite,
    surfaceContainerLow = ColorTokens.LightCardLow,
    surfaceContainer = LightSurfaceVariant,
    surfaceContainerHigh = ColorTokens.LightCardHigh,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = ErrorRedLight,
    onError = BrandWhite,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
)

private val MyDeliveryDarkColorScheme = darkColorScheme(
    primary = BrandGreenLight,
    onPrimary = BrandGreenDeep,
    primaryContainer = BrandGreenDark,
    onPrimaryContainer = BrandWhite,
    secondary = BrandGreen,
    onSecondary = BrandWhite,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkOnSurface,
    tertiary = BrandGreenTint,
    onTertiary = BrandGreenDeep,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = DarkSurfaceElevated,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = ErrorRedDark,
    onError = OnErrorContainerLight,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
)

private object ColorTokens {
    val LightCardLow = androidx.compose.ui.graphics.Color(0xFFF3F8F5)
    val LightCardHigh = androidx.compose.ui.graphics.Color(0xFFE5EFE9)
}

@Composable
fun MyDeliveryTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = if (useDarkTheme) MyDeliveryDarkColorScheme else MyDeliveryLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MyDeliveryTypography,
        shapes = MyDeliveryShapes,
        content = content,
    )
}
