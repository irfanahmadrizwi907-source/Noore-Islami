package com.example.namaz

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val ART_DEEP = Color(0xFF0F3D2E)
private val ART_MID = Color(0xFF1E5A45)
private val ART_GOLD = Color(0xFFD4AF5A)
private val ART_GOLD_LIGHT = Color(0xFFF6E7B8)
private val ART_MAT_GREEN = Color(0xFF286049)
private val ART_ROBE = Color(0xFFF4F6F4)
private val ART_ROBE_SHADE = Color(0xFFD9E2DD)
private val ART_SKIN = Color(0xFFE7C7A5)

/**
 * Emerald & gold octagonal step badge matching the reference poster.
 */
@Composable
fun OctagonalBadge(no: Int, size: Dp = 32.dp) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val r = this.size.minDimension / 2f
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val outer = octagonPath(cx, cy, r - 1f)
            val inner = octagonPath(cx, cy, r - 4f)
            drawPath(outer, ART_GOLD)
            drawPath(
                inner,
                Brush.linearGradient(listOf(ART_MID, ART_DEEP)),
            )
        }
        Text(
            text = "$no",
            color = ART_GOLD_LIGHT,
            fontSize = (size.value * 0.44f).sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

private fun octagonPath(cx: Float, cy: Float, radius: Float): Path {
    val path = Path()
    for (i in 0 until 8) {
        val angle = (i * 45.0 + 22.5) * PI / 180.0
        val x = cx + radius * cos(angle).toFloat()
        val y = cy + radius * sin(angle).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

/**
 * Delicate emerald & gold hanging lantern drawn with pure Compose Canvas.
 */
@Composable
fun HangingLantern(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        // Cord
        drawLine(
            color = ART_DEEP,
            start = Offset(cx, 0f),
            end = Offset(cx, h * 0.30f),
            strokeWidth = 2f,
        )
        // Top cap & ring
        drawCircle(ART_GOLD, radius = w * 0.11f, center = Offset(cx, h * 0.30f))
        val cap = Path().apply {
            moveTo(cx - w * 0.24f, h * 0.43f)
            quadraticTo(cx, h * 0.28f, cx + w * 0.24f, h * 0.43f)
            close()
        }
        drawPath(cap, ART_DEEP)
        drawPath(cap, ART_GOLD, style = Stroke(width = 1.6f))
        // Glowing lantern body
        val bodyLeft = cx - w * 0.22f
        val bodyTop = h * 0.43f
        val bodyW = w * 0.44f
        val bodyH = h * 0.36f
        drawRoundRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF4C4), ART_GOLD, ART_DEEP),
                center = Offset(cx, bodyTop + bodyH * 0.5f),
                radius = bodyW * 0.72f,
            ),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        )
        // Frame bars
        drawRoundRect(
            color = ART_DEEP,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
            style = Stroke(width = 2.2f),
        )
        drawLine(ART_DEEP, Offset(cx, bodyTop), Offset(cx, bodyTop + bodyH), strokeWidth = 1.6f)
        // Bottom finial
        val bottom = Path().apply {
            moveTo(cx - w * 0.22f, bodyTop + bodyH)
            lineTo(cx, h * 0.90f)
            lineTo(cx + w * 0.22f, bodyTop + bodyH)
            close()
        }
        drawPath(bottom, ART_DEEP)
        drawCircle(ART_GOLD, radius = w * 0.06f, center = Offset(cx, h * 0.93f))
    }
}

/**
 * Corner Islamic filigree bracket for the top-left / top-right of the Namaz Ka Tarika poster.
 */
