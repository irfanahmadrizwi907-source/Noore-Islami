package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class NoorThemeTokens(
    val colors: NoorColors = NoorColors(),
    val shadowDepth: Float = 1f,
    val cornerRadiusDp: Float = 26f,
    val isRtl: Boolean = false,
) {
    val cornerRadius: Dp get() = cornerRadiusDp.dp
    val tileRadius: Dp get() = (cornerRadiusDp * 0.77f).coerceIn(12f, 26f).dp
}

val LocalNoorTheme = staticCompositionLocalOf { NoorThemeTokens() }

object NoorThemeValues {
    val tokens: NoorThemeTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalNoorTheme.current

    val colors: NoorColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNoorTheme.current.colors
}

@Composable
fun NoorEIslamTheme(
    colors: NoorColors = NoorColors(),
    shadowDepth: Float = 1f,
    cornerRadiusDp: Float = 26f,
    isRtl: Boolean = false,
    content: @Composable () -> Unit,
) {
    val onPrimaryColor = bestForegroundFor(colors.acc)
    val onSecondaryColor = bestForegroundFor(colors.gold)

    val colorScheme = if (colors.isDark) {
        darkColorScheme(
            primary = colors.accColor,
            onPrimary = onPrimaryColor,
            secondary = colors.goldColor,
            onSecondary = onSecondaryColor,
            tertiary = colors.caColor,
            background = colors.bgColor,
            onBackground = colors.inkColor,
            surface = colors.cardColor,
            onSurface = colors.inkColor,
            surfaceVariant = colors.ringColor,
            onSurfaceVariant = colors.mutColor,
            outline = colors.mutColor,
        )
    } else {
        lightColorScheme(
            primary = colors.accColor,
            onPrimary = onPrimaryColor,
            secondary = colors.goldColor,
            onSecondary = onSecondaryColor,
            tertiary = colors.caColor,
            background = colors.bgColor,
            onBackground = colors.inkColor,
            surface = colors.cardColor,
            onSurface = colors.inkColor,
            surfaceVariant = colors.ringColor,
            onSurfaceVariant = colors.mutColor,
            outline = colors.mutColor,
        )
    }

    val shapes = Shapes(
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape((cornerRadiusDp * 0.77f).dp),
        large = RoundedCornerShape(cornerRadiusDp.dp),
        extraLarge = RoundedCornerShape((cornerRadiusDp + 6f).dp),
    )

    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val tokens = NoorThemeTokens(
        colors = colors,
        shadowDepth = shadowDepth,
        cornerRadiusDp = cornerRadiusDp,
        isRtl = isRtl,
    )

    CompositionLocalProvider(
        LocalNoorTheme provides tokens,
        LocalLayoutDirection provides layoutDirection,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = shapes,
            content = content,
        )
    }
}

private fun bestForegroundFor(hex: String): Color {
    val bgLum = wcagRelativeLuminance(hex)
    val darkInk = Color(0xFF1A221C)
    val darkLum = wcagRelativeLuminance("#1a221c")
    val contrastWithWhite = (1.0 + 0.05) / (bgLum + 0.05)
    val contrastWithDark = (maxOf(bgLum, darkLum) + 0.05) / (minOf(bgLum, darkLum) + 0.05)
    return if (contrastWithDark >= contrastWithWhite) darkInk else Color.White
}

private fun wcagRelativeLuminance(hex: String): Double {
    val norm = normalizeHex(hex) ?: "#63846d"
    fun linear(c: Int): Double {
        val v = c / 255.0
        return if (v <= 0.03928) v / 12.92 else Math.pow((v + 0.055) / 1.055, 2.4)
    }
    val r = linear(norm.substring(1, 3).toInt(16))
    val g = linear(norm.substring(3, 5).toInt(16))
    val b = linear(norm.substring(5, 7).toInt(16))
    return 0.2126 * r + 0.7152 * g + 0.0722 * b
}
