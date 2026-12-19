package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class AfnanChatColors(
    val outgoingBubble: Color,
    val incomingBubble: Color,
    val isDark: Boolean,
)

val LocalAfnanColors = staticCompositionLocalOf {
    AfnanChatColors(
        outgoingBubble = OutgoingBubbleLight,
        incomingBubble = IncomingBubbleLight,
        isDark = false,
    )
}

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = WarmSlate,
    onSecondary = Color.White,
    secondaryContainer = WarmSlateContainer,
    onSecondaryContainer = LightOnSurface,
    tertiary = AmberGold,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = LightOnSurface,
    background = LightBg,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightBg,
    surfaceContainer = LightSurfaceVariant,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = Color(0xFFDEE5E1),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = MissedCallRed,
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = EmeraldOnPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = EmeraldOnContainerDark,
    secondary = WarmSlateDark,
    onSecondary = Color(0xFF14211C),
    secondaryContainer = WarmSlateContainerDark,
    onSecondaryContainer = DarkOnSurface,
    tertiary = AmberDark,
    onTertiary = Color(0xFF2B1B03),
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = DarkOnSurface,
    background = DarkBg,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF080E0C),
    surfaceContainerLow = DarkBg,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = Color(0xFF283A33),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF3E0A0A),
)

val AfnanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun AfnanChatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val chatColors = AfnanChatColors(
        outgoingBubble = if (darkTheme) OutgoingBubbleDark else OutgoingBubbleLight,
        incomingBubble = if (darkTheme) IncomingBubbleDark else IncomingBubbleLight,
        isDark = darkTheme,
    )
    CompositionLocalProvider(LocalAfnanColors provides chatColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AfnanTypography,
            shapes = AfnanShapes,
            content = content,
        )
    }
}
