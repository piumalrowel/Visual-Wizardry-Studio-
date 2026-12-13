package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.ThemeMode

private val DarkNavyGoldScheme = darkColorScheme(
    primary = GoldSacred,
    onPrimary = GoldDarkText,
    primaryContainer = GoldContainerDark,
    onPrimaryContainer = GoldBright,
    secondary = GoldBright,
    onSecondary = GoldDarkText,
    secondaryContainer = NavyContainerHigh,
    onSecondaryContainer = IvoryText,
    tertiary = SemanticSuccess,
    onTertiary = Color.White,
    background = NavyMidnight,
    onBackground = IvoryText,
    surface = NavyDeep,
    onSurface = IvoryText,
    surfaceVariant = NavyElevated,
    onSurfaceVariant = MistText,
    surfaceContainerLowest = NavyMidnight,
    surfaceContainerLow = NavyDeep,
    surfaceContainer = NavyElevated,
    surfaceContainerHigh = NavyContainerHigh,
    outline = NavyOutline,
    outlineVariant = NavyContainerHigh,
    error = SemanticError,
    onError = Color.White,
    errorContainer = SemanticErrorDark,
    onErrorContainer = Color(0xFFFFDAD6)
)

private val LightParchmentScheme = lightColorScheme(
    primary = GoldDeep,
    onPrimary = Color.White,
    primaryContainer = GoldContainerLight,
    onPrimaryContainer = Color(0xFF332600),
    secondary = NavyInk,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE4F2),
    onSecondaryContainer = NavyInk,
    tertiary = SemanticSuccess,
    onTertiary = Color.White,
    background = ParchmentBg,
    onBackground = NavyInk,
    surface = ParchmentSurface,
    onSurface = NavyInk,
    surfaceVariant = ParchmentCard,
    onSurfaceVariant = SlateInk,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = ParchmentBg,
    surfaceContainer = ParchmentSurface,
    surfaceContainerHigh = Color(0xFFEBE2D2),
    outline = ParchmentOutline,
    outlineVariant = Color(0xFFE6DEC9),
    error = Color(0xFFB3261E),
    onError = Color.White
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HolyBibleTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDark) DarkNavyGoldScheme else LightParchmentScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !useDark
                    isAppearanceLightNavigationBars = !useDark
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
