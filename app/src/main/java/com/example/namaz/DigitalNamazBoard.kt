package com.example.namaz

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.azaan.AzaanScheduler
import com.example.data.NoorUiState
import com.example.domain.IslamicCalculations
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.DigitalFontFamily
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NunitoFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.launch

// Authentic Glowing LED Mosque Board Palette
private val BOARD_BG_TOP = Color(0xFF030B18)
private val BOARD_BG_MID = Color(0xFF051326)
private val BOARD_BG_BOT = Color(0xFF020911)
private val PANEL_BG = Color(0xCC06162B)
private val FRAME_BLUE = Color(0xFF0099FF)
private val FRAME_CYAN = Color(0xFF00E5FF)
private val LED_CYAN = Color(0xFF18F0FF)
private val LED_GREEN = Color(0xFF28FF38)
private val LED_RED = Color(0xFFFF362B)
private val LED_ORANGE = Color(0xFFFF681A)
private val LED_MAGENTA = Color(0xFFFF2C96)
private val LED_GOLD = Color(0xFFFFC928)
private val LED_WHITE = Color(0xFFF2F8FF)

private val PRAYER_NAMES_EN = listOf("FAJR", "ZUHAR", "ASR", "MAGRIB", "ISHA'")
private val PRAYER_NAMES_UR = listOf("فجر", "ظہر", "عصر", "مغرب", "عشاء")

private data class BoardRow(
    val index: Int, // 0..4 for daily prayers, 5 for Jumu'ah
    val nameEn: String,
    val nameUr: String,
    val azanText: String,
    val jamaatText: String,
    val isActive: Boolean,
    val isCustomAzan: Boolean,
    val isCustomJamaat: Boolean,
    val isJumuah: Boolean = false,
)

private fun glowStyle(color: Color, blur: Float = 10f) = TextStyle(
    color = color,
    fontFeatureSettings = "tnum",
    shadow = Shadow(color = color.copy(alpha = 0.72f), offset = Offset.Zero, blurRadius = blur),
)

private fun format12NoSuffix(millis: Long?, tz: TimeZone): String {
    if (millis == null) return "--:--"
    val cal = Calendar.getInstance(tz).apply { timeInMillis = millis }
    val h12 = cal.get(Calendar.HOUR).let { if (it == 0) 12 else it }
    val m = cal.get(Calendar.MINUTE)
    return String.format(Locale.US, "%d:%02d", h12, m)
}

