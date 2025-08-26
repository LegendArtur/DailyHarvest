package com.arturgub.dailyharvest.ui.theme

import androidx.compose.ui.graphics.Color

// Light Theme Colors
val EarthyBrown = Color(0xFF8B4513)
val ForestGreen = Color(0xFF228B22)
val Beige = Color(0xFFF5F5DC)
val FloralWhite = Color(0xFFFFFAF0)
val DarkBrownText = Color(0xFF5D4037) // For text on light backgrounds
val LightBeigeText = Color(0xFFF5F5DC) // For text on dark backgrounds (like on EarthyBrown)

val WhiteText = Color(0xFFFFFFFF) // General white text

// Primary
val md_theme_light_primary = EarthyBrown // #8B4513
val md_theme_light_onPrimary = WhiteText
val md_theme_light_primaryContainer = Color(0xFFD2B48C) // Tan
val md_theme_light_onPrimaryContainer = Color(0xFF4A2C0A) // Dark Brown

// Secondary
val md_theme_light_secondary = ForestGreen // #228B22
val md_theme_light_onSecondary = WhiteText
val md_theme_light_secondaryContainer = Color(0xFFA9D1A9) // Light Green
val md_theme_light_onSecondaryContainer = Color(0xFF0E4B0E) // Dark Green

// Tertiary
val md_theme_light_tertiary = Color(0xFFFF8C00) // DarkOrange
val md_theme_light_onTertiary = WhiteText
val md_theme_light_tertiaryContainer = Color(0xFFFFDAB9) // PeachPuff
val md_theme_light_onTertiaryContainer = Color(0xFF5C3200) // Dark Brown/Orange

// Error
val md_theme_light_error = Color(0xFFB00020)
val md_theme_light_onError = WhiteText
val md_theme_light_errorContainer = Color(0xFFFCD8DF)
val md_theme_light_onErrorContainer = Color(0xFFB00020)


// Background
val md_theme_light_background = Beige // #F5F5DC
val md_theme_light_onBackground = DarkBrownText // #5D4037

// Surface
val md_theme_light_surface = FloralWhite // #FFFAF0
val md_theme_light_onSurface = DarkBrownText // #5D4037

val md_theme_light_surfaceVariant = Color(0xFFE7E0D4) // A light earthy variant
val md_theme_light_onSurfaceVariant = Color(0xFF49453F) // Darker text for variant
val md_theme_light_outline = Color(0xFF795548) // Brown for outlines

// Inverse (for components that need to stand out against the main theme)
val md_theme_light_inverseOnSurface = Color(0xFFF5F5DC) // Beige (light text for dark inverse surface)
val md_theme_light_inverseSurface = Color(0xFF303030) // A dark inverse surface
val md_theme_light_inversePrimary = Color(0xFFD2B48C) // Tan (for primary elements on inverse surface)
val md_theme_light_surfaceTint = md_theme_light_primary
val md_theme_light_outlineVariant = Color(0xFFC9C4B9)
val md_theme_light_scrim = Color(0xFF000000)


// Dark Theme Colors (currently a copy or slight variation for consistency)
// For a true dark theme, these would be different, but for now, we'll keep it simple
val md_theme_dark_primary = Color(0xFFD2B48C) // Tan (lighter for dark theme)
val md_theme_dark_onPrimary = Color(0xFF4A2C0A) // Dark Brown
val md_theme_dark_primaryContainer = EarthyBrown // #8B4513 (original primary as container)
val md_theme_dark_onPrimaryContainer = WhiteText

val md_theme_dark_secondary = Color(0xFFA9D1A9) // Light Green
val md_theme_dark_onSecondary = Color(0xFF0E4B0E) // Dark Green
val md_theme_dark_secondaryContainer = ForestGreen // #228B22
val md_theme_dark_onSecondaryContainer = WhiteText

val md_theme_dark_tertiary = Color(0xFFFFDAB9) // PeachPuff
val md_theme_dark_onTertiary = Color(0xFF5C3200) // Dark Brown/Orange
val md_theme_dark_tertiaryContainer = Color(0xFFFF8C00) // DarkOrange
val md_theme_dark_onTertiaryContainer = WhiteText

val md_theme_dark_error = Color(0xFFCF6679)
val md_theme_dark_onError = Color(0xFF000000)
val md_theme_dark_errorContainer = Color(0xFFB00020)
val md_theme_dark_onErrorContainer = Color(0xFFFCD8DF)

val md_theme_dark_background = Color(0xFF2c1f17) // Dark Brown background
val md_theme_dark_onBackground = LightBeigeText // #F5F5DC

val md_theme_dark_surface = Color(0xFF3a2a20) // Slightly lighter dark brown surface
val md_theme_dark_onSurface = LightBeigeText // #F5F5DC

val md_theme_dark_surfaceVariant = Color(0xFF49453F)
val md_theme_dark_onSurfaceVariant = Color(0xFFC9C4B9)
val md_theme_dark_outline = Color(0xFF948D84)

val md_theme_dark_inverseOnSurface = Color(0xFF303030)
val md_theme_dark_inverseSurface = Color(0xFFF5F5DC)
val md_theme_dark_inversePrimary = EarthyBrown
val md_theme_dark_surfaceTint = md_theme_dark_primary
val md_theme_dark_outlineVariant = Color(0xFF49453F)
val md_theme_dark_scrim = Color(0xFF000000)


// Old Color definitions - these will be effectively replaced by the Material Theme definitions above
// We can remove them if they are no longer directly referenced elsewhere.
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)
