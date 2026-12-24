package com.example.ui.screens

import android.Manifest
import android.graphics.Paint
import android.graphics.Typeface
import android.hardware.SensorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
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
import com.example.domain.LiveLocationHelper
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.neuRaised
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// Reference 3D Soft UI Qibla Palette (adaptive in dark mode)
private val QIBLA_SAGE = Color(0xFF527A63)
private val QIBLA_SAGE_LIGHT = Color(0xFF648B72)
private val QIBLA_DEEP = Color(0xFF294B3A)
private val QIBLA_DEEP_DARK = Color(0xFF365D45)
private val QIBLA_GOLD = Color(0xFFC6A45C)
private val QIBLA_GOLD_BRIGHT = Color(0xFFE6C873)
private val QIBLA_PIN_TOP = Color(0xFFFF8055)
private val QIBLA_PIN_BOTTOM = Color(0xFFCF3218)
private val QIBLA_ALIGNED = Color(0xFF2E8B57)
private val QIBLA_WARN = Color(0xFFC87D20)
private val QIBLA_ERR = Color(0xFFC0392B)

@Composable
private fun rememberSmoothDegrees(target: Float): Float {
    var accumulated by remember { mutableFloatStateOf(target) }
    val delta = ((target - accumulated + 540f) % 360f) - 180f
    accumulated += delta
    val animated by animateFloatAsState(
        targetValue = accumulated,
        animationSpec = spring(stiffness = 190f, dampingRatio = 0.85f),
        label = "qiblaAngle",
    )
    return animated
}

private fun normalizeDeg(d: Double): Double = (d % 360.0 + 360.0) % 360.0

