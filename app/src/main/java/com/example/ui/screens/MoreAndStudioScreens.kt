package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.azaan.AzaanScheduler
import com.example.data.AppLanguage
import com.example.data.LocalizedLabels
import com.example.data.NoorScreen
import com.example.data.NoorUiState
import com.example.launcher.IconStyleSection
import com.example.launcher.LauncherSettings
import com.example.launcher.WallpaperSection
import com.example.reminder.DailyReminderCard
import com.example.ui.components.ColorPickerDialog
import com.example.ui.components.MulticolorPalettesCard
import com.example.ui.components.NoorBackButton
import com.example.ui.components.NoorButton
import com.example.ui.components.NoorCard
import com.example.ui.components.NoorDivider
import com.example.ui.components.NoorSlider
import com.example.ui.components.SoftUiThemesCard
import com.example.ui.components.neumorphicBevel
import com.example.ui.components.neumorphicInset
import com.example.ui.components.neumorphicOuter
import com.example.ui.components.neumorphicSurface3D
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
    onShowOnboarding: () -> Unit = {},
) {
    val colors = NoorThemeValues.colors
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var azaanEnabled by remember { mutableStateOf(AzaanScheduler.isEnabled(context)) }
    var sehriIftarEnabled by remember { mutableStateOf(AzaanScheduler.isSehriIftarEnabled(context)) }
    var canExactAlarm by remember { mutableStateOf(AzaanScheduler.canScheduleExactAlarms(context)) }
    var isDefaultHome by remember { mutableStateOf(isDefaultHomeApp(context)) }
    val launcherSettings = remember(context) { LauncherSettings(context) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canExactAlarm = AzaanScheduler.canScheduleExactAlarms(context)
                isDefaultHome = isDefaultHomeApp(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MoreToolTile(
                    icon = Icons.Rounded.Tune,
                    title = "Control Center",
                    subtitle = "Volume, flash & settings",
                    tint = colors.accColor,
                    onClick = { onNavigate(NoorScreen.CONTROL) },
                    testTag = "tile_control_center",
                    modifier = Modifier.weight(1f),
                )
                MoreToolTile(
                    icon = Icons.Rounded.NotificationsActive,
                    title = "Alerts & Azaan",
                    subtitle = "Alarms & prayer schedule",
                    tint = colors.goldColor,
                    onClick = { onNavigate(NoorScreen.ALERTS) },
                    testTag = "tile_alerts_azaan",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Daily Reminder Card (live Firebase Firestore sync)
        DailyReminderCard(
            modifier = Modifier.testTag("home_daily_reminder_card"),
        )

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
                                        .neumorphicOuter(
                                            cornerRadius = 999.dp,
                                            shadowDark = colors.shadowDark,
                                            shadowLight = colors.shadowLight,
                                            elevationDp = 3.5.dp,
                                            shadowDepth = 0.9f,
                                        )
                                        .border(
                                            width = if (isActive) 2.5.dp else 1.2.dp,
                                            color = if (isActive) colors.accColor else colors.rimHighlightColor,
                                            shape = CircleShape,
                                        )
                                        .padding(if (isActive) 3.dp else 0.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    preset.colors.caColor,
                                                    preset.colors.cbColor,
                                                    preset.colors.accColor,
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
                            canExactAlarm = AzaanScheduler.canScheduleExactAlarms(context)
                        },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    )
                }

                NoorDivider()

                // Sehri ki Niyat & Iftar ki Dua Voice Alerts (45 sec before Fajr/Maghrib)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = "Sehri & Iftar Alerts",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = colors.inkColor,
                        )
                        Text(
                            text = "Niyat & Dua audio 45 sec before",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = colors.mutColor,
                        )
                    }
                    NoorButton(
                        text = if (sehriIftarEnabled) "On" else "Off",
                        active = sehriIftarEnabled,
                        testTag = "sehri_iftar_alarm_toggle",
                        onClick = {
                            val next = !sehriIftarEnabled
                            sehriIftarEnabled = next
                            AzaanScheduler.setSehriIftarEnabled(context, next)
                            canExactAlarm = AzaanScheduler.canScheduleExactAlarms(context)
                        },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    )
                }

                if ((azaanEnabled || sehriIftarEnabled) && !canExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Allow exact alarms for on-time Azaan",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            color = colors.goldColor,
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                        )
                        NoorButton(
                            text = "Allow",
                            testTag = "azaan_exact_alarm_allow",
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        },
                                    )
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }

                NoorDivider()

                // Default Launcher status / button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isDefaultHome) {
                        Text(
                            text = "Ye app default home hai",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = colors.accColor,
                            modifier = Modifier.testTag("default_home_status_text"),
                        )
                    } else {
                        NoorButton(
                            text = "Default launcher set karein",
                            testTag = "set_default_launcher_button",
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_HOME_SETTINGS).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        },
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                }

                NoorDivider()

                // Launcher Home & Drawer Switches
                LauncherToggleRow(
                    title = "Islamic greeting",
                    checked = launcherSettings.islamicGreeting,
                    testTag = "switch_islamic_greeting",
                    onCheckedChange = { launcherSettings.setIslamicGreeting(it) },
                )
                LauncherToggleRow(
                    title = "Show app labels",
                    checked = launcherSettings.showAppLabels,
                    testTag = "switch_show_app_labels",
                    onCheckedChange = { launcherSettings.setShowAppLabels(it) },
                )
                LauncherToggleRow(
                    title = "Quick access",
                    checked = launcherSettings.quickAccess,
                    testTag = "switch_quick_access",
                    onCheckedChange = { launcherSettings.setQuickAccess(it) },
                )

                NoorDivider()

                NoorButton(
                    text = "Onboarding dobara dikhayein",
                    testTag = "replay_onboarding_button",
                    onClick = {
                        LauncherSettings.setOnboardingDone(context, false)
                        onShowOnboarding()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                )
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

        // 10 Islamic 3D Soft UI Themes (Light & Dark Mode)
        SoftUiThemesCard(
            activeColors = state.colors,
            onApplyPreset = onApplyPreset,
        )

        // 6 code-drawn Islamic wallpapers matched to current theme preset
        WallpaperSection()

        // Icon shape, size slider (40dp–64dp), and monochrome tint settings
        IconStyleSection()

        // NOOR-E-ISLAM Info folder card (replaces old inline developer footer)
        NoorCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("open_noor_info_card")
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = { onNavigate(NoorScreen.INFO) },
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
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = colors.accColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "NOOR-E-ISLAM Info",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = colors.inkColor,
                        )
                        Text(
                            text = "About, Vision, Developer & Instagram",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = colors.mutColor,
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Open NOOR-E-ISLAM Info",
                    tint = colors.mutColor,
                )
            }
        }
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
                        val chipShape = RoundedCornerShape(99.dp)
                        val chipSurface = if (isActive) {
                            Modifier
                                .clip(chipShape)
                                .neumorphicInset(
                                    cornerRadius = 99.dp,
                                    baseColor = colors.accColor.copy(alpha = if (colors.isDark) 0.24f else 0.14f),
                                    shadowDark = colors.shadowDark,
                                    shadowLight = colors.shadowLight,
                                    depthDp = 2.8.dp,
                                )
                                .border(1.4.dp, colors.accColor, chipShape)
                        } else {
                            Modifier
                                .neumorphicOuter(
                                    cornerRadius = 99.dp,
                                    shadowDark = colors.shadowDark,
                                    shadowLight = colors.shadowLight,
                                    elevationDp = 3.2.dp,
                                    shadowDepth = 0.85f,
                                )
                                .clip(chipShape)
                                .neumorphicSurface3D(
                                    baseColor = colors.cardColor,
                                    lightTint = colors.convexLightTint,
                                    darkTint = colors.convexDarkTint,
                                    cornerRadius = 99.dp,
                                )
                                .neumorphicBevel(
                                    cornerRadius = 99.dp,
                                    highlightColor = colors.rimHighlightColor,
                                    shadowColor = colors.rimShadowColor,
                                    strokeWidth = 0.9.dp,
                                )
                        }
                        Row(
                            modifier = Modifier
                                .testTag("preset_${preset.name.lowercase().replace(" ", "_")}")
                                .minimumInteractiveComponentSize()
                                .then(chipSurface)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = true),
                                    onClick = { onApplyPreset(preset) },
                                )
                                .padding(start = 7.dp, end = 12.dp, top = 7.dp, bottom = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                preset.colors.caColor,
                                                preset.colors.cbColor,
                                                preset.colors.accColor,
                                            ),
                                        ),
                                    )
                                    .border(1.dp, colors.rimHighlightColor, CircleShape),
                            )
                            Text(
                                text = preset.name,
                                fontFamily = NunitoFontFamily,
                                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Bold,
                                fontSize = 12.sp,
                                color = colors.inkColor,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // 10 Islamic 3D Soft UI Themes (Light & Dark Mode)
        SoftUiThemesCard(
            activeColors = state.colors,
            onApplyPreset = onApplyPreset,
        )

        // Multicolor Soft UI Palettes (all 7 palettes / 30 swatches & gradient orbs)
        MulticolorPalettesCard(
            currentColorsHex = { key -> state.colors.valueOf(key) },
            onApplySwatch = { slotKey, hex -> onUpdateColorSlot(slotKey, hex) },
            onApplyGradient = { startHex, endHex ->
                onUpdateColorSlot("ca", startHex)
                onUpdateColorSlot("cb", endHex)
            },
        )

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

private fun isDefaultHomeApp(context: Context): Boolean = runCatching {
    val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.packageManager.resolveActivity(
            homeIntent,
            PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
        )
    } else {
        @Suppress("DEPRECATION")
        context.packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
    }
    resolveInfo?.activityInfo?.packageName == context.packageName
}.getOrDefault(false)

@Composable
private fun LauncherToggleRow(
    title: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = NoorThemeValues.tokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = colors.inkColor,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.cardColor,
                checkedTrackColor = colors.accColor,
                uncheckedThumbColor = colors.mutColor,
                uncheckedTrackColor = colors.bgColor,
                uncheckedBorderColor = colors.dividerColor,
            ),
        )
    }
}
