package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DhikrPreset
import com.example.data.LocalizedLabels
import com.example.data.NoorUiState
import com.example.domain.IslamicCalculations
import com.example.ui.components.NoorBackButton
import com.example.ui.components.NoorButton
import com.example.ui.components.NoorCard
import com.example.ui.components.NoorSegmentedControl
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RamadanScreen(
    state: NoorUiState,
    labels: LocalizedLabels,
    onBack: () -> Unit,
) {
    val colors = NoorThemeValues.colors
    val activeTimeZone = remember(state.timeZoneId) { TimeZone.getTimeZone(state.timeZoneId) }
    val hijri = remember(state.nowMillis / 60_000L, state.hijriAdjustment, state.timeZoneId) {
        IslamicCalculations.toHijri(state.nowMillis, state.hijriAdjustment, activeTimeZone)
    }
    val ramadan = remember(state.nowMillis / 1_000L, hijri, state.cachedTimetable) {
        IslamicCalculations.ramadanCountdown(
            nowMillis = state.nowMillis,
            hijri = hijri,
            timetable = state.cachedTimetable,
        )
    }

    val sehriCardBg = if (colors.isDark) Color(0xFFEEF3EC) else Color(0xFFEFF4EC)
    val sehriInk = Color(0xFF3E634D)
    val iftarCardBg = if (colors.isDark) Color(0xFFF6ECDD) else Color(0xFFF8EDE0)
    val iftarInk = Color(0xFFA07237)
    val modeBadgeBg = if (colors.isDark) Color(0xFF1A4331) else Color(0xFFD6EDE0)
    val modeBadgeText = if (colors.isDark) Color(0xFF66D195) else Color(0xFF1E7B48)

    val countdownText = ramadan.targetMillis?.let {
        IslamicCalculations.formatCountdownHMS(it - state.nowMillis)
    } ?: "--:--:--"

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        NoorBackButton(label = labels.back, onClick = onBack)

        // Header row matching Ramadan Mode reference card
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "رمضان المبارک",
                fontFamily = NastaliqFontFamily,
                fontSize = 26.sp,
                lineHeight = 44.sp,
                color = colors.inkColor,
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(modeBadgeBg)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Text(
                    text = "Ramadan Mode",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = modeBadgeText,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = hijri?.let { "${it.urduDay} ${it.urduMonth} ${it.urduYear}" } ?: labels.ramadanNotInProgress,
                    fontFamily = NastaliqFontFamily,
                    fontSize = 22.sp,
                    lineHeight = 36.sp,
                    color = colors.accColor,
                )
            }
            Text(
                text = buildString {
                    append(if (ramadan.isRamadan) labels.ramadanDay(ramadan.ramadanDay) else labels.ramadanNotInProgress)
                    if (!state.locationName.isNullOrBlank()) {
                        append(" · ")
                        append(state.locationName)
                    }
                },
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = colors.mutColor,
            )
        }

        // Side-by-side tinted SEHRI & IFTAR countdown cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // SEHRI Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .testTag("ramadan_sehri_card")
                    .clip(RoundedCornerShape(22.dp))
                    .background(sehriCardBg)
                    .padding(18.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    SunHorizonArrowIcon(color = sehriInk, pointsUp = true)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "SEHRI",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        letterSpacing = 0.8.sp,
                        color = Color(0xFF1A221C),
                    )
                    Text(
                        text = IslamicCalculations.formatTimeHM(ramadan.sehriMillis, activeTimeZone),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = sehriInk,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                    Text(
                        text = "سحری ختم ہونے میں",
                        fontFamily = NastaliqFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 24.sp,
                        color = sehriInk.copy(alpha = 0.85f),
                    )
                    Text(
                        text = if (!ramadan.isIftarCountdown && ramadan.targetMillis != null) {
                            countdownText
                        } else {
                            "Ends at Fajr"
                        },
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = sehriInk,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }
            }

            // IFTAR Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .testTag("ramadan_iftar_card")
                    .clip(RoundedCornerShape(22.dp))
                    .background(iftarCardBg)
                    .padding(18.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    SunHorizonArrowIcon(color = iftarInk, pointsUp = false)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "IFTAR",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        letterSpacing = 0.8.sp,
                        color = Color(0xFF282014),
                    )
                    Text(
                        text = IslamicCalculations.formatTimeHM(ramadan.iftarMillis, activeTimeZone),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = iftarInk,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                    Text(
                        text = "افطار میں باقی وقت",
                        fontFamily = NastaliqFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 24.sp,
                        color = iftarInk.copy(alpha = 0.85f),
                    )
                    Text(
                        text = if (ramadan.isIftarCountdown && ramadan.targetMillis != null) {
                            countdownText
                        } else {
                            "At Maghrib"
                        },
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = iftarInk,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }
            }
        }

        // Daily Plan Card
        NoorCard(
            modifier = Modifier.fillMaxWidth(),
            surfaceColor = colors.ramColor,
            contentPadding = PaddingValues(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = labels.dailyPlan,
                    fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    letterSpacing = if (state.language.isRtl) 0.sp else 1.8.sp,
                    color = colors.accColor,
                )
                Text(
                    text = stringResource(R.string.ramadan_daily_plan_title),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = colors.inkColor,
                )
                Text(
                    text = stringResource(R.string.ramadan_daily_plan_desc),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = colors.mutColor,
                )
            }
        }

        Text(
            text = stringResource(R.string.ramadan_disclaimer),
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = colors.mutColor,
        )
    }
}