private fun accuracyLabel(accuracy: Int?): Pair<String, Color> = when (accuracy) {
    SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "High" to QIBLA_ALIGNED
    SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "Medium" to QIBLA_SAGE
    SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "Low · Calibrate" to QIBLA_WARN
    SensorManager.SENSOR_STATUS_UNRELIABLE -> "Uncalibrated" to QIBLA_ERR
    else -> "Waiting" to QIBLA_SAGE
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QiblaScreen(
    state: NoorUiState,
    labels: LocalizedLabels,
    onToggleCompass: (String) -> Unit,
    onUseMyLocation: () -> Unit = {},
    onBack: () -> Unit = {},
) {
    val colors = NoorThemeValues.colors
    val isDark = colors.isDark
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var permissionDeniedNote by remember { mutableStateOf<String?>(null) }
    var showCalibrationDialog by remember { mutableStateOf(false) }
    var wasAligned by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            permissionDeniedNote = null
            onUseMyLocation()
        } else {
            permissionDeniedNote = "Location permission denied. Allow location access in Android settings to calculate Qibla from your GPS."
        }
    }

    val bearing = remember(state.latitude, state.longitude) {
        if (state.latitude != null && state.longitude != null) {
            IslamicCalculations.qiblaBearingDegrees(state.latitude, state.longitude)
        } else {
            null
        }
    }

    val headingDeg = state.compassHeadingDeg
    val dialTarget = -(headingDeg ?: 0f)
    val smoothDialAngle = rememberSmoothDegrees(dialTarget)
    val relQiblaTarget = if (bearing != null && headingDeg != null) {
        normalizeDeg(bearing - headingDeg).toFloat()
    } else if (bearing != null) {
        bearing.toFloat()
    } else {
        0f
    }
    val smoothKaabaAngle = rememberSmoothDegrees(relQiblaTarget)

    val alignmentDiff = remember(bearing, headingDeg) {
        if (bearing != null && headingDeg != null) {
            val d1 = normalizeDeg(bearing - headingDeg)
            val d2 = normalizeDeg(headingDeg - bearing)
            minOf(d1, d2)
        } else {
            null
        }
    }
    val isAligned = alignmentDiff != null && alignmentDiff < 4.0

    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        wasAligned = isAligned
    }

    val isLowAccuracy = state.compassAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW ||
        state.compassAccuracy == SensorManager.SENSOR_STATUS_UNRELIABLE

    // Surface palette blending the warm ivory/sage reference with dark-mode support
    val screenCardBg = if (isDark) colors.cardColor else Color(0xFFF7F5EE)
    val deepInk = if (isDark) colors.inkColor else QIBLA_DEEP
    val mutedInk = if (isDark) colors.mutColor else Color(0xFF78847C)
    val dialOuterLight = if (isDark) lerp(colors.cardColor, Color.White, 0.12f) else Color(0xFFFFFFFF)
    val dialOuterDark = if (isDark) lerp(colors.bgColor, Color.Black, 0.35f) else Color(0xFFE7E5DC)
    val rimBorderColor by animateColorAsState(
        targetValue = when {
            isAligned -> QIBLA_ALIGNED
            isDark -> Color(0xFF6B7F74)
            else -> Color(0xFF829187)
        },
        label = "qiblaRimColor",
    )
    val dialFaceStart = if (isDark) Color(0xFF232F2B) else Color(0xFFFFFFFF)
    val dialFaceMid = if (isDark) Color(0xFF1A2420) else Color(0xFFF8F7F1)
    val dialFaceEnd = if (isDark) Color(0xFF121A17) else Color(0xFFE7E6DE)
    val tickColor = if (isDark) Color(0xFF7C9286) else Color(0xFF64756A)
    val dashColor = if (isDark) Color(0xFF5D7266) else Color(0xFF9DA79E)
    val centerRingColor = if (isDark) Color(0xFF6B7E73) else Color(0xFFA0A69F)
    val pillBg = if (isDark) Color(0xFF1E2B25) else Color(0xFFE9EEE7)
    val pillBorder = if (isDark) Color(0xFF31443A) else Color(0xFFDCE5DC)
    val statusBg = if (isAligned) {
        if (isDark) Color(0xFF163524) else Color(0xFFDFF2E6)
    } else if (isLowAccuracy) {
        if (isDark) Color(0xFF382A14) else Color(0xFFFBF1DF)
    } else {
        if (isDark) Color(0xFF1D2923) else Color(0xFFE8EDE6)
    }
    val statusBorder = if (isAligned) {
        QIBLA_ALIGNED.copy(alpha = 0.55f)
    } else if (isLowAccuracy) {
        QIBLA_WARN.copy(alpha = 0.55f)
    } else {
        if (isDark) Color(0xFF2E4036) else Color(0xFFDBE4D9)
    }

    val compassCd = stringResource(R.string.cd_qibla_compass)
    val backCd = stringResource(R.string.cd_navigate_back)

    val cardinalPaint = remember(deepInk) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = deepInk.toArgb()
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .neuRaised(
                base = screenCardBg,
                isDark = isDark,
                depth = state.shadowDepth,
                corner = 28.dp,
                offset = 8.dp,
                blur = 18.dp,
            )
            .clip(RoundedCornerShape(28.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Header: Back arrow + Centered Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("qibla_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = backCd,
                        tint = deepInk,
                        modifier = Modifier.size(30.dp),
                    )
                }
                Text(
                    text = "Qibla Direction",
                    fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp,
                    color = deepInk,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.size(48.dp))
            }

            // Hero 3D Isometric Kaaba with floating location pin
            Box(
                modifier = Modifier
                    .height(126.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(
                    modifier = Modifier.size(width = 128.dp, height = 114.dp),
                ) {
                    drawHeroKaabaWithPin()
                }
            }
            Text(
                text = "KAABA • QIBLA",
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                letterSpacing = 2.sp,
                color = deepInk,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 3D Soft UI Circular Compass Dial
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                val dialSize = minOf(maxWidth * 0.92f, 332.dp)
                Box(
                    modifier = Modifier
                        .size(dialSize)
                        .aspectRatio(1f)
                        .shadow(
                            elevation = if (isDark) 12.dp else 14.dp,
                            shape = CircleShape,
                            ambientColor = if (isDark) Color.Black else Color(0xFFB5B3AA),
                            spotColor = if (isDark) Color.Black else Color(0xFFB5B3AA),
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(dialOuterLight, dialOuterDark),
                                start = Offset.Zero,
                                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                            ),
                        )
                        .border(
                            width = 1.dp,
                            color = if (isDark) Color(0xFF33433B) else Color.White.copy(alpha = 0.85f),
                            shape = CircleShape,
                        )
                        .padding(14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .semantics { contentDescription = compassCd },
                    ) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension / 2f

                        // Inner dial face with subtle 3D radial lighting
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(dialFaceStart, dialFaceMid, dialFaceEnd),
                                center = Offset(cx - r * 0.28f, cy - r * 0.34f),
                                radius = r * 1.45f,
                            ),
                            radius = r,
                            center = Offset(cx, cy),
                        )

                        // Metallic outer rim (glows emerald when aligned!)
                        drawCircle(
                            color = rimBorderColor,
                            radius = r - 1.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = if (isAligned) 3.2.dp.toPx() else 2.dp.toPx()),
                        )

                        // Degree ticks (every 5°, bold at 30°, crimson accent at North)
                        val tickOuter = r * 0.905f
                        rotate(degrees = smoothDialAngle, pivot = Offset(cx, cy)) {
                            for (deg in 0 until 360 step 5) {
                                val isMajor = deg % 30 == 0
                                val isNorth = deg == 0
                                val tickLen = when {
                                    isNorth -> r * 0.08f
                                    isMajor -> r * 0.062f
                                    else -> r * 0.036f
                                }
                                rotate(degrees = deg.toFloat(), pivot = Offset(cx, cy)) {
                                    drawLine(
                                        color = when {
                                            isNorth -> QIBLA_PIN_BOTTOM
                                            isMajor -> tickColor
                                            else -> tickColor.copy(alpha = 0.52f)
                                        },
                                        start = Offset(cx, cy - tickOuter),
                                        end = Offset(cx, cy - tickOuter + tickLen),
                                        strokeWidth = when {
                                            isNorth -> 2.4.dp.toPx()
                                            isMajor -> 1.5.dp.toPx()
                                            else -> 0.9.dp.toPx()
                                        },
                                        cap = StrokeCap.Round,
                                    )
                                }
                            }

                            // Rotating cardinal labels (N / E / S / W)
                            val labelRadius = r * 0.77f
                            cardinalPaint.textSize = r * 0.115f
                            val cardinals = listOf(0f to "N", 90f to "E", 180f to "S", 270f to "W")
                            for ((deg, letter) in cardinals) {
                                val rad = (deg - 90f) * PI / 180.0
                                val lx = cx + labelRadius * cos(rad).toFloat()
                                val ly = cy + labelRadius * sin(rad).toFloat()
                                cardinalPaint.color = if (deg == 0f) QIBLA_PIN_BOTTOM.toArgb() else deepInk.toArgb()
                                rotate(degrees = -smoothDialAngle, pivot = Offset(lx, ly)) {
                                    drawContext.canvas.nativeCanvas.drawText(
                                        letter,
                                        lx,
                                        ly + r * 0.042f,
                                        cardinalPaint,
                                    )
                                }
                            }
                        }

                        // Inner dashed ring
                        drawCircle(
                            color = dashColor,
                            radius = r * 0.64f,
                            center = Offset(cx, cy),
                            style = Stroke(
                                width = 1.6.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                            ),
                        )

                        // Double-bordered soft center disc
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(dialFaceStart, dialFaceEnd),
                                start = Offset(cx - r * 0.35f, cy - r * 0.35f),
                                end = Offset(cx + r * 0.35f, cy + r * 0.35f),
                            ),
                            radius = r * 0.38f,
                            center = Offset(cx, cy),
                        )
                        drawCircle(
                            color = centerRingColor,
                            radius = r * 0.38f,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.5.dp.toPx()),
                        )
                        drawCircle(
                            color = centerRingColor.copy(alpha = 0.68f),
                            radius = r * 0.34f,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.2.dp.toPx()),
                        )

                        // Fixed straight-ahead Gold Needle + Sage tail (12 o'clock phone direction)
                        val needleTop = r * 0.70f
                        val needleBottom = r * 0.43f
                        val needleHalfW = r * 0.052f

                        val northLeft = Path().apply {
                            moveTo(cx, cy - needleTop)
                            lineTo(cx - needleHalfW, cy)
                            lineTo(cx, cy)
                            close()
                        }
                        val northRight = Path().apply {
                            moveTo(cx, cy - needleTop)
                            lineTo(cx + needleHalfW, cy)
                            lineTo(cx, cy)
                            close()
                        }
                        val southNeedle = Path().apply {
                            moveTo(cx, cy + needleBottom)
                            lineTo(cx - needleHalfW, cy)
                            lineTo(cx + needleHalfW, cy)
                            close()
                        }
                        drawPath(northLeft, if (isAligned) QIBLA_ALIGNED else QIBLA_GOLD)
                        drawPath(northRight, if (isAligned) Color(0xFF47B877) else QIBLA_GOLD_BRIGHT)
                        drawPath(southNeedle, if (isDark) Color(0xFF56685F) else Color(0xFF66736B))

                        // Orbiting Soft UI Kaaba Marker Badge pinned at (bearing - headingDeg)
                        if (bearing != null) {
                            val markerDist = r * 0.76f
                            val rad = (smoothKaabaAngle - 90f) * PI / 180.0
                            val mx = cx + markerDist * cos(rad).toFloat()
                            val my = cy + markerDist * sin(rad).toFloat()
                            val badgeR = r * 0.148f

                            // Soft drop shadow under badge
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0x40000000), Color.Transparent),
                                    center = Offset(mx + 2.dp.toPx(), my + 3.dp.toPx()),
                                    radius = badgeR * 1.25f,
                                ),
                                radius = badgeR * 1.25f,
                                center = Offset(mx + 2.dp.toPx(), my + 3.dp.toPx()),
                            )
                            // Raised badge surface
                            drawCircle(
                                brush = Brush.linearGradient(
                                    colors = if (isAligned) {
                                        listOf(Color(0xFFE7F9EE), Color(0xFFC1EAD0))
                                    } else if (isDark) {
                                        listOf(Color(0xFF33423B), Color(0xFF1E2924))
                                    } else {
                                        listOf(Color.White, Color(0xFFE9E8DF))
                                    },
                                    start = Offset(mx - badgeR, my - badgeR),
                                    end = Offset(mx + badgeR, my + badgeR),
                                ),
                                radius = badgeR,
                                center = Offset(mx, my),
                            )
                            drawCircle(
                                color = if (isAligned) QIBLA_ALIGNED else if (isDark) Color(0xFF4D6358) else Color(0xFFE2E3D9),
                                radius = badgeR,
                                center = Offset(mx, my),
                                style = Stroke(width = if (isAligned) 2.dp.toPx() else 1.2.dp.toPx()),
                            )
                            drawMiniKaabaIcon(mx, my + badgeR * 0.05f, badgeR * 0.56f)
                        }

                        // Metallic Center Pivot Hub
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White, Color(0xFF9EAFA2), QIBLA_DEEP),
                                center = Offset(cx - 2.dp.toPx(), cy - 2.dp.toPx()),
                                radius = r * 0.085f,
                            ),
                            radius = r * 0.068f,
                            center = Offset(cx, cy),
                        )
                        drawCircle(
                            color = Color.White,
                            radius = r * 0.068f,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.6.dp.toPx()),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Readout Pills
            val (accText, accColor) = accuracyLabel(state.compassAccuracy)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QiblaPill(
                    text = if (bearing != null) "Qibla: ${bearing.roundToInt()}° from North" else "Qibla: --°",
                    bg = pillBg,
                    border = pillBorder,
                    textColor = deepInk,
                )
                QiblaPill(
                    text = if (headingDeg != null) "Phone: ${headingDeg.roundToInt()}°" else "Phone: --°",
                    bg = pillBg,
                    border = pillBorder,
                    textColor = deepInk,
                )
                if (state.compassEnabled) {
                    QiblaPill(
                        text = "Sensor: $accText",
                        bg = accColor.copy(alpha = if (isDark) 0.22f else 0.14f),
                        border = accColor.copy(alpha = 0.45f),
                        textColor = if (isDark) Color.White else accColor,
                        onClick = { showCalibrationDialog = true },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Live Status & Guidance Box
            val statusText = remember(
                permissionDeniedNote,
                state.compassError,
                bearing,
                headingDeg,
                isAligned,
                isLowAccuracy,
                state.gpsAccuracyMeters,
                state.magneticDeclinationDeg,
                state.locationName,
                state.locationSource,
                state.compassEnabled,
            ) {
                when {
                    permissionDeniedNote != null -> permissionDeniedNote!!
                    state.compassError != null -> state.compassError
                    bearing == null -> "Allow location access to calculate the exact Qibla direction for your current GPS position."
                    isAligned -> "You are facing approximately towards the Qibla. Keep your phone level for the best reading."
                    isLowAccuracy -> "Compass accuracy is low. Move your phone in a figure-8 motion away from magnets or metal objects."
                    state.compassEnabled && headingDeg == null -> "Compass enabled. Rotate your phone slowly to receive heading updates."
                    state.gpsAccuracyMeters != null -> {
                        val acc = state.gpsAccuracyMeters.roundToInt()
                        val decl = state.magneticDeclinationDeg
                        val declPart = if (decl != null) {
                            " True North correction: ${String.format(Locale.US, "%+.1f", decl)}°."
                        } else ""
                        val locPart = state.locationName?.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""
                        "Qibla calculated from your GPS location$locPart. GPS accuracy: ±$acc m.$declPart"
                    }
                    state.locationName != null -> {
                        val tag = if (state.locationSource == LocationSource.LIVE_GPS) "Live GPS" else "Selected city"
                        "Showing Qibla for ${state.locationName} ($tag). Tap \"Use my location\" for fresh GPS."
                    }
                    else -> "Rotate your phone until the Kaaba marker aligns straight ahead."
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(17.dp))
                    .background(statusBg)
                    .border(1.dp, statusBorder, RoundedCornerShape(17.dp))
                    .padding(horizontal = 16.dp, vertical = 13.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (isLowAccuracy || permissionDeniedNote != null) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "Warning",
                            tint = if (isLowAccuracy) QIBLA_WARN else QIBLA_ERR,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = statusText,
                            fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = deepInk,
                        )
                        if (isLowAccuracy || state.compassEnabled) {
                            Text(
                                text = "Tap for calibration guide",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = if (isLowAccuracy) QIBLA_WARN else QIBLA_SAGE,
                                modifier = Modifier
                                    .clickable { showCalibrationDialog = true }
                                    .padding(vertical = 2.dp)
                                    .testTag("qibla_calibrate_link"),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Primary & Secondary Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Primary: Use my location (handles runtime permission cleanly)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .shadow(
                            elevation = 6.dp,
                            shape = RoundedCornerShape(14.dp),
                            ambientColor = if (isDark) Color.Black else Color(0xFFB5BEB4),
                            spotColor = if (isDark) Color.Black else Color(0xFFB5BEB4),
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(QIBLA_SAGE_LIGHT, QIBLA_DEEP_DARK)))
                        .clickable {
                            if (LiveLocationHelper.hasLocationPermission(context)) {
                                permissionDeniedNote = null
                                onUseMyLocation()
                            } else {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                    ),
                                )
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 12.dp)
                        .testTag("qibla_use_location_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Use my location",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = Color.White,
                            maxLines = 1,
                        )
                    }
                }

                // Secondary: Enable / Stop compass (retains toggle_compass_button testTag)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .shadow(
                            elevation = 6.dp,
                            shape = RoundedCornerShape(14.dp),
                            ambientColor = if (isDark) Color.Black else Color(0xFFC9CEC5),
                            spotColor = if (isDark) Color.Black else Color(0xFFC9CEC5),
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                if (state.compassEnabled) {
                                    listOf(Color(0xFF426A51), QIBLA_DEEP)
                                } else if (isDark) {
                                    listOf(Color(0xFF283730), Color(0xFF1D2823))
                                } else {
                                    listOf(Color.White, Color(0xFFE9E8DF))
                                },
                            ),
                        )
                        .border(
                            width = 1.dp,
                            color = if (state.compassEnabled) QIBLA_SAGE_LIGHT else pillBorder,
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable { onToggleCompass(labels.compassUnavailable) }
                        .padding(horizontal = 10.dp, vertical = 12.dp)
                        .testTag("toggle_compass_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = if (state.compassEnabled) Color.White else deepInk,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (state.compassEnabled) "Stop compass" else "Enable compass",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = if (state.compassEnabled) Color.White else deepInk,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Rotate your phone until the Kaaba marker is straight ahead.",
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp,
                color = mutedInk,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Keep your phone level and away from magnets or metal objects. Compass accuracy depends on device sensors and calibration.",
                fontFamily = NunitoFontFamily,
                fontSize = 10.5.sp,
                lineHeight = 15.sp,
                color = mutedInk.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }

    if (showCalibrationDialog) {
        AlertDialog(
            onDismissRequest = { showCalibrationDialog = false },
            title = {
                Text(
                    text = "Calibrate Compass",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Canvas(modifier = Modifier.size(width = 160.dp, height = 74.dp)) {
                        drawFigureEightCalibration()
                    }
                    Text(
                        text = "Move your phone slowly in a figure-8 pattern several times until sensor accuracy changes to High. Keep away from magnetic phone cases, speakers, and laptops.",
                        fontFamily = NunitoFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showCalibrationDialog = false },
                    modifier = Modifier.testTag("qibla_calibration_done"),
                ) {
                    Text("Got it")
                }
            },
        )
    }
}

