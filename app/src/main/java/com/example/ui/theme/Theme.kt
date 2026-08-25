package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PrimaryVibrant,
    onPrimary = OnPrimaryVibrant,
    primaryContainer = PrimaryContainerVibrant,
    onPrimaryContainer = OnPrimaryContainerVibrant,
    secondary = SecondaryVibrant,
    onSecondary = OnSecondaryVibrant,
    secondaryContainer = SecondaryContainerVibrant,
    onSecondaryContainer = OnSecondaryContainerVibrant,
    tertiary = TertiaryVibrant,
    onTertiary = OnTertiaryVibrant,
    tertiaryContainer = TertiaryContainerVibrant,
    onTertiaryContainer = OnTertiaryContainerVibrant,
    background = BackgroundVibrant,
    onBackground = TextDark,
    surface = SurfaceWhite,
    onSurface = TextDark,
    surfaceVariant = SurfaceVariantVibrant,
    onSurfaceVariant = OnSurfaceVariantVibrant,
    outline = OutlineVibrant,
    outlineVariant = OutlineVariantVibrant
)

private val DarkColorScheme = darkColorScheme(
    primary = VibrantOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF5F2005),
    onPrimaryContainer = Color(0xFFFFDBC8),
    secondary = WarmAccentOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF6E2600),
    onSecondaryContainer = Color(0xFFFFDBCF),
    tertiary = SageGreen,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF065F46),
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = Color(0xFF1A1715),
    onBackground = Color(0xFFFCF9F7),
    surface = Color(0xFF24201D),
    onSurface = Color(0xFFFCF9F7),
    surfaceVariant = Color(0xFF352F2B),
    onSurfaceVariant = Color(0xFFC7BCB3),
    outline = Color(0xFF5A5048)
)

@Composable
fun AIFridgeChefTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
