package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val EcoGreenColorScheme = darkColorScheme(
    primary = EcoGreenPrimary,
    primaryContainer = EcoGreenPrimaryContainer,
    secondary = EcoGreenSecondary,
    secondaryContainer = EcoGreenSecondaryContainer,
    tertiary = EcoGreenTertiary,
    background = EcoGreenBackground,
    surface = EcoGreenSurface,
    surfaceVariant = EcoGreenSurfaceVariant,
    onBackground = EcoGreenOnBackground,
    onSurface = EcoGreenOnSurface,
    onPrimary = EcoGreenBackground,
    onSecondary = EcoGreenBackground,
    onTertiary = EcoGreenBackground
)

// Standard Light scheme as a fallback, but styled with green accents too!
private val EcoLightColorScheme = lightColorScheme(
    primary = EcoGreenPrimary,
    primaryContainer = EcoGreenPrimaryContainer,
    secondary = EcoGreenSecondary,
    background = androidx.compose.ui.graphics.Color(0xFFF4FBF7),
    surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    onBackground = androidx.compose.ui.graphics.Color(0xFF111814),
    onSurface = androidx.compose.ui.graphics.Color(0xFF111814)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force Dark theme or respect system. Let's make it beautiful dark by default
    dynamicColor: Boolean = false, // Set to false so our beautiful Eco-Green color theme is primary!
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) EcoGreenColorScheme else EcoLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
