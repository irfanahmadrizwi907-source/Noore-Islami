package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NoorThemeValues

/**
 * Theme-adaptive visual tokens for the Recite Quran section, Surah & Parah lists,
 * PDF reader, and Sirat-ul-Jinan online reader. Always follows NoorThemeValues.colors.
 */
@Immutable
data class QuranPalette(
    val isDark: Boolean,
    val accent: Color,
    val onAccent: Color,
    val gold: Color,
    val surfaceBg: Color,
    val latticeLine: Color,
    val cardBg: Color,
    val cardBorder: Color,
    val ink: Color,
    val muted: Color,
    val pillTrack: Color,
    val inactiveTabText: Color,
    val topBarBg: Color,
    val topBarBorder: Color,
    val readyColor: Color,
)

@Composable
fun rememberQuranPalette(): QuranPalette {
    val colors = NoorThemeValues.colors
    return remember(colors) {
        val isDark = colors.isDark
        val accent = colors.accColor
        val onAccent = if (accent.luminance() > 0.55f) Color(0xFF1A1F1C) else Color.White
        val cardBg = if (isDark) {
            lerp(colors.cardColor, Color.White, 0.06f)
        } else {
            lerp(colors.cardColor, Color.White, 0.58f)
        }
        val latticeLine = if (isDark) {
            Color.White.copy(alpha = 0.055f)
        } else {
            colors.inkColor.copy(alpha = 0.075f)
        }
        val pillTrack = if (isDark) {
            lerp(colors.cardColor, Color.Black, 0.25f)
        } else {
            lerp(colors.bgColor, colors.inkColor, 0.08f)
        }
        QuranPalette(
            isDark = isDark,
            accent = accent,
            onAccent = onAccent,
            gold = colors.goldColor,
            surfaceBg = colors.bgColor,
            latticeLine = latticeLine,
            cardBg = cardBg,
            cardBorder = accent.copy(alpha = if (isDark) 0.28f else 0.22f),
            ink = colors.inkColor,
            muted = colors.mutColor,
            pillTrack = pillTrack,
            inactiveTabText = colors.inkColor.copy(alpha = 0.85f),
            topBarBg = cardBg,
            topBarBorder = accent.copy(alpha = if (isDark) 0.35f else 0.40f),
            readyColor = accent,
        )
    }
}

/**
 * Subtle repeating Islamic geometric diamond-and-star lattice backdrop.
 */
@Composable
fun IslamicLatticeBackground(
    modifier: Modifier = Modifier,
    palette: QuranPalette = rememberQuranPalette(),
    content: @Composable BoxScope.() -> Unit,
) {
    val bgColor = palette.surfaceBg
    val lineColor = palette.latticeLine

    Box(modifier = modifier.background(bgColor)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 36.dp.toPx()
            val stroke = 0.85.dp.toPx()
            val cols = (size.width / step).toInt() + 2
            val rows = (size.height / step).toInt() + 2

            for (r in 0..rows) {
                val cy = r * step
                for (c in 0..cols) {
                    val cx = c * step
                    val diamond = Path().apply {
                        moveTo(cx, cy - step * 0.5f)
                        lineTo(cx + step * 0.5f, cy)
                        lineTo(cx, cy + step * 0.5f)
                        lineTo(cx - step * 0.5f, cy)
                        close()
                    }
                    drawPath(diamond, lineColor, style = Stroke(width = stroke))

                    val r2 = step * 0.22f
                    drawLine(lineColor, Offset(cx - r2, cy - r2), Offset(cx + r2, cy + r2), stroke * 0.8f)
                    drawLine(lineColor, Offset(cx + r2, cy - r2), Offset(cx - r2, cy + r2), stroke * 0.8f)
                    drawCircle(
                        color = lineColor,
                        radius = step * 0.14f,
                        center = Offset(cx, cy),
                        style = Stroke(width = stroke * 0.75f),
                    )
                }
            }
        }
        content()
    }
}

/**
 * Ornate floral arabesque corner flourishes drawn at top-right and bottom-left
 * of every Parah card, tinted to the active app theme accent color.
 */
@Composable
fun OrnateCornerFlourishes(
    modifier: Modifier = Modifier,
    color: Color = rememberQuranPalette().accent,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawCornerFlourish(color = color, mirrorToBottomLeft = false)
        drawCornerFlourish(color = color, mirrorToBottomLeft = true)
    }
}