@Composable
fun CornerArabesque(mirrorX: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sx = if (mirrorX) -1f else 1f
        val ox = if (mirrorX) w else 0f
        fun px(f: Float) = ox + sx * w * f
        fun py(f: Float) = h * f

        val arch = Path().apply {
            moveTo(px(0f), py(0f))
            lineTo(px(1f), py(0f))
            quadraticTo(px(0.32f), py(0.28f), px(0f), py(1f))
            close()
        }
        drawPath(arch, ART_DEEP)
        val innerGold = Path().apply {
            moveTo(px(0.08f), py(0.08f))
            lineTo(px(0.76f), py(0.08f))
            quadraticTo(px(0.26f), py(0.26f), px(0.08f), py(0.76f))
            close()
        }
        drawPath(innerGold, ART_GOLD, style = Stroke(width = 2f))
        // Subtle floral dots
        drawCircle(ART_GOLD_LIGHT, radius = 3.2f, center = Offset(px(0.22f), py(0.22f)))
        drawCircle(ART_GOLD, radius = 2.4f, center = Offset(px(0.42f), py(0.14f)))
        drawCircle(ART_GOLD, radius = 2.4f, center = Offset(px(0.14f), py(0.42f)))
    }
}

/**
 * Subtle emerald mosque dome silhouette for the bottom footer of the poster.
 */
@Composable
fun MosqueFooterSilhouette(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Base strip
        drawRect(ART_MID.copy(alpha = 0.22f), topLeft = Offset(0f, h * 0.72f), size = Size(w, h * 0.28f))
        // Central dome
        val dome = Path().apply {
            moveTo(w * 0.22f, h * 0.74f)
            cubicTo(w * 0.22f, h * 0.36f, w * 0.44f, h * 0.22f, w * 0.50f, h * 0.14f)
            cubicTo(w * 0.56f, h * 0.22f, w * 0.78f, h * 0.36f, w * 0.78f, h * 0.74f)
            close()
        }
        drawPath(dome, ART_MID.copy(alpha = 0.26f))
        // Spire + crescent
        drawLine(ART_GOLD.copy(alpha = 0.65f), Offset(w * 0.50f, h * 0.14f), Offset(w * 0.50f, h * 0.04f), strokeWidth = 2f)
        drawCircle(ART_GOLD.copy(alpha = 0.7f), radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.05f))
        // Side minarets
        drawRoundRect(
            color = ART_MID.copy(alpha = 0.24f),
            topLeft = Offset(w * 0.07f, h * 0.22f),
            size = Size(w * 0.09f, h * 0.58f),
            cornerRadius = CornerRadius(4f, 4f),
        )
        drawRoundRect(
            color = ART_MID.copy(alpha = 0.24f),
            topLeft = Offset(w * 0.84f, h * 0.22f),
            size = Size(w * 0.09f, h * 0.58f),
            cornerRadius = CornerRadius(4f, 4f),
        )
    }
}

/**
 * Clean, dignified vector prayer posture figure on an emerald-and-gold prayer mat.
 * Pure Compose Canvas (no external JPG/PNG/PDF).
 */
@Composable
fun PrayerPostureIllustration(posture: PrayerPosture, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Perspective prayer mat
        drawPrayerMat(w, h)
        when (posture) {
            PrayerPosture.TAKBEER -> drawStandingTakbeer(w, h)
            PrayerPosture.QIYAM, PrayerPosture.SECOND_RAKAT -> drawStandingQiyam(w, h)
            PrayerPosture.RUKU -> drawRuku(w, h)
            PrayerPosture.SAJDAH -> drawSajdah(w, h)
            PrayerPosture.JALSA, PrayerPosture.QADAH -> drawSitting(w, h, pointingFinger = false, salam = false)
            PrayerPosture.TASHAHHUD -> drawSitting(w, h, pointingFinger = true, salam = false)
            PrayerPosture.SALAM -> drawSitting(w, h, pointingFinger = false, salam = true)
        }
    }
}

private fun DrawScope.drawPrayerMat(w: Float, h: Float) {
    val mat = Path().apply {
        moveTo(w * 0.10f, h * 0.84f)
        lineTo(w * 0.90f, h * 0.84f)
        lineTo(w * 0.96f, h * 0.96f)
        lineTo(w * 0.04f, h * 0.96f)
        close()
    }
    drawPath(mat, ART_MAT_GREEN)
    drawPath(mat, ART_GOLD, style = Stroke(width = 2.2f, join = StrokeJoin.Round))
    // Inner gold stripe
    drawLine(
        ART_GOLD_LIGHT.copy(alpha = 0.7f),
        Offset(w * 0.16f, h * 0.88f),
        Offset(w * 0.84f, h * 0.88f),
        strokeWidth = 1.4f,
    )
}