@Composable
private fun SunHorizonArrowIcon(
    color: Color,
    pointsUp: Boolean,
) {
    Canvas(modifier = Modifier.size(30.dp)) {
        val w = size.width
        val h = size.height
        val stroke = 2.dp.toPx()
        val horizonY = h * 0.80f

        // Horizon lines
        drawLine(color, Offset(w * 0.14f, horizonY), Offset(w * 0.86f, horizonY), stroke, cap = StrokeCap.Round)
        drawLine(color.copy(alpha = 0.7f), Offset(w * 0.28f, h * 0.93f), Offset(w * 0.72f, h * 0.93f), stroke, cap = StrokeCap.Round)

        // Half sun dome
        val r = w * 0.21f
        val sunCenter = Offset(w * 0.5f, horizonY - 1.dp.toPx())
        drawArc(
            color = color,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(sunCenter.x - r, sunCenter.y - r),
            size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
        // Side rays
        drawLine(color, Offset(w * 0.14f, h * 0.60f), Offset(w * 0.23f, h * 0.64f), stroke * 0.85f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.86f, h * 0.60f), Offset(w * 0.77f, h * 0.64f), stroke * 0.85f, cap = StrokeCap.Round)

        // Vertical arrow
        val ax = w * 0.5f
        val topY = h * 0.14f
        val botY = h * 0.44f
        drawLine(color, Offset(ax, topY), Offset(ax, botY), stroke, cap = StrokeCap.Round)
        if (pointsUp) {
            drawLine(color, Offset(ax, topY), Offset(ax - 4.5.dp.toPx(), topY + 4.5.dp.toPx()), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(ax, topY), Offset(ax + 4.5.dp.toPx(), topY + 4.5.dp.toPx()), stroke, cap = StrokeCap.Round)
        } else {
            drawLine(color, Offset(ax, botY), Offset(ax - 4.5.dp.toPx(), botY - 4.5.dp.toPx()), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(ax, botY), Offset(ax + 4.5.dp.toPx(), botY - 4.5.dp.toPx()), stroke, cap = StrokeCap.Round)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TasbeehScreen(
    state: NoorUiState,
    labels: LocalizedLabels,
    onBack: () -> Unit,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onSelectTarget: (Int) -> Unit,
    onSelectDhikr: (DhikrPreset) -> Unit,
) {
    val colors = NoorThemeValues.colors
    val progressTarget = if (state.tasbeehTarget > 0) {
        (state.tasbeehCount.toFloat() / state.tasbeehTarget.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = spring(stiffness = 280f),
        label = "tasbeehProgress",
    )
    var pulseScale by remember { mutableFloatStateOf(1f) }
    val scale by animateFloatAsState(
        targetValue = pulseScale,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 600f),
        finishedListener = { pulseScale = 1f },
        label = "tasbeehScale",
    )
    val countCd = stringResource(R.string.cd_tasbeeh_button)
    val beadGreen = if (colors.isDark) colors.accColor else Color(0xFF1F6E43)
    val beadDark = if (colors.isDark) Color(0xFF14352A) else Color(0xFF13482B)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        NoorBackButton(label = labels.back, onClick = onBack)

        Text(
            text = if (state.language.isRtl) labels.tasbeeh else "Prayer beads",
            fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = colors.inkColor,
        )

        // Dhikr selector chips
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DhikrPreset.entries.forEach { preset ->
                NoorButton(
                    text = preset.labelEn,
                    active = preset == state.selectedDhikr,
                    onClick = { onSelectDhikr(preset) },
                    testTag = "dhikr_${preset.name.lowercase()}",
                )
            }
        }

        // Clean Dhikr Card matching reference prayer-beads layout
        NoorCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(18.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Target: ${state.tasbeehTarget}",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = colors.mutColor,
                    )
                    Box(
                        modifier = Modifier
                            .testTag("tasbeeh_reset_button")
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, colors.mutColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                onClick = onReset,
                            )
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = labels.reset,
                            fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = colors.inkColor,
                        )
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = state.selectedDhikr.arabic,
                        fontFamily = NastaliqFontFamily,
                        fontSize = 28.sp,
                        lineHeight = 52.sp,
                        color = colors.inkColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Text(
                    text = state.selectedDhikr.meaning,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = colors.mutColor,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = state.selectedDhikr.transliteration,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = colors.inkColor,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Circular Prayer-Bead Counter with hanging tassel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(265.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            // Hanging braided cord + knot beads + soft tassel
            Canvas(
                modifier = Modifier
                    .size(width = 160.dp, height = 260.dp),
            ) {
                val cx = size.width / 2f
                val beadRingCenterY = 86.dp.toPx()
                val ringRadius = 62.dp.toPx()

                // Ring of prayer beads around the green counter button
                val beadCount = 24
                val beadRadius = 5.6.dp.toPx()
                val filledBeads = (animatedProgress * beadCount).toInt()
                for (i in 0 until beadCount) {
                    val angle = (-90.0 + (360.0 / beadCount) * i) * PI / 180.0
                    val bx = cx + (ringRadius * cos(angle)).toFloat()
                    val by = beadRingCenterY + (ringRadius * sin(angle)).toFloat()
                    val active = i < filledBeads
                    drawCircle(
                        color = if (active) beadGreen else beadDark.copy(alpha = 0.72f),
                        radius = beadRadius,
                        center = Offset(bx, by),
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = if (active) 0.35f else 0.14f),
                        radius = beadRadius * 0.35f,
                        center = Offset(bx - beadRadius * 0.25f, by - beadRadius * 0.25f),
                    )
                }

                // Imam bead + hanging tassel below the ring
                val imamTop = beadRingCenterY + ringRadius + 10.dp.toPx()
                drawLine(
                    color = beadDark,
                    start = Offset(cx, beadRingCenterY + ringRadius - 2.dp.toPx()),
                    end = Offset(cx, imamTop + 56.dp.toPx()),
                    strokeWidth = 3.dp.toPx(),
                )
                drawCircle(beadDark, radius = 8.dp.toPx(), center = Offset(cx, imamTop + 4.dp.toPx()))
                drawCircle(beadGreen, radius = 6.dp.toPx(), center = Offset(cx, imamTop + 19.dp.toPx()))
                drawCircle(beadDark, radius = 5.dp.toPx(), center = Offset(cx, imamTop + 32.dp.toPx()))

                // Soft fanned tassel strands
                val tasselTop = imamTop + 38.dp.toPx()
                val tasselColor = if (colors.isDark) colors.mutColor else Color(0xFF9EA5A0)
                val strands = 11
                for (s in 0 until strands) {
                    val frac = (s - (strands - 1) / 2f) / ((strands - 1) / 2f)
                    drawLine(
                        color = tasselColor.copy(alpha = 0.85f),
                        start = Offset(cx + frac * 3.dp.toPx(), tasselTop),
                        end = Offset(cx + frac * 14.dp.toPx(), tasselTop + 46.dp.toPx()),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }

            // Central clickable green prayer-bead counter circle
            Box(
                modifier = Modifier
                    .padding(top = 34.dp)
                    .size(104.dp)
                    .scale(scale)
                    .testTag("tasbeeh_counter_button")
                    .semantics { contentDescription = countCd }
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                beadGreen.copy(alpha = 0.92f),
                                beadDark,
                            ),
                        ),
                        CircleShape,
                    )
                    .border(3.dp, colors.cardColor.copy(alpha = 0.65f), CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true),
                        onClick = {
                            pulseScale = 0.92f
                            onIncrement()
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = state.tasbeehCount.toString(),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 36.sp,
                    color = Color.White,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NoorSegmentedControl(
                options = listOf(33 to "33", 99 to "99", 100 to "100"),
                selected = state.tasbeehTarget,
                onSelect = onSelectTarget,
                testTagPrefix = "tasbeeh_target",
            )
        }
    }
}
