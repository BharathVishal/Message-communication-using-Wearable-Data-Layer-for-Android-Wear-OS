package com.bharathvishal.messagecommunicationusingwearabledatalayer.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = Color(0xFF006A5F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF74F7E5),
    onPrimaryContainer = Color(0xFF00201C),
    inversePrimary = Color(0xFF53DBC9),
    secondary = Color(0xFF006B58),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF7BF8DA),
    onSecondaryContainer = Color(0xFF002019),
    tertiary = Color(0xFF006B5D),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF75F8E2),
    onTertiaryContainer = Color(0xFF00201B),
    error = Color(0xFFBA1B1B),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD4),
    onErrorContainer = Color(0xFF410001),
    background = Color(0xFFFAFDFA),
    onBackground = Color(0xFF191C1B),
    surface = Color(0xFFFAFDFA),
    onSurface = Color(0xFF191C1B),
    surfaceVariant = Color(0xFFDBE5E2),
    onSurfaceVariant = Color(0xFF3F4947),
    inverseSurface = Color(0xFF2D3130),
    inverseOnSurface = Color(0xFFEFF1EF),
    outline = Color(0xFF6E7976),
    outlineVariant = Color(0xFFBFC9C6),
    surfaceBright = Color(0xFFFAFDFA),
    surfaceDim = Color(0xFFDADDDA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4F7F4),
    surfaceContainer = Color(0xFFEFF1EF),
    surfaceContainerHigh = Color(0xFFE9ECE9),
    surfaceContainerHighest = Color(0xFFE3E6E3),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF53DBC9),
    onPrimary = Color(0xFF003730),
    primaryContainer = Color(0xFF005047),
    onPrimaryContainer = Color(0xFF74F7E5),
    inversePrimary = Color(0xFF006A5F),
    secondary = Color(0xFF5CDBBE),
    onSecondary = Color(0xFF00382D),
    secondaryContainer = Color(0xFF005142),
    onSecondaryContainer = Color(0xFF7BF8DA),
    tertiary = Color(0xFF55DBC6),
    onTertiary = Color(0xFF003730),
    tertiaryContainer = Color(0xFF005045),
    onTertiaryContainer = Color(0xFF75F8E2),
    error = Color(0xFFFFB4A9),
    onError = Color(0xFF680003),
    errorContainer = Color(0xFF930006),
    onErrorContainer = Color(0xFFFFDAD4),
    background = Color(0xFF191C1B),
    onBackground = Color(0xFFE0E3E1),
    surface = Color(0xFF191C1B),
    onSurface = Color(0xFFE0E3E1),
    surfaceVariant = Color(0xFF3F4947),
    onSurfaceVariant = Color(0xFFBFC9C6),
    inverseSurface = Color(0xFFE0E3E1),
    inverseOnSurface = Color(0xFF191C1B),
    outline = Color(0xFF889390),
    outlineVariant = Color(0xFF3F4947),
    surfaceBright = Color(0xFF3F4341),
    surfaceDim = Color(0xFF191C1B),
    surfaceContainerLowest = Color(0xFF0C0F0E),
    surfaceContainerLow = Color(0xFF1D201F),
    surfaceContainer = Color(0xFF212524),
    surfaceContainerHigh = Color(0xFF2B2F2E),
    surfaceContainerHighest = Color(0xFF363A38),
)

/** Material 3 Expressive theme. Uses the wallpaper colors on Android 12+ and the teal palette below. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
