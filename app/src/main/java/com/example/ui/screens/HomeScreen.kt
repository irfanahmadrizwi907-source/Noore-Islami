package com.example.ui.screens

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.BatteryManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.LocationSource
import com.example.data.LocalizedLabels
import com.example.data.NoorScreen
import com.example.data.NoorUiState
import com.example.data.WatchDial
import com.example.domain.IslamicCalculations
import com.example.domain.LiveLocationHelper
import com.example.launcher.IslamicGreetingCard
import com.example.launcher.LauncherSettings
import com.example.launcher.QuickAccessRow
import com.example.launcher.ZikrCounterCard
import com.example.ui.components.DayNightToggleButton
import com.example.ui.components.NoorCard
import com.example.ui.components.PrayerWeatherIcon
import com.example.ui.components.WatchDialFace
import com.example.ui.components.neumorphicBevel
import com.example.ui.components.neumorphicInset
import com.example.ui.components.neumorphicOuter
import com.example.ui.components.neumorphicSurface3D
import com.example.ui.theme.DefaultPillBackground
import com.example.ui.theme.DefaultPillText
import com.example.ui.theme.DigitalFontFamily
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.neuInset
import com.example.ui.theme.neuRaised
import java.util.TimeZone
import kotlin.math.roundToInt

/**
 * Zero-scroll soft matte neumorphic bento Home screen featuring:
 * - Digital 12H clock with AM/PM & combined English + Urdu date & weekday
 * - Compact warm-sand neumorphic Music Player (real local audio via document picker)
 * - Tall vertical capsule progress meters (Year remaining + live Battery / Day)
 * - Live Urdu Numeral Analog Clock dial in India IST
 * - Circular Next Prayer countdown ring with boxed digits
 * - Single animated Day / Night Soft UI theme toggle switch
 * - Sehri/Iftar recessed pill & live Tasbeeh wave pill
 * - Compact 5-Prayer weather-icon strip
 */
