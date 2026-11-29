package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val MelloShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

val LocalPastelThemeOption = staticCompositionLocalOf { PastelThemeOption.Lavender }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

@Composable
fun MelloTheme(
    pastelTheme: PastelThemeOption = PastelThemeOption.Lavender,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = pastelTheme.darkPrimary,
            onPrimary = pastelTheme.darkOnPrimary,
            primaryContainer = pastelTheme.darkPrimaryContainer,
            onPrimaryContainer = pastelTheme.darkOnPrimaryContainer,
            secondary = pastelTheme.darkSecondary,
            onSecondary = pastelTheme.darkOnPrimary,
            secondaryContainer = pastelTheme.darkSurfaceVariant,
            onSecondaryContainer = pastelTheme.darkOnPrimaryContainer,
            background = pastelTheme.darkBackground,
            onBackground = Color(0xFFF4EFFA),
            surface = pastelTheme.darkSurface,
            onSurface = Color(0xFFF4EFFA),
            surfaceVariant = pastelTheme.darkSurfaceVariant,
            onSurfaceVariant = Color(0xFFC9C0D4),
            outline = pastelTheme.cardBorderDark,
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005)
        )
    } else {
        lightColorScheme(
            primary = pastelTheme.lightPrimary,
            onPrimary = pastelTheme.lightOnPrimary,
            primaryContainer = pastelTheme.lightPrimaryContainer,
            onPrimaryContainer = pastelTheme.lightOnPrimaryContainer,
            secondary = pastelTheme.lightSecondary,
            onSecondary = Color.White,
            secondaryContainer = pastelTheme.lightSecondaryContainer,
            onSecondaryContainer = pastelTheme.lightOnPrimaryContainer,
            background = pastelTheme.lightBackground,
            onBackground = Color(0xFF241D2E),
            surface = pastelTheme.lightSurface,
            onSurface = Color(0xFF241D2E),
            surfaceVariant = pastelTheme.lightSurfaceVariant,
            onSurfaceVariant = Color(0xFF61576E),
            outline = pastelTheme.cardBorderLight,
            error = Color(0xFFBA1A1A),
            onError = Color.White
        )
    }

    CompositionLocalProvider(
        LocalPastelThemeOption provides pastelTheme,
        LocalIsDarkTheme provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = MelloShapes,
            content = content
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MelloTheme(
        pastelTheme = PastelThemeOption.Lavender,
        darkTheme = darkTheme,
        content = content
    )
}
