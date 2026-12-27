package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.AppLanguage
import com.example.data.NoorScreen
import com.example.data.NoorUiState
import com.example.data.stringsFor
import com.example.domain.LiveLocationHelper
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import com.example.launcher.AlertsScreen
import com.example.launcher.ControlCenterScreen
import com.example.launcher.LauncherSettings
import com.example.launcher.OnboardingScreen
import kotlin.math.abs
import com.example.ui.components.neumorphicBevel
import com.example.ui.components.neumorphicInset
import com.example.ui.components.neumorphicOuter
import com.example.ui.components.neumorphicSurface3D
import com.example.ui.screens.AppDrawerScreen
import com.example.ui.screens.ColourStudioScreen
import com.example.ui.screens.DuaScreen
import com.example.ui.screens.HijriCalendarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.NamazScreen
import com.example.ui.screens.NoorInfoScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.RamadanScreen
import com.example.ui.screens.TasbeehScreen
import com.example.ui.screens.WatchDialsScreen
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.neuInset
import com.example.ui.theme.neuRaised
import java.util.TimeZone

@Composable
fun NoorApp(
    state: NoorUiState,
    viewModel: NoorViewModel,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val labels = remember(state.language) { stringsFor(state.language) }
    val scrollState = rememberScrollState()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    var showOnboarding by remember { mutableStateOf(!LauncherSettings.isOnboardingDone(context)) }
    var autoFocusDrawerSearch by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { /* Gracefully continue whether allowed or denied */ }

    fun requestNotificationsIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                runCatching {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }

    val startupLocationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.startLiveLocationTracking()
            viewModel.refreshLiveLocation(
                preferFresh = true,
                locatingLabel = labels.locating,
                doneLabel = labels.locationSet,
                fallbackLabel = labels.allowLocationHint,
            )
        } else {
            viewModel.setLocationStatus(labels.allowLocationHint)
        }
        if (!showOnboarding) {
            requestNotificationsIfNeeded()
        }
    }

    fun requestLocationPermissionFlow() {
        viewModel.markLocationPermissionRequested()
        runCatching {
            startupLocationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        }
    }

    LaunchedEffect(showOnboarding) {
        if (showOnboarding) return@LaunchedEffect
        if (LiveLocationHelper.hasLocationPermission(context)) {
            viewModel.startLiveLocationTracking()
            viewModel.refreshLiveLocation(
                preferFresh = false,
                doneLabel = null,
            )
            requestNotificationsIfNeeded()
        } else if (!state.hasRequestedLocationOnLaunch) {
            requestLocationPermissionFlow()
        }
    }

    LaunchedEffect(state.currentScreen) {
        scrollState.scrollTo(0)
    }

    DisposableEffect(lifecycleOwner, viewModel, context) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    viewModel.unregisterCompass()
                    viewModel.stopLiveLocationTracking()
                }
                Lifecycle.Event.ON_RESUME -> {
                    viewModel.resumeCompassIfEnabled()
                    if (LiveLocationHelper.hasLocationPermission(context)) {
                        viewModel.startLiveLocationTracking()
                        viewModel.refreshLiveLocation(preferFresh = false)
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (showOnboarding) {
        OnboardingScreen(
            currentLanguage = state.language,
            activeColors = state.colors,
            onSelectLanguage = viewModel::setLanguage,
            onApplyPreset = viewModel::applyPreset,
            onRequestNotifications = { requestNotificationsIfNeeded() },
            onRequestLocation = { requestLocationPermissionFlow() },
            onFinish = {
                LauncherSettings.setOnboardingDone(context, true)
                showOnboarding = false
                viewModel.navigateTo(NoorScreen.HOME)
            },
        )
        return
    }

    BackHandler(enabled = !state.currentScreen.isTopLevel) {
        viewModel.navigateBack()
    }
    BackHandler(enabled = state.currentScreen == NoorScreen.HOME) { }

    // Keep background full bleed edge-to-edge while safely constraining card column width
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgColor),
    ) {
        AnimatedContent(
            targetState = state.currentScreen,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "screenTransition",
            modifier = Modifier.fillMaxSize(),
        ) { screen ->
            if (screen == NoorScreen.HOME) {
                val swipeThresholdPx = with(LocalDensity.current) { 80.dp.toPx() }
                val swipeVelocityThreshold = 450f
                val homeNestedScroll = remember(swipeThresholdPx) {
                    var overscrollY = 0f
                    var triggered = false
                    object : NestedScrollConnection {
                        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                            if (source == NestedScrollSource.UserInput &&
                                ((overscrollY > 0f && available.y < 0f) || (overscrollY < 0f && available.y > 0f))
                            ) {
                                overscrollY = 0f
                            }
                            return Offset.Zero
                        }

                        override fun onPostScroll(
                            consumed: Offset,
                            available: Offset,
                            source: NestedScrollSource,
                        ): Offset {
                            if (source == NestedScrollSource.UserInput && !triggered) {
                                if (abs(available.y) > 0f) {
                                    overscrollY += available.y
                                    if (overscrollY <= -swipeThresholdPx) {
                                        triggered = true
                                        overscrollY = 0f
                                        viewModel.navigateTo(NoorScreen.APPS)
                                    } else if (overscrollY >= swipeThresholdPx) {
                                        triggered = true
                                        overscrollY = 0f
                                        viewModel.navigateTo(NoorScreen.CONTROL)
                                    }
                                }
                            }
                            return Offset.Zero
                        }

                        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                            if (!triggered) {
                                if (overscrollY <= -swipeThresholdPx || (overscrollY <= -swipeThresholdPx * 0.5f && available.y <= -swipeVelocityThreshold)) {
                                    viewModel.navigateTo(NoorScreen.APPS)
                                } else if (overscrollY >= swipeThresholdPx || (overscrollY >= swipeThresholdPx * 0.5f && available.y >= swipeVelocityThreshold)) {
                                    viewModel.navigateTo(NoorScreen.CONTROL)
                                }
                            }
                            overscrollY = 0f
                            triggered = false
                            return Velocity.Zero
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(homeNestedScroll)
                        .pointerInput(swipeThresholdPx) {
                            val velocityTracker = VelocityTracker()
                            var totalDragY = 0f
                            detectVerticalDragGestures(
                                onDragStart = {
                                    totalDragY = 0f
                                    velocityTracker.resetTracking()
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    totalDragY += dragAmount
                                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                                },
                                onDragEnd = {
                                    val velocityY = velocityTracker.calculateVelocity().y
                                    if (totalDragY <= -swipeThresholdPx || (totalDragY <= -swipeThresholdPx * 0.5f && velocityY <= -swipeVelocityThreshold)) {
                                        viewModel.navigateTo(NoorScreen.APPS)
                                    } else if (totalDragY >= swipeThresholdPx || (totalDragY >= swipeThresholdPx * 0.5f && velocityY >= swipeVelocityThreshold)) {
                                        viewModel.navigateTo(NoorScreen.CONTROL)
                                    }
                                    totalDragY = 0f
                                },
                                onDragCancel = {
                                    totalDragY = 0f
                                },
                            )
                        }
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp, bottom = 102.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 460.dp),
                    ) {
                        HomeScreen(
                            state = state,
                            labels = labels,
                            onNavigate = viewModel::navigateTo,
                            onToggleDayNight = viewModel::toggleDayNight,
                            onAddAudioTracks = viewModel::addAudioTracks,
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onSkipPrevTrack = viewModel::skipPrevTrack,
                            onSkipNextTrack = viewModel::skipNextTrack,
                            onOpenAppSearch = {
                                autoFocusDrawerSearch = true
                                viewModel.navigateTo(NoorScreen.APPS)
                            },
                        )
                    }
                }
            } else if (screen == NoorScreen.QURAN) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                        .padding(bottom = 102.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp),
                    ) {
                        CompositionLocalProvider(LocalContentColor provides colors.inkColor) {
                            QuranHomeScreen(
                                modifier = Modifier.fillMaxSize(),
                                onExit = { viewModel.navigateTo(NoorScreen.HOME) },
                            )
                        }
                    }
                }
            } else if (screen == NoorScreen.APPS) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                        .padding(horizontal = 16.dp)
                        .padding(top = 14.dp, bottom = 102.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp),
                    ) {
                        AppDrawerScreen(
                            onClose = viewModel::navigateBack,
                            showLabels = LauncherSettings(context).showAppLabels,
                            autoFocusSearch = autoFocusDrawerSearch,
                            onSearchFocusConsumed = { autoFocusDrawerSearch = false },
                            onNavigateScreen = viewModel::navigateTo,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            } else if (screen == NoorScreen.CONTROL) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                        .padding(horizontal = 16.dp)
                        .padding(top = 14.dp, bottom = 102.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        ControlCenterScreen(
                            onBack = viewModel::navigateBack,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            } else if (screen == NoorScreen.ALERTS) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                        .padding(horizontal = 16.dp)
                        .padding(top = 14.dp, bottom = 102.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        AlertsScreen(
                            onBack = viewModel::navigateBack,
                            prayers = state.todayPrayers,
                            nextPrayer = state.nextPrayer,
                            timeZone = TimeZone.getTimeZone(state.timeZoneId),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                        .padding(bottom = 98.dp)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp)
                        .padding(top = 14.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 460.dp),
                    ) {
                        when (screen) {
                            NoorScreen.HOME -> Unit
                            NoorScreen.QURAN -> Unit
                            NoorScreen.APPS -> Unit
                            NoorScreen.CONTROL -> Unit
                            NoorScreen.ALERTS -> Unit
                            NoorScreen.NAMAZ -> NamazScreen(
                                state = state,
                                labels = labels,
                                onSelectCalcMethod = viewModel::setCalcMethod,
                                onSelectAsrMethod = viewModel::setAsrMethod,
                                onSetLocation = viewModel::setLocation,
                                onSetLocationStatus = viewModel::setLocationStatus,
                                onSelectManualCity = { city ->
                                    viewModel.selectManualCity(city, statusMessage = labels.locationSet)
                                },
                                onSelectTimeZone = viewModel::setPrayerTimeZone,
                                onConfirmLiveLocation = { live ->
                                    viewModel.confirmLiveLocation(live, statusMessage = labels.locationSet)
                                },
                                onAdjustPrayerOffset = viewModel::adjustPrayerOffset,
                                onResetPrayerOffsets = viewModel::resetPrayerOffsets,
                                onRefreshLiveLocation = { preferFresh ->
                                    viewModel.refreshLiveLocation(
                                        preferFresh = preferFresh,
                                        locatingLabel = labels.locating,
                                        doneLabel = labels.locationSet,
                                        fallbackLabel = labels.allowLocationHint,
                                    )
                                },
                            )
                            NoorScreen.QIBLA -> QiblaScreen(
                                state = state,
                                labels = labels,
                                onToggleCompass = viewModel::toggleCompass,
                                onUseMyLocation = {
                                    viewModel.startLiveLocationTracking()
                                    viewModel.refreshLiveLocation(
                                        preferFresh = true,
                                        locatingLabel = labels.locating,
                                        doneLabel = labels.locationSet,
                                        fallbackLabel = labels.allowLocationHint,
                                    )
                                },
                                onBack = viewModel::navigateBack,
                            )
                            NoorScreen.MORE -> MoreScreen(
                                state = state,
                                labels = labels,
                                onNavigate = viewModel::navigateTo,
                                onSelectLanguage = viewModel::setLanguage,
                                onVolumeChange = viewModel::setVolume,
                                onAdjustHijri = viewModel::adjustHijri,
                                onApplyPreset = viewModel::applyPreset,
                                onShowOnboarding = {
                                    LauncherSettings.setOnboardingDone(context, false)
                                    showOnboarding = true
                                },
                            )
                            NoorScreen.STUDIO -> ColourStudioScreen(
                                state = state,
                                labels = labels,
                                onBack = viewModel::navigateBack,
                                onApplyPreset = viewModel::applyPreset,
                                onUpdateColorSlot = viewModel::updateColorSlot,
                                onShadowDepthChange = viewModel::setShadowDepth,
                                onCornerRadiusChange = viewModel::setCornerRadius,
                                onResetTheme = viewModel::resetTheme,
                            )
                            NoorScreen.HIJRI -> HijriCalendarScreen(
                                state = state,
                                labels = labels,
                                onBack = viewModel::navigateBack,
                            )
                            NoorScreen.RAMADAN -> RamadanScreen(
                                state = state,
                                labels = labels,
                                onBack = viewModel::navigateBack,
                            )
                            NoorScreen.TASBEEH -> TasbeehScreen(
                                state = state,
                                labels = labels,
                                onBack = viewModel::navigateBack,
                                onIncrement = viewModel::incrementTasbeeh,
                                onReset = viewModel::resetTasbeeh,
                                onSelectTarget = viewModel::setTasbeehTarget,
                                onSelectDhikr = viewModel::selectDhikr,
                                onSelectDurood = viewModel::selectDurood,
                                onSelectModel = viewModel::selectTasbeehModel,
                            )
                            NoorScreen.DUA -> DuaScreen(
                                state = state,
                                labels = labels,
                                onBack = viewModel::navigateBack,
                                onNavigate = viewModel::navigateTo,
                            )
                            NoorScreen.WATCH_DIALS -> WatchDialsScreen(
                                state = state,
                                labels = labels,
                                onSelectDial = viewModel::selectWatchDial,
                                onUpdateCustomDialName = viewModel::updateCustomDialName,
                                onUpdateCustomDialTopLabel = viewModel::updateCustomDialTopLabel,
                                onUpdateCustomDialFont = viewModel::updateCustomDialFont,
                                onPickCustomDialImage = viewModel::saveCustomDialImage,
                                onResetCustomDialImage = viewModel::resetCustomDialImage,
                                onToggleBezelCrown = viewModel::toggleWatchBezelCrown,
                                onToggleGlass = viewModel::toggleWatchGlass,
                                onToggleMarkers = viewModel::toggleWatchMarkers,
                                onBack = viewModel::navigateBack,
                            )
                            NoorScreen.INFO -> NoorInfoScreen(
                                labels = labels,
                                onBack = viewModel::navigateBack,
                            )
                        }
                    }
                }
            }
        }

        // Floating Neumorphic Bottom Dock
        val dockShape = RoundedCornerShape(tokens.cornerRadius)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .neuRaised(
                    base = colors.dockColor,
                    isDark = colors.isDark,
                    depth = tokens.shadowDepth,
                    corner = tokens.cornerRadius,
                    offset = 7.dp,
                    blur = 16.dp,
                    shadowLight = colors.shadowLight,
                    shadowDark = colors.shadowDark,
                )
                .clip(dockShape)
                .padding(horizontal = 8.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DockTab(
                    label = labels.home,
                    isRtlScript = state.language.isRtl,
                    selected = state.currentScreen == NoorScreen.HOME,
                    onClick = { viewModel.navigateTo(NoorScreen.HOME) },
                    testTag = "dock_home",
                ) { tint ->
                    Canvas(modifier = Modifier.size(22.dp)) {
                        val s = size.width / 24f
                        val p = Path().apply {
                            moveTo(4f * s, 11f * s)
                            lineTo(12f * s, 4f * s)
                            lineTo(20f * s, 11f * s)
                            lineTo(20f * s, 20f * s)
                            lineTo(4f * s, 20f * s)
                            close()
                        }
                        drawPath(p, color = tint, style = Stroke(1.8f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
                DockTab(
                    label = "Apps",
                    isRtlScript = false,
                    selected = state.currentScreen == NoorScreen.APPS,
                    onClick = { viewModel.navigateTo(NoorScreen.APPS) },
                    testTag = "dock_apps",
                ) { tint ->
                    Canvas(modifier = Modifier.size(22.dp)) {
                        val s = size.width / 24f
                        val coords = floatArrayOf(5f, 12f, 19f)
                        for (cy in coords) {
                            for (cx in coords) {
                                drawCircle(color = tint, radius = 1.6f * s, center = Offset(cx * s, cy * s))
                            }
                        }
                    }
                }
                DockTab(
                    label = labels.namaz,
                    isRtlScript = state.language.isRtl,
                    selected = state.currentScreen == NoorScreen.NAMAZ,
                    onClick = { viewModel.navigateTo(NoorScreen.NAMAZ) },
                    testTag = "dock_namaz",
                ) { tint ->
                    Canvas(modifier = Modifier.size(22.dp)) {
                        val s = size.width / 24f
                        val p = Path().apply {
                            moveTo(4f * s, 20f * s)
                            lineTo(4f * s, 11f * s)
                            cubicTo(4f * s, 6.2f * s, 7.6f * s, 4f * s, 12f * s, 4f * s)
                            cubicTo(16.4f * s, 4f * s, 20f * s, 6.2f * s, 20f * s, 11f * s)
                            lineTo(20f * s, 20f * s)
                            close()
                        }
                        drawPath(p, color = tint, style = Stroke(1.8f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        drawLine(tint, Offset(12f * s, 2.2f * s), Offset(12f * s, 4.5f * s), strokeWidth = 1.8f * s, cap = StrokeCap.Round)
                    }
                }
                DockTab(
                    label = labels.quran,
                    isRtlScript = state.language.isRtl,
                    selected = state.currentScreen == NoorScreen.QURAN,
                    onClick = { viewModel.navigateTo(NoorScreen.QURAN) },
                    testTag = "dock_quran",
                ) { tint ->
                    Canvas(modifier = Modifier.size(22.dp)) {
                        val s = size.width / 24f
                        val p = Path().apply {
                            moveTo(4f * s, 5f * s)
                            quadraticTo(8f * s, 4f * s, 12f * s, 6f * s)
                            quadraticTo(16f * s, 4f * s, 20f * s, 5f * s)
                            lineTo(20f * s, 18f * s)
                            quadraticTo(16f * s, 17f * s, 12f * s, 19f * s)
                            quadraticTo(8f * s, 17f * s, 4f * s, 18f * s)
                            close()
                            moveTo(12f * s, 6f * s)
                            lineTo(12f * s, 19f * s)
                        }
                        drawPath(p, color = tint, style = Stroke(1.8f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
                DockTab(
                    label = labels.qibla,
                    isRtlScript = state.language.isRtl,
                    selected = state.currentScreen == NoorScreen.QIBLA,
                    onClick = { viewModel.navigateTo(NoorScreen.QIBLA) },
                    testTag = "dock_qibla",
                ) { tint ->
                    Canvas(modifier = Modifier.size(22.dp)) {
                        val s = size.width / 24f
                        drawCircle(color = tint, radius = 9f * s, style = Stroke(1.8f * s))
                        val diamond = Path().apply {
                            moveTo(12f * s, 6f * s)
                            lineTo(15f * s, 12f * s)
                            lineTo(12f * s, 18f * s)
                            lineTo(9f * s, 12f * s)
                            close()
                        }
                        drawPath(diamond, color = tint, style = Stroke(1.6f * s, join = StrokeJoin.Round))
                    }
                }
                DockTab(
                    label = labels.more,
                    isRtlScript = state.language.isRtl,
                    selected = state.currentScreen == NoorScreen.MORE || state.currentScreen == NoorScreen.STUDIO || state.currentScreen == NoorScreen.INFO,
                    onClick = { viewModel.navigateTo(NoorScreen.MORE) },
                    testTag = "dock_more",
                ) { tint ->
                    Canvas(modifier = Modifier.size(22.dp)) {
                        val s = size.width / 24f
                        val st = Stroke(1.8f * s)
                        val r = CornerRadius(1.2f * s, 1.2f * s)
                        val sz = Size(6f * s, 6f * s)
                        drawRoundRect(tint, Offset(4f * s, 4f * s), sz, r, style = st)
                        drawRoundRect(tint, Offset(14f * s, 4f * s), sz, r, style = st)
                        drawRoundRect(tint, Offset(4f * s, 14f * s), sz, r, style = st)
                        drawRoundRect(tint, Offset(14f * s, 14f * s), sz, r, style = st)
                    }
                }
            }
        }
    }
}

@Composable
private fun DockTab(
    label: String,
    isRtlScript: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    icon: @Composable (Color) -> Unit,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val shape = RoundedCornerShape(18.dp)
    val tint = if (selected) colors.accColor else colors.inkColor
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val tabBackground = if (selected || pressed) {
        Modifier
            .neuInset(
                base = lerp(colors.dockColor, colors.accColor, if (colors.isDark) 0.14f else 0.08f),
                isDark = colors.isDark,
                depth = tokens.shadowDepth,
                corner = 18.dp,
                offset = 4.dp,
                blur = 9.dp,
                shadowLight = colors.shadowLight,
                shadowDark = colors.shadowDark,
            )
            .clip(shape)
            .then(
                if (selected) {
                    Modifier.border(
                        width = 1.dp,
                        color = colors.accColor.copy(alpha = if (colors.isDark) 0.45f else 0.28f),
                        shape = shape,
                    )
                } else {
                    Modifier
                },
            )
    } else {
        Modifier
            .neuRaised(
                base = colors.cardColor,
                isDark = colors.isDark,
                depth = tokens.shadowDepth,
                corner = 18.dp,
                offset = 4.5.dp,
                blur = 10.dp,
                shadowLight = colors.shadowLight,
                shadowDark = colors.shadowDark,
            )
            .clip(shape)
    }

    Box(
        modifier = Modifier
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .then(tabBackground)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = onClick,
            )
            .size(width = 52.dp, height = 54.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            icon(tint)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontFamily = if (isRtlScript) NastaliqFontFamily else NunitoFontFamily,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                color = tint,
                maxLines = 1,
            )
        }
    }
}
