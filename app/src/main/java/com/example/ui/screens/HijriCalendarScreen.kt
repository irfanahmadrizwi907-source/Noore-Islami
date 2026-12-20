package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LocalizedLabels
import com.example.data.NoorUiState
import com.example.domain.CalendarDayCell
import com.example.domain.CalendarEventType
import com.example.domain.IslamicCalculations
import com.example.domain.UrduCalendarData
import com.example.ui.components.NoorBackButton
import com.example.ui.components.NoorCard
import com.example.ui.components.NoorSegmentedControl
import com.example.ui.theme.DigitalFontFamily
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.ceil

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HijriCalendarScreen(
    state: NoorUiState,
    labels: LocalizedLabels,
    onBack: () -> Unit,
) {
    val colors = NoorThemeValues.colors
    val activeTimeZone = remember(state.timeZoneId) { TimeZone.getTimeZone(state.timeZoneId) }

    val todayCal = remember(state.nowMillis / 3_600_000L, state.timeZoneId) {
        Calendar.getInstance(activeTimeZone).apply { timeInMillis = state.nowMillis }
    }
    val todayYear = todayCal.get(Calendar.YEAR)
    val todayMonth = todayCal.get(Calendar.MONTH)
    val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)

    var displayYear by remember { mutableIntStateOf(todayYear) }
    var displayMonth by remember { mutableIntStateOf(todayMonth) } // 0..11
    var selectedDay by remember { mutableStateOf<Int?>(todayDay) }

    val isCurrentMonth = displayYear == todayYear && displayMonth == todayMonth

    LaunchedEffect(displayYear, displayMonth) {
        selectedDay = if (displayYear == todayYear && displayMonth == todayMonth) todayDay else 1
    }

    val (leadingEmpty, cells) = remember(
        displayYear,
        displayMonth,
        todayYear,
        todayMonth,
        todayDay,
        state.hijriAdjustment,
        state.timeZoneId,
    ) {
        IslamicCalculations.buildMonthCalendarFor(
            year = displayYear,
            monthZeroBased = displayMonth,
            todayYear = todayYear,
            todayMonthZeroBased = todayMonth,
            todayDay = todayDay,
            adjustmentDays = state.hijriAdjustment,
            timeZone = activeTimeZone,
        )
    }

    val hijriSpanLabel = remember(cells) {
        buildHijriSpanLabel(cells)
    }

    val gregorianHeaderEn = remember(displayYear, displayMonth, state.timeZoneId) {
        val c = Calendar.getInstance(activeTimeZone).apply {
            clear()
            set(displayYear, displayMonth, 1, 12, 0, 0)
        }
        SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).apply { timeZone = activeTimeZone }.format(c.timeInMillis)
    }
    val gregorianMonthUr = UrduCalendarData.URDU_GREGORIAN_MONTHS.getOrElse(displayMonth) { "" }

    val selectedCell = cells.firstOrNull { it.gregorianDay == selectedDay }
    val monthEvents = remember(cells) {
        cells.flatMap { cell ->
            cell.events.map { event -> cell to event }
        }
    }

    val sundayRed = if (colors.isDark) Color(0xFFFF7A7A) else Color(0xFFC62828)
    val fridayGreen = if (colors.isDark) Color(0xFF66D195) else Color(0xFF1B6B43)
    val festivalColor = if (colors.isDark) Color(0xFF6EE7B7) else Color(0xFF136F43)
    val chandRaatColor = if (colors.isDark) Color(0xFF7DD3FC) else Color(0xFF0277BD)
    val ursColor = if (colors.isDark) Color(0xFFE0B86A) else Color(0xFF9C6B1F)
    val nationalColor = if (colors.isDark) Color(0xFFFF9A8B) else Color(0xFFC2413B)

    fun eventColor(type: CalendarEventType): Color = when (type) {
        CalendarEventType.FESTIVAL -> festivalColor
        CalendarEventType.CHAND_RAAT -> chandRaatColor
        CalendarEventType.URS_WISAAL -> ursColor
        CalendarEventType.NATIONAL -> nationalColor
    }

    fun shiftMonth(delta: Int) {
        var total = displayYear * 12 + displayMonth + delta
        if (total < 2020 * 12) total = 2020 * 12
        if (total > 2035 * 12 + 11) total = 2035 * 12 + 11
        displayYear = total / 12
        displayMonth = total % 12
    }

    val weekHeaders = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
    val totalSlots = leadingEmpty + cells.size
    val rows = ceil(totalSlots / 7.0).toInt()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hijri_calendar_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NoorBackButton(label = labels.back, onClick = onBack)
            if (!isCurrentMonth) {
                Box(
                    modifier = Modifier
                        .testTag("calendar_today_button")
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(colors.accColor.copy(alpha = 0.14f))
                        .clickable {
                            displayYear = todayYear
                            displayMonth = todayMonth
                            selectedDay = todayDay
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Today",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = colors.accColor,
                    )
                }
            }
        }

        // Bilingual Urdu Calendar Header Card (Gregorian + dual Hijri month span)
        NoorCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = { shiftMonth(-1) },
                        modifier = Modifier.testTag("calendar_prev_month"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Previous month",
                            tint = colors.inkColor,
                            modifier = Modifier.size(26.dp),
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = hijriSpanLabel.ifBlank { labels.hijri },
                                fontFamily = NastaliqFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                lineHeight = 36.sp,
                                color = fridayGreen,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = gregorianHeaderEn.uppercase(Locale.ENGLISH),
                                fontFamily = DigitalFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = colors.inkColor,
                            )
                            Text(
                                text = "·",
                                fontWeight = FontWeight.Bold,
                                color = colors.mutColor,
                            )
                            Text(
                                text = gregorianMonthUr,
                                fontFamily = NastaliqFontFamily,
                                fontSize = 15.sp,
                                lineHeight = 24.sp,
                                color = colors.mutColor,
                            )
                        }
                        if (!state.locationName.isNullOrBlank()) {
                            Text(
                                text = state.locationName,
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = colors.mutColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    IconButton(
                        onClick = { shiftMonth(1) },
                        modifier = Modifier.testTag("calendar_next_month"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Next month",
                            tint = colors.inkColor,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }

                // Quick 2026 / 2027 Year Switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    NoorSegmentedControl(
                        options = listOf(2026 to "2026 · ۱۴۴۷-۴۸", 2027 to "2027 · ۱۴۴۸-۴۹"),
                        selected = if (displayYear == 2027) 2027 else 2026,
                        onSelect = { year ->
                            displayYear = year
                        },
                        testTagPrefix = "calendar_year",
                    )
                }
            }
        }

        // Calendar Grid Card
        NoorCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    weekHeaders.forEachIndexed { idx, day ->
                        val headerColor = when (idx) {
                            0 -> sundayRed
                            5 -> fridayGreen
                            else -> colors.mutColor
                        }
                        Text(
                            text = day,
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            color = headerColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        for (c in 0 until 7) {
                            val slotIndex = r * 7 + c
                            val dayIdx = slotIndex - leadingEmpty
                            if (dayIdx in cells.indices) {
                                val cell = cells[dayIdx]
                                val isSelected = cell.gregorianDay == selectedDay
                                val cellShape = RoundedCornerShape(12.dp)
                                val baseBg = when {
                                    cell.isToday -> Modifier.background(
                                        Brush.linearGradient(
                                            listOf(
                                                colors.accColor.copy(alpha = 0.22f),
                                                colors.accColor.copy(alpha = 0.10f),
                                            ),
                                        ),
                                        cellShape,
                                    )
                                    isSelected -> Modifier.background(
                                        colors.shadowDark.copy(alpha = 0.18f),
                                        cellShape,
                                    )
                                    else -> Modifier
                                }
                                val borderMod = if (isSelected) {
                                    Modifier.border(1.5.dp, colors.accColor, cellShape)
                                } else {
                                    Modifier
                                }
                                val dayTextColor = when {
                                    cell.isToday -> colors.accColor
                                    cell.dayOfWeek == Calendar.SUNDAY -> sundayRed
                                    cell.dayOfWeek == Calendar.FRIDAY -> fridayGreen
                                    else -> colors.inkColor
                                }
                                val dots = cell.events
                                    .map { eventColor(it.type) }
                                    .distinct()
                                    .take(3)

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 50.dp)
                                        .testTag("calendar_day_${cell.gregorianDay}")
                                        .clip(cellShape)
                                        .then(baseBg)
                                        .then(borderMod)
                                        .clickable { selectedDay = cell.gregorianDay }
                                        .padding(vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = cell.gregorianDay.toString(),
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = if (cell.isToday || isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = dayTextColor,
                                    )
                                    Text(
                                        text = cell.hijriDayUrdu,
                                        fontFamily = NastaliqFontFamily,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp,
                                        color = if (cell.hijriDay == 1) fridayGreen else colors.mutColor,
                                    )
                                    if (dots.isNotEmpty()) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            modifier = Modifier.padding(top = 1.dp),
                                        ) {
                                            dots.forEach { dotColor ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(dotColor),
                                                )
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Compact color legend
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    CalendarLegendItem(color = festivalColor, label = "Eid / Islamic")
                    CalendarLegendItem(color = chandRaatColor, label = "Chand Raat")
                    CalendarLegendItem(color = ursColor, label = "Urs / Wisaal")
                    CalendarLegendItem(color = nationalColor, label = "Holiday")
                }
            }
        }

        // Selected Day Summary Card
        selectedCell?.let { cell ->
            val selCal = remember(displayYear, displayMonth, cell.gregorianDay, state.timeZoneId) {
                Calendar.getInstance(activeTimeZone).apply {
                    clear()
                    set(displayYear, displayMonth, cell.gregorianDay, 12, 0, 0)
                }
            }
            NoorCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calendar_selected_day_card"),
                contentPadding = PaddingValues(14.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = IslamicCalculations.formatFullDate(selCal.timeInMillis, activeTimeZone),
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = colors.inkColor,
                            )
                            Text(
                                text = IslamicCalculations.formatWeekdayEn(selCal.timeInMillis, activeTimeZone),
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = colors.mutColor,
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = "${cell.hijriDayUrdu} ${cell.hijriMonthUrdu} ${cell.hijriYearUrdu}",
                                fontFamily = NastaliqFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                lineHeight = 30.sp,
                                color = fridayGreen,
                            )
                        }
                    }

                    if (cell.events.isNotEmpty()) {
                        cell.events.forEach { ev ->
                            val accent = eventColor(ev.type)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accent.copy(alpha = 0.12f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = ev.titleEn,
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = colors.inkColor,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = ev.titleUr,
                                        fontFamily = NastaliqFontFamily,
                                        fontSize = 13.sp,
                                        lineHeight = 22.sp,
                                        color = accent,
                                        textAlign = TextAlign.End,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Monthly Important Dates & Events Card
        if (monthEvents.isNotEmpty()) {
            NoorCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calendar_events_card"),
                contentPadding = PaddingValues(14.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (displayYear == 2026) "IMPORTANT DATES · 2026" else "KEY ISLAMIC DATES · $displayYear",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            letterSpacing = 1.2.sp,
                            color = colors.accColor,
                        )
                        Text(
                            text = "${monthEvents.size} events",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = colors.mutColor,
                        )
                    }

                    monthEvents.forEach { (cell, ev) ->
                        val accent = eventColor(ev.type)
                        val isHighlighted = cell.gregorianDay == selectedDay
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isHighlighted) accent.copy(alpha = 0.14f) else Color.Transparent,
                                )
                                .clickable { selectedDay = cell.gregorianDay }
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 40.dp, height = 40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accent.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = cell.gregorianDay.toString(),
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = accent,
                                        lineHeight = 14.sp,
                                    )
                                    Text(
                                        text = cell.hijriDayUrdu,
                                        fontFamily = NastaliqFontFamily,
                                        fontSize = 10.sp,
                                        lineHeight = 14.sp,
                                        color = colors.mutColor,
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp),
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = ev.titleUr,
                                        fontFamily = NastaliqFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        lineHeight = 24.sp,
                                        color = colors.inkColor,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                Text(
                                    text = "${ev.titleEn} · ${cell.hijriDay} ${cell.hijriMonthUrdu}",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = colors.mutColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = if (displayYear == 2026) {
                "2026 (1447–1448 AH) dates & events match your uploaded Urdu Islamic Calendar PDF. Switch to 2027 or adjust moon-sighting offset in More → Hijri adjustment."
            } else {
                stringResource(R.string.hijri_disclaimer)
            },
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = colors.mutColor,
        )
    }
}

@Composable
private fun CalendarLegendItem(
    color: Color,
    label: String,
) {
    val colors = NoorThemeValues.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = colors.mutColor,
        )
    }
}

private fun buildHijriSpanLabel(cells: List<CalendarDayCell>): String {
    if (cells.isEmpty()) return ""
    val first = cells.first()
    val last = cells.last()
    return when {
        first.hijriMonth == last.hijriMonth && first.hijriYear == last.hijriYear ->
            "${first.hijriMonthUrdu} ${first.hijriYearUrdu}"
        first.hijriYear == last.hijriYear ->
            "${first.hijriMonthUrdu} · ${last.hijriMonthUrdu} ${last.hijriYearUrdu}"
        else ->
            "${first.hijriMonthUrdu} ${first.hijriYearUrdu} · ${last.hijriMonthUrdu} ${last.hijriYearUrdu}"
    }
}
