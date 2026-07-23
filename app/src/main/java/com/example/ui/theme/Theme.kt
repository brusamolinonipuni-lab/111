package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = BentoBluePrimary,
    onPrimary = Color.White,
    primaryContainer = BentoBlueContainer,
    onPrimaryContainer = BentoOnBlueContainer,
    secondary = BentoCoralSecondary,
    onSecondary = Color.White,
    secondaryContainer = BentoCoralContainer,
    onSecondaryContainer = BentoOnCoralContainer,
    tertiary = BentoTertiary,
    onTertiary = Color.White,
    tertiaryContainer = BentoTertiaryContainer,
    onTertiaryContainer = BentoOnTertiaryContainer,
    background = BentoBackground,
    onBackground = BentoOnSurface,
    surface = BentoSurface,
    onSurface = BentoOnSurface,
    surfaceVariant = BentoSurfaceVariant,
    onSurfaceVariant = BentoOnSurfaceVariant,
    outline = BentoOutline,
    outlineVariant = BentoOutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = BentoBlueContainer,
    onPrimary = BentoOnBlueContainer,
    primaryContainer = BentoBluePrimary,
    onPrimaryContainer = Color.White,
    secondary = BentoCoralContainer,
    onSecondary = BentoOnCoralContainer,
    secondaryContainer = BentoCoralSecondary,
    onSecondaryContainer = Color.White,
    tertiary = BentoTertiaryContainer,
    onTertiary = BentoOnTertiaryContainer,
    tertiaryContainer = BentoTertiary,
    onTertiaryContainer = Color.White,
    background = Color(0xFF1A1C1E),
    onBackground = Color(0xFFE2E2E6),
    surface = Color(0xFF202225),
    onSurface = Color(0xFFE2E2E6),
    surfaceVariant = Color(0xFF2C2E33),
    onSurfaceVariant = Color(0xFFC4C6D0),
    outline = Color(0xFF8E9099),
    outlineVariant = Color(0xFF44474E)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

