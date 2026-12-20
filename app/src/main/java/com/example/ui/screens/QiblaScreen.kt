package com.example.ui.screens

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
import androidx.compose.ui.res.stringResource
import java.util.Locale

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

    val rawNeedleAngle = if (bearing != null) {
        (bearing - (state.compassHeadingDeg ?: 0f)).toFloat()
    } else {
        0f
    }

    val needleAngle by animateFloatAsState(
        targetValue = rawNeedleAngle,
        animationSpec = spring(stiffness = 180f, dampingRatio = 0.85f),
        label = "qiblaNeedle",
    )

    val compassCd = stringResource(R.string.cd_qibla_compass)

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
            contentPadding = PaddingValues(24.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Canvas(
                    modifier = Modifier
                        .size(220.dp)
                        .semantics { contentDescription = compassCd },
                ) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val scale = size.width / 200f

                    // Outer dial ring
                    drawCircle(
                        color = colors.ringColor,
                        radius = 90f * scale,
                        style = Stroke(width = 8f * scale),
                    )

                    // Subtle cardinal tick marks
                    for (deg in listOf(0f, 90f, 180f, 270f)) {
                        rotate(degrees = deg) {
                            drawLine(
                                color = colors.mutColor.copy(alpha = 0.55f),
                                start = androidx.compose.ui.geometry.Offset(cx, 18f * scale),
                                end = androidx.compose.ui.geometry.Offset(cx, 26f * scale),
                                strokeWidth = 2.5f * scale,
                            )
                        }
                    }

                    // Rotating Qibla needle
                    rotate(degrees = needleAngle) {
                        val northPath = Path().apply {
                            moveTo(cx, 22f * scale)
                            lineTo(cx + 14f * scale, 100f * scale)
                            lineTo(cx - 14f * scale, 100f * scale)
                            close()
                        }
                        val southPath = Path().apply {
                            moveTo(cx, 178f * scale)
                            lineTo(cx - 10f * scale, 100f * scale)
                            lineTo(cx + 10f * scale, 100f * scale)
                            close()
                        }
                        drawPath(northPath, color = colors.goldColor)
                        drawPath(southPath, color = colors.mutColor)
                    }

                    drawCircle(
                        color = colors.inkColor,
                        radius = 6f * scale,
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (bearing != null) {
                        labels.fromNorth(String.format(Locale.US, "%.1f", bearing))
                    } else {
                        "—"
                    },
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                    color = colors.inkColor,
                    textAlign = TextAlign.Center,
                )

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

                Spacer(modifier = Modifier.height(18.dp))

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
