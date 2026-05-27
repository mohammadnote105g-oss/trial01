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

private val DarkColorScheme = darkColorScheme(
    primary = BentoAccent,
    onPrimary = BentoDarkPurple,
    primaryContainer = BentoPrimary,
    onPrimaryContainer = BentoLavender,
    secondary = BentoLavender,
    onSecondary = BentoDarkPurple,
    background = Color(0xFF141218), // Deep purple-black dark background
    onBackground = BentoBg,
    surface = Color(0xFF1C1B1F),
    onSurface = BentoBg,
    surfaceVariant = Color(0xFF25232A),
    onSurfaceVariant = BentoAccent
)

private val LightColorScheme = lightColorScheme(
    primary = BentoPrimary,
    onPrimary = Color.White,
    primaryContainer = BentoLavender,
    onPrimaryContainer = BentoDarkPurple,
    secondary = BentoMediumGrey,
    onSecondary = Color.White,
    background = BentoBg,
    onBackground = BentoText,
    surface = BentoWhite,
    onSurface = BentoText,
    surfaceVariant = BentoCardBg,
    onSurfaceVariant = BentoMediumGrey
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Always enforce our exact custom-curated Bento brand palette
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