private fun DrawScope.drawCornerFlourish(color: Color, mirrorToBottomLeft: Boolean) {
    withTransform({
        if (mirrorToBottomLeft) {
            rotate(degrees = 180f, pivot = Offset(size.width / 2f, size.height / 2f))
        }
    }) {
        val w = size.width
        val pad = 6.dp.toPx()
        val arm = minOf(size.width, size.height) * 0.36f
        val strokeMain = 1.6.dp.toPx()
        val strokeThin = 1.1.dp.toPx()

        drawLine(
            color = color,
            start = Offset(w - pad - arm, pad),
            end = Offset(w - pad - 18.dp.toPx(), pad),
            strokeWidth = strokeMain,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(w - pad - arm * 0.76f, pad + 3.8.dp.toPx()),
            end = Offset(w - pad - 20.dp.toPx(), pad + 3.8.dp.toPx()),
            strokeWidth = strokeThin,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(w - pad, pad + 18.dp.toPx()),
            end = Offset(w - pad, pad + arm),
            strokeWidth = strokeMain,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(w - pad - 3.8.dp.toPx(), pad + 20.dp.toPx()),
            end = Offset(w - pad - 3.8.dp.toPx(), pad + arm * 0.76f),
            strokeWidth = strokeThin,
            cap = StrokeCap.Round,
        )

        val cornerTeardrop = Path().apply {
            moveTo(w - pad - 2.dp.toPx(), pad + 2.dp.toPx())
            cubicTo(
                w - pad - 12.dp.toPx(), pad + 2.dp.toPx(),
                w - pad - 14.dp.toPx(), pad + 12.dp.toPx(),
                w - pad - 12.dp.toPx(), pad + 14.dp.toPx(),
            )
            cubicTo(
                w - pad - 9.dp.toPx(), pad + 14.dp.toPx(),
                w - pad - 2.dp.toPx(), pad + 10.dp.toPx(),
                w - pad - 2.dp.toPx(), pad + 2.dp.toPx(),
            )
            close()
        }
        drawPath(cornerTeardrop, color)

        val topCurl = Path().apply {
            moveTo(w - pad - 20.dp.toPx(), pad + 3.dp.toPx())
            cubicTo(
                w - pad - 16.dp.toPx(), pad + 10.dp.toPx(),
                w - pad - 24.dp.toPx(), pad + 15.dp.toPx(),
                w - pad - 26.dp.toPx(), pad + 9.dp.toPx(),
            )
            cubicTo(
                w - pad - 27.dp.toPx(), pad + 6.dp.toPx(),
                w - pad - 23.dp.toPx(), pad + 5.dp.toPx(),
                w - pad - 22.dp.toPx(), pad + 8.dp.toPx(),
            )
        }
        drawPath(topCurl, color, style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round))

        val sideCurl = Path().apply {
            moveTo(w - pad - 3.dp.toPx(), pad + 20.dp.toPx())
            cubicTo(
                w - pad - 10.dp.toPx(), pad + 16.dp.toPx(),
                w - pad - 15.dp.toPx(), pad + 24.dp.toPx(),
                w - pad - 9.dp.toPx(), pad + 26.dp.toPx(),
            )
            cubicTo(
                w - pad - 6.dp.toPx(), pad + 27.dp.toPx(),
                w - pad - 5.dp.toPx(), pad + 23.dp.toPx(),
                w - pad - 8.dp.toPx(), pad + 22.dp.toPx(),
            )
        }
        drawPath(sideCurl, color, style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round))

        val leaf = Path().apply {
            moveTo(w - pad - 12.dp.toPx(), pad + 12.dp.toPx())
            quadraticTo(w - pad - 21.dp.toPx(), pad + 15.dp.toPx(), w - pad - 21.dp.toPx(), pad + 21.dp.toPx())
            quadraticTo(w - pad - 15.dp.toPx(), pad + 21.dp.toPx(), w - pad - 12.dp.toPx(), pad + 12.dp.toPx())
            close()
        }
        drawPath(leaf, color)

        drawCircle(color, radius = 2.dp.toPx(), center = Offset(w - pad - 17.dp.toPx(), pad + 5.dp.toPx()))
        drawCircle(color, radius = 2.dp.toPx(), center = Offset(w - pad - 5.dp.toPx(), pad + 17.dp.toPx()))
    }
}

