package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AsrMethod
import com.example.data.CalcMethod
import com.example.data.LocationSource
import com.example.data.LocalizedLabels
import com.example.data.ManualCity
import com.example.data.NoorUiState
import com.example.domain.IslamicCalculations
import com.example.domain.LiveLocation
import com.example.domain.LiveLocationHelper
import com.example.namaz.DigitalNamazBoard
import com.example.namaz.NamazGuide
import com.example.ui.AutoLocationTab
import com.example.ui.components.NoorButton
import com.example.ui.components.NoorCard
import com.example.ui.components.NoorDivider
import com.example.ui.components.NoorSegmentedControl
import com.example.ui.components.PrayerStripCard
import com.example.ui.components.neumorphicOuter
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NamazScreen(
    state: NoorUiState,
    labels: LocalizedLabels,
    onSelectCalcMethod: (CalcMethod) -> Unit,
    onSelectAsrMethod: (AsrMethod) -> Unit,
    onSetLocation: (Double, Double, String?) -> Unit,
    onSetLocationStatus: (String?) -> Unit,
    onSelectManualCity: (ManualCity) -> Unit,
    onSelectTimeZone: (String) -> Unit,
    onConfirmLiveLocation: (LiveLocation) -> Unit,
    onAdjustPrayerOffset: (Int, Int) -> Unit,
    onResetPrayerOffsets: () -> Unit,
    onRefreshLiveLocation: (Boolean) -> Unit,
) {
    val colors = NoorThemeValues.colors
    val context = LocalContext.current
    val activeTimeZone = remember(state.timeZoneId) { TimeZone.getTimeZone(state.timeZoneId) }

    var latText by remember { mutableStateOf(state.latitude?.let { formatCoord(it) }.orEmpty()) }
    var lonText by remember { mutableStateOf(state.longitude?.let { formatCoord(it) }.orEmpty()) }
    var coordinateError by remember { mutableStateOf<String?>(null) }
    var showMosqueOffsets by remember { mutableStateOf(false) }
    var showCityPicker by remember { mutableStateOf(false) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var cityQuery by remember { mutableStateOf("") }
    var worldCityQuery by remember { mutableStateOf("") }
    var worldSearchResults by remember { mutableStateOf(LiveLocationHelper.MANUAL_CITY_OPTIONS) }

    LaunchedEffect(worldCityQuery, showLocationDialog) {
        if (!showLocationDialog) return@LaunchedEffect
        val q = worldCityQuery.trim()
        if (q.isEmpty()) {
            worldSearchResults = LiveLocationHelper.MANUAL_CITY_OPTIONS
        } else {
            kotlinx.coroutines.delay(250L)
            worldSearchResults = LiveLocationHelper.searchCitiesWorldwide(context, q)
        }
    }

    LaunchedEffect(state.latitude, state.longitude) {
        state.latitude?.let { latText = formatCoord(it) }
        state.longitude?.let { lonText = formatCoord(it) }
    }

    // Consume cached prayer timetable & O(1)-resolved next prayer directly from ViewModel
    val prayers = state.todayPrayers
    val nextPrayer = state.nextPrayer

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            coordinateError = null
            onRefreshLiveLocation(true)
        } else {
            onSetLocationStatus(labels.allowLocationHint)
            showCityPicker = true
        }
    }

    fun applyManualCoords(rawLat: String, rawLon: String) {
        val lat = rawLat.trim().toDoubleOrNull()
        val lon = rawLon.trim().toDoubleOrNull()
        when {
            rawLat.isBlank() || rawLon.isBlank() -> coordinateError = null
            lat == null || lat !in -90.0..90.0 -> coordinateError = "Latitude must be between -90 and 90"
            lon == null || lon !in -180.0..180.0 -> coordinateError = "Longitude must be between -180 and 180"
            else -> {
                coordinateError = null
                onSetLocation(lat, lon, labels.locationSet)
            }
        }
    }

    val statusLabel = when {
        state.locationSource == LocationSource.LIVE_GPS && !state.isTimetableStale -> "Live GPS"
        state.locationSource == LocationSource.MANUAL && !state.isTimetableStale -> "Manual"
        state.locationSource == LocationSource.UNVERIFIED && LiveLocationHelper.isRunningOnEmulator() -> "Emulator GPS"
        state.locationSource == LocationSource.UNVERIFIED -> "Unverified GPS"
        state.locationSource == LocationSource.CACHED || state.isTimetableStale -> "Cached (offline)"
        else -> "Not set"
    }
    val statusDotColor = when {
        state.locationSource == LocationSource.LIVE_GPS && !state.isTimetableStale -> Color(0xFF2E9E5B)
        state.locationSource == LocationSource.MANUAL && !state.isTimetableStale -> colors.accColor
        state.locationSource == LocationSource.UNVERIFIED || state.locationSource == LocationSource.CACHED || state.isTimetableStale -> Color(0xFFD99429)
        else -> colors.mutColor.copy(alpha = 0.6f)
    }

    val tokens = NoorThemeValues.tokens
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = labels.namaz,
            fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = colors.inkColor,
        )

        // Live Next Prayer Hero Banner (preserved exact design)
        val bannerShape = RoundedCornerShape(tokens.cornerRadius)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicOuter(
                    cornerRadius = tokens.cornerRadius,
                    shadowDark = colors.shadowDark,
                    shadowLight = colors.shadowLight,
                    elevationDp = 6.dp,
                    shadowDepth = tokens.shadowDepth,
                )
                .clip(bannerShape)
                .background(
                    Brush.linearGradient(listOf(colors.caColor, colors.cbColor)),
                    bannerShape,
                )
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = labels.nextPrayerUpper,
                    fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    letterSpacing = if (state.language.isRtl) 0.sp else 2.sp,
                    color = colors.ctColor.copy(alpha = 0.8f),
                )
                Text(
                    text = nextPrayer?.entry?.nameEn ?: labels.setLocation,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                    color = colors.ctColor,
                )
                nextPrayer?.let {
                    Text(
                        text = it.entry.nameUr,
                        fontFamily = NastaliqFontFamily,
                        fontSize = 16.sp,
                        lineHeight = 26.sp,
                        color = colors.ctColor,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    state.locationSource == LocationSource.LIVE_GPS && !state.isTimetableStale -> Color(0xFF4CE08A)
                                    state.isTimetableStale -> Color(0xFFF5B851)
                                    else -> colors.ctColor.copy(alpha = 0.65f)
                                },
                            ),
                    )
                    Text(
                        text = state.locationName ?: labels.setLocation,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = colors.ctColor.copy(alpha = 0.9f),
                    )
                }
            }
            Text(
                text = nextPrayer?.let {
                    IslamicCalculations.formatCountdownHMS(it.targetMillis - state.nowMillis)
                } ?: "--:--:--",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                letterSpacing = 0.3.sp,
                color = colors.ctColor,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
        }

        PrayerStripCard(
            prayers = prayers,
            nextIndex = nextPrayer?.index ?: -1,
            emptyMessage = labels.setLocationPrompt,
            timeZone = activeTimeZone,
        )

        // Live Glowing Digital Mosque Namaz Timetable Board (placed in red-marked area)
        DigitalNamazBoard(
            state = state,
            activeTimeZone = activeTimeZone,
        )

        // Calculation settings card (methods + madhhab + mosque adjustments)
        NoorCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = labels.calculation,
                        fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.inkColor,
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CalcMethod.entries.forEach { method ->
                            NoorButton(
                                text = method.label,
                                active = method == state.calcMethod,
                                testTag = "calc_method_${method.code}",
                                onClick = { onSelectCalcMethod(method) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
                NoorDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = labels.asr,
                        fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.inkColor,
                    )
                    NoorSegmentedControl(
                        options = AsrMethod.entries.map { it to it.label },
                        selected = state.asrMethod,
                        onSelect = onSelectAsrMethod,
                        testTagPrefix = "asr_method",
                    )
                }
                NoorDivider()
                // Expandable Local Mosque Timetable Adjustments (-30 to +30 min per prayer)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("toggle_mosque_adjustments")
                        .minimumInteractiveComponentSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = { showMosqueOffsets = !showMosqueOffsets },
                        )
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Mosque timetable adjustment",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = colors.inkColor,
                    )
                    Text(
                        text = if (showMosqueOffsets) "Hide" else if (state.prayerOffsets.isZero) "0 min" else "Custom",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = colors.accColor,
                    )
                }
                AnimatedVisibility(visible = showMosqueOffsets) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val names = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
                        names.forEachIndexed { idx, name ->
                            val offset = state.prayerOffsets.get(idx)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = name,
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = colors.inkColor,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    NoorButton(
                                        text = "−",
                                        testTag = "offset_minus_$idx",
                                        onClick = { onAdjustPrayerOffset(idx, -1) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    )
                                    Text(
                                        text = if (offset > 0) "+$offset m" else "$offset m",
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = colors.inkColor,
                                    )
                                    NoorButton(
                                        text = "+",
                                        testTag = "offset_plus_$idx",
                                        onClick = { onAdjustPrayerOffset(idx, 1) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                        if (!state.prayerOffsets.isZero) {
                            NoorButton(
                                text = labels.reset,
                                testTag = "offset_reset_all",
                                onClick = onResetPrayerOffsets,
                            )
                        }
                    }
                }
                NoorDivider()
                Text(
                    text = "${stringResource(R.string.namaz_disclaimer)} · ${activeTimeZone.id}",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = colors.mutColor,
                    modifier = Modifier.padding(vertical = 10.dp),
                )
            }
        }

        // Location card (Live GPS + Manual city picker fallback + Lat/Lon)
        NoorCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = labels.location,
                        fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = colors.inkColor,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    NoorButton(
                        text = state.locationStatus ?: labels.useMyLocation,
                        testTag = "use_location_button",
                        onClick = {
                            coordinateError = null
                            showLocationDialog = !showLocationDialog
                        },
                    )
                }
                AnimatedVisibility(visible = showLocationDialog) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 6.dp)
                            .testTag("world_location_dialog"),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Live Location & Timezone",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = colors.inkColor,
                                )
                                Text(
                                    text = "Active: ${state.locationName ?: "Not set"} · ${activeTimeZone.id}",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = colors.mutColor,
                                )
                            }
                            NoorButton(
                                text = "Close",
                                testTag = "close_location_dialog",
                                onClick = { showLocationDialog = false },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }

                        // Auto Location Tab (Get Location -> Full Address & TimeZone -> Done)
                        AutoLocationTab(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auto_location_tab"),
                            onConfirm = { live ->
                                coordinateError = null
                                onConfirmLiveLocation(live)
                                showLocationDialog = false
                            },
                        )

                        // Worldwide city search (local India + World list + live Geocoder lookup)
                        Text(
                            text = "Search any city worldwide",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = colors.inkColor,
                        )
                        OutlinedTextField(
                            value = worldCityQuery,
                            onValueChange = { worldCityQuery = it },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            placeholder = {
                                Text(
                                    text = "Mumbai, Delhi, Bareilly, Makkah, Dubai, London…",
                                    fontFamily = NunitoFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.mutColor.copy(alpha = 0.65f),
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("world_city_search_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.accColor,
                                unfocusedBorderColor = colors.mutColor.copy(alpha = 0.7f),
                                focusedTextColor = colors.inkColor,
                                unfocusedTextColor = colors.inkColor,
                                focusedContainerColor = colors.cardColor,
                                unfocusedContainerColor = colors.cardColor,
                            ),
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            worldSearchResults.take(18).forEach { city ->
                                NoorButton(
                                    text = "${city.city} · ${city.timeZoneId.substringAfterLast('/')}",
                                    active = state.locationName == city.displayName,
                                    testTag = "dialog_city_${city.city.lowercase().replace(' ', '_')}",
                                    onClick = {
                                        coordinateError = null
                                        onSelectManualCity(city)
                                        showLocationDialog = false
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }

                        // Direct Prayer Timezone selector (worldwide)
                        Text(
                            text = "Prayer Timezone",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = colors.inkColor,
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            LiveLocationHelper.WORLD_TIMEZONE_OPTIONS.forEach { (label, tzId) ->
                                NoorButton(
                                    text = label,
                                    active = state.timeZoneId == tzId,
                                    testTag = "dialog_tz_${tzId.lowercase().replace('/', '_')}",
                                    onClick = {
                                        onSelectTimeZone(tzId)
                                        showLocationDialog = false
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                        NoorDivider()
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(statusDotColor),
                    )
                    Text(
                        text = "${state.locationName ?: labels.setLocation} · $statusLabel",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = colors.mutColor,
                        modifier = Modifier.testTag("namaz_location_name"),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                NoorButton(
                    text = if (showCityPicker) "Hide city list" else "Select city manually",
                    testTag = "toggle_city_picker",
                    onClick = { showCityPicker = !showCityPicker },
                )

                AnimatedVisibility(visible = showCityPicker) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = cityQuery,
                            onValueChange = { cityQuery = it },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            placeholder = {
                                Text(
                                    text = "Search city (e.g. Mumbai, Lucknow…)",
                                    fontFamily = NunitoFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.mutColor.copy(alpha = 0.65f),
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("city_search_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.accColor,
                                unfocusedBorderColor = colors.mutColor.copy(alpha = 0.7f),
                                focusedTextColor = colors.inkColor,
                                unfocusedTextColor = colors.inkColor,
                                focusedContainerColor = colors.cardColor,
                                unfocusedContainerColor = colors.cardColor,
                            ),
                        )
                        val filteredCities = remember(cityQuery) {
                            val q = cityQuery.trim()
                            if (q.isEmpty()) {
                                LiveLocationHelper.MANUAL_CITY_OPTIONS
                            } else {
                                LiveLocationHelper.MANUAL_CITY_OPTIONS.filter {
                                    it.city.contains(q, ignoreCase = true) ||
                                        it.region.contains(q, ignoreCase = true)
                                }
                            }
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            filteredCities.forEach { city ->
                                NoorButton(
                                    text = city.city,
                                    active = state.locationName == city.displayName,
                                    testTag = "city_option_${city.city.lowercase().replace(' ', '_')}",
                                    onClick = {
                                        coordinateError = null
                                        onSelectManualCity(city)
                                        showCityPicker = false
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                NoorDivider()
                Spacer(modifier = Modifier.height(10.dp))

                CoordinateInputRow(
                    label = labels.latitude,
                    value = latText,
                    testTag = "lat_input",
                    onValueChange = { next ->
                        val filtered = filterCoordinateInput(next)
                        latText = filtered
                        applyManualCoords(filtered, lonText)
                    },
                )
                Spacer(modifier = Modifier.height(10.dp))
                CoordinateInputRow(
                    label = labels.longitude,
                    value = lonText,
                    testTag = "lon_input",
                    onValueChange = { next ->
                        val filtered = filterCoordinateInput(next)
                        lonText = filtered
                        applyManualCoords(latText, filtered)
                    },
                )
                coordinateError?.let { errorMsg ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMsg,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = colors.goldColor,
                    )
                }
            }
        }

        NamazGuide()
    }
}

@Composable
private fun CoordinateInputRow(
    label: String,
    value: String,
    testTag: String,
    onValueChange: (String) -> Unit,
) {
    val colors = NoorThemeValues.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = colors.inkColor,
        )
        Spacer(modifier = Modifier.width(12.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            placeholder = {
                Text(
                    text = "0.0000",
                    fontFamily = NunitoFontFamily,
                    color = colors.mutColor.copy(alpha = 0.6f),
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            modifier = Modifier
                .width(140.dp)
                .testTag(testTag),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.accColor,
                unfocusedBorderColor = colors.mutColor.copy(alpha = 0.7f),
                focusedTextColor = colors.inkColor,
                unfocusedTextColor = colors.inkColor,
                focusedContainerColor = colors.cardColor,
                unfocusedContainerColor = colors.cardColor,
            ),
        )
    }
}

private fun filterCoordinateInput(input: String): String =
    input.filter { it in '0'..'9' || it == '.' || it == '-' }.take(12)

private fun formatCoord(value: Double): String = String.format(Locale.US, "%.4f", value)
