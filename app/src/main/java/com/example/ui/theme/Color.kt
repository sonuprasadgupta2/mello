package com.example.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Centralized Balanced Dark Color System tokens for MELLO.
 */
object MelloDarkTokens {
    val MainBackground = Color(0xFF171A23)
    val SidebarBackground = Color(0xFF1D2230)
    val PrimaryCardBackground = Color(0xFF252B38)
    val ElevatedSurfaceBackground = Color(0xFF303849)
    val PrimaryText = Color(0xFFF1F2F6)
    val SecondaryText = Color(0xFFA1A8B8)
    val PrimaryAccent = Color(0xFFA78BFA)
    val AccentHover = Color(0xFF8B70E8)
    val BorderColor = Color(0xFF363D4D)
    val Success = Color(0xFF4ADE80)
    val Warning = Color(0xFFFBBF24)
    val Error = Color(0xFFF87171)

    // Subtle container tints for semantic statuses on dark surfaces
    val SuccessContainer = Color(0xFF1A332B)
    val WarningContainer = Color(0xFF352D1D)
    val ErrorContainer = Color(0xFF382128)
}

enum class PastelThemeOption(
    val key: String,
    val displayName: String,
    val subtitle: String,
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightPrimaryContainer: Color,
    val lightOnPrimaryContainer: Color,
    val lightSecondary: Color,
    val lightSecondaryContainer: Color,
    val lightBackground: Color,
    val lightSurface: Color,
    val lightSurfaceVariant: Color,
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkPrimaryContainer: Color,
    val darkOnPrimaryContainer: Color,
    val darkSecondary: Color,
    val darkBackground: Color,
    val darkSurface: Color,
    val darkSurfaceVariant: Color,
    val cardBgLight: Color,
    val cardBorderLight: Color,
    val cardAccentLight: Color,
    val cardBgDark: Color,
    val cardBorderDark: Color,
    val cardAccentDark: Color
) {
    Lavender(
        key = "Lavender",
        displayName = "Balanced Lavender",
        subtitle = "Charcoal slate & soft lavender (#A78BFA)",
        lightPrimary = Color(0xFF7B5EA7),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFEDE2F8),
        lightOnPrimaryContainer = Color(0xFF33204F),
        lightSecondary = Color(0xFF9C7BB5),
        lightSecondaryContainer = Color(0xFFF5EEFC),
        lightBackground = Color(0xFFFCF9FF),
        lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFF3ECF9),
        darkPrimary = MelloDarkTokens.PrimaryAccent,
        darkOnPrimary = MelloDarkTokens.MainBackground,
        darkPrimaryContainer = MelloDarkTokens.ElevatedSurfaceBackground,
        darkOnPrimaryContainer = MelloDarkTokens.PrimaryText,
        darkSecondary = MelloDarkTokens.AccentHover,
        darkBackground = MelloDarkTokens.MainBackground,
        darkSurface = MelloDarkTokens.PrimaryCardBackground,
        darkSurfaceVariant = MelloDarkTokens.ElevatedSurfaceBackground,
        cardBgLight = Color(0xFFF2E9FB),
        cardBorderLight = Color(0xFFD9C3F0),
        cardAccentLight = Color(0xFF6B4E96),
        cardBgDark = MelloDarkTokens.PrimaryCardBackground,
        cardBorderDark = MelloDarkTokens.BorderColor,
        cardAccentDark = MelloDarkTokens.PrimaryAccent
    ),
    Pink(
        key = "Pink",
        displayName = "Rose Slate",
        subtitle = "Charcoal slate & soft rose accent",
        lightPrimary = Color(0xFFB85B7C),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFFFE3EC),
        lightOnPrimaryContainer = Color(0xFF4D192D),
        lightSecondary = Color(0xFFD47A9A),
        lightSecondaryContainer = Color(0xFFFFF0F5),
        lightBackground = Color(0xFFFFF9FB),
        lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFFAEAEE),
        darkPrimary = Color(0xFFF472B6),
        darkOnPrimary = MelloDarkTokens.MainBackground,
        darkPrimaryContainer = MelloDarkTokens.ElevatedSurfaceBackground,
        darkOnPrimaryContainer = MelloDarkTokens.PrimaryText,
        darkSecondary = Color(0xFFDB2777),
        darkBackground = MelloDarkTokens.MainBackground,
        darkSurface = MelloDarkTokens.PrimaryCardBackground,
        darkSurfaceVariant = MelloDarkTokens.ElevatedSurfaceBackground,
        cardBgLight = Color(0xFFFFEBF1),
        cardBorderLight = Color(0xFFF7C6D7),
        cardAccentLight = Color(0xFFA84A6C),
        cardBgDark = MelloDarkTokens.PrimaryCardBackground,
        cardBorderDark = MelloDarkTokens.BorderColor,
        cardAccentDark = Color(0xFFF472B6)
    ),
    Mint(
        key = "Mint",
        displayName = "Emerald Slate",
        subtitle = "Charcoal slate & soft mint (#4ADE80)",
        lightPrimary = Color(0xFF3D826D),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFDDF5ED),
        lightOnPrimaryContainer = Color(0xFF123D30),
        lightSecondary = Color(0xFF5D9E8A),
        lightSecondaryContainer = Color(0xFFECF9F4),
        lightBackground = Color(0xFFF7FCFA),
        lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFE7F3EE),
        darkPrimary = MelloDarkTokens.Success,
        darkOnPrimary = MelloDarkTokens.MainBackground,
        darkPrimaryContainer = MelloDarkTokens.ElevatedSurfaceBackground,
        darkOnPrimaryContainer = MelloDarkTokens.PrimaryText,
        darkSecondary = Color(0xFF22C55E),
        darkBackground = MelloDarkTokens.MainBackground,
        darkSurface = MelloDarkTokens.PrimaryCardBackground,
        darkSurfaceVariant = MelloDarkTokens.ElevatedSurfaceBackground,
        cardBgLight = Color(0xFFE3F7F0),
        cardBorderLight = Color(0xFFB8E4D5),
        cardAccentLight = Color(0xFF2F6F5C),
        cardBgDark = MelloDarkTokens.PrimaryCardBackground,
        cardBorderDark = MelloDarkTokens.BorderColor,
        cardAccentDark = MelloDarkTokens.Success
    ),
    Butter(
        key = "Butter",
        displayName = "Amber Slate",
        subtitle = "Charcoal slate & warm amber (#FBBF24)",
        lightPrimary = Color(0xFF94762C),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFFDF3D0),
        lightOnPrimaryContainer = Color(0xFF423108),
        lightSecondary = Color(0xFFB09146),
        lightSecondaryContainer = Color(0xFFFEF8E4),
        lightBackground = Color(0xFFFFFDF7),
        lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFF7F0DC),
        darkPrimary = MelloDarkTokens.Warning,
        darkOnPrimary = MelloDarkTokens.MainBackground,
        darkPrimaryContainer = MelloDarkTokens.ElevatedSurfaceBackground,
        darkOnPrimaryContainer = MelloDarkTokens.PrimaryText,
        darkSecondary = Color(0xFFD97706),
        darkBackground = MelloDarkTokens.MainBackground,
        darkSurface = MelloDarkTokens.PrimaryCardBackground,
        darkSurfaceVariant = MelloDarkTokens.ElevatedSurfaceBackground,
        cardBgLight = Color(0xFFFEF6DA),
        cardBorderLight = Color(0xFFF0DF9E),
        cardAccentLight = Color(0xFF85671E),
        cardBgDark = MelloDarkTokens.PrimaryCardBackground,
        cardBorderDark = MelloDarkTokens.BorderColor,
        cardAccentDark = MelloDarkTokens.Warning
    ),
    Sky(
        key = "Sky",
        displayName = "Nordic Sky",
        subtitle = "Charcoal slate & serene sky blue",
        lightPrimary = Color(0xFF4578A8),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFDDF0FF),
        lightOnPrimaryContainer = Color(0xFF133352),
        lightSecondary = Color(0xFF6495C2),
        lightSecondaryContainer = Color(0xFFEEF7FF),
        lightBackground = Color(0xFFF8FBFF),
        lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFE8F1FA),
        darkPrimary = Color(0xFF60A5FA),
        darkOnPrimary = MelloDarkTokens.MainBackground,
        darkPrimaryContainer = MelloDarkTokens.ElevatedSurfaceBackground,
        darkOnPrimaryContainer = MelloDarkTokens.PrimaryText,
        darkSecondary = Color(0xFF3B82F6),
        darkBackground = MelloDarkTokens.MainBackground,
        darkSurface = MelloDarkTokens.PrimaryCardBackground,
        darkSurfaceVariant = MelloDarkTokens.ElevatedSurfaceBackground,
        cardBgLight = Color(0xFFE5F3FF),
        cardBorderLight = Color(0xFFBADBFF),
        cardAccentLight = Color(0xFF356694),
        cardBgDark = MelloDarkTokens.PrimaryCardBackground,
        cardBorderDark = MelloDarkTokens.BorderColor,
        cardAccentDark = Color(0xFF60A5FA)
    ),
    Peach(
        key = "Peach",
        displayName = "Sunset Coral",
        subtitle = "Charcoal slate & warm coral glow",
        lightPrimary = Color(0xFFB5633F),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFFFE8DC),
        lightOnPrimaryContainer = Color(0xFF4A200E),
        lightSecondary = Color(0xFFD17F5A),
        lightSecondaryContainer = Color(0xFFFFF2EC),
        lightBackground = Color(0xFFFFFAF7),
        lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFFAEDE6),
        darkPrimary = Color(0xFFFB923C),
        darkOnPrimary = MelloDarkTokens.MainBackground,
        darkPrimaryContainer = MelloDarkTokens.ElevatedSurfaceBackground,
        darkOnPrimaryContainer = MelloDarkTokens.PrimaryText,
        darkSecondary = Color(0xFFEA580C),
        darkBackground = MelloDarkTokens.MainBackground,
        darkSurface = MelloDarkTokens.PrimaryCardBackground,
        darkSurfaceVariant = MelloDarkTokens.ElevatedSurfaceBackground,
        cardBgLight = Color(0xFFFFEDE3),
        cardBorderLight = Color(0xFFF7CCB5),
        cardAccentLight = Color(0xFFA15230),
        cardBgDark = MelloDarkTokens.PrimaryCardBackground,
        cardBorderDark = MelloDarkTokens.BorderColor,
        cardAccentDark = Color(0xFFFB923C)
    );

    companion object {
        fun fromKey(key: String?): PastelThemeOption {
            return entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: Lavender
        }
    }
}

// Semantic Priority Badge Tokens
val PriorityHighBgLight = Color(0xFFFFE5EC)
val PriorityHighTextLight = Color(0xFFA83253)
val PriorityMediumBgLight = Color(0xFFFFF2D6)
val PriorityMediumTextLight = Color(0xFF8C6214)
val PriorityLowBgLight = Color(0xFFE3F6EE)
val PriorityLowTextLight = Color(0xFF286B55)

val PriorityHighBgDark = MelloDarkTokens.ErrorContainer
val PriorityHighTextDark = MelloDarkTokens.Error
val PriorityMediumBgDark = MelloDarkTokens.WarningContainer
val PriorityMediumTextDark = MelloDarkTokens.Warning
val PriorityLowBgDark = MelloDarkTokens.SuccessContainer
val PriorityLowTextDark = MelloDarkTokens.Success
