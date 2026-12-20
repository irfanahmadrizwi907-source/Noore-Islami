package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.azaan.AzaanScheduler
import com.example.data.AppLanguage
import com.example.data.LocalizedLabels
import com.example.data.NoorScreen
import com.example.data.NoorUiState
import com.example.ui.components.ColorPickerDialog
import com.example.ui.components.DeveloperCredit
import com.example.ui.components.NoorBackButton
import com.example.ui.components.NoorButton
import com.example.ui.components.NoorCard
import com.example.ui.components.NoorDivider
import com.example.ui.components.NoorSlider
import com.example.ui.theme.ColorSlotMeta
import com.example.ui.theme.ColorSlots
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorPreset
import com.example.ui.theme.NoorPresets
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.parseHexColor
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoreScreen(
    state: NoorUiState,
    labels: LocalizedLabels,
    onNavigate: (NoorScreen) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onAdjustHijri: (Int) -> Unit,
    onApplyPreset: (NoorPreset) -> Unit,
) {
    val colors = NoorThemeValues.colors
    val context = LocalContext.current
    var azaanEnabled by remember { mutableStateOf(AzaanScheduler.isEnabled(context)) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = labels.settings,
            fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = colors.inkColor,
        )

        // 2x2 Quick Tools Grid (moved cleanly from Home into More)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MoreToolTile(
                    icon = Icons.Rounded.CalendarMonth,
                    title = labels.hijri,
                    subtitle = "Islamic calendar",
                    tint = colors.accColor,
                    onClick = { onNavigate(NoorScreen.HIJRI) },
                    testTag = "tile_hijri",
                    modifier = Modifier.weight(1f),
                )
                MoreToolTile(
                    icon = Icons.Rounded.DarkMode,
                    title = labels.ramadan,
                    subtitle = "Sehri & Iftar",
                    tint = colors.goldColor,
                    onClick = { onNavigate(NoorScreen.RAMADAN) },
                    testTag = "tile_ramadan",
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MoreToolTile(
                    icon = Icons.Rounded.TouchApp,
                    title = labels.tasbeeh,
                    subtitle = "Prayer beads",
                    tint = colors.accColor,
                    onClick = { onNavigate(NoorScreen.TASBEEH) },
                    testTag = "tile_tasbeeh",
                    modifier = Modifier.weight(1f),
                )
                MoreToolTile(
                    icon = Icons.Rounded.AutoStories,
                    title = labels.islamicLibrary,
                    subtitle = "Duas & Hadith",
                    tint = colors.goldColor,
                    onClick = { onNavigate(NoorScreen.DUA) },
                    testTag = "tile_dua",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Daily Reminder Verse Card (moved from Home into More)
        NoorCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_daily_reminder_card"),
            contentPadding = PaddingValues(18.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = labels.dailyReminder,
                    fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    letterSpacing = if (state.language.isRtl) 0.sp else 1.8.sp,
                    color = colors.accColor,
                )
                Spacer(modifier = Modifier.height(6.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = stringResource(R.string.daily_reminder_arabic),
                        fontFamily = NastaliqFontFamily,
                        fontSize = 22.sp,
                        lineHeight = 42.sp,
                        color = colors.inkColor,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.daily_reminder_translation),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = colors.mutColor,
                )
            }
        }

        // Grouped Display & Settings Card (with inline circular Theme Preset color dots)
        NoorCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Inline Theme Preset Dots
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "App Theme Color",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.inkColor,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        NoorPresets.forEach { preset ->
                            val isActive = preset.colors.bg.equals(state.colors.bg, ignoreCase = true) &&
                                preset.colors.acc.equals(state.colors.acc, ignoreCase = true)
                            val dotTestTag = "more_preset_${preset.name.lowercase().replace(" ", "_")}"
                            Box(
                                modifier = Modifier
                                    .testTag(dotTestTag)
                                    .minimumInteractiveComponentSize()
                                    .semantics { contentDescription = preset.name }
                                    .clip(CircleShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(bounded = false, radius = 24.dp),
                                        onClick = { onApplyPreset(preset) },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .border(
                                            width = if (isActive) 2.5.dp else 1.dp,
                                            color = if (isActive) colors.accColor else colors.mutColor.copy(alpha = 0.25f),
                                            shape = CircleShape,
                                        )
                                        .padding(if (isActive) 3.dp else 0.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    preset.colors.caColor,
                                                    preset.colors.accColor,
                                                    preset.colors.bgColor,
                                                ),
                                            ),
                                        ),
                                )
                            }
                        }
                    }
                }

                NoorDivider()

                // Language selector
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = labels.language,
                        fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.inkColor,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            NoorButton(
                                text = lang.displayLabel,
                                active = lang == state.language,
                                onClick = { onSelectLanguage(lang) },
                                testTag = "more_lang_${lang.code}",
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                NoorDivider()

                // Volume slider
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = labels.volume,
                        fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.inkColor,
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    NoorSlider(
                        value = state.volume,
                        onValueChange = onVolumeChange,
                        valueRange = 0f..100f,
                        modifier = Modifier.width(150.dp),
                        testTag = "more_volume_slider",
                    )
                }

                NoorDivider()

                // Hijri adjustment stepper
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = labels.hijriAdjustment,
                        fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.inkColor,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NoorButton(
                            text = "−",
                            onClick = { onAdjustHijri(-1) },
                            testTag = "hijri_adj_minus",
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        )
                        Text(
                            text = "${if (state.hijriAdjustment > 0) "+" else ""}${state.hijriAdjustment} ${labels.dayUnit}",
                            fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = colors.inkColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                        NoorButton(
                            text = "+",
                            onClick = { onAdjustHijri(1) },
                            testTag = "hijri_adj_plus",
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        )
                    }
                }

                NoorDivider()

                // Azaan Alarm On/Off toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Azaan Alarm",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.inkColor,
                    )
                    NoorButton(
                        text = if (azaanEnabled) "On" else "Off",
                        active = azaanEnabled,
                        testTag = "azaan_alarm_toggle",
                        onClick = {
                            val next = !azaanEnabled
                            azaanEnabled = next
                            AzaanScheduler.setEnabled(context, next)
                        },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
            }
        }

        // Full Colour Studio link
        NoorCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("open_colour_studio_card")
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = { onNavigate(NoorScreen.STUDIO) },
                ),
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colors.accColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = colors.accColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = labels.colourStudio,
                            fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = colors.inkColor,
                        )
                        Text(
                            text = labels.colourStudioDesc,
                            fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = colors.mutColor,
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.cd_open_colour_studio),
                    tint = colors.mutColor,
                )
            }
        }

        DeveloperCredit()
    }
}

