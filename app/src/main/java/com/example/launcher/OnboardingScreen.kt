package com.example.launcher

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.azaan.AzaanScheduler
import com.example.data.AppLanguage
import com.example.domain.LiveLocationHelper
import com.example.ui.components.NoorButton
import com.example.ui.components.NoorCard
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorColors
import com.example.ui.theme.NoorPreset
import com.example.ui.theme.NoorPresets
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily

/**
 * Full-screen 4-step first-run onboarding flow for Noor-e-Islam Launcher.
 * Step 1: Language (EN, UR, AR)
 * Step 2: Soft UI theme preset
 * Step 3: Permissions (Notifications, Location, Exact Alarm, optional Notification Access)
 * Step 4: Default home launcher setup
 */
@Composable
fun OnboardingScreen(
    currentLanguage: AppLanguage,
    activeColors: NoorColors,
    onSelectLanguage: (AppLanguage) -> Unit,
    onApplyPreset: (NoorPreset) -> Unit,
    onRequestNotifications: () -> Unit,
    onRequestLocation: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = NoorThemeValues.tokens.colors
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var step by remember { mutableIntStateOf(0) }
    var notifGranted by remember { mutableStateOf(hasNotificationPermission(context)) }
    var locationGranted by remember { mutableStateOf(LiveLocationHelper.hasLocationPermission(context)) }
    var exactAlarmGranted by remember { mutableStateOf(AzaanScheduler.canScheduleExactAlarms(context)) }
    var isDefaultHome by remember { mutableStateOf(isLauncherDefaultHome(context)) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notifGranted = hasNotificationPermission(context)
                locationGranted = LiveLocationHelper.hasLocationPermission(context)
                exactAlarmGranted = AzaanScheduler.canScheduleExactAlarms(context)
                isDefaultHome = isLauncherDefaultHome(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = step > 0) {
        step -= 1
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgColor)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("onboarding_screen"),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar: Progress dots + Skip button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(4) { idx ->
                        val active = idx == step
                        val passed = idx < step
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (active) 26.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        active -> colors.accColor
                                        passed -> colors.accColor.copy(alpha = 0.50f)
                                        else -> colors.mutColor.copy(alpha = 0.28f)
                                    },
                                ),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("onboarding_skip_button")
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = onFinish,
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Chhodein",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.mutColor,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main step content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "onboardingStep",
                    modifier = Modifier.fillMaxSize(),
                ) { currentStep ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        when (currentStep) {
                            0 -> OnboardingLanguageStep(
                                currentLanguage = currentLanguage,
                                onSelectLanguage = onSelectLanguage,
                            )
                            1 -> OnboardingPresetStep(
                                activeColors = activeColors,
                                onApplyPreset = onApplyPreset,
                            )
                            2 -> OnboardingPermissionsStep(
                                notifGranted = notifGranted,
                                locationGranted = locationGranted,
                                exactAlarmGranted = exactAlarmGranted,
                                onRequestNotifications = {
                                    onRequestNotifications()
                                    notifGranted = hasNotificationPermission(context)
                                },
                                onRequestLocation = {
                                    onRequestLocation()
                                    locationGranted = LiveLocationHelper.hasLocationPermission(context)
                                },
                                onOpenExactAlarm = { openExactAlarmPermissionSettings(context) },
                                onOpenNotificationAccess = { openNotificationAccessSettings(context) },
                            )
                            else -> OnboardingDefaultHomeStep(
                                isDefaultHome = isDefaultHome,
                                onOpenHomeSettings = {
                                    openSystemSettings(context, Settings.ACTION_HOME_SETTINGS)
                                },
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom action bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (step > 0) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.cardColor)
                            .border(1.dp, colors.dividerColor, RoundedCornerShape(16.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                onClick = { step -= 1 },
                            )
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Peechhe",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = colors.inkColor,
                        )
                    }
                }

                NoorButton(
                    text = if (step < 3) "Aage" else "Home par jayein",
                    onClick = {
                        if (step < 3) {
                            step += 1
                        } else {
                            onFinish()
                        }
                    },
                    testTag = "onboarding_next_button",
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 20.dp),
                )
            }
        }
    }
}

