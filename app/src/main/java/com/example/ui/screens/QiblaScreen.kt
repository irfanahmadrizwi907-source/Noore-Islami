package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LocationSource
import com.example.data.LocalizedLabels
import com.example.data.NoorUiState
import com.example.domain.IslamicCalculations
import com.example.ui.components.NoorButton
import com.example.ui.components.NoorCard
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// Unique metallic-white Qibla compass palette inspired by the reference design
private val COMPASS_RED = Color(0xFFC82828)
private val COMPASS_SKY_BLUE = Color(0xFF4FB0E8)
private val COMPASS_NAVY = Color(0xFF1A335C)
private val COMPASS_NAVY_HIGHLIGHT = Color(0xFF2B4F8A)
private val COMPASS_GOLD = Color(0xFFE8BD48)

@Composable
private fun rememberSmoothDegrees(target: Float): Float {
    var accumulated by remember { mutableFloatStateOf(target) }
    val delta = ((target - accumulated + 540f) % 360f) - 180f
    accumulated += delta
    val animated by animateFloatAsState(
        targetValue = accumulated,
        animationSpec = spring(stiffness = 180f, dampingRatio = 0.86f),
        label = "compassAngle",
    )
    return animated
}

@Composable
fun QiblaScreen(
    state: NoorUiState,
    labels: LocalizedLabels,
    onToggleCompass: (String) -> Unit,
) {
    val colors = NoorThemeValues.colors

    val bearing = remember(state.latitude, state.longitude) {
        if (state.latitude != null && state.longitude != null) {
            IslamicCalculations.qiblaBearingDegrees(state.latitude, state.longitude)
        } else {
            null
        }
    }

    val headingDeg = state.compassHeadingDeg ?: 0f
    val dialAngle = rememberSmoothDegrees(-headingDeg)
    val qiblaNeedleAngle = rememberSmoothDegrees(
        if (bearing != null) (bearing - headingDeg).toFloat() else 0f,
    )

    val compassCd = stringResource(R.string.cd_qibla_compass)
    val isDark = colors.isDark

    val dialFaceColor = if (isDark) Color(0xFF1A222E) else Color(0xFFFFFFFF)
    val bezelOuter = if (isDark) Color(0xFF465060) else Color(0xFFD5D9DF)
    val bezelLight = if (isDark) Color(0xFF6B7688) else Color(0xFFF6F7F9)
    val bezelInnerShadow = if (isDark) Color(0xFF0E141C) else Color(0xFFC8CDD5)
    val tickColor = if (isDark) Color(0xFF7B879B) else Color(0xFFD2D6DC)
    val cardinalColor = if (isDark) Color(0xFFD6DCE6) else Color(0xFF7B8089)
    val starColor = if (isDark) Color(0xFF2B3647) else Color(0xFFE6E8EC)
    val centerCapBg = if (isDark) Color(0xFF2A3444) else Color(0xFFFFFFFF)

    val cardinalPaint = remember(cardinalColor) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardinalColor.toArgb()
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = labels.qibla,
            fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = colors.inkColor,
        )

        NoorCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Canvas(
                    modifier = Modifier
                        .size(286.dp)
                        .semantics { contentDescription = compassCd },
                ) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val s = size.minDimension / 280f
                    val dialRadius = 104f * s
                    val bezelThickness = 9.5f * s

                    // 1) Top fixed crimson pointer needle (12 o'clock phone heading)
                    val topPointer = Path().apply {
                        moveTo(cx, cy - dialRadius - 32f * s)
                        lineTo(cx + 4.8f * s, cy - dialRadius - 4f * s)
                        lineTo(cx - 4.8f * s, cy - dialRadius - 4f * s)
                        close()
                    }
                    drawPath(topPointer, COMPASS_RED)

                    // 2) Bottom fixed sky-blue pointer needle (6 o'clock)
                    val bottomPointer = Path().apply {
                        moveTo(cx, cy + dialRadius + 32f * s)
                        lineTo(cx + 4.8f * s, cy + dialRadius + 4f * s)
                        lineTo(cx - 4.8f * s, cy + dialRadius + 4f * s)
                        close()
                    }
                    drawPath(bottomPointer, COMPASS_SKY_BLUE)

                    // 3) Soft outer drop shadow halo under metallic bezel
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x28000000), Color.Transparent),
                            center = Offset(cx, cy + 3f * s),
                            radius = dialRadius + 15f * s,
                        ),
                        radius = dialRadius + 15f * s,
                        center = Offset(cx, cy + 3f * s),
                    )

                    // 4) Crisp 3D metallic-silver circular bezel
                    drawCircle(
                        color = dialFaceColor,
                        radius = dialRadius,
                        center = Offset(cx, cy),
                    )
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(bezelLight, bezelOuter, bezelInnerShadow, bezelLight),
                            start = Offset(cx - dialRadius, cy - dialRadius),
                            end = Offset(cx + dialRadius, cy + dialRadius),
                        ),
                        radius = dialRadius,
                        center = Offset(cx, cy),
                        style = Stroke(width = bezelThickness),
                    )
                    // Subtle inner bevel rim
                    drawCircle(
                        color = bezelInnerShadow.copy(alpha = 0.72f),
                        radius = dialRadius - bezelThickness / 2f + 0.6f * s,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.6f * s),
                    )

                    // 5) Rotating Compass Rose, Ticks, Cardinal Letters (N, E, S, W), & North Arrow
                    rotate(degrees = dialAngle, pivot = Offset(cx, cy)) {
                        // Delicate 8-pointed Islamic compass rose watermark in center
                        drawCompassStarWatermark(cx, cy, outerR = 46f * s, innerR = 17f * s, color = starColor)
                        drawCircle(
                            color = starColor,
                            radius = 22f * s,
                            center = Offset(cx, cy),
                            style = Stroke(width = 4.2f * s),
                        )
                        drawCircle(
                            color = dialFaceColor,
                            radius = 18.5f * s,
                            center = Offset(cx, cy),
                        )

                        // Fine 360° degree ticks
                        val tickOuter = dialRadius - bezelThickness * 0.65f
                        for (i in 0 until 120) {
                            val deg = i * 3f
                            val isMajor = i % 10 == 0
                            val isCardinal = i % 30 == 0
                            if (!isCardinal) {
                                rotate(degrees = deg, pivot = Offset(cx, cy)) {
                                    drawLine(
                                        color = if (isMajor) cardinalColor.copy(alpha = 0.50f) else tickColor,
                                        start = Offset(cx, cy - tickOuter),
                                        end = Offset(cx, cy - tickOuter + if (isMajor) 8f * s else 4.5f * s),
                                        strokeWidth = if (isMajor) 1.5f * s else 0.9f * s,
                                        cap = StrokeCap.Round,
                                    )
                                }
                            }
                        }

                        // Subtle triangular arrowheads at N, E, S, W rim positions
                        for (deg in listOf(0f, 90f, 180f, 270f)) {
                            rotate(degrees = deg, pivot = Offset(cx, cy)) {
                                val marker = Path().apply {
                                    moveTo(cx, cy - tickOuter - 1f * s)
                                    lineTo(cx - 4.8f * s, cy - tickOuter + 10.5f * s)
                                    lineTo(cx + 4.8f * s, cy - tickOuter + 10.5f * s)
                                    close()
                                }
                                drawPath(marker, if (deg == 0f) COMPASS_RED.copy(alpha = 0.72f) else cardinalColor.copy(alpha = 0.42f))
                            }
                        }

                        // Serif cardinal letters (N, E, S, W) positioned cleanly inside markers
                        val textRadius = tickOuter - 20f * s
                        cardinalPaint.textSize = 15.5f * s
                        val cardinals = listOf(0f to "N", 90f to "E", 180f to "S", 270f to "W")
                        for ((deg, letter) in cardinals) {
                            val rad = (deg - 90f) * PI / 180.0
                            val lx = cx + textRadius * cos(rad).toFloat()
                            val ly = cy + textRadius * sin(rad).toFloat()
                            rotate(degrees = deg, pivot = Offset(lx, ly)) {
                                drawContext.canvas.nativeCanvas.drawText(
                                    letter,
                                    lx,
                                    ly + 5.5f * s,
                                    cardinalPaint,
                                )
                            }
                        }

                        // Sharp crimson red North needle pointing toward N
                        val northNeedle = Path().apply {
                            moveTo(cx, cy - 64f * s)
                            lineTo(cx + 6.2f * s, cy)
                            lineTo(cx - 6.2f * s, cy)
                            close()
                        }
                        drawPath(northNeedle, COMPASS_RED)
                    }

                    // 6) Deep Navy-Blue Qibla Needle + 3D Miniature Kaaba Sharif Icon at Tip
                    rotate(degrees = qiblaNeedleAngle, pivot = Offset(cx, cy)) {
                        val qiblaLeft = Path().apply {
                            moveTo(cx, cy - 65f * s)
                            lineTo(cx - 6.4f * s, cy)
                            lineTo(cx, cy)
                            close()
                        }
                        val qiblaRight = Path().apply {
                            moveTo(cx, cy - 65f * s)
                            lineTo(cx + 6.4f * s, cy)
                            lineTo(cx, cy)
                            close()
                        }
                        drawPath(qiblaLeft, COMPASS_NAVY)
                        drawPath(qiblaRight, COMPASS_NAVY_HIGHLIGHT)

                        // Crisp miniature 3D Kaaba cube sitting right at the tip of the Qibla needle
                        drawMiniKaaba(cx = cx, cy = cy - 77f * s, unit = 10f * s)
                    }

                    // 7) Clean Center Pivot Cap
                    drawCircle(
                        color = bezelInnerShadow.copy(alpha = 0.7f),
                        radius = 8.2f * s,
                        center = Offset(cx, cy),
                    )
                    drawCircle(
                        color = centerCapBg,
                        radius = 6.4f * s,
                        center = Offset(cx, cy),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (bearing != null) {
                        "Qibla Directions : ${bearing.roundToInt()}° N"
                    } else {
                        "—"
                    },
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = colors.inkColor,
                    textAlign = TextAlign.Center,
                )

                if (bearing != null) {
                    Text(
                        text = labels.fromNorth(String.format(Locale.US, "%.1f", bearing)),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = colors.mutColor,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = when {
                        state.locationName.isNullOrBlank() -> labels.setLocationInNamaz
                        state.locationSource == LocationSource.LIVE_GPS && !state.isTimetableStale -> "${state.locationName} · Live"
                        state.locationSource == LocationSource.UNVERIFIED -> "${state.locationName} · Unverified GPS"
                        state.locationSource == LocationSource.CACHED || state.isTimetableStale -> "${state.locationName} · Cached"
                        else -> state.locationName
                    },
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = colors.accColor,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = when {
                        state.compassError != null -> state.compassError
                        bearing == null -> labels.setLocationInNamaz
                        state.compassHeadingDeg == null -> labels.qiblaNoHeading
                        else -> labels.qiblaRotateUp
                    },
                    fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = colors.mutColor,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(16.dp))

                NoorButton(
                    text = if (state.compassEnabled) labels.stopCompass else labels.turnOnCompass,
                    active = state.compassEnabled,
                    testTag = "toggle_compass_button",
                    onClick = { onToggleCompass(labels.compassUnavailable) },
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                )
            }
        }
    }
}

