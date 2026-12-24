package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * Fast, GPU-native 3D Soft UI (neumorphism) helpers.
 * Renders dual outer shadows, diagonal convex shading, beveled rims, and carved-in
 * inner shadows using pure hardware-accelerated Compose drawing (zero Paint.setShadowLayer
 * or BlurMaskFilter stalls, safe on every Android API level and streaming emulators).
 */

private fun lightEdge(base: Color, dark: Boolean) =
    lerp(base, Color.White, if (dark) 0.14f else 0.88f).copy(alpha = 0.92f)

private fun darkEdge(base: Color, dark: Boolean) =
    lerp(base, Color.Black, if (dark) 0.72f else 0.32f).copy(alpha = 0.56f)

internal fun DrawScope.drawNeuOuterShadows(
    cornerRadiusPx: Float,
    lightColor: Color,
    darkColor: Color,
    offsetPx: Float,
    blurPx: Float,
) {
    val layers = 5
    // 1) Soft top-left highlight lift (pure GPU alpha feathering)
    val lightMaxAlpha = lightColor.alpha * 0.24f
    for (i in layers downTo 1) {
        val t = i.toFloat() / layers.toFloat()
        val inv = 1f - t * 0.80f
        val alpha = (inv * inv * lightMaxAlpha).coerceIn(0f, 1f)
        val spread = blurPx * 0.38f * t
        val dx = -offsetPx * 0.54f - spread * 0.65f
        val dy = -offsetPx * 0.54f - spread * 0.65f
        val cr = cornerRadiusPx + spread * 0.50f
        drawRoundRect(
            color = lightColor.copy(alpha = alpha),
            topLeft = Offset(dx, dy),
            size = Size(size.width + spread * 1.15f, size.height + spread * 1.15f),
            cornerRadius = CornerRadius(cr, cr),
        )
    }

    // 2) Soft bottom-right ambient shadow
    val darkMaxAlpha = darkColor.alpha * 0.26f
    for (i in layers downTo 1) {
        val t = i.toFloat() / layers.toFloat()
        val inv = 1f - t * 0.80f
        val alpha = (inv * inv * darkMaxAlpha).coerceIn(0f, 1f)
        val spread = blurPx * 0.42f * t
        val dx = offsetPx * 0.56f - spread * 0.45f
        val dy = offsetPx * 0.60f - spread * 0.45f
        val cr = cornerRadiusPx + spread * 0.50f
        drawRoundRect(
            color = darkColor.copy(alpha = alpha),
            topLeft = Offset(dx, dy),
            size = Size(size.width + spread * 1.12f, size.height + spread * 1.12f),
            cornerRadius = CornerRadius(cr, cr),
        )
    }

    // 3) Subtle tight contact shadow directly under bottom-right rim for crisp 3D grounding
    val cOff = offsetPx * 0.22f
    drawRoundRect(
        color = darkColor.copy(alpha = (darkColor.alpha * 0.14f).coerceIn(0f, 1f)),
        topLeft = Offset(cOff, cOff * 1.15f),
        size = size,
        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
    )
}

internal fun DrawScope.drawNeuInnerBevels(
    cornerRadiusPx: Float,
    lightColor: Color,
    darkColor: Color,
    depthPx: Float,
) {
    val end = Offset(size.width, size.height)
    // Smooth concave inner diagonal wash
    drawRoundRect(
        brush = Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to darkColor.copy(alpha = (darkColor.alpha * 0.34f).coerceIn(0f, 1f)),
                0.42f to Color.Transparent,
                0.58f to Color.Transparent,
                1.0f to lightColor.copy(alpha = (lightColor.alpha * 0.32f).coerceIn(0f, 1f)),
            ),
            start = Offset.Zero,
            end = end,
        ),
        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
    )

    // Nested directional inner shadow rings simulating a carved 3D pocket (zero clipPath/blur!)
    val steps = 4
    val maxThickness = (depthPx * 1.15f).coerceIn(2f, minOf(size.width, size.height) * 0.28f)
    val bandWidth = (maxThickness / steps).coerceAtLeast(1f)
    for (i in 0 until steps) {
        val t = i.toFloat() / steps.toFloat()
        val fade = (1f - t) * (1f - t)
        val inset = i * bandWidth + bandWidth * 0.5f
        val innerW = (size.width - inset * 2f).coerceAtLeast(0f)
        val innerH = (size.height - inset * 2f).coerceAtLeast(0f)
        if (innerW <= 0f || innerH <= 0f) break
        val r = (cornerRadiusPx - inset).coerceAtLeast(0f)
        drawRoundRect(
            brush = Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to darkColor.copy(alpha = (darkColor.alpha * 0.44f * fade).coerceIn(0f, 1f)),
                    0.46f to Color.Transparent,
                    0.54f to Color.Transparent,
                    1.0f to lightColor.copy(alpha = (lightColor.alpha * 0.40f * fade).coerceIn(0f, 1f)),
                ),
                start = Offset(inset, inset),
                end = Offset(size.width - inset, size.height - inset),
            ),
            topLeft = Offset(inset, inset),
            size = Size(innerW, innerH),
            cornerRadius = CornerRadius(r, r),
            style = Stroke(width = bandWidth + 0.6f),
        )
    }
}