@Composable
private fun OnboardingLanguageStep(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
) {
    val colors = NoorThemeValues.tokens.colors
    val languages = listOf(
        Triple(AppLanguage.EN, "English", "Continue in English"),
        Triple(AppLanguage.UR, "اردو", "اردو میں استعمال کریں"),
        Triple(AppLanguage.AR, "العربية", "المتابعة باللغة العربية"),
    )

    StepHeader(
        badge = "Step 1 of 4",
        title = "Zabaan chunein",
        subtitle = "Noor-e-Islam ko apni pasandeeda zabaan mein set karein.",
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        languages.forEach { (lang, title, subtitle) ->
            val selected = currentLanguage == lang
            val shape = RoundedCornerShape(20.dp)
            NoorCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_lang_${lang.code}")
                    .then(
                        if (selected) {
                            Modifier.border(2.dp, colors.accColor, shape)
                        } else {
                            Modifier
                        },
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true),
                        onClick = { onSelectLanguage(lang) },
                    ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = title,
                            fontFamily = if (lang.isRtl) NastaliqFontFamily else NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (lang.isRtl) 22.sp else 18.sp,
                            color = if (selected) colors.accColor else colors.inkColor,
                        )
                        Text(
                            text = subtitle,
                            fontFamily = if (lang.isRtl) NastaliqFontFamily else NunitoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = colors.mutColor,
                        )
                    }
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Selected",
                            tint = colors.accColor,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingPresetStep(
    activeColors: NoorColors,
    onApplyPreset: (NoorPreset) -> Unit,
) {
    val colors = NoorThemeValues.tokens.colors

    StepHeader(
        badge = "Step 2 of 4",
        title = "Soft UI Preset chunein",
        subtitle = "Tap karte hi theme turant preview aur apply ho jayegi.",
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        NoorPresets.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { preset ->
                    val isSelected = preset.colors.bg.equals(activeColors.bg, ignoreCase = true) &&
                        preset.colors.acc.equals(activeColors.acc, ignoreCase = true)
                    val shape = RoundedCornerShape(18.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 74.dp)
                            .testTag("onboarding_preset_${preset.name.lowercase().replace(" ", "_")}")
                            .clip(shape)
                            .background(colors.cardColor)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) colors.accColor else colors.dividerColor,
                                shape = shape,
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                onClick = { onApplyPreset(preset) },
                            )
                            .padding(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                preset.colors.caColor,
                                                preset.colors.cbColor,
                                                preset.colors.accColor,
                                            ),
                                        ),
                                    )
                                    .border(1.5.dp, preset.colors.bgColor, CircleShape),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.name,
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isSelected) colors.accColor else colors.inkColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (preset.colors.isDark) "Dark" else "Light",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = colors.mutColor,
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun OnboardingPermissionsStep(
    notifGranted: Boolean,
    locationGranted: Boolean,
    exactAlarmGranted: Boolean,
    onRequestNotifications: () -> Unit,
    onRequestLocation: () -> Unit,
    onOpenExactAlarm: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
) {
    StepHeader(
        badge = "Step 3 of 4",
        title = "Permissions set karein",
        subtitle = "Sahi namaz waqt aur azaan alerts ke liye permission allow karein.",
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PermissionCard(
            icon = Icons.Rounded.Notifications,
            title = "Notifications",
            subtitle = "Azaan aur daily Islamic reminders ke liye.",
            granted = notifGranted,
            buttonLabel = "Allow karein",
            testTag = "onboarding_perm_notifications",
            onClick = onRequestNotifications,
        )
        PermissionCard(
            icon = Icons.Rounded.LocationOn,
            title = "Location",
            subtitle = "Live namaz waqt aur Qibla direction ke liye.",
            granted = locationGranted,
            buttonLabel = "Allow karein",
            testTag = "onboarding_perm_location",
            onClick = onRequestLocation,
        )
        PermissionCard(
            icon = Icons.Rounded.Alarm,
            title = "Exact Alarm",
            subtitle = "Azaan theek waqt par bajne ke liye.",
            granted = exactAlarmGranted,
            buttonLabel = "Settings kholein",
            testTag = "onboarding_perm_exact_alarm",
            onClick = onOpenExactAlarm,
        )
        PermissionCard(
            icon = Icons.Rounded.NotificationsActive,
            title = "Notification Access (Optional)",
            subtitle = "Sirf optional hai; system Settings screen khulegi.",
            granted = false,
            buttonLabel = "Open",
            testTag = "onboarding_perm_notif_access",
            onClick = onOpenNotificationAccess,
        )
    }
}

