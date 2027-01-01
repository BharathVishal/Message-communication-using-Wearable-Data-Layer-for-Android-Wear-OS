package com.bharathvishal.messagecommunicationusingwearabledatalayer.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.MotionScheme
import androidx.wear.compose.material3.dynamicColorScheme

private val TealColors = ColorScheme(
    primary = Color(0xFF74F7E5),
    primaryDim = Color(0xFF53DBC9),
    primaryContainer = Color(0xFF005047),
    onPrimary = Color(0xFF003730),
    onPrimaryContainer = Color(0xFF74F7E5),
    secondary = Color(0xFF7BF8DA),
    secondaryDim = Color(0xFF5CDBBE),
    secondaryContainer = Color(0xFF005142),
    onSecondary = Color(0xFF00382D),
    onSecondaryContainer = Color(0xFF7BF8DA),
    tertiary = Color(0xFF75F8E2),
    tertiaryDim = Color(0xFF55DBC6),
    tertiaryContainer = Color(0xFF005045),
    onTertiary = Color(0xFF003730),
    onTertiaryContainer = Color(0xFF75F8E2),
    surfaceContainerLow = Color(0xFF1D201F),
    surfaceContainer = Color(0xFF212524),
    surfaceContainerHigh = Color(0xFF2B2F2E),
    onSurface = Color(0xFFE0E3E1),
    onSurfaceVariant = Color(0xFFBFC9C6),
    outline = Color(0xFF889390),
    outlineVariant = Color(0xFF3F4947),
)

/** Wear Material 3 Expressive theme. Uses the watch face colors when the watch supports it. */
@Composable
fun WearAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = dynamicColorScheme(LocalContext.current) ?: TealColors,
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