private fun DrawScope.drawCompassStarWatermark(
    cx: Float,
    cy: Float,
    outerR: Float,
    innerR: Float,
    color: Color,
) {
    val path = Path()
    for (i in 0 until 16) {
        val angle = (i * 22.5 - 90.0) * PI / 180.0
        val r = if (i % 2 == 0) outerR else innerR
        val x = cx + r * cos(angle).toFloat()
        val y = cy + r * sin(angle).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}

private fun DrawScope.drawMiniKaaba(cx: Float, cy: Float, unit: Float) {
    // Top roof face
    val top = Path().apply {
        moveTo(cx, cy - unit * 0.92f)
        lineTo(cx + unit * 0.88f, cy - unit * 0.62f)
        lineTo(cx, cy - unit * 0.34f)
        lineTo(cx - unit * 0.88f, cy - unit * 0.62f)
        close()
    }
    // Left dark face
    val left = Path().apply {
        moveTo(cx - unit * 0.88f, cy - unit * 0.62f)
        lineTo(cx, cy - unit * 0.34f)
        lineTo(cx, cy + unit * 0.88f)
        lineTo(cx - unit * 0.88f, cy + unit * 0.62f)
        close()
    }
    // Right slightly lighter face
    val right = Path().apply {
        moveTo(cx, cy - unit * 0.34f)
        lineTo(cx + unit * 0.88f, cy - unit * 0.62f)
        lineTo(cx + unit * 0.88f, cy + unit * 0.62f)
        lineTo(cx, cy + unit * 0.88f)
        close()
    }
    drawPath(top, Color(0xFF2B2F36))
    drawPath(left, Color(0xFF111317))
    drawPath(right, Color(0xFF1D2128))

    // Golden Kiswah Hizam band
    val beltLeft = Path().apply {
        moveTo(cx - unit * 0.88f, cy - unit * 0.28f)
        lineTo(cx, cy)
        lineTo(cx, cy + unit * 0.20f)
        lineTo(cx - unit * 0.88f, cy - unit * 0.08f)
        close()
    }
    val beltRight = Path().apply {
        moveTo(cx, cy)
        lineTo(cx + unit * 0.88f, cy - unit * 0.28f)
        lineTo(cx + unit * 0.88f, cy - unit * 0.08f)
        lineTo(cx, cy + unit * 0.20f)
        close()
    }
    drawPath(beltLeft, COMPASS_GOLD)
    drawPath(beltRight, Color(0xFFFFD866))

    // Subtle white trim near base (Mataf reflection)
    drawLine(
        Color(0xFFDADEE5),
        Offset(cx - unit * 0.88f, cy + unit * 0.60f),
        Offset(cx, cy + unit * 0.86f),
        strokeWidth = unit * 0.14f,
    )
    drawLine(
        Color(0xFFECEFF4),
        Offset(cx, cy + unit * 0.86f),
        Offset(cx + unit * 0.88f, cy + unit * 0.60f),
        strokeWidth = unit * 0.14f,
    )

    // Tiny golden door on right face
    val door = Path().apply {
        moveTo(cx + unit * 0.24f, cy + unit * 0.26f)
        lineTo(cx + unit * 0.52f, cy + unit * 0.18f)
        lineTo(cx + unit * 0.52f, cy + unit * 0.64f)
        lineTo(cx + unit * 0.24f, cy + unit * 0.72f)
        close()
    }
    drawPath(door, COMPASS_GOLD)
}