@Composable
private fun MoreToolTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val colors = NoorThemeValues.colors
    NoorCard(
        modifier = modifier
            .testTag(testTag)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick,
            ),
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = title,
                    fontFamily = if (title.any { it.code in 0x0600..0x06FF }) NastaliqFontFamily else NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = colors.inkColor,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = colors.mutColor,
                    maxLines = 1,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColourStudioScreen(
    state: NoorUiState,
    labels: LocalizedLabels,
    onBack: () -> Unit,
    onApplyPreset: (NoorPreset) -> Unit,
    onUpdateColorSlot: (String, String) -> Unit,
    onShadowDepthChange: (Float) -> Unit,
    onCornerRadiusChange: (Float) -> Unit,
    onResetTheme: () -> Unit,
) {
    val colors = NoorThemeValues.colors
    var editingSlot by remember { mutableStateOf<ColorSlotMeta?>(null) }

    editingSlot?.let { slot ->
        ColorPickerDialog(
            title = slot.labelEn,
            initialHex = state.colors.valueOf(slot.key),
            onDismiss = { editingSlot = null },
            onConfirm = { newHex ->
                onUpdateColorSlot(slot.key, newHex)
                editingSlot = null
            },
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        NoorBackButton(label = labels.back, onClick = onBack)

        Text(
            text = labels.colourStudio,
            fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = colors.inkColor,
        )

        // Presets card
        NoorCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = labels.presets,
                    fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = colors.inkColor,
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NoorPresets.forEach { preset ->
                        val isActive = preset.colors.bg.equals(state.colors.bg, ignoreCase = true) &&
                            preset.colors.acc.equals(state.colors.acc, ignoreCase = true)
                        NoorButton(
                            text = preset.name,
                            active = isActive,
                            onClick = { onApplyPreset(preset) },
                            testTag = "preset_${preset.name.lowercase().replace(" ", "_")}",
                        )
                    }
                }
            }
        }

        // Shadow & Corner controls
        NoorCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = labels.shadowDepth,
                            fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = colors.inkColor,
                        )
                        Text(
                            text = "${(state.shadowDepth * 100f).roundToInt()}%",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = colors.mutColor,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    NoorSlider(
                        value = state.shadowDepth,
                        onValueChange = onShadowDepthChange,
                        valueRange = 0.3f..1.8f,
                        modifier = Modifier.width(150.dp),
                        testTag = "shadow_depth_slider",
                    )
                }
                NoorDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = labels.cornerRoundness,
                            fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = colors.inkColor,
                        )
                        Text(
                            text = "${state.cornerRadiusDp.roundToInt()} dp",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = colors.mutColor,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    NoorSlider(
                        value = state.cornerRadiusDp,
                        onValueChange = onCornerRadiusChange,
                        valueRange = 12f..40f,
                        modifier = Modifier.width(150.dp),
                        testTag = "corner_roundness_slider",
                    )
                }
            }
        }

        // 12 editable color slots
        NoorCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ColorSlots.forEachIndexed { idx, slot ->
                    if (idx > 0) NoorDivider()
                    val currentHex = state.colors.valueOf(slot.key)
                    val swatchColor = parseHexColor(currentHex)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("color_slot_${slot.key}")
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                onClick = { editingSlot = slot },
                            )
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = slot.labelEn,
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = colors.inkColor,
                            )
                            Text(
                                text = slot.labelUr,
                                fontFamily = NastaliqFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 22.sp,
                                color = colors.mutColor,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(2.dp, colors.mutColor, CircleShape),
                        )
                    }
                }
            }
        }

        NoorButton(
            text = labels.resetAll,
            onClick = onResetTheme,
            testTag = "studio_reset_button",
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 12.dp),
        )
    }
}