@Composable
fun DigitalNamazBoard(
    state: NoorUiState,
    activeTimeZone: TimeZone,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var config by remember { mutableStateOf(LedBoardStorage.load(context)) }
    var showFullSettings by remember { mutableStateOf(false) }
    var selectedPrayerToEdit by remember { mutableStateOf<Int?>(null) } // 0..4 daily, 5 Jumu'ah
    var showMasjidConnect by remember { mutableStateOf(false) }
    var connectedMasjidId by remember { mutableStateOf(LedBoardStorage.connectedMasjidId(context)) }
    var isConnectedMasjidOwner by remember { mutableStateOf(LedBoardStorage.isConnectedMasjidOwner(context)) }
    val connectScope = rememberCoroutineScope()
    val connectRepository = remember(context) { MasjidConnectRepository(context) }

    DisposableEffect(connectedMasjidId) {
        if (connectedMasjidId.isBlank()) return@DisposableEffect onDispose { }
        val registration = connectRepository.listen(connectedMasjidId, { cloudConfig ->
            config = cloudConfig
            LedBoardStorage.save(context, cloudConfig)
        }, { /* Keep the last locally cached board available if the network is unavailable. */ })
        onDispose { registration.remove() }
    }

    val now = state.nowMillis
    val prayers = state.todayPrayers

    val cal = remember(now / 1_000L, state.timeZoneId) {
        Calendar.getInstance(activeTimeZone).apply { timeInMillis = now }
    }
    val hour12 = cal.get(Calendar.HOUR).let { if (it == 0) 12 else it }
    val minuteStr = String.format(Locale.US, "%02d", cal.get(Calendar.MINUTE))
    val secondStr = String.format(Locale.US, "%02d", cal.get(Calendar.SECOND))
    val amPmStr = if (cal.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
    val weekdayShort = remember(now / 60_000L, state.timeZoneId) {
        SimpleDateFormat("EEE", Locale.US).apply { timeZone = activeTimeZone }.format(Date(now)).uppercase(Locale.US)
    }
    val dateDMY = remember(now / 60_000L, state.timeZoneId) {
        SimpleDateFormat("dd-MM-yyyy", Locale.US).apply { timeZone = activeTimeZone }.format(Date(now))
    }
    val monthName = remember(now / 60_000L, state.timeZoneId) {
        SimpleDateFormat("MMMM", Locale.US).apply { timeZone = activeTimeZone }.format(Date(now)).uppercase(Locale.US)
    }
    val isFriday = cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

    val hijri = remember(now / 60_000L, state.hijriAdjustment, state.timeZoneId) {
        IslamicCalculations.toHijri(now, state.hijriAdjustment, activeTimeZone)
    }
    val hijriShort = remember(hijri) {
        if (hijri != null) "${hijri.day} ${hijri.urduMonth.take(6)}" else amPmStr
    }

    // Effective Azan & Jama'at millis (custom override wins; otherwise auto calculated)
    val autoAzanMillisList = (0..4).map { prayers?.getOrNull(it)?.timeMillis }
    val effectiveAzanMillisList = (0..4).map { i ->
        val customRaw = config.customAzanTimes.getOrNull(i).orEmpty()
        if (customRaw.isNotBlank()) {
            LedBoardStorage.resolveTodayMillis(customRaw, now, activeTimeZone) ?: autoAzanMillisList[i]
        } else {
            autoAzanMillisList[i]
        }
    }
    val effectiveJamaatMillisList = (0..4).map { i ->
        val customRaw = config.customJamaatTimes.getOrNull(i).orEmpty()
        if (customRaw.isNotBlank()) {
            LedBoardStorage.resolveTodayMillis(customRaw, now, activeTimeZone)
                ?: effectiveAzanMillisList[i]?.plus(config.jamaatOffsetsMin[i] * 60_000L)
        } else {
            effectiveAzanMillisList[i]?.plus(config.jamaatOffsetsMin[i] * 60_000L)
        }
    }

    // Live next-prayer resolution using the EFFECTIVE (customized or auto) times
    val ongoingJamaatIdx = (0..4).firstOrNull { i ->
        val j = effectiveJamaatMillisList[i] ?: return@firstOrNull false
        now in j..(j + 10 * 60_000L)
    }
    val awaitingJamaatIdx = if (ongoingJamaatIdx == null) {
        (0..4).firstOrNull { i ->
            val a = effectiveAzanMillisList[i] ?: return@firstOrNull false
            val j = effectiveJamaatMillisList[i] ?: return@firstOrNull false
            now in a until j
        }
    } else null

    val nextUpcomingIdx = (0..4).firstOrNull { i ->
        val a = effectiveAzanMillisList[i] ?: return@firstOrNull false
        a > now
    }
    val nextAzanTargetMs = if (nextUpcomingIdx != null) {
        effectiveAzanMillisList[nextUpcomingIdx] ?: now
    } else {
        (effectiveAzanMillisList[0] ?: now) + 86_400_000L
    }

    val focusIdx = ongoingJamaatIdx ?: awaitingJamaatIdx ?: nextUpcomingIdx ?: 0
    val focusAzanTime = format12NoSuffix(effectiveAzanMillisList.getOrNull(focusIdx), activeTimeZone)
    val focusJamaatTime = format12NoSuffix(effectiveJamaatMillisList.getOrNull(focusIdx), activeTimeZone)
    val focusNameEn = PRAYER_NAMES_EN.getOrElse(focusIdx) { "FAJR" }

    val statusTitle: String
    val statusDetail: String
    val statusColor: Color
    when {
        ongoingJamaatIdx != null -> {
            val minsOver = ((now - (effectiveJamaatMillisList[ongoingJamaatIdx] ?: now)) / 60_000L).coerceAtLeast(0L)
            statusTitle = "Jamaat ON"
            statusDetail = "$minsOver Mins over"
            statusColor = LED_GREEN
        }
        awaitingJamaatIdx != null -> {
            val diffMs = ((effectiveJamaatMillisList[awaitingJamaatIdx] ?: now) - now).coerceAtLeast(0L)
            val minsLeft = (diffMs / 60_000L) + 1
            statusTitle = "Azan Done"
            statusDetail = "$minsLeft Min left"
            statusColor = LED_CYAN
        }
        else -> {
            statusTitle = "Next Azan"
            statusDetail = IslamicCalculations.formatCountdownHMS((nextAzanTargetMs - now).coerceAtLeast(0L))
            statusColor = LED_GREEN
        }
    }

    val rows = remember(
        effectiveAzanMillisList,
        effectiveJamaatMillisList,
        focusIdx,
        isFriday,
        config.customAzanTimes,
        config.customJamaatTimes,
        config.jumuahAzan,
        config.jumuahJamaat,
        state.timeZoneId,
    ) {
        (0..4).map { i ->
            BoardRow(
                index = i,
                nameEn = PRAYER_NAMES_EN[i],
                nameUr = PRAYER_NAMES_UR[i],
                azanText = format12NoSuffix(effectiveAzanMillisList[i], activeTimeZone),
                jamaatText = format12NoSuffix(effectiveJamaatMillisList[i], activeTimeZone),
                isActive = i == focusIdx,
                isCustomAzan = config.customAzanTimes.getOrNull(i).orEmpty().isNotBlank(),
                isCustomJamaat = config.customJamaatTimes.getOrNull(i).orEmpty().isNotBlank(),
            )
        } + BoardRow(
            index = 5,
            nameEn = "JUM'AH",
            nameUr = "جمعہ",
            azanText = LedBoardStorage.formatTo12H(config.jumuahAzan),
            jamaatText = LedBoardStorage.formatTo12H(config.jumuahJamaat),
            isActive = isFriday && focusIdx == 1,
            isCustomAzan = true,
            isCustomJamaat = true,
            isJumuah = true,
        )
    }

    val outerShape = RoundedCornerShape(22.dp)
    val innerShape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("digital_namaz_board")
            .clip(outerShape)
            .background(Brush.verticalGradient(listOf(BOARD_BG_TOP, BOARD_BG_MID, BOARD_BG_BOT)))
            .border(2.2.dp, Brush.horizontalGradient(listOf(FRAME_BLUE, FRAME_CYAN, LED_GREEN, FRAME_CYAN)), outerShape)
            .padding(4.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(innerShape)
                .border(1.4.dp, Brush.verticalGradient(listOf(LED_GREEN, FRAME_CYAN, LED_GREEN)), innerShape)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // 1) Top Banner: Green Dome | Golden Kalima | Kaaba Sharif
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                GreenDomeIcon(modifier = Modifier.size(46.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = "لَا إِلَٰهَ إِلَّا اللَّهُ مُحَمَّدٌ رَسُولُ اللَّهِ",
                        fontFamily = ArabicQuranFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 28.sp,
                        textAlign = TextAlign.Center,
                        style = glowStyle(LED_GOLD, 12f),
                        modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                    )
                }
                KaabaIcon(modifier = Modifier.size(46.dp))
            }

            // 2) Live Digital Clock / Jama'at / Date / Status Panels
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1.08f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LedPanel(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "TIME",
                                    fontFamily = DigitalFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    style = glowStyle(LED_GOLD, 6f),
                                )
                                Text(
                                    text = amPmStr,
                                    fontFamily = DigitalFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp,
                                    style = glowStyle(LED_CYAN, 6f),
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = "$hour12:$minuteStr",
                                    fontFamily = DigitalFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 31.sp,
                                    lineHeight = 32.sp,
                                    style = glowStyle(LED_CYAN, 14f),
                                    maxLines = 1,
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = secondStr,
                                    fontFamily = DigitalFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    lineHeight = 18.sp,
                                    style = glowStyle(LED_CYAN, 10f),
                                    modifier = Modifier.padding(bottom = 3.dp),
                                    maxLines = 1,
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = weekdayShort,
                                    fontFamily = DigitalFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    style = glowStyle(LED_MAGENTA, 9f),
                                    maxLines = 1,
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = hijriShort,
                                        fontFamily = NastaliqFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        lineHeight = 18.sp,
                                        style = glowStyle(LED_ORANGE, 8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    LedPanel(modifier = Modifier.fillMaxWidth().weight(1f)) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = "DATE",
                                fontFamily = DigitalFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.5.sp,
                                style = glowStyle(LED_GOLD, 6f),
                            )
                            Text(
                                text = dateDMY,
                                fontFamily = DigitalFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                lineHeight = 18.sp,
                                letterSpacing = 0.5.sp,
                                style = glowStyle(LED_RED, 10f),
                                maxLines = 1,
                            )
                            Text(
                                text = monthName,
                                fontFamily = DigitalFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                lineHeight = 14.sp,
                                letterSpacing = 1.sp,
                                style = glowStyle(LED_CYAN, 10f),
                                maxLines = 1,
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LedPanel(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "JAMA'AT",
                                    fontFamily = DigitalFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.5.sp,
                                    style = glowStyle(LED_GOLD, 6f),
                                )
                                Text(
                                    text = focusNameEn,
                                    fontFamily = DigitalFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    style = glowStyle(LED_CYAN, 8f),
                                )
                            }
                            Text(
                                text = focusJamaatTime,
                                fontFamily = DigitalFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 31.sp,
                                lineHeight = 32.sp,
                                style = glowStyle(LED_GREEN, 14f),
                                maxLines = 1,
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "AZAN",
                                    fontFamily = DigitalFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    style = glowStyle(LED_GOLD, 6f),
                                )
                                Text(
                                    text = focusAzanTime,
                                    fontFamily = DigitalFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    style = glowStyle(LED_CYAN, 9f),
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    LedPanel(modifier = Modifier.fillMaxWidth().weight(1f)) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "START",
                                    fontFamily = DigitalFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 8.5.sp,
                                    style = glowStyle(LED_GOLD, 5f),
                                )
                                Text(
                                    text = statusTitle,
                                    fontFamily = DigitalFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    style = glowStyle(statusColor, 9f),
                                    maxLines = 1,
                                )
                                Text(
                                    text = "END",
                                    fontFamily = DigitalFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 8.5.sp,
                                    style = glowStyle(LED_GOLD, 5f),
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = statusDetail,
                                fontFamily = DigitalFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                lineHeight = 20.sp,
                                style = glowStyle(statusColor, 12f),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // 3) Main 6-Row Live Azan / Jama'at Table (Tap ANY prayer row to customize its exact Azan & Jama'at!)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Tap row to edit",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 9.5.sp,
                        color = LED_CYAN.copy(alpha = 0.78f),
                        modifier = Modifier.weight(1.05f),
                    )
                    Text(
                        text = "Azan",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        color = LED_WHITE,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "Jama'at",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        color = LED_WHITE,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.weight(0.75f))
                }

                rows.forEach { row ->
                    val rowShape = RoundedCornerShape(10.dp)
                    val rowBorder = when {
                        row.isActive -> LED_GREEN
                        row.isJumuah -> FRAME_CYAN
                        else -> FRAME_BLUE.copy(alpha = 0.65f)
                    }
                    val rowBg = if (row.isActive) Color(0xFF0A2A22) else PANEL_BG
                    val labelColor = if (row.isJumuah) LED_WHITE else LED_GOLD
                    val jamaatColor = if (row.isJumuah) LED_ORANGE else LED_GREEN

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("masjid_row_${row.nameEn.lowercase().replace("'", "")}")
                            .clip(rowShape)
                            .background(rowBg)
                            .border(if (row.isActive) 1.5.dp else 1.dp, rowBorder, rowShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true, color = LED_GREEN),
                                onClick = { selectedPrayerToEdit = row.index },
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = row.nameEn,
                            fontFamily = DigitalFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            style = glowStyle(labelColor, 8f),
                            modifier = Modifier.weight(1.05f),
                            maxLines = 1,
                        )
                        Text(
                            text = row.azanText,
                            fontFamily = DigitalFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.5.sp,
                            textAlign = TextAlign.Center,
                            style = glowStyle(LED_RED, 11f),
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                        )
                        Text(
                            text = row.jamaatText,
                            fontFamily = DigitalFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.5.sp,
                            textAlign = TextAlign.Center,
                            style = glowStyle(jamaatColor, 11f),
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = row.nameUr,
                                fontFamily = NastaliqFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                lineHeight = 24.sp,
                                textAlign = TextAlign.End,
                                style = glowStyle(labelColor, 8f),
                                modifier = Modifier.weight(0.75f),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // 4) Glowing Quranic Ayah Banner
            LedPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = LED_GOLD.copy(alpha = 0.65f),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا",
                        fontFamily = ArabicQuranFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        lineHeight = 26.sp,
                        textAlign = TextAlign.Center,
                        style = glowStyle(LED_GOLD, 10f).copy(textDirection = TextDirection.Rtl),
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "بیشک نماز ایمان والوں پر مقررہ وقت میں فرض ہے",
                            fontFamily = NastaliqFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            lineHeight = 22.sp,
                            textAlign = TextAlign.Center,
                            style = glowStyle(LED_WHITE, 6f),
                        )
                    }
                }
            }

            // 5) Customizable Mosque Name Bar + "اپنی مسجد کا نام لکھیں" edit trigger
            val displayName = config.mosqueName.trim()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("masjid_name_edit_button")
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF04141D))
                    .border(1.2.dp, LED_GREEN.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true, color = LED_GREEN),
                        onClick = { showFullSettings = true },
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (displayName.isNotEmpty()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = displayName,
                            fontFamily = NastaliqFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            lineHeight = 36.sp,
                            textAlign = TextAlign.Center,
                            style = glowStyle(LED_GREEN, 14f),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit mosque name and prayer timetable",
                        tint = LED_GOLD,
                        modifier = Modifier.size(14.dp),
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "اپنی مسجد کا نام لکھیں",
                            fontFamily = NastaliqFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (displayName.isEmpty()) 17.sp else 12.sp,
                            lineHeight = if (displayName.isEmpty()) 30.sp else 20.sp,
                            style = glowStyle(if (displayName.isEmpty()) LED_GREEN else LED_GOLD, 10f),
                        )
                    }
                }
            }
        }
    }

    // Quick per-prayer editor when tapping any row on the LED board
    selectedPrayerToEdit?.let { idx ->
        SinglePrayerTimeDialog(
            prayerIndex = idx,
            config = config,
            autoAzanMillis = autoAzanMillisList.getOrNull(idx),
            activeTimeZone = activeTimeZone,
            onDismiss = { selectedPrayerToEdit = null },
            onSave = { updated ->
                config = updated
                LedBoardStorage.save(context, updated)
                runCatching { AzaanScheduler.rescheduleFromSaved(context) }
                if (connectedMasjidId.isNotBlank() && isConnectedMasjidOwner) {
                    connectScope.launch { runCatching { connectRepository.publish(connectedMasjidId, updated) } }
                }
                selectedPrayerToEdit = null
            },
        )
    }

    // Full Masjid Board Settings Dialog (Mosque name + all 6 prayers Azan & Jama'at)
    if (showFullSettings) {
        MasjidBoardSettingsDialog(
            initial = config,
            autoAzanMillisList = autoAzanMillisList,
            activeTimeZone = activeTimeZone,
            onDismiss = { showFullSettings = false },
            onConnect = { showFullSettings = false; showMasjidConnect = true },
            connectedMasjidId = connectedMasjidId,
            isConnectedMasjidOwner = isConnectedMasjidOwner,
            onSave = { updated ->
                config = updated
                LedBoardStorage.save(context, updated)
                runCatching { AzaanScheduler.rescheduleFromSaved(context) }
                if (connectedMasjidId.isNotBlank() && isConnectedMasjidOwner) {
                    connectScope.launch { runCatching { connectRepository.publish(connectedMasjidId, updated) } }
                }
                showFullSettings = false
            },
        )
    }

    if (showMasjidConnect) {
        MasjidConnectDialog(
            currentConfig = config,
            onDismiss = { showMasjidConnect = false },
            onConnected = { id, cloudConfig, owner ->
                connectedMasjidId = id
                isConnectedMasjidOwner = owner
                LedBoardStorage.saveConnection(context, id, owner)
                config = cloudConfig
                LedBoardStorage.save(context, cloudConfig)
                if (!owner) showMasjidConnect = false
            },
        )
    }
}

