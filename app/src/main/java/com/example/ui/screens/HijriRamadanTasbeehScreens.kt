package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DhikrPreset
import com.example.data.DuroodShareefCollection
import com.example.data.LocalizedLabels
import com.example.data.NoorUiState
import com.example.data.TasbeehCounterModel
import com.example.data.TasbeehModelFamily
import com.example.domain.IslamicCalculations
import com.example.ui.components.DuroodShareefFolderCard
import com.example.ui.components.DuroodReminderCard
import com.example.ui.components.NoorBackButton
import com.example.ui.components.NoorButton
import com.example.ui.components.NoorCard
import com.example.ui.components.NoorSegmentedControl
import com.example.ui.components.TasbeehCounter3D
import com.example.ui.components.copyArabicToClipboard
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import java.util.TimeZone
import kotlinx.coroutines.delay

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

    val sehriCardBg = if (colors.isDark) Color(0xFF1A2E25) else Color(0xFFEFF4EC)
    val sehriInk = if (colors.isDark) Color(0xFF9EE3BE) else Color(0xFF3E634D)
    val sehriTitleInk = if (colors.isDark) Color(0xFFE8F5ED) else Color(0xFF1A221C)
    val iftarCardBg = if (colors.isDark) Color(0xFF332619) else Color(0xFFF8EDE0)
    val iftarInk = if (colors.isDark) Color(0xFFF2CC8F) else Color(0xFFA07237)
    val iftarTitleInk = if (colors.isDark) Color(0xFFF8EFE2) else Color(0xFF282014)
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
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(sehriInk.copy(alpha = 0.14f))
                            .border(1.dp, sehriInk.copy(alpha = 0.28f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(id = com.example.R.drawable.ic_sehri_art),
                            contentDescription = stringResource(com.example.R.string.cd_sehri_icon),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(37.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "SEHRI",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.5.sp,
                        letterSpacing = 0.8.sp,
                        color = sehriTitleInk,
                    )
                    Text(
                        text = IslamicCalculations.formatTimeHM(ramadan.sehriMillis, activeTimeZone),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = sehriInk,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1,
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
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(iftarInk.copy(alpha = 0.14f))
                            .border(1.dp, iftarInk.copy(alpha = 0.28f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(id = com.example.R.drawable.ic_iftar_art),
                            contentDescription = stringResource(com.example.R.string.cd_iftar_icon),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(37.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "IFTAR",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.5.sp,
                        letterSpacing = 0.8.sp,
                        color = iftarTitleInk,
                    )
                    Text(
                        text = IslamicCalculations.formatTimeHM(ramadan.iftarMillis, activeTimeZone),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = iftarInk,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1,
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
    onSelectDurood: (String) -> Unit,
    onSelectModel: (String) -> Unit,
) {
    val colors = NoorThemeValues.colors
    val context = LocalContext.current
    var showAllZikr by rememberSaveable { mutableStateOf(false) }
    var showCustomLimitDialog by rememberSaveable { mutableStateOf(false) }
    var copiedHeroArabic by remember { mutableStateOf(false) }
    LaunchedEffect(copiedHeroArabic) {
        if (copiedHeroArabic) {
            delay(1500L)
            copiedHeroArabic = false
        }
    }
    val activeDurood = remember(state.selectedDuroodId) {
        DuroodShareefCollection.fromId(state.selectedDuroodId)
    }
    val activeTitle = activeDurood?.let { "Durood #${it.number} · ${it.title}" } ?: state.selectedDhikr.labelEn
    val activeArabic = activeDurood?.arabic ?: state.selectedDhikr.arabic
    val activeTransliteration = activeDurood?.transliteration ?: state.selectedDhikr.transliteration
    val activeMeaning = activeDurood?.meaning ?: state.selectedDhikr.meaning

    val activeModel = remember(state.tasbeehModelId) {
        TasbeehCounterModel.fromId(state.tasbeehModelId)
    }
    val familyModels = remember(activeModel.family) {
        TasbeehCounterModel.byFamily(activeModel.family)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        NoorBackButton(label = labels.back, onClick = onBack)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (state.language.isRtl) labels.tasbeeh else "Tasbih & Zikr",
                fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                color = colors.inkColor,
            )

            Row(
                modifier = Modifier
                    .testTag("tasbeeh_all_zikr_toggle")
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.cardColor)
                    .border(
                        width = 1.dp,
                        color = colors.accColor.copy(alpha = if (showAllZikr) 0.55f else 0.25f),
                        shape = RoundedCornerShape(14.dp),
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true),
                        onClick = { showAllZikr = !showAllZikr },
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(
                        if (showAllZikr) R.string.tasbeeh_all_zikr_hide else R.string.tasbeeh_all_zikr_show,
                    ),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = colors.accColor,
                )
                Icon(
                    imageVector = if (showAllZikr) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = stringResource(
                        if (showAllZikr) R.string.tasbeeh_all_zikr_hide else R.string.tasbeeh_all_zikr_show,
                    ),
                    tint = colors.accColor,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        // Scrollable horizontal selector strip across all 18 Zikr / Duas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DhikrPreset.entries.forEach { preset ->
                NoorButton(
                    text = preset.labelEn,
                    active = activeDurood == null && preset == state.selectedDhikr,
                    onClick = { onSelectDhikr(preset) },
                    testTag = "dhikr_${preset.name.lowercase()}",
                )
            }
        }

        // Expandable full list of all 18 Zikrs with crisp Quranic Arabic script
        AnimatedVisibility(visible = showAllZikr) {
            NoorCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tasbeeh_all_zikr_card"),
                contentPadding = PaddingValues(12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DhikrPreset.entries.forEachIndexed { index, preset ->
                        val isSelected = activeDurood == null && preset == state.selectedDhikr
                        val rowShape = RoundedCornerShape(14.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("zikr_list_item_${preset.name.lowercase()}")
                                .minimumInteractiveComponentSize()
                                .clip(rowShape)
                                .background(
                                    if (isSelected) {
                                        colors.accColor.copy(alpha = if (colors.isDark) 0.18f else 0.11f)
                                    } else {
                                        colors.bgColor.copy(alpha = 0.45f)
                                    },
                                )
                                .border(
                                    width = if (isSelected) 1.2.dp else 0.6.dp,
                                    color = if (isSelected) colors.accColor.copy(alpha = 0.5f) else colors.dividerColor,
                                    shape = rowShape,
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = true),
                                    onClick = { onSelectDhikr(preset) },
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) colors.accColor else colors.mutColor.copy(alpha = 0.20f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${index + 1}.",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    color = if (isSelected) Color.White else colors.inkColor,
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = preset.arabic,
                                        fontFamily = ArabicQuranFontFamily,
                                        fontSize = 17.sp,
                                        lineHeight = 29.sp,
                                        color = colors.inkColor,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                Text(
                                    text = "${preset.labelEn} · ${preset.transliteration}",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = if (isSelected) colors.accColor else colors.mutColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Durood Shareef Folder (all 35 Durood & Salam with search, filter, copy & count)
        DuroodShareefFolderCard(
            selectedDuroodId = state.selectedDuroodId,
            onSelectDurood = onSelectDurood,
        )

        // Durood Reminder Card (reference Durood reminder from attached HTML)
        DuroodReminderCard()

        // Selected Zikr / Durood Shareef Card with full harakat Arabic script and single Reset trigger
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
                    Column {
                        Text(
                            text = activeTitle,
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = colors.accColor,
                        )
                        Text(
                            text = "Target: ${state.tasbeehTarget}",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = colors.mutColor,
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .testTag("tasbeeh_copy_arabic_button")
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, colors.goldColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = true),
                                    onClick = {
                                        copyArabicToClipboard(context, activeArabic)
                                        copiedHeroArabic = true
                                    },
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (copiedHeroArabic) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                contentDescription = stringResource(R.string.durood_copy_arabic),
                                tint = colors.inkColor,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = stringResource(
                                    if (copiedHeroArabic) R.string.durood_copied else R.string.durood_copy_arabic,
                                ),
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = colors.inkColor,
                            )
                        }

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
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = activeArabic,
                        fontFamily = ArabicQuranFontFamily,
                        fontSize = 23.sp,
                        lineHeight = 40.sp,
                        color = colors.inkColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Text(
                    text = activeMeaning,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    color = colors.mutColor,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = activeTransliteration,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp,
                    color = colors.inkColor,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Interactive 3D Physical Tasbih Counter showing strictly the counter number on its LCD
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            TasbeehCounter3D(
                model = activeModel,
                count = state.tasbeehCount,
                target = state.tasbeehTarget,
                onIncrement = onIncrement,
                onReset = onReset,
            )
        }

        val isCustomTarget = state.tasbeehTarget !in setOf(33, 99, 100)
        val customChipLabel = if (isCustomTarget) {
            "${stringResource(R.string.tasbeeh_custom_limit_chip)} · ${state.tasbeehTarget}"
        } else {
            stringResource(R.string.tasbeeh_custom_limit_chip)
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        ) {
            NoorSegmentedControl(
                options = listOf(33 to "33", 99 to "99", 100 to "100"),
                selected = state.tasbeehTarget,
                onSelect = onSelectTarget,
                testTagPrefix = "tasbeeh_target",
            )
            NoorButton(
                text = customChipLabel,
                active = isCustomTarget,
                onClick = { showCustomLimitDialog = true },
                testTag = "tasbeeh_target_custom",
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            )
        }

        AnimatedVisibility(visible = showCustomLimitDialog) {
            CustomTasbeehLimitCard(
                currentTarget = state.tasbeehTarget,
                onDismiss = { showCustomLimitDialog = false },
                onConfirm = { customLimit ->
                    onSelectTarget(customLimit)
                    showCustomLimitDialog = false
                },
            )
        }

        // 3D Tasbih Counter Model & Color Finish Picker
        NoorCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tasbeeh_model_picker_card"),
            contentPadding = PaddingValues(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.tasbeeh_model_title),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = colors.inkColor,
                    )
                    Text(
                        text = activeModel.label,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = colors.accColor,
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TasbeehModelFamily.entries.forEach { family ->
                        NoorButton(
                            text = family.label,
                            active = family == activeModel.family,
                            onClick = {
                                if (family != activeModel.family) {
                                    TasbeehCounterModel.byFamily(family).firstOrNull()?.let { first ->
                                        onSelectModel(first.id)
                                    }
                                }
                            },
                            testTag = "tasbeeh_family_${family.name.lowercase()}",
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    familyModels.forEach { model ->
                        val isSelected = model.id == activeModel.id
                        Column(
                            modifier = Modifier
                                .testTag("tasbeeh_model_${model.id}")
                                .semantics { contentDescription = model.label }
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = true),
                                    onClick = { onSelectModel(model.id) },
                                )
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                lerp(model.primaryColor, Color.White, 0.22f),
                                                model.primaryColor,
                                                model.secondaryColor,
                                            ),
                                        ),
                                    )
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) colors.accColor else colors.dividerColor,
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = if (model.hasMarbleVeins) Color(0xFF2B2825) else Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Text(
                                text = model.label,
                                fontFamily = NunitoFontFamily,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontSize = 10.sp,
                                color = if (isSelected) colors.accColor else colors.mutColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomTasbeehLimitCard(
    currentTarget: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val colors = NoorThemeValues.colors
    var inputText by rememberSaveable(currentTarget) { mutableStateOf(currentTarget.toString()) }
    val parsed = inputText.toIntOrNull()
    val isValid = parsed != null && parsed in 1..99_999

    NoorCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tasbeeh_custom_limit_dialog"),
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.tasbeeh_custom_limit_title),
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = colors.inkColor,
            )

            Text(
                text = stringResource(R.string.tasbeeh_custom_limit_subtitle),
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = colors.mutColor,
            )

            OutlinedTextField(
                value = inputText,
                onValueChange = { raw ->
                    inputText = raw.filter { it.isDigit() }.take(5)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tasbeeh_custom_limit_input"),
                label = {
                    Text(
                        text = stringResource(R.string.tasbeeh_custom_limit_label),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                    )
                },
                placeholder = {
                    Text(
                        text = stringResource(R.string.tasbeeh_custom_limit_hint),
                        fontFamily = NunitoFontFamily,
                    )
                },
                singleLine = true,
                isError = inputText.isNotEmpty() && !isValid,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.inkColor,
                    unfocusedTextColor = colors.inkColor,
                    focusedBorderColor = colors.accColor,
                    unfocusedBorderColor = colors.dividerColor,
                    focusedLabelColor = colors.accColor,
                    unfocusedLabelColor = colors.mutColor,
                    cursorColor = colors.accColor,
                ),
            )

            if (inputText.isNotEmpty() && !isValid) {
                Text(
                    text = stringResource(R.string.tasbeeh_custom_limit_error),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Text(
                text = stringResource(R.string.tasbeeh_custom_limit_presets),
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp,
                color = colors.mutColor,
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(7, 11, 41, 70, 313, 500, 1000).forEach { preset ->
                    NoorButton(
                        text = preset.toString(),
                        active = parsed == preset,
                        onClick = { inputText = preset.toString() },
                        testTag = "tasbeeh_custom_preset_$preset",
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NoorButton(
                    text = stringResource(R.string.tasbeeh_custom_limit_cancel),
                    active = false,
                    onClick = onDismiss,
                    testTag = "tasbeeh_custom_limit_cancel",
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                )
                NoorButton(
                    text = stringResource(R.string.tasbeeh_custom_limit_set),
                    active = true,
                    onClick = {
                        val value = parsed?.takeIf { it in 1..99_999 }
                        if (value != null) {
                            onConfirm(value)
                        }
                    },
                    testTag = "tasbeeh_custom_limit_confirm",
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }
    }
}
