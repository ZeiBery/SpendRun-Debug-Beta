package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.domain.model.ThemeMode

object SpendRunShapes {
    val LargeCard = RoundedCornerShape(20.dp)
    val StandardCard = RoundedCornerShape(16.dp)
    val Button = RoundedCornerShape(14.dp)
    val Input = RoundedCornerShape(12.dp)
    val Chip = RoundedCornerShape(8.dp)
}

private val AppShapes = Shapes(
    extraSmall = SpendRunShapes.Chip,
    small = SpendRunShapes.Input,
    medium = SpendRunShapes.StandardCard,
    large = SpendRunShapes.LargeCard,
    extraLarge = SpendRunShapes.LargeCard
)

private val LightScheme = lightColorScheme(
    primary = SpendRunColors.SportYellow,
    onPrimary = SpendRunColors.Charcoal,
    primaryContainer = SpendRunColors.SportYellow.copy(alpha = 0.24f),
    onPrimaryContainer = SpendRunColors.Charcoal,
    secondary = SpendRunColors.Charcoal,
    onSecondary = SpendRunColors.LightBg,
    background = SpendRunColors.LightBg,
    onBackground = SpendRunColors.Charcoal,
    surface = SpendRunColors.LightSurface,
    onSurface = SpendRunColors.Charcoal,
    surfaceVariant = SpendRunColors.LightCard,
    onSurfaceVariant = SpendRunColors.LightSecondaryText,
    error = SpendRunColors.ExpenseCoral
)

private val DarkScheme = darkColorScheme(
    primary = SpendRunColors.SportYellow,
    onPrimary = SpendRunColors.Charcoal,
    primaryContainer = SpendRunColors.SportYellow.copy(alpha = 0.22f),
    onPrimaryContainer = SpendRunColors.DarkText,
    secondary = SpendRunColors.SportYellow,
    onSecondary = SpendRunColors.Charcoal,
    background = SpendRunColors.DarkBg,
    onBackground = SpendRunColors.DarkText,
    surface = SpendRunColors.DarkSurface,
    onSurface = SpendRunColors.DarkText,
    surfaceVariant = SpendRunColors.DarkCard,
    onSurfaceVariant = SpendRunColors.DarkSecondaryText,
    error = SpendRunColors.ExpenseCoral
)

@Composable
fun SpendRunTheme(themeMode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (isDark) DarkScheme else LightScheme,
        typography = SpendRunTypography,
        shapes = AppShapes,
        content = content
    )
}