/**
 * Outlined theme-tinted Kaaba icon for Makki Surahs.
 */
@Composable
fun KaabaLineIcon(
    modifier: Modifier = Modifier,
    color: Color = rememberQuranPalette().accent,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = (w * 0.05f).coerceAtLeast(1.3.dp.toPx())

        val top = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.88f, h * 0.28f)
            lineTo(w * 0.50f, h * 0.44f)
            lineTo(w * 0.12f, h * 0.28f)
            close()
        }
        val leftFace = Path().apply {
            moveTo(w * 0.12f, h * 0.28f)
            lineTo(w * 0.50f, h * 0.44f)
            lineTo(w * 0.50f, h * 0.90f)
            lineTo(w * 0.12f, h * 0.74f)
            close()
        }
        val rightFace = Path().apply {
            moveTo(w * 0.50f, h * 0.44f)
            lineTo(w * 0.88f, h * 0.28f)
            lineTo(w * 0.88f, h * 0.74f)
            lineTo(w * 0.50f, h * 0.90f)
            close()
        }
        drawPath(top, color, style = Stroke(sw, join = StrokeJoin.Round))
        drawPath(leftFace, color, style = Stroke(sw, join = StrokeJoin.Round))
        drawPath(rightFace, color, style = Stroke(sw, join = StrokeJoin.Round))

        drawLine(color, Offset(w * 0.12f, h * 0.40f), Offset(w * 0.50f, h * 0.56f), sw)
        drawLine(color, Offset(w * 0.50f, h * 0.56f), Offset(w * 0.88f, h * 0.40f), sw)
        drawLine(color, Offset(w * 0.12f, h * 0.48f), Offset(w * 0.50f, h * 0.64f), sw * 0.7f)
        drawLine(color, Offset(w * 0.50f, h * 0.64f), Offset(w * 0.88f, h * 0.48f), sw * 0.7f)

        for (i in 1..3) {
            val f = i / 4f
            val lx = w * (0.12f + 0.38f * f)
            val ly = h * (0.40f + 0.16f * f)
            drawLine(color, Offset(lx, ly), Offset(lx, ly + h * 0.07f), sw * 0.65f)
            val rx = w * (0.50f + 0.38f * f)
            val ry = h * (0.56f - 0.16f * f)
            drawLine(color, Offset(rx, ry), Offset(rx, ry + h * 0.07f), sw * 0.65f)
        }

        val door = Path().apply {
            moveTo(w * 0.28f, h * 0.81f)
            lineTo(w * 0.28f, h * 0.63f)
            lineTo(w * 0.39f, h * 0.68f)
            lineTo(w * 0.39f, h * 0.85f)
        }
        drawPath(door, color, style = Stroke(sw * 0.75f, join = StrokeJoin.Round))
    }
}

/**
 * Outlined theme-tinted Mosque dome & minaret icon for Madani Surahs.
 */
@Composable
fun MosqueLineIcon(
    modifier: Modifier = Modifier,
    color: Color = rememberQuranPalette().accent,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = (w * 0.048f).coerceAtLeast(1.3.dp.toPx())

        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.10f, h * 0.81f),
            size = Size(w * 0.80f, h * 0.09f),
            cornerRadius = CornerRadius(2.dp.toPx()),
            style = Stroke(sw),
        )
        drawRect(
            color = color,
            topLeft = Offset(w * 0.14f, h * 0.65f),
            size = Size(w * 0.50f, h * 0.16f),
            style = Stroke(sw),
        )
        val dome = Path().apply {
            moveTo(w * 0.17f, h * 0.65f)
            cubicTo(w * 0.17f, h * 0.42f, w * 0.33f, h * 0.34f, w * 0.39f, h * 0.25f)
            cubicTo(w * 0.45f, h * 0.34f, w * 0.61f, h * 0.42f, w * 0.61f, h * 0.65f)
        }
        drawPath(dome, color, style = Stroke(sw, join = StrokeJoin.Round))
        drawLine(color, Offset(w * 0.39f, h * 0.25f), Offset(w * 0.39f, h * 0.14f), sw, cap = StrokeCap.Round)

        for (i in 0..4) {
            val wx = w * (0.20f + i * 0.09f)
            drawLine(color, Offset(wx, h * 0.71f), Offset(wx, h * 0.78f), sw * 0.75f, cap = StrokeCap.Round)
        }

        drawRect(
            color = color,
            topLeft = Offset(w * 0.72f, h * 0.26f),
            size = Size(w * 0.14f, h * 0.55f),
            style = Stroke(sw),
        )
        drawLine(color, Offset(w * 0.68f, h * 0.42f), Offset(w * 0.90f, h * 0.42f), sw, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.68f, h * 0.60f), Offset(w * 0.90f, h * 0.60f), sw, cap = StrokeCap.Round)
        val spire = Path().apply {
            moveTo(w * 0.72f, h * 0.26f)
            lineTo(w * 0.79f, h * 0.12f)
            lineTo(w * 0.86f, h * 0.26f)
            close()
        }
        drawPath(spire, color, style = Stroke(sw, join = StrokeJoin.Round))
    }
}

