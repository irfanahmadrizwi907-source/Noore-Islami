package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.IslamicCalculations
import com.example.domain.PrayerTimeEntry
import com.example.ui.theme.DefaultCrescentFill
import com.example.ui.theme.DefaultCrescentStar
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily

/**
 * Draws layered soft outer shadows replicating CSS dual neumorphic box-shadow
 * on all Android API levels without clipping artifacts.
 */
fun Modifier.neumorphicOuter(
    cornerRadius: Dp,
    shadowDark: Color,
    shadowLight: Color,
    elevationDp: Dp = 7.dp,
    shadowDepth: Float = 1f,
): Modifier = drawBehind {
    val k = shadowDepth.coerceIn(0.25f, 2f)
    val offsetPx = (elevationDp * k).toPx()
    val blurPx = (elevationDp * 2.15f * k).toPx()
    val radiusPx = cornerRadius.toPx()
    val layers = 7

    // Light highlight (top-left)
    for (i in layers downTo 1) {
        val fraction = i.toFloat() / layers.toFloat()
        val spread = blurPx * 0.55f * fraction
        val alpha = (1f - fraction * 0.85f) * (shadowLight.alpha * 0.24f)
        drawRoundRect(
            color = shadowLight.copy(alpha = alpha),
            topLeft = Offset(-offsetPx * 0.72f - spread, -offsetPx * 0.72f - spread),
            size = Size(size.width + spread * 2f, size.height + spread * 2f),
            cornerRadius = CornerRadius(radiusPx + spread * 0.65f, radiusPx + spread * 0.65f),
        )
    }

    // Dark shadow (bottom-right)
    for (i in layers downTo 1) {
        val fraction = i.toFloat() / layers.toFloat()
        val spread = blurPx * 0.55f * fraction
        val alpha = (1f - fraction * 0.85f) * (shadowDark.alpha * 0.30f)
        drawRoundRect(
            color = shadowDark.copy(alpha = alpha),
            topLeft = Offset(offsetPx * 0.75f - spread * 0.55f, offsetPx * 0.75f - spread * 0.55f),
            size = Size(size.width + spread * 1.1f, size.height + spread * 1.1f),
            cornerRadius = CornerRadius(radiusPx + spread * 0.65f, radiusPx + spread * 0.65f),
        )
    }
}

@Composable
fun NoorCard(
    modifier: Modifier = Modifier,
    surfaceColor: Color = NoorThemeValues.colors.cardColor,
    cornerRadius: Dp = NoorThemeValues.tokens.cornerRadius,
    elevationDp: Dp = 7.dp,
    inset: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val shape = RoundedCornerShape(cornerRadius)

    val cardModifier = if (inset) {
        modifier
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(colors.shadowDark.copy(alpha = 0.42f), colors.shadowLight.copy(alpha = 0.55f)),
                ),
                shape = shape,
            )
            .padding(contentPadding)
    } else {
        modifier
            .neumorphicOuter(
                cornerRadius = cornerRadius,
                shadowDark = colors.shadowDark,
                shadowLight = colors.shadowLight,
                elevationDp = elevationDp,
                shadowDepth = tokens.shadowDepth,
            )
            .clip(shape)
            .background(surfaceColor, shape)
            .border(width = 1.dp, color = colors.rimHighlightColor, shape = shape)
            .padding(contentPadding)
    }

    Box(modifier = cardModifier, content = content)
}

@Composable
fun NoorButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    testTag: String? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val shape = RoundedCornerShape(12.dp)
    val baseModifier = if (testTag != null) modifier.testTag(testTag) else modifier

    val bgModifier = if (active) {
        Modifier
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(colors.shadowDark.copy(alpha = 0.44f), colors.shadowLight.copy(alpha = 0.55f)),
                ),
                shape = shape,
            )
    } else {
        Modifier
            .neumorphicOuter(
                cornerRadius = 12.dp,
                shadowDark = colors.shadowDark,
                shadowLight = colors.shadowLight,
                elevationDp = 3.5.dp,
                shadowDepth = tokens.shadowDepth,
            )
            .clip(shape)
            .background(colors.cardColor, shape)
    }

    Box(
        modifier = baseModifier
            .minimumInteractiveComponentSize()
            .then(bgModifier)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick,
            )
            .heightIn(min = 38.dp)
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontFamily = if (text.any { it.code in 0x0600..0x06FF }) NastaliqFontFamily else NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            color = if (active) colors.accColor else colors.mutColor,
            maxLines = 1,
        )
    }
}