@Composable
private fun QiblaPill(
    text: String,
    bg: Color,
    border: Color,
    textColor: Color,
    onClick: (() -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(99.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            color = textColor,
            maxLines = 1,
        )
    }
}

private fun DrawScope.drawHeroKaabaWithPin() {
    val cx = size.width / 2f
    val s = size.minDimension / 114f

    // Soft drop shadow beneath Kaaba
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x38000000), Color.Transparent),
            center = Offset(cx, 104f * s),
            radius = 50f * s,
        ),
        topLeft = Offset(cx - 50f * s, 92f * s),
        size = androidx.compose.ui.geometry.Size(100f * s, 18f * s),
    )

    // Skewed Ivory Roof (matches HTML reference .roof)
    val roof = Path().apply {
        moveTo(cx - 46f * s, 44f * s)
        lineTo(cx + 46f * s, 30f * s)
        lineTo(cx + 46f * s, 60f * s)
        lineTo(cx - 46f * s, 72f * s)
        close()
    }
    drawPath(
        roof,
        Brush.linearGradient(
            colors = listOf(Color(0xFFFFF9DF), Color(0xFFCFC6B1)),
            start = Offset(cx - 46f * s, 30f * s),
            end = Offset(cx + 46f * s, 72f * s),
        ),
    )
    drawPath(roof, Color(0xFFBDB49F), style = Stroke(width = 2.6f * s))

    // Kaaba dark obsidian cube body (matches HTML .body)
    val bodyLeft = cx - 40f * s
    val bodyTop = 48f * s
    val bodyW = 80f * s
    val bodyH = 52f * s
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFF101513), Color(0xFF343B36), Color(0xFF111111)),
            startX = bodyLeft,
            endX = bodyLeft + bodyW,
        ),
        topLeft = Offset(bodyLeft, bodyTop),
        size = androidx.compose.ui.geometry.Size(bodyW, bodyH),
    )
    drawRect(
        color = Color(0xFF171B19),
        topLeft = Offset(bodyLeft, bodyTop),
        size = androidx.compose.ui.geometry.Size(bodyW, bodyH),
        style = Stroke(width = 2f * s),
    )

    // Golden Kiswah Hizam band (matches HTML .band)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFFE58B), Color(0xFFB58A24)),
            startY = bodyTop + 12f * s,
            endY = bodyTop + 21f * s,
        ),
        topLeft = Offset(bodyLeft, bodyTop + 12f * s),
        size = androidx.compose.ui.geometry.Size(bodyW, 9f * s),
    )

    // Subtle golden door detail
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFE58B), Color(0xFFB58A24))),
        topLeft = Offset(cx + 10f * s, bodyTop + 27f * s),
        size = androidx.compose.ui.geometry.Size(12f * s, 21f * s),
    )

    // Floating Red Teardrop Location Pin (matches HTML .pin)
    val pinCx = cx
    val pinTopY = 2f * s
    val pinHeadR = 13f * s
    val pinHeadCy = pinTopY + pinHeadR
    val pinTipY = pinHeadCy + 23f * s
    val pinPath = Path().apply {
        moveTo(pinCx, pinTipY)
        cubicTo(
            pinCx - 16f * s, pinHeadCy + 8f * s,
            pinCx - pinHeadR, pinHeadCy + 2f * s,
            pinCx - pinHeadR, pinHeadCy,
        )
        cubicTo(
            pinCx - pinHeadR, pinTopY - 1f * s,
            pinCx + pinHeadR, pinTopY - 1f * s,
            pinCx + pinHeadR, pinHeadCy,
        )
        cubicTo(
            pinCx + pinHeadR, pinHeadCy + 2f * s,
            pinCx + 16f * s, pinHeadCy + 8f * s,
            pinCx, pinTipY,
        )
        close()
    }
    drawPath(
        pinPath,
        Brush.linearGradient(
            colors = listOf(QIBLA_PIN_TOP, QIBLA_PIN_BOTTOM),
            start = Offset(pinCx - pinHeadR, pinTopY),
            end = Offset(pinCx + pinHeadR, pinTipY),
        ),
    )
    drawCircle(
        color = Color.White,
        radius = 4.6f * s,
        center = Offset(pinCx, pinHeadCy),
    )
}

