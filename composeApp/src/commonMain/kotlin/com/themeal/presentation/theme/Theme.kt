package com.themeal.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFC8553D),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFCE6DF),
    onPrimaryContainer = Color(0xFF4C1408),
    secondary = Color(0xFF4A6B54),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDDECE1),
    onSecondaryContainer = Color(0xFF142B1B),
    tertiary = Color(0xFFD1901B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFEFC7),
    onTertiaryContainer = Color(0xFF3A2400),
    background = Color(0xFFFFFAF5),
    onBackground = Color(0xFF231915),
    surface = Color(0xFFFFFAF5),
    onSurface = Color(0xFF231915),
    surfaceVariant = Color(0xFFF3E7DF),
    onSurfaceVariant = Color(0xFF5D4B42),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFBF3EC),
    surfaceContainer = Color(0xFFF6ECE3),
    surfaceContainerHigh = Color(0xFFF0E4DA),
    outline = Color(0xFF8C776C),
    outlineVariant = Color(0xFFE3D3C8),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB4A1),
    onPrimary = Color(0xFF5B1B0C),
    primaryContainer = Color(0xFF7D2E1B),
    onPrimaryContainer = Color(0xFFFFDAD2),
    secondary = Color(0xFFA9CFB2),
    onSecondary = Color(0xFF183823),
    secondaryContainer = Color(0xFF304F39),
    onSecondaryContainer = Color(0xFFC5EBD0),
    tertiary = Color(0xFFF3C363),
    onTertiary = Color(0xFF442C00),
    background = Color(0xFF171210),
    onBackground = Color(0xFFF3E5DE),
    surface = Color(0xFF171210),
    onSurface = Color(0xFFF3E5DE),
    surfaceVariant = Color(0xFF2C221D),
    onSurfaceVariant = Color(0xFFD6C2B8),
    surfaceContainerLowest = Color(0xFF120D0B),
    surfaceContainerLow = Color(0xFF211916),
    surfaceContainer = Color(0xFF281F1B),
    surfaceContainerHigh = Color(0xFF322823),
    outline = Color(0xFF9F8C82),
    outlineVariant = Color(0xFF4B3D36),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 30.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp,
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.Normal,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
    ),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun TheMealTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