/** Raised, rounded, soft 3D surface: dual shadow + gentle surface gradient + bevel highlight. */
fun Modifier.neuRaised(
    base: Color,
    isDark: Boolean,
    depth: Float = 1f,
    corner: Dp = 26.dp,
    offset: Dp = 7.dp,
    blur: Dp = 16.dp,
    shadowLight: Color? = null,
    shadowDark: Color? = null,
): Modifier {
    val light = shadowLight ?: lightEdge(base, isDark)
    val dark = shadowDark ?: darkEdge(base, isDark)
    return this.drawBehind {
        val k = depth.coerceIn(0.25f, 2f)
        val r = minOf(corner.toPx(), size.minDimension / 2f)
        val o = offset.toPx() * k
        val b = (blur.toPx() * k).coerceAtLeast(1f)

        drawNeuOuterShadows(
            cornerRadiusPx = r,
            lightColor = light,
            darkColor = dark,
            offsetPx = o,
            blurPx = b,
        )

        val end = Offset(size.width, size.height)
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(
                    lerp(base, Color.White, if (isDark) 0.08f else 0.36f),
                    base,
                    lerp(base, dark.copy(alpha = 1f), 0.14f),
                ),
                start = Offset.Zero,
                end = end,
            ),
            cornerRadius = CornerRadius(r, r),
        )
        drawRoundRect(
            brush = Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to Color.White.copy(alpha = if (isDark) 0.18f else 0.78f),
                    0.46f to Color.Transparent,
                    0.54f to Color.Transparent,
                    1.0f to dark.copy(alpha = if (isDark) 0.38f else 0.24f),
                ),
                start = Offset.Zero,
                end = end,
            ),
            cornerRadius = CornerRadius(r, r),
            style = Stroke(width = 1.15.dp.toPx()),
        )
    }
}

/** Pressed-in (engraved) surface, for displays, inputs, selected and pressed states. */
fun Modifier.neuInset(
    base: Color,
    isDark: Boolean,
    depth: Float = 1f,
    corner: Dp = 20.dp,
    offset: Dp = 5.dp,
    blur: Dp = 10.dp,
    shadowLight: Color? = null,
    shadowDark: Color? = null,
): Modifier {
    val light = shadowLight ?: lightEdge(base, isDark)
    val dark = shadowDark ?: darkEdge(base, isDark)
    return this.drawBehind {
        val k = depth.coerceIn(0.25f, 2f)
        val r = minOf(corner.toPx(), size.minDimension / 2f)
        val d = ((offset.toPx() * 0.65f + blur.toPx() * 0.28f) * k).coerceAtLeast(2f)

        drawRoundRect(color = base, cornerRadius = CornerRadius(r, r))
        drawNeuInnerBevels(
            cornerRadiusPx = r,
            lightColor = light,
            darkColor = dark,
            depthPx = d,
        )
    }
}

@Composable
fun NeuSurface(
    base: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    depth: Float = 1f,
    corner: Dp = 26.dp,
    content: @Composable BoxScope.() -> Unit,
) = Box(modifier.neuRaised(base, isDark, depth, corner), content = content)

@Composable
fun NeuInsetSurface(
    base: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    depth: Float = 1f,
    corner: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit,
) = Box(modifier.neuInset(base, isDark, depth, corner), content = content)

/** Raised button that sinks in while pressed, for the real 3D click feel. */
@Composable
fun NeuButton(
    onClick: () -> Unit,
    base: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    depth: Float = 1f,
    corner: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val look = if (pressed) {
        Modifier.neuInset(base, isDark, depth, corner, 4.dp, 8.dp)
    } else {
        Modifier.neuRaised(base, isDark, depth, corner, 5.dp, 11.dp)
    }
    Box(
        modifier
            .then(look)
            .clickable(interactionSource = source, indication = null, onClick = onClick),
        content = content,
    )
}

fun Modifier.softNeumorphic(
    shape: Shape = RoundedCornerShape(20.dp),
    backgroundColor: Color = Color(0xFFE8F0E9),
    elevation: Dp = 8.dp
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = Color(0xFFB5C2B7),
        spotColor = Color(0xFFB5C2B7)
    )
    .background(backgroundColor, shape)

@Composable
fun SoftInsetBox(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFDCE6DE))
            .border(
                1.dp,
                Color(0xFFD2DDD4),
                RoundedCornerShape(20.dp)
            ),
        content = content
    )
}