@Composable
fun HomeScreen(
    state: NoorUiState,
    labels: LocalizedLabels,
    onNavigate: (NoorScreen) -> Unit,
    onToggleDayNight: () -> Unit,
    onAddAudioTracks: (List<Uri>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipPrevTrack: () -> Unit,
    onSkipNextTrack: () -> Unit,
    onOpenAppSearch: () -> Unit = { onNavigate(NoorScreen.APPS) },
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val context = LocalContext.current
    val launcherSettings = remember(context) { LauncherSettings(context) }

    // Zero-permission Android document picker for real local audio playback (Naat, Tilawat, etc.)
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        if (uris.isNotEmpty()) {
            onAddAudioTracks(uris)
        }
    }

    val activeTimeZone = remember(state.timeZoneId) {
        TimeZone.getTimeZone(state.timeZoneId)
    }
    // Zero-permission live battery readout via BatteryManager + ACTION_BATTERY_CHANGED + ON_RESUME
    val batteryStatus = rememberBatteryStatus(context, state.nowMillis)
    val yearLeftPct = remember(state.nowMillis / 3_600_000L, state.timeZoneId) {
        IslamicCalculations.yearRemainingPercent(state.nowMillis, activeTimeZone)
    }
    val dayLeftPct = remember(state.nowMillis / 60_000L, state.timeZoneId) {
        IslamicCalculations.dayRemainingPercent(state.nowMillis, activeTimeZone)
    }

    // Consume cached timetable & O(1)-resolved next prayer directly from ViewModel (no per-second recalculation)
    val prayers = state.todayPrayers
    val nextPrayer = state.nextPrayer
    val hijri = remember(state.nowMillis / 60_000L, state.hijriAdjustment, state.timeZoneId) {
        IslamicCalculations.toHijri(state.nowMillis, state.hijriAdjustment, activeTimeZone)
    }

    val (hourStr, minStr, amPmLabel) = remember(state.nowMillis / 1_000L, state.timeZoneId) {
        IslamicCalculations.formatClockParts(state.nowMillis, is24Hour = false, timeZone = activeTimeZone)
    }
    val shortDateEn = remember(state.nowMillis / 60_000L, state.timeZoneId) {
        IslamicCalculations.formatShortDateEn(state.nowMillis, activeTimeZone)
    }
    val weekdayEn = remember(state.nowMillis / 60_000L, state.timeZoneId) {
        IslamicCalculations.formatWeekdayEn(state.nowMillis, activeTimeZone)
    }
    val weekdayUr = remember(state.nowMillis / 60_000L, state.timeZoneId) {
        IslamicCalculations.formatWeekdayUr(state.nowMillis, activeTimeZone)
    }

    val sehriTime = IslamicCalculations.formatTimeHM(prayers?.getOrNull(0)?.timeMillis, activeTimeZone)
    val iftarTime = IslamicCalculations.formatTimeHM(prayers?.getOrNull(3)?.timeMillis, activeTimeZone)

    // Harmonized Soft UI accent palette derived dynamically from active NoorColors
    val roseMeterColor = if (colors.isDark) {
        lerp(colors.cbColor, colors.accColor, 0.45f)
    } else {
        lerp(colors.accColor, colors.caColor, 0.30f)
    }
    val sageMeterColor = if (colors.isDark) {
        lerp(colors.goldColor, colors.accColor, 0.32f)
    } else {
        lerp(colors.cbColor, colors.accColor, 0.25f)
    }
    val coralBannerColor = if (colors.isDark) {
        colors.goldColor
    } else {
        lerp(colors.accColor, colors.inkColor, 0.18f)
    }
    val palePillBg = lerp(colors.cardColor, colors.caColor, if (colors.isDark) 0.24f else 0.22f)

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
    ) {
        val bentoGridHeight = (maxHeight - 166.dp).coerceAtLeast(480.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Compact neumorphic Home search pill (opens Apps drawer with search focused)
            val searchPillShape = RoundedCornerShape(999.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("home_search_pill")
                    .neuRaised(
                        base = colors.cardColor,
                        isDark = colors.isDark,
                        depth = tokens.shadowDepth,
                        corner = 24.dp,
                        offset = 4.dp,
                        blur = 10.dp,
                        shadowLight = colors.shadowLight,
                        shadowDark = colors.shadowDark,
                    )
                    .clip(searchPillShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true),
                        onClick = onOpenAppSearch,
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Canvas(modifier = Modifier.size(16.dp)) {
                    val r = size.minDimension * 0.36f
                    val center = Offset(size.width * 0.42f, size.height * 0.42f)
                    drawCircle(
                        color = colors.mutColor,
                        radius = r,
                        center = center,
                        style = Stroke(width = 1.9.dp.toPx()),
                    )
                    drawLine(
                        color = colors.mutColor,
                        start = Offset(center.x + r * 0.72f, center.y + r * 0.72f),
                        end = Offset(size.width * 0.90f, size.height * 0.90f),
                        strokeWidth = 1.9.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
                Text(
                    text = "Apps ya folder search karein…",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = colors.mutColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // MAIN 2-COLUMN NEUMORPHIC BENTO GRID
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bentoGridHeight),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
            // ==================== LEFT COLUMN ====================
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // 1) Digital Clock Card with Combined English + Urdu Date & Weekday
                val clockShape = RoundedCornerShape(tokens.cornerRadius)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.30f)
                        .testTag("home_clock_card")
                        .neumorphicOuter(
                            cornerRadius = tokens.cornerRadius,
                            shadowDark = colors.shadowDark,
                            shadowLight = colors.shadowLight,
                            elevationDp = 7.dp,
                            shadowDepth = tokens.shadowDepth,
                        )
                        .clip(clockShape)
                        .background(
                            brush = Brush.linearGradient(
                                listOf(
                                    lerp(colors.caColor, Color.White, if (colors.isDark) 0.08f else 0.14f),
                                    colors.caColor,
                                    colors.cbColor,
                                ),
                            ),
                            shape = clockShape,
                        )
                        .neumorphicBevel(
                            cornerRadius = tokens.cornerRadius,
                            highlightColor = colors.rimHighlightColor,
                            shadowColor = colors.rimShadowColor,
                            strokeWidth = 1.2.dp,
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = { onNavigate(NoorScreen.HIJRI) },
                        )
                        .padding(horizontal = 9.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        // Crisp 3D recessed 12H (HH | MM + AM/PM) readout
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_clock_12h_display")
                                .neuInset(
                                    base = if (colors.isDark) colors.bgColor.copy(alpha = 0.90f)
                                    else Color.White.copy(alpha = 0.94f),
                                    isDark = colors.isDark,
                                    depth = tokens.shadowDepth,
                                    corner = 16.dp,
                                    offset = 3.5.dp,
                                    blur = 7.dp,
                                    shadowLight = colors.shadowLight,
                                    shadowDark = colors.shadowDark,
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .padding(top = 6.dp, bottom = 5.dp, start = 6.dp, end = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = hourStr,
                                        fontFamily = DigitalFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 33.sp,
                                        lineHeight = 36.sp,
                                        letterSpacing = 1.sp,
                                        color = colors.inkColor,
                                        style = TextStyle(fontFeatureSettings = "tnum"),
                                        maxLines = 1,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 5.dp)
                                            .width(3.8.dp)
                                            .height(15.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(coralBannerColor),
                                    )
                                    Text(
                                        text = minStr,
                                        fontFamily = DigitalFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 33.sp,
                                        lineHeight = 36.sp,
                                        letterSpacing = 1.sp,
                                        color = colors.inkColor,
                                        style = TextStyle(fontFeatureSettings = "tnum"),
                                        maxLines = 1,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(coralBannerColor.copy(alpha = if (colors.isDark) 0.24f else 0.14f))
                                        .padding(horizontal = 8.dp, vertical = 1.dp),
                                ) {
                                    Text(
                                        text = amPmLabel,
                                        fontFamily = DigitalFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 9.5.sp,
                                        letterSpacing = 0.8.sp,
                                        color = coralBannerColor,
                                    )
                                }
                            }
                        }

                        // Combined English + Urdu Date in ONE prominent unified block
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.testTag("home_combined_date"),
                        ) {
                            Text(
                                text = shortDateEn,
                                fontFamily = DigitalFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp,
                                lineHeight = 22.sp,
                                letterSpacing = 0.8.sp,
                                color = colors.ctColor,
                                maxLines = 1,
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = hijri?.let { "${it.urduDay} ${it.urduMonth}" } ?: "—",
                                    fontFamily = NastaliqFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    lineHeight = 32.sp,
                                    color = colors.ctColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        // Combined English + Urdu Weekday pill (single horizontal line across all Android versions)
                        val isLongWeekday = weekdayEn.length >= 8
                        val enFontSize = if (isLongWeekday) 13.sp else 14.5.sp
                        val urFontSize = if (isLongWeekday) 17.sp else 18.5.sp
                        val cleanPlatformStyle = PlatformTextStyle(includeFontPadding = false)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 38.dp)
                                .background(DefaultPillBackground, shape = RoundedCornerShape(99.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(
                                    space = if (isLongWeekday) 4.dp else 5.dp,
                                    alignment = Alignment.CenterHorizontally,
                                ),
                            ) {
                                Text(
                                    text = weekdayEn,
                                    fontFamily = DigitalFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = enFontSize,
                                    lineHeight = enFontSize,
                                    letterSpacing = 0.sp,
                                    color = DefaultPillText,
                                    style = TextStyle(platformStyle = cleanPlatformStyle),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Text(
                                    text = "·",
                                    fontFamily = DigitalFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = enFontSize,
                                    lineHeight = enFontSize,
                                    color = DefaultPillText.copy(alpha = 0.65f),
                                    style = TextStyle(platformStyle = cleanPlatformStyle),
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                Text(
                                    text = weekdayUr,
                                    fontFamily = NastaliqFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = urFontSize,
                                    color = DefaultPillText,
                                    style = TextStyle(platformStyle = cleanPlatformStyle),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Visible,
                                )
                            }
                        }
                    }
                }

                // 2) Two Vertical Capsule Meters (Year remaining + live Battery / Day)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.05f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    VerticalCapsuleMeter(
                        percent = yearLeftPct,
                        fillColor = roseMeterColor,
                        labelTop = "Year",
                        labelSub = "سال باقی",
                        isBattery = false,
                        isCharging = false,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("home_year_progress_card"),
                    )
                    val useBattery = batteryStatus != null
                    VerticalCapsuleMeter(
                        percent = batteryStatus?.percent ?: dayLeftPct,
                        fillColor = sageMeterColor,
                        labelTop = when {
                            batteryStatus?.isCharging == true -> "Charging"
                            useBattery -> "Battery"
                            else -> "Day"
                        },
                        labelSub = when {
                            batteryStatus?.isCharging == true -> "چارجنگ"
                            useBattery -> "بیٹری"
                            else -> "دن باقی"
                        },
                        isBattery = true,
                        isCharging = batteryStatus?.isCharging == true,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("home_battery_card"),
                    )
                }

                // 3) Square Next Prayer Circular Countdown Ring Card
                NoorCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.05f)
                        .testTag("home_next_prayer_card")
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = { onNavigate(NoorScreen.NAMAZ) },
                        ),
                    contentPadding = PaddingValues(10.dp),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Top-left live location pill (takes zero extra height)
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .testTag("home_live_location_badge")
                                .padding(end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            state.locationSource == LocationSource.LIVE_GPS && !state.isTimetableStale -> Color(0xFF2E9E5B)
                                            state.locationSource == LocationSource.UNVERIFIED || state.isTimetableStale || state.locationSource == LocationSource.CACHED -> Color(0xFFD99429)
                                            state.locationSource == LocationSource.MANUAL -> colors.accColor
                                            else -> colors.mutColor.copy(alpha = 0.55f)
                                        },
                                    ),
                            )
                            Text(
                                text = LiveLocationHelper.shortCityName(state.locationName),
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                color = colors.mutColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        // Circular recessed dial with arc + boxed countdown digits
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.size(120.dp)) {
                                val strokePx = 7.5.dp.toPx()
                                val inset = strokePx / 2f
                                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                                // Carved recessed groove shadow
                                drawArc(
                                    color = colors.shadowDark.copy(alpha = 0.28f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset + 0.8.dp.toPx(), inset + 0.8.dp.toPx()),
                                    size = arcSize,
                                    style = Stroke(width = strokePx + 0.8.dp.toPx(), cap = StrokeCap.Round),
                                )
                                // Outer subtle track
                                drawArc(
                                    color = colors.ringColor.copy(alpha = 0.72f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                                )
                                // Progress arc remaining with 3D sheen
                                val sweep = 360f * (nextPrayer?.progressRemaining ?: 1f).coerceIn(0.05f, 1f)
                                drawArc(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            lerp(colors.accColor, Color.White, 0.24f),
                                            colors.accColor,
                                            lerp(colors.accColor, colors.shadowDark, 0.22f),
                                        ),
                                    ),
                                    startAngle = -90f,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = nextPrayer?.entry?.nameEn ?: "—",
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    color = colors.inkColor,
                                )
                                Box(
                                    modifier = Modifier
                                        .neuInset(
                                            base = if (colors.isDark) colors.bgColor.copy(alpha = 0.88f)
                                            else Color.White.copy(alpha = 0.92f),
                                            isDark = colors.isDark,
                                            depth = tokens.shadowDepth,
                                            corner = 8.dp,
                                            offset = 2.5.dp,
                                            blur = 5.dp,
                                            shadowLight = colors.shadowLight,
                                            shadowDark = colors.shadowDark,
                                        )
                                        .clip(RoundedCornerShape(8.dp))
                                        .padding(horizontal = 7.dp, vertical = 2.5.dp),
                                ) {
                                    Text(
                                        text = nextPrayer?.let {
                                            IslamicCalculations.formatCountdownHMS(it.targetMillis - state.nowMillis)
                                        } ?: "--:--:--",
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        letterSpacing = 0.2.sp,
                                        color = colors.accColor,
                                        style = TextStyle(fontFeatureSettings = "tnum"),
                                        maxLines = 1,
                                    )
                                }
                                nextPrayer?.let {
                                    Text(
                                        text = it.entry.nameUr,
                                        fontFamily = NastaliqFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        lineHeight = 22.sp,
                                        color = colors.inkColor,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ==================== RIGHT COLUMN ====================
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // 1) Compact Theme-Harmonized Neumorphic Music Player
                val currentTrack = state.audioPlaylist.getOrNull(state.currentTrackIndex)
                val playerBg = lerp(colors.cardColor, colors.goldColor, if (colors.isDark) 0.24f else 0.34f)
                val playerIsBright = (0.2126f * playerBg.red + 0.7152f * playerBg.green + 0.0722f * playerBg.blue) > 0.48f
                val playerInk = if (playerIsBright) {
                    if (colors.isDark) colors.bgColor else colors.inkColor
                } else {
                    if (colors.isDark) colors.inkColor else colors.cardColor
                }
                val playerHighlight = if (colors.isDark) {
                    colors.goldColor.copy(alpha = 0.28f)
                } else {
                    colors.rimHighlightColor
                }
                val playerShape = RoundedCornerShape(20.dp)
                val progressFraction = if (state.audioDurationMs > 0) {
                    (state.audioPositionMs.toFloat() / state.audioDurationMs.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.54f)
                        .testTag("home_music_player_card")
                        .neuRaised(
                            base = playerBg,
                            isDark = colors.isDark,
                            depth = tokens.shadowDepth,
                            corner = 20.dp,
                            offset = 5.5.dp,
                            blur = 12.dp,
                            shadowLight = colors.shadowLight,
                            shadowDark = colors.shadowDark,
                        )
                        .clip(playerShape),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            // Teardrop-leaf album badge matching reference music player
                            val leafShape = RoundedCornerShape(topStart = 16.dp, topEnd = 3.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(leafShape)
                                    .background(playerInk.copy(alpha = 0.14f))
                                    .border(1.dp, playerInk.copy(alpha = 0.25f), leafShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(bounded = true),
                                        onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Canvas(modifier = Modifier.size(16.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    // Music note icon
                                    drawCircle(playerInk, radius = 2.6.dp.toPx(), center = Offset(w * 0.30f, h * 0.76f))
                                    drawCircle(playerInk, radius = 2.6.dp.toPx(), center = Offset(w * 0.76f, h * 0.66f))
                                    drawLine(playerInk, Offset(w * 0.43f, h * 0.74f), Offset(w * 0.43f, h * 0.20f), 1.8.dp.toPx(), StrokeCap.Round)
                                    drawLine(playerInk, Offset(w * 0.89f, h * 0.64f), Offset(w * 0.89f, h * 0.12f), 1.8.dp.toPx(), StrokeCap.Round)
                                    drawLine(playerInk, Offset(w * 0.43f, h * 0.20f), Offset(w * 0.89f, h * 0.12f), 2.4.dp.toPx(), StrokeCap.Round)
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(0.dp),
                            ) {
                                Text(
                                    text = currentTrack?.title ?: "Play Music",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp,
                                    lineHeight = 13.sp,
                                    color = playerInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (currentTrack != null) {
                                        if (state.isAudioPlaying) "Playing…" else "Paused"
                                    } else {
                                        "Tap + to add"
                                    },
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 9.sp,
                                    lineHeight = 11.sp,
                                    color = playerInk.copy(alpha = 0.72f),
                                    maxLines = 1,
                                )
                            }

                            // Small + button to pick real audio tracks from device
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .testTag("home_music_add_button")
                                    .clip(CircleShape)
                                    .background(playerInk.copy(alpha = 0.12f))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(bounded = true),
                                        onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "+",
                                    fontFamily = DigitalFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    lineHeight = 14.sp,
                                    color = playerInk,
                                )
                            }
                        }

                        // Compact raised neumorphic transport controls (Prev / Play-Pause / Next)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MiniPlayerButton(
                                bg = playerBg,
                                tint = playerInk,
                                highlight = playerHighlight,
                                sizeDp = 24,
                                testTag = "home_music_prev",
                                onClick = {
                                    if (state.audioPlaylist.isEmpty()) {
                                        audioPickerLauncher.launch(arrayOf("audio/*"))
                                    } else {
                                        onSkipPrevTrack()
                                    }
                                },
                            ) {
                                Canvas(modifier = Modifier.size(10.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    val tri = Path().apply {
                                        moveTo(w * 0.85f, h * 0.15f)
                                        lineTo(w * 0.25f, h * 0.50f)
                                        lineTo(w * 0.85f, h * 0.85f)
                                        close()
                                    }
                                    drawPath(tri, playerInk)
                                    drawLine(playerInk, Offset(w * 0.18f, h * 0.18f), Offset(w * 0.18f, h * 0.82f), 1.6.dp.toPx(), StrokeCap.Round)
                                }
                            }

                            MiniPlayerButton(
                                bg = playerBg,
                                tint = playerInk,
                                highlight = playerHighlight,
                                sizeDp = 28,
                                testTag = "home_music_play_pause",
                                onClick = {
                                    if (state.audioPlaylist.isEmpty()) {
                                        audioPickerLauncher.launch(arrayOf("audio/*"))
                                    } else {
                                        onTogglePlayPause()
                                    }
                                },
                            ) {
                                Canvas(modifier = Modifier.size(12.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    if (state.isAudioPlaying) {
                                        drawRoundRect(playerInk, Offset(w * 0.20f, h * 0.15f), Size(w * 0.22f, h * 0.70f), CornerRadius(2f))
                                        drawRoundRect(playerInk, Offset(w * 0.58f, h * 0.15f), Size(w * 0.22f, h * 0.70f), CornerRadius(2f))
                                    } else {
                                        val tri = Path().apply {
                                            moveTo(w * 0.25f, h * 0.12f)
                                            lineTo(w * 0.86f, h * 0.50f)
                                            lineTo(w * 0.25f, h * 0.88f)
                                            close()
                                        }
                                        drawPath(tri, playerInk)
                                    }
                                }
                            }

                            MiniPlayerButton(
                                bg = playerBg,
                                tint = playerInk,
                                highlight = playerHighlight,
                                sizeDp = 24,
                                testTag = "home_music_next",
                                onClick = {
                                    if (state.audioPlaylist.isEmpty()) {
                                        audioPickerLauncher.launch(arrayOf("audio/*"))
                                    } else {
                                        onSkipNextTrack()
                                    }
                                },
                            ) {
                                Canvas(modifier = Modifier.size(10.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    val tri = Path().apply {
                                        moveTo(w * 0.15f, h * 0.15f)
                                        lineTo(w * 0.75f, h * 0.50f)
                                        lineTo(w * 0.15f, h * 0.85f)
                                        close()
                                    }
                                    drawPath(tri, playerInk)
                                    drawLine(playerInk, Offset(w * 0.82f, h * 0.18f), Offset(w * 0.82f, h * 0.82f), 1.6.dp.toPx(), StrokeCap.Round)
                                }
                            }
                        }

                        // Thin subtle playback progress bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .clip(RoundedCornerShape(50))
                                .background(playerInk.copy(alpha = 0.18f)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(fraction = progressFraction.coerceAtLeast(0.02f))
                                    .clip(RoundedCornerShape(50))
                                    .background(playerInk.copy(alpha = 0.80f)),
                            )
                        }
                    }
                }

                // 2) Live Watch Dialer Square Card (tap to change dial face)
                val activeWatchDial = remember(state.selectedWatchDialId) {
                    WatchDial.fromId(state.selectedWatchDialId)
                }
                val openWatchDialsCd = stringResource(R.string.cd_open_watch_dials)
                NoorCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.16f)
                        .testTag("home_analog_clock_card")
                        .semantics { contentDescription = openWatchDialsCd }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = { onNavigate(NoorScreen.WATCH_DIALS) },
                        ),
                    contentPadding = PaddingValues(10.dp),
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        WatchDialFace(
                            dial = activeWatchDial,
                            nowMillis = state.nowMillis,
                            timeZone = activeTimeZone,
                            isDark = colors.isDark,
                            customName = state.customDialName,
                            customTopLabel = state.customDialTopLabel,
                            customFontId = state.customDialFontId,
                            customImagePath = state.customDialImagePath,
                            customImageVersion = state.customDialImageVersion,
                            showBezelAndCrown = state.watchShowBezelCrown,
                            showGlassSheen = state.watchShowGlass,
                            showOverlayMarkers = state.watchShowMarkers,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                // 3) Compact Sleek Day / Night Soft UI Toggle Switch (centered capsule)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    DayNightToggleButton(
                        isDark = colors.isDark,
                        onToggle = onToggleDayNight,
                        modifier = Modifier
                            .fillMaxWidth(0.74f)
                            .height(50.dp),
                    )
                }

                // 4) Expanded Pale Blue Recessed Sehri / Iftar Pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.84f)
                        .testTag("home_hijri_card")
                        .neuRaised(
                            base = colors.cardColor,
                            isDark = colors.isDark,
                            depth = tokens.shadowDepth,
                            corner = 18.dp,
                            offset = 5.5.dp,
                            blur = 12.dp,
                            shadowLight = colors.shadowLight,
                            shadowDark = colors.shadowDark,
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .padding(5.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = { onNavigate(NoorScreen.RAMADAN) },
                        ),
                ) {
                    val sehriBadgeBg = colors.accColor.copy(alpha = if (colors.isDark) 0.28f else 0.14f)
                    val sehriBadgeRim = colors.accColor.copy(alpha = if (colors.isDark) 0.50f else 0.30f)
                    val iftarBadgeBg = colors.goldColor.copy(alpha = if (colors.isDark) 0.26f else 0.22f)
                    val iftarBadgeRim = colors.goldColor.copy(alpha = if (colors.isDark) 0.52f else 0.44f)
                    val iftarTimeColor = if (colors.isDark) {
                        colors.goldColor
                    } else {
                        lerp(colors.goldColor, colors.inkColor, 0.45f)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .neuInset(
                                base = palePillBg,
                                isDark = colors.isDark,
                                depth = tokens.shadowDepth,
                                corner = 14.dp,
                                offset = 4.dp,
                                blur = 8.dp,
                                shadowLight = colors.shadowLight,
                                shadowDark = colors.shadowDark,
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val urduLabelSize = 14.5.sp
                        val urduLabelStyle = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(1.5.dp, Alignment.CenterVertically),
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = "سحری",
                                    fontFamily = NastaliqFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = urduLabelSize,
                                    color = colors.accColor,
                                    style = urduLabelStyle,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.testTag("home_sehri_urdu_label"),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(sehriBadgeBg)
                                    .border(1.dp, sehriBadgeRim, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_sehri_art),
                                    contentDescription = stringResource(R.string.cd_sehri_icon),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Text(
                                text = "Sehri",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.5.sp,
                                lineHeight = 13.sp,
                                color = colors.inkColor,
                                maxLines = 1,
                            )
                            Text(
                                text = sehriTime,
                                fontFamily = DigitalFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                lineHeight = 14.sp,
                                letterSpacing = 0.sp,
                                color = colors.inkColor,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                maxLines = 1,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .width(1.dp)
                                .fillMaxHeight(0.74f)
                                .background(colors.inkColor.copy(alpha = 0.16f)),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(1.5.dp, Alignment.CenterVertically),
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = "افطار",
                                    fontFamily = NastaliqFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = urduLabelSize,
                                    color = iftarTimeColor,
                                    style = urduLabelStyle,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.testTag("home_iftar_urdu_label"),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(iftarBadgeBg)
                                    .border(1.dp, iftarBadgeRim, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_iftar_art),
                                    contentDescription = stringResource(R.string.cd_iftar_icon),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Text(
                                text = "Iftar",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.5.sp,
                                lineHeight = 13.sp,
                                color = colors.inkColor,
                                maxLines = 1,
                            )
                            Text(
                                text = iftarTime,
                                fontFamily = DigitalFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                lineHeight = 14.sp,
                                letterSpacing = 0.sp,
                                color = iftarTimeColor,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                maxLines = 1,
                            )
                        }
                    }
                }

                // 5) Live Tasbeeh Wave Pill
                NoorCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.57f)
                        .testTag("home_dhikr_pill")
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = { onNavigate(NoorScreen.TASBEEH) },
                        ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        // Overlapping dual-circle badge echoing reference pill
                        Box(modifier = Modifier.size(width = 40.dp, height = 28.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(colors.inkColor.copy(alpha = 0.85f))
                                    .align(Alignment.CenterStart),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = state.tasbeehCount.toString(),
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.5.sp,
                                    color = if (colors.isDark) colors.bgColor else Color.White,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(sageMeterColor)
                                    .border(1.5.dp, colors.cardColor, CircleShape)
                                    .align(Alignment.BottomEnd),
                            )
                        }

                        val activeDhikrTitle = remember(state.selectedDuroodId, state.selectedDhikr) {
                            com.example.data.DuroodShareefCollection.fromId(state.selectedDuroodId)?.title
                                ?: state.selectedDhikr.labelEn
                        }
                        Text(
                            text = activeDhikrTitle,
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = colors.mutColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp),
                        )

                        // Delicate waveform progress bars
                        val ratio = if (state.tasbeehTarget > 0) {
                            (state.tasbeehCount.toFloat() / state.tasbeehTarget.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val heights = listOf(10, 18, 12, 22, 16, 20, 11, 17, 10)
                            val activeBars = (ratio * heights.size).toInt()
                            heights.forEachIndexed { idx, h ->
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(h.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (idx < activeBars || (activeBars == 0 && idx % 3 == 0)) {
                                                sageMeterColor
                                            } else {
                                                sageMeterColor.copy(alpha = 0.35f)
                                            },
                                        ),
                                )
                            }
                        }
                    }
                }
            }
        }

        // BOTTOM FULL-WIDTH COMPACT 5-PRAYER STRIP (Fajr, Dhuhr, Asr, Maghrib, Isha)
        NoorCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_prayer_strip_card")
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = { onNavigate(NoorScreen.NAMAZ) },
                ),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
        ) {
            if (prayers != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    prayers.forEachIndexed { idx, prayer ->
                        val isNext = idx == nextPrayer?.index
                        val tileShape = RoundedCornerShape(12.dp)
                        val tint = if (isNext) colors.accColor else colors.inkColor
                        val subTint = if (isNext) colors.accColor else colors.mutColor
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(tileShape)
                                .background(
                                    if (isNext) {
                                        colors.accColor.copy(alpha = if (colors.isDark) 0.24f else 0.14f)
                                    } else {
                                        colors.shadowDark.copy(alpha = if (colors.isDark) 0.22f else 0.06f)
                                    },
                                )
                                .border(
                                    width = if (isNext) 1.dp else 0.dp,
                                    color = if (isNext) colors.accColor.copy(alpha = 0.45f) else Color.Transparent,
                                    shape = tileShape,
                                )
                                .padding(vertical = 7.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            PrayerWeatherIcon(
                                prayerIndex = idx,
                                tint = tint,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = prayer.nameEn,
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                color = subTint,
                                maxLines = 1,
                            )
                            val (pDigits, pPeriod) = IslamicCalculations.formatTime12HParts(prayer.timeMillis, activeTimeZone)
                            Text(
                                text = pDigits,
                                fontFamily = DigitalFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp,
                                lineHeight = 13.sp,
                                letterSpacing = 0.1.sp,
                                color = tint,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                maxLines = 1,
                            )
                            if (pPeriod.isNotEmpty()) {
                                Text(
                                    text = pPeriod,
                                    fontFamily = DigitalFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.sp,
                                    lineHeight = 9.sp,
                                    color = subTint,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Launcher widgets kept intact below the Image 1 Home bento layout
        if (launcherSettings.islamicGreeting) IslamicGreetingCard()
        if (launcherSettings.quickAccess) QuickAccessRow()
        ZikrCounterCard(
            count = launcherSettings.zikrCount,
            onIncrement = { launcherSettings.incrementZikr() },
            onReset = { launcherSettings.resetZikr() },
        )
        }
    }
}

@Composable
private fun VerticalCapsuleMeter(
    percent: Int,
    fillColor: Color,
    labelTop: String,
    labelSub: String,
    isBattery: Boolean,
    isCharging: Boolean,
    modifier: Modifier = Modifier,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val shape = RoundedCornerShape(22.dp)
    val clampedFraction = (percent / 100f).coerceIn(0.06f, 1f)
    val labelOnFill = clampedFraction >= 0.42f
    val fillIsBright = (0.2126f * fillColor.red + 0.7152f * fillColor.green + 0.0722f * fillColor.blue) > 0.56f
    val labelPrimaryColor = if (labelOnFill) {
        if (fillIsBright) {
            if (colors.isDark) colors.bgColor else colors.inkColor
        } else {
            Color.White
        }
    } else {
        colors.inkColor
    }
    val labelSecondaryColor = if (labelOnFill) {
        labelPrimaryColor.copy(alpha = 0.88f)
    } else {
        colors.mutColor
    }

    Box(
        modifier = modifier
            .neuRaised(
                base = colors.cardColor,
                isDark = colors.isDark,
                depth = tokens.shadowDepth,
                corner = 22.dp,
                offset = 5.5.dp,
                blur = 12.dp,
                shadowLight = colors.shadowLight,
                shadowDark = colors.shadowDark,
            )
            .clip(shape)
            .padding(5.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .neuInset(
                    base = lerp(colors.bgColor, colors.shadowDark, if (colors.isDark) 0.28f else 0.08f),
                    isDark = colors.isDark,
                    depth = tokens.shadowDepth,
                    corner = 17.dp,
                    offset = 4.5.dp,
                    blur = 9.dp,
                    shadowLight = colors.shadowLight,
                    shadowDark = colors.shadowDark,
                )
                .clip(RoundedCornerShape(17.dp)),
        ) {
            // Top Icon (Hourglass or Lightning Bolt — filled solid when charging)
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
                    .size(20.dp),
            ) {
                val w = size.width
                val h = size.height
                val stroke = 1.8.dp.toPx()
                if (!isBattery) {
                    drawLine(fillColor, Offset(w * 0.2f, h * 0.12f), Offset(w * 0.8f, h * 0.12f), stroke, cap = StrokeCap.Round)
                    drawLine(fillColor, Offset(w * 0.2f, h * 0.88f), Offset(w * 0.8f, h * 0.88f), stroke, cap = StrokeCap.Round)
                    val path = Path().apply {
                        moveTo(w * 0.26f, h * 0.12f)
                        lineTo(w * 0.74f, h * 0.12f)
                        lineTo(w * 0.50f, h * 0.50f)
                        lineTo(w * 0.74f, h * 0.88f)
                        lineTo(w * 0.26f, h * 0.88f)
                        lineTo(w * 0.50f, h * 0.50f)
                        close()
                    }
                    drawPath(path, fillColor, style = Stroke(stroke, join = StrokeJoin.Round))
                } else {
                    val bolt = Path().apply {
                        moveTo(w * 0.58f, h * 0.08f)
                        lineTo(w * 0.24f, h * 0.54f)
                        lineTo(w * 0.52f, h * 0.54f)
                        lineTo(w * 0.42f, h * 0.92f)
                        lineTo(w * 0.76f, h * 0.44f)
                        lineTo(w * 0.48f, h * 0.44f)
                        close()
                    }
                    if (isCharging) {
                        drawPath(bolt, fillColor)
                    } else {
                        drawPath(bolt, fillColor, style = Stroke(stroke, join = StrokeJoin.Round))
                    }
                }
            }

            // Rising rounded 3D cylindrical liquid fill from bottom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fraction = clampedFraction)
                    .align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to lerp(fillColor, Color.White, 0.22f),
                                0.35f to fillColor,
                                1.0f to lerp(fillColor, Color.Black, 0.12f),
                            ),
                        ),
                    )
                    .border(
                        width = 0.8.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                        ),
                        shape = RoundedCornerShape(16.dp),
                    ),
            )

            // Always-visible bold digital percentage + bilingual label
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp, start = 4.dp, end = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "$percent%",
                    fontFamily = DigitalFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    letterSpacing = 0.5.sp,
                    color = labelPrimaryColor,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    maxLines = 1,
                )
                Text(
                    text = labelTop,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.sp,
                    lineHeight = 11.sp,
                    color = labelSecondaryColor,
                    maxLines = 1,
                )
                Text(
                    text = labelSub,
                    fontFamily = NastaliqFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    lineHeight = 15.sp,
                    color = labelSecondaryColor,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun MiniPlayerButton(
    bg: Color,
    tint: Color,
    highlight: Color,
    sizeDp: Int,
    testTag: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .testTag(testTag)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, highlight, CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        icon()
    }
}

