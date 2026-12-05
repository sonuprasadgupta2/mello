package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val MelloShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Immutable
data class MelloSemanticColors(
    val mainBackground: Color,
    val sidebarBackground: Color,
    val primaryCardBackground: Color,
    val elevatedSurfaceBackground: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val primaryAccent: Color,
    val accentHover: Color,
    val borderColor: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val error: Color,
    val errorContainer: Color
)

val BalancedDarkSemanticColors = MelloSemanticColors(
    mainBackground = MelloDarkTokens.MainBackground,
    sidebarBackground = MelloDarkTokens.SidebarBackground,
    primaryCardBackground = MelloDarkTokens.PrimaryCardBackground,
    elevatedSurfaceBackground = MelloDarkTokens.ElevatedSurfaceBackground,
    primaryText = MelloDarkTokens.PrimaryText,
    secondaryText = MelloDarkTokens.SecondaryText,
    primaryAccent = MelloDarkTokens.PrimaryAccent,
    accentHover = MelloDarkTokens.AccentHover,
    borderColor = MelloDarkTokens.BorderColor,
    success = MelloDarkTokens.Success,
    successContainer = MelloDarkTokens.SuccessContainer,
    warning = MelloDarkTokens.Warning,
    warningContainer = MelloDarkTokens.WarningContainer,
    error = MelloDarkTokens.Error,
    errorContainer = MelloDarkTokens.ErrorContainer
)

val LocalPastelThemeOption = staticCompositionLocalOf { PastelThemeOption.Lavender }
val LocalIsDarkTheme = staticCompositionLocalOf { true }
val LocalMelloColors = staticCompositionLocalOf { BalancedDarkSemanticColors }

@Composable
fun MelloTheme(
    pastelTheme: PastelThemeOption = PastelThemeOption.Lavender,
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val semanticColors = if (darkTheme) {
        BalancedDarkSemanticColors.copy(
            primaryAccent = pastelTheme.darkPrimary,
            accentHover = pastelTheme.darkSecondary
        )
    } else {
        MelloSemanticColors(
            mainBackground = pastelTheme.lightBackground,
            sidebarBackground = pastelTheme.lightSurfaceVariant,
            primaryCardBackground = pastelTheme.lightSurface,
            elevatedSurfaceBackground = pastelTheme.lightPrimaryContainer,
            primaryText = Color(0xFF1E222D),
            secondaryText = Color(0xFF5D6475),
            primaryAccent = pastelTheme.lightPrimary,
            accentHover = pastelTheme.lightSecondary,
            borderColor = pastelTheme.cardBorderLight,
            success = Color(0xFF286B55),
            successContainer = PriorityLowBgLight,
            warning = Color(0xFF8C6214),
            warningContainer = PriorityMediumBgLight,
            error = Color(0xFFA83253),
            errorContainer = PriorityHighBgLight
        )
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = pastelTheme.darkPrimary,
            onPrimary = MelloDarkTokens.MainBackground,
            primaryContainer = MelloDarkTokens.ElevatedSurfaceBackground,
            onPrimaryContainer = MelloDarkTokens.PrimaryText,
            secondary = pastelTheme.darkSecondary,
            onSecondary = MelloDarkTokens.PrimaryText,
            secondaryContainer = MelloDarkTokens.ElevatedSurfaceBackground,
            onSecondaryContainer = MelloDarkTokens.PrimaryText,
            tertiary = MelloDarkTokens.Success,
            onTertiary = MelloDarkTokens.MainBackground,
            tertiaryContainer = MelloDarkTokens.SuccessContainer,
            onTertiaryContainer = MelloDarkTokens.Success,
            background = MelloDarkTokens.MainBackground,
            onBackground = MelloDarkTokens.PrimaryText,
            surface = MelloDarkTokens.PrimaryCardBackground,
            onSurface = MelloDarkTokens.PrimaryText,
            surfaceContainerLowest = MelloDarkTokens.MainBackground,
            surfaceContainerLow = MelloDarkTokens.SidebarBackground,
            surfaceContainer = MelloDarkTokens.PrimaryCardBackground,
            surfaceContainerHigh = MelloDarkTokens.ElevatedSurfaceBackground,
            surfaceContainerHighest = MelloDarkTokens.ElevatedSurfaceBackground,
            surfaceVariant = MelloDarkTokens.ElevatedSurfaceBackground,
            onSurfaceVariant = MelloDarkTokens.SecondaryText,
            outline = MelloDarkTokens.BorderColor,
            outlineVariant = MelloDarkTokens.BorderColor.copy(alpha = 0.65f),
            error = MelloDarkTokens.Error,
            onError = MelloDarkTokens.MainBackground,
            errorContainer = MelloDarkTokens.ErrorContainer,
            onErrorContainer = MelloDarkTokens.Error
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
            onBackground = Color(0xFF1E222D),
            surface = pastelTheme.lightSurface,
            onSurface = Color(0xFF1E222D),
            surfaceVariant = pastelTheme.lightSurfaceVariant,
            onSurfaceVariant = Color(0xFF5D6475),
            outline = pastelTheme.cardBorderLight,
            error = Color(0xFFBA1A1A),
            onError = Color.White
        )
    }

    CompositionLocalProvider(
        LocalPastelThemeOption provides pastelTheme,
        LocalIsDarkTheme provides darkTheme,
        LocalMelloColors provides semanticColors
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
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MelloTheme(
        pastelTheme = PastelThemeOption.Lavender,
        darkTheme = darkTheme,
        content = content
    )
}