@Composable
fun NoorBackButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = modifier
            .testTag("back_button")
            .minimumInteractiveComponentSize()
            .neumorphicOuter(
                cornerRadius = 12.dp,
                shadowDark = colors.shadowDark,
                shadowLight = colors.shadowLight,
                elevationDp = 3.5.dp,
                shadowDepth = tokens.shadowDepth,
            )
            .clip(shape)
            .background(colors.cardColor, shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = stringResource(R.string.cd_navigate_back),
            tint = colors.mutColor,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = label,
            fontFamily = if (label.any { it.code in 0x0600..0x06FF }) NastaliqFontFamily else NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            color = colors.mutColor,
        )
    }
}

@Composable
fun <T> NoorSegmentedControl(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "seg",
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEach { (value, label) ->
            NoorButton(
                text = label,
                active = value == selected,
                onClick = { onSelect(value) },
                testTag = "${testTagPrefix}_${label.lowercase()}",
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
fun NoorSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    testTag: String? = null,
) {
    val colors = NoorThemeValues.colors
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        modifier = (if (testTag != null) modifier.testTag(testTag) else modifier),
        colors = SliderDefaults.colors(
            thumbColor = colors.accColor,
            activeTrackColor = colors.accColor,
            inactiveTrackColor = colors.ringColor,
        ),
    )
}

@Composable
fun NoorDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = NoorThemeValues.colors.dividerColor,
    )
}

@Composable
fun CrescentStarGraphic(
    modifier: Modifier = Modifier,
    crescentColor: Color = DefaultCrescentFill,
    starColor: Color = DefaultCrescentStar,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 64f
        val sy = size.height / 64f

        val moonPath = Path().apply {
            // Smooth crescent silhouette matching HTML SVG (M44 10a24 24 0 1 0 8 36A19 19 0 0 1 44 10z)
            addOval(
                androidx.compose.ui.geometry.Rect(
                    left = 8f * sx,
                    top = 8f * sy,
                    right = 56f * sx,
                    bottom = 56f * sy,
                ),
            )
        }
        val cutoutPath = Path().apply {
            addOval(
                androidx.compose.ui.geometry.Rect(
                    left = 20f * sx,
                    top = 5f * sy,
                    right = 58f * sx,
                    bottom = 45f * sy,
                ),
            )
        }
        val crescent = Path().apply {
            op(moonPath, cutoutPath, androidx.compose.ui.graphics.PathOperation.Difference)
        }
        drawPath(path = crescent, color = crescentColor)
        drawCircle(
            color = starColor,
            radius = 3.2f * minOf(sx, sy),
            center = Offset(50f * sx, 18f * sy),
        )
    }
}