private fun DrawScope.drawMiniKaabaIcon(cx: Float, cy: Float, unit: Float) {
    val top = Path().apply {
        moveTo(cx, cy - unit * 0.90f)
        lineTo(cx + unit * 0.86f, cy - unit * 0.56f)
        lineTo(cx, cy - unit * 0.24f)
        lineTo(cx - unit * 0.86f, cy - unit * 0.56f)
        close()
    }
    val left = Path().apply {
        moveTo(cx - unit * 0.86f, cy - unit * 0.56f)
        lineTo(cx, cy - unit * 0.24f)
        lineTo(cx, cy + unit * 0.84f)
        lineTo(cx - unit * 0.86f, cy + unit * 0.54f)
        close()
    }
    val right = Path().apply {
        moveTo(cx, cy - unit * 0.24f)
        lineTo(cx + unit * 0.86f, cy - unit * 0.56f)
        lineTo(cx + unit * 0.86f, cy + unit * 0.54f)
        lineTo(cx, cy + unit * 0.84f)
        close()
    }
    drawPath(top, Color(0xFF2B2F36))
    drawPath(left, Color(0xFF101317))
    drawPath(right, Color(0xFF22272E))

    val bandLeft = Path().apply {
        moveTo(cx - unit * 0.86f, cy - unit * 0.24f)
        lineTo(cx, cy + unit * 0.08f)
        lineTo(cx, cy + unit * 0.28f)
        lineTo(cx - unit * 0.86f, cy - unit * 0.04f)
        close()
    }
    val bandRight = Path().apply {
        moveTo(cx, cy + unit * 0.08f)
        lineTo(cx + unit * 0.86f, cy - unit * 0.24f)
        lineTo(cx + unit * 0.86f, cy - unit * 0.04f)
        lineTo(cx, cy + unit * 0.28f)
        close()
    }
    drawPath(bandLeft, QIBLA_GOLD)
    drawPath(bandRight, QIBLA_GOLD_BRIGHT)
}

private fun DrawScope.drawFigureEightCalibration() {
    val w = size.width
    val h = size.height
    val cy = h / 2f
    val path = Path().apply {
        moveTo(w * 0.5f, cy)
        cubicTo(w * 0.34f, cy - h * 0.45f, w * 0.06f, cy - h * 0.45f, w * 0.06f, cy)
        cubicTo(w * 0.06f, cy + h * 0.45f, w * 0.34f, cy + h * 0.45f, w * 0.5f, cy)
        cubicTo(w * 0.66f, cy - h * 0.45f, w * 0.94f, cy - h * 0.45f, w * 0.94f, cy)
        cubicTo(w * 0.94f, cy + h * 0.45f, w * 0.66f, cy + h * 0.45f, w * 0.5f, cy)
    }
    drawPath(
        path,
        QIBLA_SAGE,
        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))),
    )
    drawCircle(QIBLA_GOLD, radius = 6.dp.toPx(), center = Offset(w * 0.5f, cy))
}