@Composable
private fun PermissionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    buttonLabel: String,
    testTag: String,
    onClick: () -> Unit,
) {
    val colors = NoorThemeValues.tokens.colors
    NoorCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.accColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.accColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = colors.inkColor,
                )
                Text(
                    text = subtitle,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = colors.mutColor,
                )
            }
            if (granted) {
                Text(
                    text = "Allowed ✓",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = colors.accColor,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            } else {
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(testTag)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.accColor.copy(alpha = 0.14f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = onClick,
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = buttonLabel,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = colors.accColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingDefaultHomeStep(
    isDefaultHome: Boolean,
    onOpenHomeSettings: () -> Unit,
) {
    val colors = NoorThemeValues.tokens.colors

    StepHeader(
        badge = "Step 4 of 4",
        title = "Default Home banayein",
        subtitle = "Noor-e-Islam ko phone ka default launcher banakar poora tajurba paayein.",
    )

    NoorCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                colors.accColor.copy(alpha = 0.24f),
                                colors.caColor.copy(alpha = 0.10f),
                                Color.Transparent,
                            ),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(86.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val s = size.minDimension * 0.62f
                    val topLeft = Offset(cx - s / 2f, cy - s / 2f)
                    drawRect(
                        color = colors.accColor,
                        topLeft = topLeft,
                        size = androidx.compose.ui.geometry.Size(s, s),
                        style = Stroke(width = 3.dp.toPx()),
                    )
                    rotate(degrees = 45f, pivot = Offset(cx, cy)) {
                        drawRect(
                            color = colors.goldColor,
                            topLeft = topLeft,
                            size = androidx.compose.ui.geometry.Size(s, s),
                            style = Stroke(width = 3.dp.toPx()),
                        )
                    }
                    // Inner crescent emblem
                    drawCircle(
                        color = colors.accColor,
                        radius = size.minDimension * 0.15f,
                        center = Offset(cx, cy),
                    )
                    drawCircle(
                        color = colors.cardColor,
                        radius = size.minDimension * 0.12f,
                        center = Offset(cx + size.minDimension * 0.055f, cy - size.minDimension * 0.035f),
                    )
                }
            }

            if (isDefaultHome) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = colors.accColor,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = "Ye app default home hai",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = colors.accColor,
                    )
                }
            } else {
                Text(
                    text = "Neeche button dabakar Home app list mein Noor-e-Islam chunein, phir wapas aakar \"Home par jayein\" tap karein.",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = colors.mutColor,
                    textAlign = TextAlign.Center,
                )
                NoorButton(
                    text = "Default home banayein",
                    onClick = onOpenHomeSettings,
                    testTag = "onboarding_default_home_button",
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 16.dp),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = null,
                    tint = colors.mutColor,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Swipe up: Apps · Swipe down: Control Center",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    color = colors.mutColor,
                )
            }
        }
    }
}

@Composable
private fun StepHeader(
    badge: String,
    title: String,
    subtitle: String,
) {
    val colors = NoorThemeValues.tokens.colors
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(99.dp))
                .background(colors.accColor.copy(alpha = 0.14f))
                .padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
            Text(
                text = badge,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                color = colors.accColor,
            )
        }
        Text(
            text = title,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 26.sp,
            color = colors.inkColor,
        )
        Text(
            text = subtitle,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = colors.mutColor,
        )
    }
}

private fun hasNotificationPermission(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }

private fun isLauncherDefaultHome(context: Context): Boolean = runCatching {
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

private fun openExactAlarmPermissionSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
            .setData(Uri.parse("package:${context.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }.onFailure {
            openSystemSettings(context, Settings.ACTION_SETTINGS)
        }
    } else {
        openSystemSettings(context, Settings.ACTION_SETTINGS)
    }
}

private fun openNotificationAccessSettings(context: Context) {
    openSystemSettings(context, Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
}
