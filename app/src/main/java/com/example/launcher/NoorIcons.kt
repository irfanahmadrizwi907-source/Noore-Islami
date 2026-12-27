package com.example.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import com.example.data.NoorScreen
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Built-in Noor-e-Islam app shortcuts rendered as custom Canvas vector icons in the Apps drawer.
 */
enum class NoorShortcut(
    val screen: NoorScreen,
    val label: String,
    val testTag: String,
) {
    QURAN(NoorScreen.QURAN, "Quran", "noor_shortcut_quran"),
    QIBLA(NoorScreen.QIBLA, "Qibla", "noor_shortcut_qibla"),
    TASBEEH(NoorScreen.TASBEEH, "Tasbeeh", "noor_shortcut_tasbeeh"),
    NAMAZ(NoorScreen.NAMAZ, "Namaz", "noor_shortcut_namaz"),
    HIJRI(NoorScreen.HIJRI, "Hijri", "noor_shortcut_hijri"),
    RAMADAN(NoorScreen.RAMADAN, "Ramadan", "noor_shortcut_ramadan"),
}

@Composable
fun NoorShortcutIcon(
    shortcut: NoorShortcut,
    tint: Color,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = (w * 0.085f).coerceAtLeast(1.5f)
        val strokeStyle = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (shortcut) {
            NoorShortcut.QURAN -> {
                val book = Path().apply {
                    moveTo(w * 0.14f, h * 0.24f)
                    quadraticTo(w * 0.34f, h * 0.16f, w * 0.50f, h * 0.28f)
                    quadraticTo(w * 0.66f, h * 0.16f, w * 0.86f, h * 0.24f)
                    lineTo(w * 0.86f, h * 0.78f)
                    quadraticTo(w * 0.66f, h * 0.70f, w * 0.50f, h * 0.82f)
                    quadraticTo(w * 0.34f, h * 0.70f, w * 0.14f, h * 0.78f)
                    close()
                }
                drawPath(book, color = accent.copy(alpha = 0.20f))
                drawPath(book, color = tint, style = strokeStyle)
                drawLine(tint, Offset(w * 0.50f, h * 0.28f), Offset(w * 0.50f, h * 0.82f), stroke, StrokeCap.Round)
                // Decorative page lines
                drawLine(accent, Offset(w * 0.24f, h * 0.42f), Offset(w * 0.42f, h * 0.44f), stroke * 0.7f, StrokeCap.Round)
                drawLine(accent, Offset(w * 0.24f, h * 0.56f), Offset(w * 0.42f, h * 0.58f), stroke * 0.7f, StrokeCap.Round)
                drawLine(accent, Offset(w * 0.58f, h * 0.44f), Offset(w * 0.76f, h * 0.42f), stroke * 0.7f, StrokeCap.Round)
                drawLine(accent, Offset(w * 0.58f, h * 0.58f), Offset(w * 0.76f, h * 0.56f), stroke * 0.7f, StrokeCap.Round)
            }

            NoorShortcut.QIBLA -> {
                val cx = w / 2f
                val cy = h / 2f
                val r = w * 0.38f
                drawCircle(color = accent.copy(alpha = 0.18f), radius = r, center = Offset(cx, cy))
                drawCircle(color = tint, radius = r, center = Offset(cx, cy), style = strokeStyle)
                val topNeedle = Path().apply {
                    moveTo(cx, cy - r * 0.70f)
                    lineTo(cx + r * 0.28f, cy)
                    lineTo(cx - r * 0.28f, cy)
                    close()
                }
                val bottomNeedle = Path().apply {
                    moveTo(cx, cy + r * 0.70f)
                    lineTo(cx + r * 0.28f, cy)
                    lineTo(cx - r * 0.28f, cy)
                    close()
                }
                drawPath(topNeedle, color = accent)
                drawPath(bottomNeedle, color = tint.copy(alpha = 0.55f))
                drawCircle(color = tint, radius = r * 0.12f, center = Offset(cx, cy))
            }

            NoorShortcut.TASBEEH -> {
                val cx = w / 2f
                val cy = h * 0.54f
                val ringR = w * 0.32f
                val beadCount = 10
                for (i in 0 until beadCount) {
                    val angle = (i * (360.0 / beadCount) - 90.0) * PI / 180.0
                    val bx = cx + (ringR * cos(angle)).toFloat()
                    val by = cy + (ringR * sin(angle)).toFloat()
                    drawCircle(
                        color = if (i == 0) accent else tint,
                        radius = if (i == 0) w * 0.085f else w * 0.068f,
                        center = Offset(bx, by),
                    )
                }
                // Imam bead / tassel at top
                drawLine(accent, Offset(cx, h * 0.18f), Offset(cx, h * 0.07f), stroke * 1.1f, StrokeCap.Round)
            }

            NoorShortcut.NAMAZ -> {
                val dome = Path().apply {
                    moveTo(w * 0.18f, h * 0.84f)
                    lineTo(w * 0.18f, h * 0.54f)
                    cubicTo(w * 0.18f, h * 0.30f, w * 0.36f, h * 0.22f, w * 0.50f, h * 0.18f)
                    cubicTo(w * 0.64f, h * 0.22f, w * 0.82f, h * 0.30f, w * 0.82f, h * 0.54f)
                    lineTo(w * 0.82f, h * 0.84f)
                    close()
                }
                drawPath(dome, color = accent.copy(alpha = 0.20f))
                drawPath(dome, color = tint, style = strokeStyle)
                // Arch door
                val door = Path().apply {
                    moveTo(w * 0.40f, h * 0.84f)
                    lineTo(w * 0.40f, h * 0.64f)
                    quadraticTo(w * 0.50f, h * 0.50f, w * 0.60f, h * 0.64f)
                    lineTo(w * 0.60f, h * 0.84f)
                }
                drawPath(door, color = accent, style = strokeStyle)
                // Spire finial
                drawLine(accent, Offset(w * 0.50f, h * 0.08f), Offset(w * 0.50f, h * 0.18f), stroke, StrokeCap.Round)
            }

            NoorShortcut.HIJRI -> {
                drawRoundRect(
                    color = accent.copy(alpha = 0.16f),
                    topLeft = Offset(w * 0.16f, h * 0.24f),
                    size = Size(w * 0.68f, h * 0.62f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.16f, h * 0.24f),
                    size = Size(w * 0.68f, h * 0.62f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = strokeStyle,
                )
                drawLine(tint, Offset(w * 0.16f, h * 0.42f), Offset(w * 0.84f, h * 0.42f), stroke * 0.85f)
                drawLine(accent, Offset(w * 0.34f, h * 0.14f), Offset(w * 0.34f, h * 0.28f), stroke, StrokeCap.Round)
                drawLine(accent, Offset(w * 0.66f, h * 0.14f), Offset(w * 0.66f, h * 0.28f), stroke, StrokeCap.Round)
                // Crescent inside calendar
                val cx = w * 0.50f
                val cy = h * 0.64f
                val r = w * 0.14f
                val outer = Path().apply { addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r)) }
                val cut = Path().apply { addOval(androidx.compose.ui.geometry.Rect(cx - r * 0.35f, cy - r * 1.15f, cx + r * 1.4f, cy + r * 0.70f)) }
                val crescent = Path().apply { op(outer, cut, androidx.compose.ui.graphics.PathOperation.Difference) }
                drawPath(crescent, color = accent)
            }

            NoorShortcut.RAMADAN -> {
                val cx = w * 0.48f
                val cy = h * 0.52f
                val r = w * 0.30f
                val outer = Path().apply { addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r)) }
                val cut = Path().apply { addOval(androidx.compose.ui.geometry.Rect(cx - r * 0.25f, cy - r * 1.18f, cx + r * 1.45f, cy + r * 0.72f)) }
                val crescent = Path().apply { op(outer, cut, androidx.compose.ui.graphics.PathOperation.Difference) }
                clipPath(crescent) {
                    drawRect(color = accent)
                }
                drawPath(crescent, color = tint, style = Stroke(width = stroke * 0.65f))
                // 4-point star
                val sx = w * 0.68f
                val sy = h * 0.34f
                val sr = w * 0.11f
                val star = Path().apply {
                    moveTo(sx, sy - sr)
                    quadraticTo(sx + sr * 0.22f, sy - sr * 0.22f, sx + sr, sy)
                    quadraticTo(sx + sr * 0.22f, sy + sr * 0.22f, sx, sy + sr)
                    quadraticTo(sx - sr * 0.22f, sy + sr * 0.22f, sx - sr, sy)
                    quadraticTo(sx - sr * 0.22f, sy - sr * 0.22f, sx, sy - sr)
                    close()
                }
                drawPath(star, color = tint)
            }
        }
    }
}