@Composable
fun PrayerProgressRing(
    progressRemaining: Float,
    nextLabel: String,
    prayerName: String,
    modifier: Modifier = Modifier,
) {
    val colors = NoorThemeValues.colors
    val animatedProgress by animateFloatAsState(
        targetValue = progressRemaining.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 220f),
        label = "prayerArc",
    )

    Box(modifier = modifier.size(112.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(112.dp)) {
            val strokePx = 10.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            drawArc(
                color = colors.ringColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            // HTML stroke-dashoffset draws the elapsed fraction from 12 o'clock clockwise
            val sweep = 360f * (1f - animatedProgress)
            if (sweep > 0.5f) {
                drawArc(
                    color = colors.accColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = nextLabel,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = colors.mutColor,
            )
            Text(
                text = prayerName,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp,
                color = colors.inkColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun PrayerStripCard(
    prayers: List<PrayerTimeEntry>?,
    nextIndex: Int,
    emptyMessage: String,
    timeZone: java.util.TimeZone = java.util.TimeZone.getDefault(),
    footerText: String? = null,
    modifier: Modifier = Modifier,
) {
    val colors = NoorThemeValues.colors

    NoorCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (prayers == null) {
                Text(
                    text = emptyMessage,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = colors.mutColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    prayers.forEachIndexed { index, prayer ->
                        val isNext = index == nextIndex
                        val shape = RoundedCornerShape(16.dp)
                        val itemModifier = if (isNext) {
                            Modifier
                                .weight(1f)
                                .clip(shape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            colors.shadowDark.copy(alpha = 0.36f),
                                            colors.shadowLight.copy(alpha = 0.50f),
                                        ),
                                    ),
                                    shape,
                                )
                                .padding(vertical = 8.dp, horizontal = 2.dp)
                        } else {
                            Modifier
                                .weight(1f)
                                .padding(vertical = 8.dp, horizontal = 2.dp)
                        }
                        val accentOrInk = if (isNext) colors.accColor else colors.inkColor
                        val accentOrMut = if (isNext) colors.accColor else colors.mutColor

                        Column(
                            modifier = itemModifier,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            PrayerWeatherIcon(
                                prayerIndex = index,
                                tint = accentOrInk,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = prayer.nameEn,
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = accentOrMut,
                                maxLines = 1,
                            )
                            Text(
                                text = IslamicCalculations.formatTimeHM(prayer.timeMillis, timeZone),
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = accentOrInk,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            if (!footerText.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = footerText,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = colors.mutColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun PrayerWeatherIcon(
    prayerIndex: Int,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        val st = Stroke(width = 1.7f * s, cap = StrokeCap.Round)
        when (prayerIndex) {
            0 -> {
                // Fajr: sunrise with horizon lines
                drawArc(
                    color = tint,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(7f * s, 9f * s),
                    size = Size(10f * s, 10f * s),
                    style = st,
                )
                drawLine(tint, Offset(4f * s, 15f * s), Offset(20f * s, 15f * s), strokeWidth = 1.7f * s, cap = StrokeCap.Round)
                drawLine(tint, Offset(8f * s, 18.5f * s), Offset(16f * s, 18.5f * s), strokeWidth = 1.5f * s, cap = StrokeCap.Round)
                drawLine(tint, Offset(12f * s, 4f * s), Offset(12f * s, 6.8f * s), strokeWidth = 1.7f * s, cap = StrokeCap.Round)
                drawLine(tint, Offset(6.5f * s, 7.5f * s), Offset(8.2f * s, 9.2f * s), strokeWidth = 1.6f * s, cap = StrokeCap.Round)
                drawLine(tint, Offset(17.5f * s, 7.5f * s), Offset(15.8f * s, 9.2f * s), strokeWidth = 1.6f * s, cap = StrokeCap.Round)
            }
            1 -> {
                // Dhuhr: full midday sun
                drawCircle(color = tint, radius = 4.6f * s, center = Offset(12f * s, 12f * s), style = st)
                for (angle in 0 until 360 step 45) {
                    val rad = Math.toRadians(angle.toDouble())
                    val x1 = 12f * s + (7.6f * s) * kotlin.math.cos(rad).toFloat()
                    val y1 = 12f * s + (7.6f * s) * kotlin.math.sin(rad).toFloat()
                    val x2 = 12f * s + (9.6f * s) * kotlin.math.cos(rad).toFloat()
                    val y2 = 12f * s + (9.6f * s) * kotlin.math.sin(rad).toFloat()
                    drawLine(tint, Offset(x1, y1), Offset(x2, y2), strokeWidth = 1.6f * s, cap = StrokeCap.Round)
                }
            }
            2 -> {
                // Asr: afternoon sun with slant ray
                drawCircle(color = tint, radius = 4.2f * s, center = Offset(12f * s, 11.5f * s), style = st)
                drawLine(tint, Offset(6.5f * s, 18.5f * s), Offset(17.5f * s, 12.5f * s), strokeWidth = 1.7f * s, cap = StrokeCap.Round)
                drawLine(tint, Offset(12f * s, 3.8f * s), Offset(12f * s, 5.5f * s), strokeWidth = 1.6f * s, cap = StrokeCap.Round)
                drawLine(tint, Offset(5.5f * s, 7.5f * s), Offset(7f * s, 8.8f * s), strokeWidth = 1.6f * s, cap = StrokeCap.Round)
                drawLine(tint, Offset(18.5f * s, 7.5f * s), Offset(17f * s, 8.8f * s), strokeWidth = 1.6f * s, cap = StrokeCap.Round)
            }
            3 -> {
                // Maghrib: sunset low on horizon
                drawArc(
                    color = tint,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(7f * s, 10f * s),
                    size = Size(10f * s, 10f * s),
                    style = st,
                )
                drawLine(tint, Offset(4f * s, 15.5f * s), Offset(20f * s, 15.5f * s), strokeWidth = 1.7f * s, cap = StrokeCap.Round)
                drawLine(tint, Offset(7.5f * s, 19f * s), Offset(16.5f * s, 19f * s), strokeWidth = 1.5f * s, cap = StrokeCap.Round)
                drawLine(tint, Offset(12f * s, 5.2f * s), Offset(12f * s, 8f * s), strokeWidth = 1.6f * s, cap = StrokeCap.Round)
            }
            else -> {
                // Isha: crescent moon
                val outer = Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(5f * s, 4f * s, 19f * s, 18f * s))
                }
                val cut = Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(9.5f * s, 2.5f * s, 22f * s, 15f * s))
                }
                val crescent = Path().apply { op(outer, cut, androidx.compose.ui.graphics.PathOperation.Difference) }
                drawPath(crescent, color = tint, style = st)
            }
        }
    }
}

@Composable
fun DeveloperCredit(modifier: Modifier = Modifier) {
    val colors = NoorThemeValues.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.developer_label) + " ",
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = colors.mutColor,
        )
        Text(
            text = stringResource(R.string.developer_name),
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            letterSpacing = 1.5.sp,
            color = colors.goldColor,
        )
    }
}