/**
 * Small theme-tinted open-Quran-on-rehal icon matching the Surah & Parah badges.
 */
@Composable
fun OpenQuranBookIcon(
    modifier: Modifier = Modifier,
    color: Color = rememberQuranPalette().accent,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = (w * 0.07f).coerceAtLeast(1.1.dp.toPx())

        val leftPage = Path().apply {
            moveTo(w * 0.50f, h * 0.28f)
            lineTo(w * 0.14f, h * 0.16f)
            lineTo(w * 0.08f, h * 0.58f)
            lineTo(w * 0.50f, h * 0.70f)
            close()
        }
        val rightPage = Path().apply {
            moveTo(w * 0.50f, h * 0.28f)
            lineTo(w * 0.86f, h * 0.16f)
            lineTo(w * 0.92f, h * 0.58f)
            lineTo(w * 0.50f, h * 0.70f)
            close()
        }
        drawPath(leftPage, color, style = Stroke(sw, join = StrokeJoin.Round))
        drawPath(rightPage, color, style = Stroke(sw, join = StrokeJoin.Round))

        drawLine(color, Offset(w * 0.24f, h * 0.86f), Offset(w * 0.50f, h * 0.70f), sw, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.76f, h * 0.86f), Offset(w * 0.50f, h * 0.70f), sw, cap = StrokeCap.Round)

        drawLine(color, Offset(w * 0.22f, h * 0.34f), Offset(w * 0.42f, h * 0.40f), sw * 0.65f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.20f, h * 0.46f), Offset(w * 0.42f, h * 0.52f), sw * 0.65f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.78f, h * 0.34f), Offset(w * 0.58f, h * 0.40f), sw * 0.65f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.80f, h * 0.46f), Offset(w * 0.58f, h * 0.52f), sw * 0.65f, cap = StrokeCap.Round)
    }
}

/**
 * Bold theme-tinted stacked-book icon for the Last Reading card.
 */
@Composable
fun LastReadingIcon(
    modifier: Modifier = Modifier,
    color: Color = rememberQuranPalette().accent,
    detailColor: Color = rememberQuranPalette().onAccent,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.085f
        scale(1f, 1f) {
            drawRoundRect(
                color = color,
                topLeft = Offset(w * 0.16f, h * 0.10f),
                size = Size(w * 0.68f, h * 0.80f),
                cornerRadius = CornerRadius(w * 0.12f),
            )
            drawRoundRect(
                color = detailColor,
                topLeft = Offset(w * 0.30f, h * 0.18f),
                size = Size(w * 0.075f, h * 0.64f),
                cornerRadius = CornerRadius(w * 0.04f),
            )
            drawRoundRect(
                color = detailColor,
                topLeft = Offset(w * 0.23f, h * 0.72f),
                size = Size(w * 0.56f, h * 0.11f),
                cornerRadius = CornerRadius(w * 0.05f),
            )
            drawLine(detailColor, Offset(w * 0.48f, h * 0.30f), Offset(w * 0.68f, h * 0.30f), sw * 0.9f, cap = StrokeCap.Round)
            drawLine(detailColor, Offset(w * 0.48f, h * 0.44f), Offset(w * 0.68f, h * 0.44f), sw * 0.9f, cap = StrokeCap.Round)
            drawLine(detailColor, Offset(w * 0.48f, h * 0.60f), Offset(w * 0.66f, h * 0.60f), sw * 0.7f, cap = StrokeCap.Round)
        }
    }
}
