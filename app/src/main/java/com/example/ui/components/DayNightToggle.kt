package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.NoorThemeValues

/**
 * Single animated Day/Night Soft UI pill toggle matching the reference sky/sun <-> night/moon switch.
 * Smoothly slides the sun into a cratered silver moon while morphing concentric sky arcs, clouds, and stars.
 */
@Composable
fun DayNightToggleButton(
    isDark: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val toggleCd = stringResource(R.string.cd_toggle_day_night)
    val progress by animateFloatAsState(
        targetValue = if (isDark) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = 340f),
        label = "dayNightToggleProgress",
    )

    val rimColor = lerp(
        Color.White.copy(alpha = 0.94f),
        Color(0xFFDDE3EA).copy(alpha = 0.58f),
        progress,
    )

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("home_day_night_toggle")
            .semantics {
                contentDescription = toggleCd
                role = Role.Switch
                stateDescription = if (isDark) "Night" else "Day"
            }
            .neumorphicOuter(
                cornerRadius = 999.dp,
                shadowDark = colors.shadowDark,
                shadowLight = colors.shadowLight,
                elevationDp = 5.dp,
                shadowDepth = tokens.shadowDepth,
            )
            .clip(CircleShape)
            .border(width = 2.2.dp, color = rimColor, shape = CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onToggle,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val trackPad = h * 0.11f
            val thumbR = (h - trackPad * 2f) / 2f
            val leftX = trackPad + thumbR
            val rightX = w - trackPad - thumbR
            val thumbX = leftX + (rightX - leftX) * progress
            val thumbY = h / 2f

            // Clip inner sky artwork cleanly to pill stadium shape
            val pillPath = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        left = 0f,
                        top = 0f,
                        right = w,
                        bottom = h,
                        radiusX = h / 2f,
                        radiusY = h / 2f,
                    ),
                )
            }

            clipPath(pillPath) {
                // Smooth base sky blend (Day Azure -> Night Midnight Slate)
                drawRect(
                    color = lerp(Color(0xFF33A1F2), Color(0xFF1D2430), progress),
                )

                val dayAlpha = (1f - progress).coerceIn(0f, 1f)
                val nightAlpha = progress.coerceIn(0f, 1f)

                // -------- DAY SCENE (Stepped concentric arcs + layered fluffy clouds) --------
                if (dayAlpha > 0.01f) {
                    val arcOrigin = Offset(thumbX, thumbY)
                    drawCircle(
                        color = Color(0xFF4EB2F7).copy(alpha = dayAlpha),
                        radius = h * 1.48f,
                        center = arcOrigin,
                    )
                    drawCircle(
                        color = Color(0xFF72C5FA).copy(alpha = dayAlpha),
                        radius = h * 1.12f,
                        center = arcOrigin,
                    )
                    drawCircle(
                        color = Color(0xFF9AD8FC).copy(alpha = dayAlpha),
                        radius = h * 0.78f,
                        center = arcOrigin,
                    )

                    // Rear soft blue-white clouds (gentle parallax as switch slides)
                    val cloudShift = progress * w * 0.18f
                    val backCloudColor = Color(0xFFD9EEFC).copy(alpha = dayAlpha)
                    val backCircles = listOf(
                        Triple(0.28f, 0.96f, 0.30f),
                        Triple(0.46f, 0.92f, 0.28f),
                        Triple(0.62f, 0.80f, 0.30f),
                        Triple(0.76f, 0.68f, 0.31f),
                        Triple(0.92f, 0.56f, 0.34f),
                        Triple(1.01f, 0.80f, 0.32f),
                    )
                    backCircles.forEach { (cxF, cyF, rF) ->
                        drawCircle(
                            color = backCloudColor,
                            radius = h * rF,
                            center = Offset(w * cxF + cloudShift, h * cyF),
                        )
                    }

                    // Front crisp white clouds
                    val frontCloudColor = Color.White.copy(alpha = dayAlpha)
                    val frontCircles = listOf(
                        Triple(0.18f, 1.04f, 0.28f),
                        Triple(0.36f, 1.01f, 0.27f),
                        Triple(0.54f, 0.95f, 0.26f),
                        Triple(0.70f, 0.86f, 0.28f),
                        Triple(0.86f, 0.74f, 0.31f),
                        Triple(1.00f, 0.66f, 0.33f),
                    )
                    frontCircles.forEach { (cxF, cyF, rF) ->
                        drawCircle(
                            color = frontCloudColor,
                            radius = h * rF,
                            center = Offset(w * cxF + cloudShift, h * cyF + h * 0.04f),
                        )
                    }
                }

                // -------- NIGHT SCENE (Stepped concentric arcs + twinkling stars) --------
                if (nightAlpha > 0.01f) {
                    val arcOrigin = Offset(thumbX, thumbY)
                    drawCircle(
                        color = Color(0xFF2D3542).copy(alpha = nightAlpha),
                        radius = h * 1.44f,
                        center = arcOrigin,
                    )
                    drawCircle(
                        color = Color(0xFF47505C).copy(alpha = nightAlpha),
                        radius = h * 1.08f,
                        center = arcOrigin,
                    )
                    drawCircle(
                        color = Color(0xFF6B737F).copy(alpha = nightAlpha),
                        radius = h * 0.76f,
                        center = arcOrigin,
                    )

                    val starShift = -(1f - progress) * w * 0.14f
                    val starColor = Color.White.copy(alpha = nightAlpha)
                    // 4-point diamond sparkle stars
                    drawSparkleStar(Offset(w * 0.19f + starShift, h * 0.26f), h * 0.075f, starColor)
                    drawSparkleStar(Offset(w * 0.56f + starShift, h * 0.25f), h * 0.068f, starColor)
                    drawSparkleStar(Offset(w * 0.49f + starShift, h * 0.74f), h * 0.062f, starColor)

                    // Crisp small dot stars
                    val dotStars = listOf(
                        Triple(0.11f, 0.52f, 0.022f),
                        Triple(0.18f, 0.76f, 0.036f),
                        Triple(0.28f, 0.54f, 0.022f),
                        Triple(0.35f, 0.29f, 0.024f),
                        Triple(0.45f, 0.47f, 0.034f),
                        Triple(0.55f, 0.56f, 0.021f),
                    )
                    dotStars.forEach { (sxF, syF, rF) ->
                        drawCircle(
                            color = starColor,
                            radius = h * rF,
                            center = Offset(w * sxF + starShift, h * syF),
                        )
                    }
                }

                // Soft recessed inner track shadow along upper inner edge for true carved depth
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.28f),
                            Color.Black.copy(alpha = 0.06f),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = h * 0.34f,
                    ),
                )
            }

            // -------- SLIDING THUMB (Sun <-> Cratered Silver Moon) --------
            // Subtle raised contact shadow under thumb
            drawCircle(
                color = Color.Black.copy(alpha = 0.24f),
                radius = thumbR * 1.03f,
                center = Offset(thumbX + h * 0.015f, thumbY + h * 0.045f),
            )

            // Outer bevel lip
            drawCircle(
                color = lerp(Color(0xFFE3A200), Color(0xFFA7B0BC), progress),
                radius = thumbR,
                center = Offset(thumbX, thumbY),
            )
            // Main glowing sun / pale moon sphere
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        lerp(Color(0xFFFFDE3A), Color(0xFFF1F4F8), progress),
                        lerp(Color(0xFFFFC107), Color(0xFFD5DCE4), progress),
                    ),
                    startY = thumbY - thumbR,
                    endY = thumbY + thumbR,
                ),
                radius = thumbR * 0.94f,
                center = Offset(thumbX, thumbY - thumbR * 0.02f),
            )

            // Soft recessed moon craters (fade in smoothly during Night transition)
            if (progress > 0.08f) {
                val craterAlpha = ((progress - 0.08f) / 0.92f).coerceIn(0f, 1f)
                drawMoonCrater(
                    center = Offset(thumbX - thumbR * 0.30f, thumbY + thumbR * 0.14f),
                    radius = thumbR * 0.25f,
                    alpha = craterAlpha,
                )
                drawMoonCrater(
                    center = Offset(thumbX + thumbR * 0.06f, thumbY - thumbR * 0.38f),
                    radius = thumbR * 0.15f,
                    alpha = craterAlpha,
                )
                drawMoonCrater(
                    center = Offset(thumbX + thumbR * 0.38f, thumbY + thumbR * 0.28f),
                    radius = thumbR * 0.18f,
                    alpha = craterAlpha,
                )
            }
        }
    }
}

private fun DrawScope.drawSparkleStar(center: Offset, radius: Float, color: Color) {
    val inner = radius * 0.30f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner * 0.35f, center.y - inner * 0.35f, center.x + radius, center.y)
        quadraticTo(center.x + inner * 0.35f, center.y + inner * 0.35f, center.x, center.y + radius)
        quadraticTo(center.x - inner * 0.35f, center.y + inner * 0.35f, center.x - radius, center.y)
        quadraticTo(center.x - inner * 0.35f, center.y - inner * 0.35f, center.x, center.y - radius)
        close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawMoonCrater(center: Offset, radius: Float, alpha: Float) {
    // Upper-left recessed shadow lip
    drawCircle(
        color = Color(0xFF7D8693).copy(alpha = 0.52f * alpha),
        radius = radius,
        center = center,
    )
    // Soft inner crater dish shifted slightly down-right for realistic depth
    drawCircle(
        color = Color(0xFF9EA7B4).copy(alpha = 0.88f * alpha),
        radius = radius * 0.88f,
        center = Offset(center.x + radius * 0.08f, center.y + radius * 0.08f),
    )
}
