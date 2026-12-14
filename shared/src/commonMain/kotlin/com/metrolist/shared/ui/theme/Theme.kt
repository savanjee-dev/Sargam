package com.metrolist.shared.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.metrolist.shared.ui.haptics.MetrolistHapticsProvider

private val LightColors =
    lightColorScheme(
        primary = Color(0xFF76521C),
        onPrimary = Color.White,
        secondary = Color(0xFF665F52),
        onSecondary = Color.White,
        background = Color(0xFFF5F2EB),
        onBackground = Color(0xFF1C1B18),
        surface = Color(0xFFFAF8F3),
        onSurface = Color(0xFF1C1B18),
        surfaceVariant = Color(0xFFE9E3D8),
        onSurfaceVariant = Color(0xFF4D473D),
        error = Color(0xFFBA1A1A),
        onError = Color.White,
    )

private val DarkColors =
    darkColorScheme(
        primary = Color(0xFFE2BD78),
        onPrimary = Color(0xFF261A06),
        secondary = Color(0xFFC8BDA9),
        onSecondary = Color(0xFF29251D),
        background = Color(0xFF111316),
        onBackground = Color(0xFFE9E6DF),
        surface = Color(0xFF171A1E),
        onSurface = Color(0xFFE9E6DF),
        surfaceVariant = Color(0xFF292D32),
        onSurfaceVariant = Color(0xFFC8C2B7),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MetrolistTheme(
    useDarkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = if (useDarkTheme) DarkColors else LightColors

    val motionScheme = remember { MotionScheme.expressive() }
    MaterialExpressiveTheme(
        colorScheme = animateColorScheme(colors, motionScheme),
        motionScheme = motionScheme,
        typography = Typography(),
        content = { MetrolistHapticsProvider(content) },
    )
}