private fun DrawScope.drawHeadWithTopi(cx: Float, cy: Float, r: Float, lookOffset: Float = 0f) {
    // Head silhouette (clean dignified minimal style)
    drawCircle(ART_SKIN, radius = r, center = Offset(cx, cy))
    // Subtle beard contour for realistic dignified look
    val beard = Path().apply {
        moveTo(cx - r * 0.86f + lookOffset, cy + r * 0.12f)
        quadraticTo(cx + lookOffset, cy + r * 1.18f, cx + r * 0.86f + lookOffset, cy + r * 0.12f)
        quadraticTo(cx + lookOffset, cy + r * 0.65f, cx - r * 0.86f + lookOffset, cy + r * 0.12f)
        close()
    }
    drawPath(beard, Color(0xFF3E3530).copy(alpha = 0.72f))
    // White Islamic topi/cap
    val topi = Path().apply {
        moveTo(cx - r * 0.95f, cy - r * 0.20f)
        quadraticTo(cx, cy - r * 1.38f, cx + r * 0.95f, cy - r * 0.20f)
        close()
    }
    drawPath(topi, ART_ROBE)
    drawPath(topi, ART_DEEP, style = Stroke(width = 1.8f))
}

private fun DrawScope.drawStandingTakbeer(w: Float, h: Float) {
    val cx = w * 0.50f
    // Feet
    drawRoundRect(ART_SKIN, Offset(cx - w * 0.10f, h * 0.82f), Size(w * 0.07f, h * 0.06f), CornerRadius(6f))
    drawRoundRect(ART_SKIN, Offset(cx + w * 0.03f, h * 0.82f), Size(w * 0.07f, h * 0.06f), CornerRadius(6f))
    // White jubbah robe
    val robe = Path().apply {
        moveTo(cx - w * 0.15f, h * 0.30f)
        lineTo(cx + w * 0.15f, h * 0.30f)
        lineTo(cx + w * 0.19f, h * 0.83f)
        lineTo(cx - w * 0.19f, h * 0.83f)
        close()
    }
    drawPath(robe, ART_ROBE)
    drawPath(robe, ART_DEEP, style = Stroke(width = 2.0f, join = StrokeJoin.Round))
    // Raised sleeves & hands at earlobes
    val armL = Path().apply {
        moveTo(cx - w * 0.14f, h * 0.31f)
        lineTo(cx - w * 0.26f, h * 0.39f)
        lineTo(cx - w * 0.20f, h * 0.20f)
    }
    val armR = Path().apply {
        moveTo(cx + w * 0.14f, h * 0.31f)
        lineTo(cx + w * 0.26f, h * 0.39f)
        lineTo(cx + w * 0.20f, h * 0.20f)
    }
    drawPath(armL, ART_ROBE, style = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(armL, ART_DEEP, style = Stroke(width = 2.0f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(armR, ART_ROBE, style = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(armR, ART_DEEP, style = Stroke(width = 2.0f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawCircle(ART_SKIN, radius = w * 0.048f, center = Offset(cx - w * 0.19f, h * 0.19f))
    drawCircle(ART_SKIN, radius = w * 0.048f, center = Offset(cx + w * 0.19f, h * 0.19f))
    drawHeadWithTopi(cx, h * 0.19f, w * 0.105f)
}

private fun DrawScope.drawStandingQiyam(w: Float, h: Float) {
    val cx = w * 0.50f
    // Feet
    drawRoundRect(ART_SKIN, Offset(cx - w * 0.10f, h * 0.82f), Size(w * 0.07f, h * 0.06f), CornerRadius(6f))
    drawRoundRect(ART_SKIN, Offset(cx + w * 0.03f, h * 0.82f), Size(w * 0.07f, h * 0.06f), CornerRadius(6f))
    // White jubbah robe
    val robe = Path().apply {
        moveTo(cx - w * 0.16f, h * 0.30f)
        lineTo(cx + w * 0.16f, h * 0.30f)
        lineTo(cx + w * 0.19f, h * 0.83f)
        lineTo(cx - w * 0.19f, h * 0.83f)
        close()
    }
    drawPath(robe, ART_ROBE)
    drawPath(robe, ART_DEEP, style = Stroke(width = 2.0f, join = StrokeJoin.Round))
    // Center subtle crease
    drawLine(ART_ROBE_SHADE, Offset(cx, h * 0.50f), Offset(cx, h * 0.82f), strokeWidth = 2f)
    // Folded hands respectfully placed over navel/chest
    drawRoundRect(
        ART_ROBE_SHADE,
        Offset(cx - w * 0.15f, h * 0.44f),
        Size(w * 0.30f, h * 0.085f),
        CornerRadius(14f),
    )
    drawRoundRect(
        ART_DEEP,
        Offset(cx - w * 0.15f, h * 0.44f),
        Size(w * 0.30f, h * 0.085f),
        CornerRadius(14f),
        style = Stroke(width = 1.8f),
    )
    drawOval(ART_SKIN, topLeft = Offset(cx - w * 0.07f, h * 0.45f), size = Size(w * 0.14f, h * 0.065f))
    drawHeadWithTopi(cx, h * 0.19f, w * 0.105f)
}

private fun DrawScope.drawRuku(w: Float, h: Float) {
    // Side profile bowing figure facing left
    // Legs vertical on right side
    val legX = w * 0.66f
    drawRoundRect(ART_ROBE, Offset(legX - w * 0.08f, h * 0.46f), Size(w * 0.16f, h * 0.38f), CornerRadius(10f))
    drawRoundRect(ART_DEEP, Offset(legX - w * 0.08f, h * 0.46f), Size(w * 0.16f, h * 0.38f), CornerRadius(10f), style = Stroke(2f))
    // Feet
    drawRoundRect(ART_SKIN, Offset(legX - w * 0.11f, h * 0.82f), Size(w * 0.14f, h * 0.055f), CornerRadius(6f))
    // Straight horizontal torso bending forward to the left
    val back = Path().apply {
        moveTo(legX + w * 0.08f, h * 0.46f)
        lineTo(w * 0.34f, h * 0.38f)
        lineTo(w * 0.34f, h * 0.53f)
        lineTo(legX - w * 0.06f, h * 0.56f)
        close()
    }
    drawPath(back, ART_ROBE)
    drawPath(back, ART_DEEP, style = Stroke(2f, join = StrokeJoin.Round))
    // Arm down to knee
    drawLine(ART_ROBE, Offset(w * 0.40f, h * 0.48f), Offset(legX - w * 0.06f, h * 0.64f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
    drawLine(ART_DEEP, Offset(w * 0.40f, h * 0.48f), Offset(legX - w * 0.06f, h * 0.64f), strokeWidth = 2.0f, cap = StrokeCap.Round)
    drawCircle(ART_SKIN, radius = w * 0.044f, center = Offset(legX - w * 0.07f, h * 0.64f))
    // Head bowed straight with back
    drawHeadWithTopi(w * 0.25f, h * 0.44f, w * 0.095f, lookOffset = -w * 0.02f)
}

private fun DrawScope.drawSajdah(w: Float, h: Float) {
    // Side profile prostrating figure facing right toward mat
    // Back/knees folded on left
    val body = Path().apply {
        moveTo(w * 0.18f, h * 0.84f)
        lineTo(w * 0.22f, h * 0.62f)
        quadraticTo(w * 0.35f, h * 0.42f, w * 0.62f, h * 0.66f)
        lineTo(w * 0.68f, h * 0.80f)
        lineTo(w * 0.46f, h * 0.84f)
        close()
    }
    drawPath(body, ART_ROBE)
    drawPath(body, ART_DEEP, style = Stroke(2f, join = StrokeJoin.Round))
    // Feet tucked on left
    drawRoundRect(ART_SKIN, Offset(w * 0.12f, h * 0.78f), Size(w * 0.08f, h * 0.08f), CornerRadius(6f))
    // Forearm & palm resting on mat
    drawLine(ART_ROBE, Offset(w * 0.56f, h * 0.66f), Offset(w * 0.66f, h * 0.83f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
    drawOval(ART_SKIN, topLeft = Offset(w * 0.64f, h * 0.81f), size = Size(w * 0.11f, h * 0.05f))
    // Head bowed gently down onto prayer mat
    drawHeadWithTopi(w * 0.72f, h * 0.77f, w * 0.092f, lookOffset = w * 0.02f)
}

private fun DrawScope.drawSitting(w: Float, h: Float, pointingFinger: Boolean, salam: Boolean) {
    val cx = w * 0.50f
    // Folded seated legs base on prayer mat
    drawRoundRect(
        ART_ROBE_SHADE,
        Offset(cx - w * 0.24f, h * 0.70f),
        Size(w * 0.48f, h * 0.16f),
        CornerRadius(18f),
    )
    drawRoundRect(
        ART_DEEP,
        Offset(cx - w * 0.24f, h * 0.70f),
        Size(w * 0.48f, h * 0.16f),
        CornerRadius(18f),
        style = Stroke(2f),
    )
    // Upright torso
    val torso = Path().apply {
        moveTo(cx - w * 0.15f, h * 0.36f)
        lineTo(cx + w * 0.15f, h * 0.36f)
        lineTo(cx + w * 0.20f, h * 0.73f)
        lineTo(cx - w * 0.20f, h * 0.73f)
        close()
    }
    drawPath(torso, ART_ROBE)
    drawPath(torso, ART_DEEP, style = Stroke(2f, join = StrokeJoin.Round))
    // Hands resting on thighs
    drawCircle(ART_SKIN, radius = w * 0.048f, center = Offset(cx - w * 0.14f, h * 0.69f))
    if (pointingFinger) {
        // Right hand gently raised with index finger pointing (Shahadah in Tashahhud)
        drawCircle(ART_SKIN, radius = w * 0.050f, center = Offset(cx + w * 0.15f, h * 0.65f))
        drawLine(
            color = ART_SKIN,
            start = Offset(cx + w * 0.15f, h * 0.64f),
            end = Offset(cx + w * 0.15f, h * 0.54f),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round,
        )
    } else {
        drawCircle(ART_SKIN, radius = w * 0.048f, center = Offset(cx + w * 0.14f, h * 0.69f))
    }
    // Head (slightly turned for Salam with gentle directional arrows)
    drawHeadWithTopi(cx, h * 0.25f, w * 0.115f, lookOffset = if (salam) w * 0.028f else 0f)
    if (salam) {
        // Subtle gold curved indicator arrows showing right -> left salam turn
        drawLine(ART_GOLD, Offset(cx + w * 0.17f, h * 0.25f), Offset(cx + w * 0.31f, h * 0.25f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        drawLine(ART_GOLD, Offset(cx + w * 0.26f, h * 0.20f), Offset(cx + w * 0.31f, h * 0.25f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        drawLine(ART_GOLD, Offset(cx + w * 0.26f, h * 0.30f), Offset(cx + w * 0.31f, h * 0.25f), strokeWidth = 2.6f, cap = StrokeCap.Round)

        drawLine(ART_GOLD, Offset(cx - w * 0.17f, h * 0.25f), Offset(cx - w * 0.31f, h * 0.25f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        drawLine(ART_GOLD, Offset(cx - w * 0.26f, h * 0.20f), Offset(cx - w * 0.31f, h * 0.25f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        drawLine(ART_GOLD, Offset(cx - w * 0.26f, h * 0.30f), Offset(cx - w * 0.31f, h * 0.25f), strokeWidth = 2.6f, cap = StrokeCap.Round)
    }
}