private data class BatteryStatus(
    val percent: Int,
    val isCharging: Boolean,
)

@Composable
private fun rememberBatteryStatus(context: Context, tickMillis: Long): BatteryStatus? {
    val lifecycleOwner = LocalLifecycleOwner.current

    fun queryLiveBattery(intent: Intent? = null): BatteryStatus? {
        val batteryIntent = intent ?: runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()

        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        // Prefer direct hardware fuel-gauge reading when available on real devices
        val bmCapacity = runCatching {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
            bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        }.getOrNull()?.takeIf { it in 0..100 }

        val intentPct = batteryIntent?.let { bi ->
            val level = bi.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = bi.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (level >= 0 && scale > 0) {
                ((level * 100f) / scale.toFloat()).roundToInt().coerceIn(0, 100)
            } else {
                null
            }
        }

        val resolvedPct = bmCapacity ?: intentPct ?: return null
        return BatteryStatus(percent = resolvedPct, isCharging = isCharging)
    }

    var batteryStatus by remember { mutableStateOf(queryLiveBattery()) }

    // Poll live hardware fuel gauge every 5 seconds without re-registering the receiver
    val pollBucket = tickMillis / 5_000L
    LaunchedEffect(pollBucket) {
        batteryStatus = queryLiveBattery()
    }

    DisposableEffect(context, lifecycleOwner) {
        batteryStatus = queryLiveBattery()
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                batteryStatus = queryLiveBattery(if (intent?.action == Intent.ACTION_BATTERY_CHANGED) intent else null)
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                batteryStatus = queryLiveBattery()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }
        val sticky = runCatching { context.registerReceiver(receiver, filter) }.getOrNull()
        if (sticky != null) {
            batteryStatus = queryLiveBattery(sticky)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    return batteryStatus
}