@Composable
private fun LedPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = FRAME_BLUE.copy(alpha = 0.72f),
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(PANEL_BG)
            .border(1.dp, borderColor, shape),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

private fun openTimePicker(
    context: android.content.Context,
    initialHour: Int,
    initialMinute: Int,
    onPicked: (String) -> Unit,
) {
    TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            onPicked(String.format(Locale.US, "%d:%02d", hourOfDay, minute))
        },
        initialHour,
        initialMinute,
        false,
    ).show()
}

@Composable
private fun SinglePrayerTimeDialog(
    prayerIndex: Int, // 0..4 daily, 5 Jumu'ah
    config: MasjidBoardConfig,
    autoAzanMillis: Long?,
    activeTimeZone: TimeZone,
    onDismiss: () -> Unit,
    onConnect: () -> Unit,
    connectedMasjidId: String,
    isConnectedMasjidOwner: Boolean,
    onSave: (MasjidBoardConfig) -> Unit,
) {
    val context = LocalContext.current
    val isJumuah = prayerIndex == 5
    val titleEn = if (isJumuah) "JUM'AH" else PRAYER_NAMES_EN[prayerIndex]
    val titleUr = if (isJumuah) "جمعہ" else PRAYER_NAMES_UR[prayerIndex]

    var azanRaw by remember {
        mutableStateOf(if (isJumuah) config.jumuahAzan else config.customAzanTimes.getOrNull(prayerIndex).orEmpty())
    }
    var jamaatRaw by remember {
        mutableStateOf(if (isJumuah) config.jumuahJamaat else config.customJamaatTimes.getOrNull(prayerIndex).orEmpty())
    }
    var offsetMin by remember {
        mutableStateOf(if (isJumuah) 0 else config.jamaatOffsetsMin.getOrElse(prayerIndex) { 15 })
    }

    val autoAzanLabel = format12NoSuffix(autoAzanMillis, activeTimeZone)
    val autoJamaatLabel = format12NoSuffix(autoAzanMillis?.plus(offsetMin * 60_000L), activeTimeZone)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("$titleEn Timetable", fontFamily = NunitoFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(titleUr, fontFamily = NastaliqFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Azan picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Azan Time", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        Text(
                            text = if (isJumuah) "Custom" else if (azanRaw.isBlank()) "Auto ($autoAzanLabel)" else "Custom",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = {
                                val (h, m) = LedBoardStorage.parseHourMinute(azanRaw)
                                    ?: LedBoardStorage.hourMinuteFromMillis(autoAzanMillis, activeTimeZone)
                                openTimePicker(context, h, m) { azanRaw = it }
                            },
                        ) {
                            Text(
                                text = if (azanRaw.isBlank()) autoAzanLabel else LedBoardStorage.formatTo12HWithPeriod(azanRaw),
                                fontFamily = DigitalFontFamily,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        if (!isJumuah && azanRaw.isNotBlank()) {
                            TextButton(onClick = { azanRaw = "" }) { Text("Auto", fontSize = 11.sp) }
                        }
                    }
                }

                // Jama'at picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Jama'at Time", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        Text(
                            text = if (isJumuah) "Custom" else if (jamaatRaw.isBlank()) "Auto (+${offsetMin}m)" else "Custom",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = {
                                val (h, m) = LedBoardStorage.parseHourMinute(jamaatRaw)
                                    ?: LedBoardStorage.hourMinuteFromMillis(
                                        autoAzanMillis?.plus(offsetMin * 60_000L),
                                        activeTimeZone,
                                    )
                                openTimePicker(context, h, m) { jamaatRaw = it }
                            },
                        ) {
                            Text(
                                text = if (jamaatRaw.isBlank()) autoJamaatLabel else LedBoardStorage.formatTo12HWithPeriod(jamaatRaw),
                                fontFamily = DigitalFontFamily,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        if (!isJumuah && jamaatRaw.isNotBlank()) {
                            TextButton(onClick = { jamaatRaw = "" }) { Text("Auto", fontSize = 11.sp) }
                        }
                    }
                }

                // Quick +min offset when Jama'at is in Auto mode
                if (!isJumuah && jamaatRaw.isBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Auto gap after Azan", fontFamily = NunitoFontFamily, fontSize = 12.5.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { offsetMin = (offsetMin - 1).coerceAtLeast(0) }) { Text("−", fontSize = 18.sp) }
                            Text("${offsetMin}m", fontFamily = DigitalFontFamily, fontWeight = FontWeight.Bold)
                            TextButton(onClick = { offsetMin = (offsetMin + 1).coerceAtMost(90) }) { Text("+", fontSize = 18.sp) }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (isJumuah) {
                        onSave(config.copy(jumuahAzan = azanRaw, jumuahJamaat = jamaatRaw))
                    } else {
                        val nextAzans = config.customAzanTimes.toMutableList().apply { this[prayerIndex] = azanRaw }
                        val nextJamaats = config.customJamaatTimes.toMutableList().apply { this[prayerIndex] = jamaatRaw }
                        val nextOffsets = config.jamaatOffsetsMin.toMutableList().apply { this[prayerIndex] = offsetMin }
                        onSave(
                            config.copy(
                                customAzanTimes = nextAzans,
                                customJamaatTimes = nextJamaats,
                                jamaatOffsetsMin = nextOffsets,
                            ),
                        )
                    }
                },
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun MasjidBoardSettingsDialog(
    initial: MasjidBoardConfig,
    autoAzanMillisList: List<Long?>,
    activeTimeZone: TimeZone,
    onDismiss: () -> Unit,
    onConnect: () -> Unit,
    connectedMasjidId: String,
    isConnectedMasjidOwner: Boolean,
    onSave: (MasjidBoardConfig) -> Unit,
) {
    val context = LocalContext.current
    var mosqueName by remember { mutableStateOf(initial.mosqueName) }
    var jumuahAzan by remember { mutableStateOf(initial.jumuahAzan) }
    var jumuahJamaat by remember { mutableStateOf(initial.jumuahJamaat) }
    val customAzans = remember { mutableStateListOf(*initial.customAzanTimes.toTypedArray()) }
    val customJamaats = remember { mutableStateListOf(*initial.customJamaatTimes.toTypedArray()) }
    val offsets = remember { mutableStateListOf(*initial.jamaatOffsetsMin.toTypedArray()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Masjid Board Settings",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                )
                TextButton(
                    onClick = {
                        for (i in 0..4) {
                            customAzans[i] = ""
                            customJamaats[i] = ""
                        }
                    },
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset all to live auto", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Auto", fontSize = 12.sp)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = mosqueName,
                    onValueChange = { mosqueName = it },
                    label = { Text("اپنی مسجد کا نام لکھیں") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("masjid_name_input"),
                )
                OutlinedButton(onClick = onConnect, modifier = Modifier.fillMaxWidth()) {
                    Text(if (connectedMasjidId.isBlank()) "Masjid Connect · Create / Join" else "Masjid Connect · ${if (isConnectedMasjidOwner) "Owner" else "Connected"}")
                }
                if (connectedMasjidId.isNotBlank()) {
                    Text("Masjid ID: $connectedMasjidId", fontSize = 11.sp)
                }
                Text(
                    text = "Tap any time to customize Azan & Jama'at",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                )

                for (i in 0..4) {
                    val autoA = autoAzanMillisList.getOrNull(i)
                    val aLabel = if (customAzans[i].isBlank()) {
                        "${format12NoSuffix(autoA, activeTimeZone)} Auto"
                    } else {
                        LedBoardStorage.formatTo12HWithPeriod(customAzans[i])
                    }
                    val jLabel = if (customJamaats[i].isBlank()) {
                        "${format12NoSuffix(autoA?.plus(offsets[i] * 60_000L), activeTimeZone)} (+${offsets[i]}m)"
                    } else {
                        LedBoardStorage.formatTo12HWithPeriod(customJamaats[i])
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${PRAYER_NAMES_EN[i]} · ${PRAYER_NAMES_UR[i]}",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val (h, m) = LedBoardStorage.parseHourMinute(customAzans[i])
                                        ?: LedBoardStorage.hourMinuteFromMillis(autoA, activeTimeZone)
                                    openTimePicker(context, h, m) { customAzans[i] = it }
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("A: $aLabel", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = {
                                    val (h, m) = LedBoardStorage.parseHourMinute(customJamaats[i])
                                        ?: LedBoardStorage.hourMinuteFromMillis(
                                            autoA?.plus(offsets[i] * 60_000L),
                                            activeTimeZone,
                                        )
                                    openTimePicker(context, h, m) { customJamaats[i] = it }
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("J: $jLabel", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    HorizontalDivider()
                }

                // Jumu'ah row
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "JUM'AH · جمعہ",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                val (h, m) = LedBoardStorage.parseHourMinute(jumuahAzan) ?: (12 to 45)
                                openTimePicker(context, h, m) { jumuahAzan = it }
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("A: ${LedBoardStorage.formatTo12HWithPeriod(jumuahAzan)}", fontSize = 11.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val (h, m) = LedBoardStorage.parseHourMinute(jumuahJamaat) ?: (13 to 30)
                                openTimePicker(context, h, m) { jumuahJamaat = it }
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("J: ${LedBoardStorage.formatTo12HWithPeriod(jumuahJamaat)}", fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        MasjidBoardConfig(
                            mosqueName = mosqueName,
                            jamaatOffsetsMin = offsets.toList(),
                            customAzanTimes = customAzans.toList(),
                            customJamaatTimes = customJamaats.toList(),
                            jumuahAzan = jumuahAzan,
                            jumuahJamaat = jumuahJamaat,
                        ),
                    )
                },
                modifier = Modifier.testTag("masjid_name_save_button"),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
