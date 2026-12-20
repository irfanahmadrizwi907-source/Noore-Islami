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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.LocationSource
import com.example.data.LocalizedLabels
import com.example.data.NoorScreen
import com.example.data.NoorUiState
import com.example.domain.IslamicCalculations
import com.example.domain.LiveLocationHelper
import com.example.ui.components.NoorCard
import com.example.ui.components.PrayerWeatherIcon
import com.example.ui.components.neumorphicOuter
import com.example.ui.theme.DefaultPillBackground
import com.example.ui.theme.DefaultPillText
import com.example.ui.theme.DigitalFontFamily
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Zero-scroll soft matte neumorphic bento Home screen featuring:
 * - Digital IST clock (12H/24H toggle) with combined English + Urdu date & weekday
 * - Compact warm-sand neumorphic Music Player (real local audio via document picker)
 * - Tall vertical capsule progress meters (Year remaining + live Battery / Day)
 * - Live Urdu Numeral Analog Clock dial in India IST
 * - Circular Next Prayer countdown ring with boxed digits
 * - Pastel quick tiles (Hijri calendar & Ramadan mode)
 * - Sehri/Iftar recessed pill & live Tasbeeh wave pill
 * - Compact 5-Prayer weather-icon strip
 */
@Composable
fun HomeScreen(
    state: NoorUiState,
    labels: LocalizedLabels,
    onNavigate: (NoorScreen) -> Unit,
    onToggleClockFormat: () -> Unit,
    onAddAudioTracks: (List<Uri>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipPrevTrack: () -> Unit,
    onSkipNextTrack: () -> Unit,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val context = LocalContext.current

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

    val (hourStr, minStr, amPmLabel) = remember(state.nowMillis / 1_000L, state.is24HourFormat, state.timeZoneId) {
        IslamicCalculations.formatClockParts(state.nowMillis, state.is24HourFormat, activeTimeZone)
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

    // Harmonized pastel accent palette matching soft matte neumorphic grid
    val roseMeterColor = if (colors.isDark) Color(0xFFB5727E) else Color(0xFFC98D96)
    val sageMeterColor = if (colors.isDark) Color(0xFF5D968A) else Color(0xFF7BA79B)
    val coralBannerColor = if (colors.isDark) Color(0xFF9C5E57) else Color(0xFFCB867B)
    val sandTileColor = if (colors.isDark) Color(0xFF8C7454) else Color(0xFFE7CEAD)
    val skyTileColor = if (colors.isDark) Color(0xFF4B687C) else Color(0xFF92ACC0)
    val palePillBg = if (colors.isDark) Color(0xFF1D3337) else Color(0xFFCADAE0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // MAIN 2-COLUMN NEUMORPHIC BENTO GRID
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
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
                            elevationDp = 6.dp,
                            shadowDepth = tokens.shadowDepth,
                        )
                        .clip(clockShape)
                        .background(
                            brush = Brush.linearGradient(listOf(colors.caColor, colors.cbColor)),
                            shape = clockShape,
                        )
                        .border(1.dp, colors.rimHighlightColor, clockShape)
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
                        // Crisp white rounded HH | MM readout with tap-to-toggle 12H / 24H option
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_clock_format_toggle")
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (colors.isDark) colors.bgColor.copy(alpha = 0.78f)
                                    else Color.White.copy(alpha = 0.92f),
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = true),
                                    onClick = onToggleClockFormat,
                                )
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    if (amPmLabel != null) {
                                        Text(
                                            text = amPmLabel,
                                            fontFamily = DigitalFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 9.5.sp,
                                            color = coralBannerColor,
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(colors.accColor.copy(alpha = if (colors.isDark) 0.30f else 0.16f))
                                            .padding(horizontal = 7.dp, vertical = 1.dp),
                                    ) {
                                        Text(
                                            text = if (state.is24HourFormat) "24H" else "12H",
                                            fontFamily = DigitalFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 8.5.sp,
                                            letterSpacing = 0.6.sp,
                                            color = colors.inkColor.copy(alpha = 0.85f),
                                        )
                                    }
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

                        // Combined English + Urdu Weekday pill
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(99.dp))
                                .background(DefaultPillBackground)
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = weekdayEn,
                                    fontFamily = DigitalFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    letterSpacing = 0.3.sp,
                                    color = DefaultPillText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "·",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    color = DefaultPillText.copy(alpha = 0.6f),
                                )
                                Text(
                                    text = weekdayUr,
                                    fontFamily = NastaliqFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp,
                                    color = DefaultPillText,
                                    maxLines = 1,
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
                            Canvas(modifier = Modifier.size(116.dp)) {
                                val strokePx = 7.dp.toPx()
                                val inset = strokePx / 2f
                                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                                // Outer subtle track
                                drawArc(
                                    color = colors.ringColor.copy(alpha = 0.6f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                                )
                                // Progress arc remaining
                                val sweep = 360f * (nextPrayer?.progressRemaining ?: 1f).coerceIn(0.05f, 1f)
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
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = nextPrayer?.entry?.nameEn ?: "—",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = colors.inkColor,
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (colors.isDark) colors.bgColor.copy(alpha = 0.72f)
                                            else Color.White.copy(alpha = 0.85f),
                                        )
                                        .border(0.8.dp, colors.dividerColor, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = nextPrayer?.let {
                                            IslamicCalculations.formatCountdownHMS(it.targetMillis - state.nowMillis)
                                        } ?: "--:--:--",
                                        fontFamily = DigitalFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        letterSpacing = 0.6.sp,
                                        color = colors.accColor,
                                        style = TextStyle(fontFeatureSettings = "tnum"),
                                        maxLines = 1,
                                    )
                                }
                                nextPrayer?.let {
                                    Text(
                                        text = it.entry.nameUr,
                                        fontFamily = NastaliqFontFamily,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp,
                                        color = colors.mutColor,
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
                // 1) Compact Warm-Sand Neumorphic Music Player (exact same size & slot as previous banner)
                val currentTrack = state.audioPlaylist.getOrNull(state.currentTrackIndex)
                val playerBg = if (colors.isDark) Color(0xFF473D2B) else Color(0xFFE7D3A3)
                val playerInk = if (colors.isDark) Color(0xFFF3E4C2) else Color(0xFF5D4D33)
                val playerHighlight = if (colors.isDark) Color(0x28FFFFFF) else Color(0x88FFF8E2)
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
                        .neumorphicOuter(
                            cornerRadius = 20.dp,
                            shadowDark = colors.shadowDark,
                            shadowLight = colors.shadowLight,
                            elevationDp = 5.dp,
                            shadowDepth = tokens.shadowDepth,
                        )
                        .clip(playerShape)
                        .background(playerBg, playerShape)
                        .border(1.dp, playerHighlight, playerShape),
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

                // 2) Live Urdu Numeral Analog Clock Square Card (India IST)
                NoorCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.16f)
                        .testTag("home_analog_clock_card")
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = { onNavigate(NoorScreen.NAMAZ) },
                        ),
                    contentPadding = PaddingValues(10.dp),
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        UrduAnalogClockDial(
                            nowMillis = state.nowMillis,
                            timeZone = activeTimeZone,
                            isDark = colors.isDark,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                // 3) Two Small Pastel Square Shortcut Tiles (Hijri & Ramadan)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.56f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PastelMiniTile(
                        bgColor = sandTileColor,
                        onClick = { onNavigate(NoorScreen.HIJRI) },
                        testTag = "home_quick_hijri",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    ) {
                        // Geometric 8-petal Islamic flower icon
                        Canvas(modifier = Modifier.size(34.dp)) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val petalColors = listOf(
                                Color(0xFF4F7D89),
                                Color(0xFFCB867B),
                                Color(0xFF7BA79B),
                                Color(0xFFD6A85C),
                                Color(0xFF5D768E),
                                Color(0xFFC98D96),
                            )
                            petalColors.forEachIndexed { idx, pColor ->
                                rotate(degrees = idx * 60f, pivot = center) {
                                    drawOval(
                                        color = pColor,
                                        topLeft = Offset(center.x - 4.dp.toPx(), center.y - 14.dp.toPx()),
                                        size = Size(8.dp.toPx(), 13.dp.toPx()),
                                    )
                                }
                            }
                            drawCircle(Color(0xFFFBF7EF), radius = 3.dp.toPx(), center = center)
                        }
                    }

                    PastelMiniTile(
                        bgColor = skyTileColor,
                        onClick = { onNavigate(NoorScreen.RAMADAN) },
                        testTag = "home_quick_ramadan",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    ) {
                        // Crescent & star badge icon
                        Canvas(modifier = Modifier.size(34.dp)) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            drawCircle(
                                color = Color(0xFFFBF7EF),
                                radius = 12.5.dp.toPx(),
                                center = Offset(cx, cy),
                            )
                            drawCircle(
                                color = skyTileColor,
                                radius = 10.dp.toPx(),
                                center = Offset(cx + 5.dp.toPx(), cy - 3.dp.toPx()),
                            )
                            drawCircle(
                                color = colors.goldColor,
                                radius = 3.dp.toPx(),
                                center = Offset(cx + 7.dp.toPx(), cy - 5.dp.toPx()),
                            )
                        }
                    }
                }

                // 4) Pale Blue Recessed Sehri / Iftar Pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.57f)
                        .testTag("home_hijri_card")
                        .neumorphicOuter(
                            cornerRadius = 18.dp,
                            shadowDark = colors.shadowDark,
                            shadowLight = colors.shadowLight,
                            elevationDp = 4.dp,
                            shadowDepth = tokens.shadowDepth,
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (colors.isDark) colors.cardColor else Color(0xFFF2EFE8))
                        .padding(5.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = { onNavigate(NoorScreen.RAMADAN) },
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palePillBg)
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Sehri",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                color = colors.mutColor,
                            )
                            Text(
                                text = sehriTime,
                                fontFamily = DigitalFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                letterSpacing = 0.5.sp,
                                color = colors.inkColor,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(26.dp)
                                .background(colors.inkColor.copy(alpha = 0.16f)),
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Iftar",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                color = colors.mutColor,
                            )
                            Text(
                                text = iftarTime,
                                fontFamily = DigitalFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                letterSpacing = 0.5.sp,
                                color = colors.goldColor,
                                style = TextStyle(fontFeatureSettings = "tnum"),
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
                            Text(
                                text = IslamicCalculations.formatTimeHM(prayer.timeMillis, activeTimeZone),
                                fontFamily = DigitalFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                letterSpacing = 0.4.sp,
                                color = tint,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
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
    val labelPrimaryColor = if (labelOnFill) Color.White else colors.inkColor
    val labelSecondaryColor = if (labelOnFill) Color.White.copy(alpha = 0.92f) else colors.mutColor

    Box(
        modifier = modifier
            .neumorphicOuter(
                cornerRadius = 22.dp,
                shadowDark = colors.shadowDark,
                shadowLight = colors.shadowLight,
                elevationDp = 5.dp,
                shadowDepth = tokens.shadowDepth,
            )
            .clip(shape)
            .background(if (colors.isDark) colors.cardColor else Color(0xFFF3F0EA), shape)
            .border(1.dp, colors.rimHighlightColor, shape)
            .padding(5.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(17.dp))
                .background(if (colors.isDark) colors.bgColor.copy(alpha = 0.6f) else Color(0xFFE9E5DD)),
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

            // Rising rounded liquid fill from bottom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fraction = clampedFraction)
                    .align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(16.dp))
                    .background(fillColor),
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

@Composable
private fun UrduAnalogClockDial(
    nowMillis: Long,
    timeZone: TimeZone,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val cal = remember(nowMillis / 1_000L, timeZone.id) {
        Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
    }
    val hour = cal.get(Calendar.HOUR)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)

    val dialFace = if (isDark) Color(0xFF1F2F31) else Color(0xFFFFFFFF)
    val rimColor = if (isDark) Color(0xFF33494B) else Color(0xFFE7E2D7)
    val handColor = if (isDark) Color(0xFFF3F0E8) else Color(0xFF161616)
    val numeralColor = if (isDark) Color(0xFFF5F2EA) else Color(0xFF141414)
    val tickColor = if (isDark) Color(0xFFB8C4C2) else Color(0xFF222222)
    val secondHandColor = Color(0xFFC62828)
    val brassPinColor = Color(0xFFC8A24D)

    val urduHours = remember {
        listOf("۱۲", "۱", "۲", "۳", "۴", "۵", "۶", "۷", "۸", "۹", "۱۰", "۱۱")
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        val dialSize = maxWidth.coerceAtMost(maxHeight)
        val numeralRadiusDp = dialSize * 0.34f

        // Dial background, 60 crisp minute ticks, tapered hands, red second hand & brass center cap
        Canvas(modifier = Modifier.size(dialSize)) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            drawCircle(color = dialFace, radius = radius, center = center)
            drawCircle(color = rimColor, radius = radius, center = center, style = Stroke(width = 1.5.dp.toPx()))

            // 60 fine minute ticks around the outer perimeter
            for (i in 0 until 60) {
                val isHourTick = i % 5 == 0
                val angle = (i * 6.0 - 90.0) * PI / 180.0
                val outerR = radius * 0.94f
                val innerR = radius * if (isHourTick) 0.855f else 0.89f
                val start = Offset(
                    center.x + (outerR * cos(angle)).toFloat(),
                    center.y + (outerR * sin(angle)).toFloat(),
                )
                val end = Offset(
                    center.x + (innerR * cos(angle)).toFloat(),
                    center.y + (innerR * sin(angle)).toFloat(),
                )
                drawLine(
                    color = if (isHourTick) tickColor else tickColor.copy(alpha = 0.65f),
                    start = start,
                    end = end,
                    strokeWidth = if (isHourTick) 1.4.dp.toPx() else 0.85.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }

        // 12 crisp Urdu numerals positioned around the dial face
        urduHours.forEachIndexed { idx, glyph ->
            val angleRad = (idx * 30.0 - 90.0) * PI / 180.0
            val ox = numeralRadiusDp * cos(angleRad).toFloat()
            val oy = numeralRadiusDp * sin(angleRad).toFloat()
            Text(
                text = glyph,
                fontFamily = NastaliqFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                lineHeight = 14.sp,
                color = numeralColor,
                modifier = Modifier.offset(x = ox, y = oy - 1.dp),
            )
        }

        // Hands drawn on top of numerals so they always stay clear & legible
        Canvas(modifier = Modifier.size(dialSize)) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Tapered Hour hand
            val hourAngle = (hour + minute / 60f) * 30f
            rotate(degrees = hourAngle, pivot = center) {
                val hPath = Path().apply {
                    moveTo(center.x, center.y - radius * 0.44f)
                    lineTo(center.x + 2.6.dp.toPx(), center.y - radius * 0.22f)
                    lineTo(center.x + 1.4.dp.toPx(), center.y + 3.dp.toPx())
                    lineTo(center.x - 1.4.dp.toPx(), center.y + 3.dp.toPx())
                    lineTo(center.x - 2.6.dp.toPx(), center.y - radius * 0.22f)
                    close()
                }
                drawPath(hPath, color = handColor)
            }

            // Tapered Minute hand
            val minuteAngle = (minute + second / 60f) * 6f
            rotate(degrees = minuteAngle, pivot = center) {
                val mPath = Path().apply {
                    moveTo(center.x, center.y - radius * 0.67f)
                    lineTo(center.x + 2.1.dp.toPx(), center.y - radius * 0.34f)
                    lineTo(center.x + 1.2.dp.toPx(), center.y + 3.dp.toPx())
                    lineTo(center.x - 1.2.dp.toPx(), center.y + 3.dp.toPx())
                    lineTo(center.x - 2.1.dp.toPx(), center.y - radius * 0.34f)
                    close()
                }
                drawPath(mPath, color = handColor)
            }

            // Crisp red Second hand with counterweight tail
            val secondAngle = second * 6f
            rotate(degrees = secondAngle, pivot = center) {
                drawLine(
                    color = secondHandColor,
                    start = Offset(center.x, center.y + radius * 0.16f),
                    end = Offset(center.x, center.y - radius * 0.74f),
                    strokeWidth = 1.2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            // Brass / gold center pin
            drawCircle(color = brassPinColor, radius = 3.8.dp.toPx(), center = center)
            drawCircle(color = handColor, radius = 1.5.dp.toPx(), center = center)
        }
    }
}

@Composable
private fun PastelMiniTile(
    bgColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .testTag(testTag)
            .neumorphicOuter(
                cornerRadius = 18.dp,
                shadowDark = colors.shadowDark,
                shadowLight = colors.shadowLight,
                elevationDp = 4.dp,
                shadowDepth = tokens.shadowDepth,
            )
            .clip(shape)
            .background(bgColor, shape)
            .border(1.dp, Color.White.copy(alpha = 0.25f), shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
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
