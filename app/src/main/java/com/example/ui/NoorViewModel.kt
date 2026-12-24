package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.media.ExifInterface
import android.location.Location
import android.location.LocationListener
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.OpenableColumns
import android.view.Display
import android.view.Surface
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.azaan.AzaanScheduler
import com.example.data.AppLanguage
import com.example.data.AsrMethod
import com.example.data.AudioTrackItem
import com.example.data.CalcMethod
import com.example.data.CustomDialFont
import com.example.data.DhikrPreset
import com.example.data.DuroodShareefCollection
import com.example.data.LocationSource
import com.example.data.ManualCity
import com.example.data.NoorPreferencesRepository
import com.example.data.NoorScreen
import com.example.data.NoorUiState
import com.example.data.PrayerOffsets
import com.example.data.TasbeehCounterModel
import com.example.domain.CachedPrayerTimetable
import com.example.domain.IslamicCalculations
import com.example.domain.LiveLocation
import com.example.domain.LiveLocationHelper
import com.example.domain.LiveLocationResult
import com.example.domain.LiveLocationTimeZone
import com.example.domain.VerifiedLocationResult
import com.example.data.CUSTOM_DIAL_IMAGE_FILENAME
import com.example.data.WatchDial
import com.example.ui.theme.NoorColors
import com.example.ui.theme.NoorPreset
import com.example.ui.theme.NoorPresets
import com.example.ui.theme.pairedDayNightVariant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.TimeZone

class NoorViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    private val repository = NoorPreferencesRepository(application)
    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val accelReading = FloatArray(3)
    private val magnetReading = FloatArray(3)
    private var hasAccel = false
    private var hasMagnet = false
    private val displayManager = application.getSystemService(DisplayManager::class.java)
    private val rotationMatrix = FloatArray(9)
    private val remappedRotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)
    private var smoothedHeading: Float? = null
    private var cachedDeclinationDeg: Float? = null
    private var cachedDeclinationKey: Pair<Int, Int>? = null
    private var mediaPlayer: MediaPlayer? = null
    private var isPlayerPrepared = false
    private var activeLocationCancelSignal: CancellationSignal? = null
    private var activeLocationJob: Job? = null
    private var locationUpdatesRegistered = false
    private var lastLightColors: NoorColors = NoorColors()
    private val rawCoordPattern = Regex("""^-?\d+\.\d+,\s*-?\d+\.\d+$""")
    private var pendingTasbeehCount: Int? = null
    private var pendingTasbeehTarget: Int? = null
    private var pendingDhikr: DhikrPreset? = null
    private var hasPendingDuroodOverride: Boolean = false
    private var pendingDuroodId: String? = null
    private var pendingTasbeehModelId: String? = null

    private val movementLocationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            if (!LiveLocationHelper.isValidCoordinate(location.latitude, location.longitude)) return
            handleVerifiedFix(
                VerifiedLocationResult.Fix(
                    location = location,
                    isMock = LiveLocationHelper.isMockLocation(location) || LiveLocationHelper.isRunningOnEmulator(),
                    provider = location.provider ?: "gps",
                ),
                doneLabel = null,
            )
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
        override fun onProviderEnabled(provider: String) = Unit
        override fun onProviderDisabled(provider: String) = Unit
    }

    private val _uiState = MutableStateFlow(NoorUiState())
    val uiState: StateFlow<NoorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // Immediately purge any legacy unverified/stale coordinates & prayer cache (v1 -> v2)
            repository.purgeLegacyUnverifiedLocationIfNeeded()
        }

        viewModelScope.launch {
            repository.preferencesFlow.collect { prefs ->
                val now = System.currentTimeMillis()

                _uiState.update { current ->
                    val resolvedTzId = if (prefs.latitude != null && prefs.longitude != null) {
                        prefs.locationTimeZoneId?.takeIf {
                            it.isNotBlank() && TimeZone.getTimeZone(it).id == it
                        } ?: LiveLocationTimeZone.timeZoneFor(prefs.latitude, prefs.longitude).id
                    } else {
                        TimeZone.getDefault().id
                    }
                    val tz = TimeZone.getTimeZone(resolvedTzId)
                    val currentDateKey = IslamicCalculations.localDateKey(now, tz)

                    val effectiveSource = when {
                        prefs.latitude == null || prefs.longitude == null -> LocationSource.NONE
                        current.locationSource == LocationSource.LIVE_GPS &&
                            prefs.locationSource == LocationSource.CACHED -> LocationSource.LIVE_GPS
                        else -> prefs.locationSource
                    }

                    // Discard cached timetable if stored coordinates or timezone don't match active prefs
                    val usableCache = if (prefs.latitude == null || prefs.longitude == null) {
                        null
                    } else {
                        (current.cachedTimetable ?: prefs.cachedTimetable)?.takeIf {
                            kotlin.math.abs(it.lat - prefs.latitude) < 0.001 &&
                                kotlin.math.abs(it.lon - prefs.longitude) < 0.001 &&
                                it.timeZoneId == resolvedTzId
                        }
                    }

                    if (!prefs.colors.isDark) {
                        lastLightColors = prefs.colors
                    }
                    val resolvedCount = pendingTasbeehCount?.let { pending ->
                        if (prefs.tasbeehCount == pending) {
                            pendingTasbeehCount = null
                            prefs.tasbeehCount
                        } else {
                            current.tasbeehCount
                        }
                    } ?: prefs.tasbeehCount

                    val resolvedTarget = pendingTasbeehTarget?.let { pending ->
                        if (prefs.tasbeehTarget == pending) {
                            pendingTasbeehTarget = null
                            prefs.tasbeehTarget
                        } else {
                            current.tasbeehTarget
                        }
                    } ?: prefs.tasbeehTarget

                    val resolvedDhikr = pendingDhikr?.let { pending ->
                        if (prefs.selectedDhikr == pending) {
                            pendingDhikr = null
                            prefs.selectedDhikr
                        } else {
                            current.selectedDhikr
                        }
                    } ?: prefs.selectedDhikr

                    val resolvedDuroodId = if (hasPendingDuroodOverride) {
                        if (prefs.selectedDuroodId == pendingDuroodId) {
                            hasPendingDuroodOverride = false
                            pendingDuroodId = null
                            prefs.selectedDuroodId
                        } else {
                            current.selectedDuroodId
                        }
                    } else {
                        prefs.selectedDuroodId
                    }

                    val resolvedModelId = pendingTasbeehModelId?.let { pending ->
                        if (prefs.tasbeehModelId == pending) {
                            pendingTasbeehModelId = null
                            prefs.tasbeehModelId
                        } else {
                            current.tasbeehModelId
                        }
                    } ?: prefs.tasbeehModelId

                    val updated = current.copy(
                        colors = prefs.colors,
                        shadowDepth = prefs.shadowDepth,
                        cornerRadiusDp = prefs.cornerRadiusDp,
                        language = prefs.language,
                        volume = prefs.volume,
                        hijriAdjustment = prefs.hijriAdjustment,
                        is24HourFormat = prefs.is24HourFormat,
                        latitude = prefs.latitude,
                        longitude = prefs.longitude,
                        locationName = prefs.locationName,
                        locationCountryCode = prefs.locationCountryCode,
                        locationSource = effectiveSource,
                        isLiveLocation = effectiveSource == LocationSource.LIVE_GPS,
                        isCustomLocation = prefs.isCustomLocation,
                        timeZoneId = resolvedTzId,
                        calcMethod = prefs.calcMethod,
                        asrMethod = prefs.asrMethod,
                        prayerOffsets = prefs.prayerOffsets,
                        cachedTimetable = usableCache,
                        tasbeehCount = resolvedCount,
                        tasbeehTarget = resolvedTarget,
                        selectedDhikr = resolvedDhikr,
                        selectedDuroodId = resolvedDuroodId,
                        tasbeehModelId = resolvedModelId,
                        lastReadAyah = prefs.lastReadAyah,
                        selectedWatchDialId = prefs.selectedWatchDialId,
                        customDialName = prefs.customDialName,
                        customDialTopLabel = prefs.customDialTopLabel,
                        customDialFontId = prefs.customDialFontId,
                        customDialImagePath = prefs.customDialImagePath,
                        customDialImageVersion = prefs.customDialImageVersion,
                        watchShowBezelCrown = prefs.watchShowBezelCrown,
                        watchShowGlass = prefs.watchShowGlass,
                        watchShowMarkers = prefs.watchShowMarkers,
                    )
                    reconcileTimetableState(updated, now, tz, currentDateKey, persistIfRecomputed = true)
                }

                val v = (prefs.volume / 100f).coerceIn(0f, 1f)
                runCatching { mediaPlayer?.setVolume(v, v) }
            }
        }

        // Lightweight 1-second ticker: O(1) lookup from cached timetable; only recomputes Adhan on
        // midnight/date change, timezone change, location change, method/madhhab or offset change.
        viewModelScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                val player = mediaPlayer
                val playing = isPlayerPrepared && runCatching { player?.isPlaying == true }.getOrDefault(false)
                val posMs = if (isPlayerPrepared && player != null) {
                    runCatching { player.currentPosition }.getOrDefault(0)
                } else {
                    _uiState.value.audioPositionMs
                }
                val durMs = if (isPlayerPrepared && player != null) {
                    runCatching { player.duration.coerceAtLeast(0) }.getOrDefault(0)
                } else {
                    _uiState.value.audioDurationMs
                }

                _uiState.update { current ->
                    val tzId = if (current.latitude != null && current.longitude != null) {
                        current.timeZoneId.takeIf {
                            it.isNotBlank() && TimeZone.getTimeZone(it).id == it
                        } ?: LiveLocationTimeZone.timeZoneFor(current.latitude, current.longitude).id
                    } else {
                        TimeZone.getDefault().id
                    }
                    val tz = TimeZone.getTimeZone(tzId)
                    val dateKey = IslamicCalculations.localDateKey(now, tz)
                    val base = current.copy(
                        nowMillis = now,
                        timeZoneId = tzId,
                        isAudioPlaying = playing,
                        audioPositionMs = posMs,
                        audioDurationMs = durMs,
                    )
                    reconcileTimetableState(base, now, tz, dateKey, persistIfRecomputed = true)
                }
                delay(1000L)
            }
        }
    }

    /**
     * Reuses the cached timetable whenever date, timezone, coordinates, method, madhhab,
     * and mosque offsets match. Recomputes via Adhan only when one of those inputs changes.
     */
    private fun reconcileTimetableState(
        state: NoorUiState,
        nowMillis: Long,
        tz: TimeZone,
        dateKey: String,
        persistIfRecomputed: Boolean,
    ): NoorUiState {
        val lat = state.latitude
        val lon = state.longitude
        val existing = state.cachedTimetable

        if (lat == null || lon == null || !LiveLocationHelper.isValidCoordinate(lat, lon)) {
            if (existing != null) {
                // Keep showing cached timetable marked clearly as stale if coordinates are missing
                val next = IslamicCalculations.resolveNextPrayerFromCache(nowMillis, existing)
                return state.copy(
                    todayPrayers = existing.toPrayerEntries(),
                    nextPrayer = next,
                    isTimetableStale = true,
                )
            }
            return state.copy(
                todayPrayers = null,
                nextPrayer = null,
                isTimetableStale = false,
            )
        }

        val matches = existing != null && existing.matches(
            expectedDateKey = dateKey,
            expectedTimeZoneId = tz.id,
            expectedLat = lat,
            expectedLon = lon,
            method = state.calcMethod,
            asr = state.asrMethod,
            expectedOffsets = state.prayerOffsets,
        )

        val activeTable: CachedPrayerTimetable = if (matches) {
            existing
        } else {
            val fresh = IslamicCalculations.buildCachedTimetable(
                dateMillis = nowMillis,
                lat = lat,
                lon = lon,
                method = state.calcMethod,
                asrMethod = state.asrMethod,
                offsets = state.prayerOffsets,
                timeZone = tz,
            )
            val canPersist = persistIfRecomputed &&
                state.locationSource != LocationSource.UNVERIFIED &&
                state.locationSource != LocationSource.NONE
            if (canPersist) {
                val app = getApplication<Application>()
                viewModelScope.launch { repository.saveCachedTimetable(fresh) }
                runCatching {
                    AzaanScheduler.saveConfig(
                        context = app,
                        lat = lat,
                        lon = lon,
                        timeZone = tz,
                        method = state.calcMethod,
                        asr = state.asrMethod,
                        offsets = state.prayerOffsets,
                    )
                    AzaanScheduler.rescheduleFromSaved(app)
                }
            }
            fresh
        }

        val next = IslamicCalculations.resolveNextPrayerFromCache(nowMillis, activeTable)
        val stale = activeTable.isStaleFor(nowMillis, dateKey, tz.id) ||
            state.locationSource == LocationSource.CACHED ||
            state.locationSource == LocationSource.UNVERIFIED
        return state.copy(
            cachedTimetable = activeTable,
            todayPrayers = activeTable.toPrayerEntries(),
            nextPrayer = next,
            isTimetableStale = stale,
        )
    }

    private val backStack = ArrayDeque<NoorScreen>()

    fun navigateTo(screen: NoorScreen, addToBackStack: Boolean = true) {
        _uiState.update { state ->
            if (state.currentScreen == screen) return@update state
            if (state.currentScreen == NoorScreen.QIBLA && screen != NoorScreen.QIBLA) {
                unregisterCompass()
            }
            if (addToBackStack) {
                if (screen.isTopLevel) {
                    backStack.clear()
                } else {
                    backStack.addLast(state.currentScreen)
                }
            }
            state.copy(
                previousScreen = state.currentScreen,
                currentScreen = screen,
                compassEnabled = if (screen == NoorScreen.QIBLA) state.compassEnabled else false,
            )
        }
    }

    fun navigateBack() {
        val target = if (backStack.isNotEmpty()) {
            backStack.removeLast()
        } else {
            when (_uiState.value.currentScreen) {
                NoorScreen.STUDIO, NoorScreen.DUA, NoorScreen.TASBEEH, NoorScreen.INFO -> NoorScreen.MORE
                else -> NoorScreen.HOME
            }
        }
        navigateTo(target, addToBackStack = false)
    }

    fun setLanguage(language: AppLanguage) {
        _uiState.update { it.copy(language = language) }
        viewModelScope.launch { repository.saveLanguage(language) }
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 100f)
        _uiState.update { it.copy(volume = clamped) }
        val v = clamped / 100f
        runCatching { mediaPlayer?.setVolume(v, v) }
        runCatching { AzaanScheduler.saveVolume(getApplication<Application>(), v) }
        viewModelScope.launch { repository.saveVolume(clamped) }
    }

    fun toggleClockFormat() {
        val next = !_uiState.value.is24HourFormat
        _uiState.update { it.copy(is24HourFormat = next) }
        viewModelScope.launch { repository.saveClockFormat(next) }
    }

    fun selectWatchDial(dialId: String) {
        _uiState.update { it.copy(selectedWatchDialId = dialId) }
        viewModelScope.launch { repository.saveWatchDial(dialId) }
    }

    fun toggleWatchBezelCrown() {
        val next = !_uiState.value.watchShowBezelCrown
        _uiState.update { it.copy(watchShowBezelCrown = next) }
        viewModelScope.launch { repository.saveWatchShowBezelCrown(next) }
    }

    fun toggleWatchGlass() {
        val next = !_uiState.value.watchShowGlass
        _uiState.update { it.copy(watchShowGlass = next) }
        viewModelScope.launch { repository.saveWatchShowGlass(next) }
    }

    fun toggleWatchMarkers() {
        val next = !_uiState.value.watchShowMarkers
        _uiState.update { it.copy(watchShowMarkers = next) }
        viewModelScope.launch { repository.saveWatchShowMarkers(next) }
    }

    fun updateCustomDialName(name: String) {
        val trimmed = name.take(28)
        _uiState.update { it.copy(customDialName = trimmed) }
        viewModelScope.launch { repository.saveCustomDialName(trimmed) }
    }

    fun updateCustomDialTopLabel(label: String) {
        val trimmed = label.take(22)
        _uiState.update { it.copy(customDialTopLabel = trimmed) }
        viewModelScope.launch { repository.saveCustomDialTopLabel(trimmed) }
    }

    fun updateCustomDialFont(fontId: String) {
        val safeId = CustomDialFont.fromId(fontId).id
        _uiState.update { it.copy(customDialFontId = safeId) }
        viewModelScope.launch { repository.saveCustomDialFontId(safeId) }
    }

    fun saveCustomDialImage(uri: Uri) {
        val app = getApplication<Application>()
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val resolver = app.contentResolver
                    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    resolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, boundsOpts)
                    }
                    val maxDim = 512
                    var sampleSize = 1
                    val srcMax = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
                    while (srcMax / sampleSize > maxDim * 2) {
                        sampleSize *= 2
                    }
                    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                    val decoded = resolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, decodeOpts)
                    } ?: return@runCatching null

                    val orientation = runCatching {
                        resolver.openInputStream(uri)?.use { stream ->
                            ExifInterface(stream).getAttributeInt(
                                ExifInterface.TAG_ORIENTATION,
                                ExifInterface.ORIENTATION_NORMAL,
                            )
                        } ?: ExifInterface.ORIENTATION_NORMAL
                    }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

                    val rotated = applyExifRotation(decoded, orientation)
                    val scaled = scaleBitmapDown(rotated, maxDim)
                    val outFile = File(app.filesDir, CUSTOM_DIAL_IMAGE_FILENAME)
                    FileOutputStream(outFile).use { fos ->
                        scaled.compress(Bitmap.CompressFormat.JPEG, 90, fos)
                    }
                    if (scaled !== rotated) scaled.recycle()
                    if (rotated !== decoded) rotated.recycle()
                    decoded.recycle()
                    outFile.absolutePath
                }.getOrNull()
            } ?: return@launch

            val version = System.currentTimeMillis()
            _uiState.update {
                it.copy(
                    selectedWatchDialId = WatchDial.CUSTOM_PHOTO_NAME.id,
                    customDialImagePath = savedPath,
                    customDialImageVersion = version,
                )
            }
            repository.saveWatchDial(WatchDial.CUSTOM_PHOTO_NAME.id)
            repository.saveCustomDialImage(savedPath, version)
        }
    }

    fun resetCustomDialImage() {
        val app = getApplication<Application>()
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                runCatching {
                    val outFile = File(app.filesDir, CUSTOM_DIAL_IMAGE_FILENAME)
                    if (outFile.exists()) outFile.delete()
                }
            }
            val version = System.currentTimeMillis()
            _uiState.update {
                it.copy(
                    customDialImagePath = null,
                    customDialImageVersion = version,
                )
            }
            repository.saveCustomDialImage(null, version)
        }
    }

    private fun applyExifRotation(bitmap: Bitmap, orientation: Int): Bitmap {
        val angle = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return bitmap
        }
        val matrix = Matrix().apply { postRotate(angle) }
        return runCatching {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }.getOrDefault(bitmap)
    }

    private fun scaleBitmapDown(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val longest = maxOf(w, h)
        if (longest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / longest.toFloat()
        val targetW = (w * ratio).toInt().coerceAtLeast(1)
        val targetH = (h * ratio).toInt().coerceAtLeast(1)
        return runCatching {
            Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
        }.getOrDefault(bitmap)
    }

    fun addAudioTracks(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val app = getApplication<Application>()
        val cr = app.contentResolver
        val added = mutableListOf<AudioTrackItem>()
        uris.forEach { uri ->
            runCatching {
                cr.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val displayName = resolveTrackTitle(cr, uri)
            added.add(AudioTrackItem(uriString = uri.toString(), title = displayName))
        }
        if (added.isEmpty()) return
        val currentList = _uiState.value.audioPlaylist
        val existingUris = currentList.map { it.uriString }.toSet()
        val uniqueNew = added.filterNot { it.uriString in existingUris }
        val updated = currentList + uniqueNew
        val targetIndex = if (uniqueNew.isNotEmpty()) currentList.size else 0
        _uiState.update {
            it.copy(
                audioPlaylist = updated,
                currentTrackIndex = targetIndex,
            )
        }
        playTrackAt(targetIndex, updated)
    }

    private fun resolveTrackTitle(cr: android.content.ContentResolver, uri: Uri): String {
        val queried = runCatching {
            cr.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
        val raw = queried?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment ?: "Audio Track"
        return raw.substringBeforeLast('.').ifBlank { raw }
    }

    fun togglePlayPause() {
        val state = _uiState.value
        if (state.audioPlaylist.isEmpty()) return
        val player = mediaPlayer
        if (player != null && isPlayerPrepared) {
            runCatching {
                if (player.isPlaying) {
                    player.pause()
                    _uiState.update { it.copy(isAudioPlaying = false) }
                } else {
                    player.start()
                    _uiState.update { it.copy(isAudioPlaying = true) }
                }
            }
        } else {
            val idx = state.currentTrackIndex.coerceIn(0, state.audioPlaylist.lastIndex)
            playTrackAt(idx, state.audioPlaylist)
        }
    }

    fun skipNextTrack() {
        val list = _uiState.value.audioPlaylist
        if (list.isEmpty()) return
        val next = (_uiState.value.currentTrackIndex + 1) % list.size
        playTrackAt(next, list)
    }

    fun skipPrevTrack() {
        val list = _uiState.value.audioPlaylist
        if (list.isEmpty()) return
        val prev = if (_uiState.value.currentTrackIndex <= 0) list.lastIndex else _uiState.value.currentTrackIndex - 1
        playTrackAt(prev, list)
    }

    private fun playTrackAt(index: Int, playlist: List<AudioTrackItem>) {
        val track = playlist.getOrNull(index) ?: return
        releaseMediaPlayer()
        val app = getApplication<Application>()
        val vol = (_uiState.value.volume / 100f).coerceIn(0f, 1f)
        _uiState.update {
            it.copy(
                currentTrackIndex = index,
                audioPositionMs = 0,
                audioDurationMs = 0,
                isAudioPlaying = false,
            )
        }
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build(),
                )
                setDataSource(app, Uri.parse(track.uriString))
                setVolume(vol, vol)
                setOnPreparedListener { ready ->
                    isPlayerPrepared = true
                    ready.start()
                    _uiState.update {
                        it.copy(
                            isAudioPlaying = true,
                            audioDurationMs = ready.duration.coerceAtLeast(0),
                            audioPositionMs = 0,
                        )
                    }
                }
                setOnCompletionListener { skipNextTrack() }
                setOnErrorListener { _, _, _ ->
                    isPlayerPrepared = false
                    _uiState.update { it.copy(isAudioPlaying = false) }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        }
    }

    private fun releaseMediaPlayer() {
        isPlayerPrepared = false
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }

    fun adjustHijri(delta: Int) {
        val next = (_uiState.value.hijriAdjustment + delta).coerceIn(-2, 2)
        _uiState.update { it.copy(hijriAdjustment = next) }
        viewModelScope.launch { repository.saveHijriAdjustment(next) }
    }

    private fun resolveActiveTimeZone(state: NoorUiState): TimeZone {
        val tzId = if (state.latitude != null && state.longitude != null) {
            state.timeZoneId.takeIf {
                it.isNotBlank() && TimeZone.getTimeZone(it).id == it
            } ?: LiveLocationTimeZone.timeZoneFor(state.latitude, state.longitude).id
        } else {
            TimeZone.getDefault().id
        }
        return TimeZone.getTimeZone(tzId)
    }

    fun setCalcMethod(method: CalcMethod) {
        val now = System.currentTimeMillis()
        _uiState.update { current ->
            val tz = resolveActiveTimeZone(current)
            val dateKey = IslamicCalculations.localDateKey(now, tz)
            reconcileTimetableState(
                current.copy(calcMethod = method, timeZoneId = tz.id),
                now,
                tz,
                dateKey,
                persistIfRecomputed = true,
            )
        }
        viewModelScope.launch { repository.saveCalcMethod(method) }
    }

    fun setAsrMethod(method: AsrMethod) {
        val now = System.currentTimeMillis()
        _uiState.update { current ->
            val tz = resolveActiveTimeZone(current)
            val dateKey = IslamicCalculations.localDateKey(now, tz)
            reconcileTimetableState(
                current.copy(asrMethod = method, timeZoneId = tz.id),
                now,
                tz,
                dateKey,
                persistIfRecomputed = true,
            )
        }
        viewModelScope.launch { repository.saveAsrMethod(method) }
    }

    fun adjustPrayerOffset(prayerIndex: Int, deltaMinutes: Int) {
        val now = System.currentTimeMillis()
        var updatedOffsets = _uiState.value.prayerOffsets
        _uiState.update { current ->
            val tz = resolveActiveTimeZone(current)
            val dateKey = IslamicCalculations.localDateKey(now, tz)
            updatedOffsets = current.prayerOffsets.withOffset(
                prayerIndex,
                current.prayerOffsets.get(prayerIndex) + deltaMinutes,
            )
            reconcileTimetableState(
                current.copy(prayerOffsets = updatedOffsets, timeZoneId = tz.id),
                now,
                tz,
                dateKey,
                persistIfRecomputed = true,
            )
        }
        viewModelScope.launch { repository.savePrayerOffsets(updatedOffsets) }
    }

    fun resetPrayerOffsets() {
        val now = System.currentTimeMillis()
        val zero = PrayerOffsets()
        _uiState.update { current ->
            val tz = resolveActiveTimeZone(current)
            val dateKey = IslamicCalculations.localDateKey(now, tz)
            reconcileTimetableState(
                current.copy(prayerOffsets = zero, timeZoneId = tz.id),
                now,
                tz,
                dateKey,
                persistIfRecomputed = true,
            )
        }
        viewModelScope.launch { repository.savePrayerOffsets(zero) }
    }

    fun markLocationPermissionRequested() {
        _uiState.update { it.copy(hasRequestedLocationOnLaunch = true) }
    }

    fun startLiveLocationTracking() {
        val app = getApplication<Application>()
        if (locationUpdatesRegistered || !LiveLocationHelper.hasLocationPermission(app)) return
        locationUpdatesRegistered = LiveLocationHelper.startForegroundUpdates(app, movementLocationListener)
    }

    fun stopLiveLocationTracking() {
        if (!locationUpdatesRegistered) return
        val app = getApplication<Application>()
        LiveLocationHelper.stopForegroundUpdates(app, movementLocationListener)
        locationUpdatesRegistered = false
    }

    fun refreshLiveLocation(
        preferFresh: Boolean = false,
        locatingLabel: String? = null,
        doneLabel: String? = null,
        fallbackLabel: String? = null,
    ) {
        val app = getApplication<Application>()
        if (!LiveLocationHelper.hasLocationPermission(app)) {
            if (fallbackLabel != null) {
                _uiState.update { it.copy(locationStatus = fallbackLabel) }
            }
            return
        }
        if (!LiveLocationHelper.isLocationServiceEnabled(app)) {
            _uiState.update {
                val keepManual = it.locationSource == LocationSource.MANUAL && it.latitude != null
                it.copy(
                    locationStatus = "GPS off · enable or pick city",
                    isLiveLocation = false,
                    locationSource = when {
                        keepManual -> LocationSource.MANUAL
                        it.latitude != null -> LocationSource.CACHED
                        else -> LocationSource.NONE
                    },
                    isTimetableStale = if (keepManual) false else it.cachedTimetable != null,
                )
            }
            return
        }
        // Never treat emulator virtual GPS (e.g., cloud US-West coordinates) as real Live GPS.
        if (LiveLocationHelper.isRunningOnEmulator()) {
            _uiState.update { current ->
                val hasManual = current.locationSource == LocationSource.MANUAL && current.latitude != null
                current.copy(
                    locationStatus = "Emulator GPS · Tap Location set",
                    isLiveLocation = false,
                    locationSource = if (hasManual) LocationSource.MANUAL else LocationSource.UNVERIFIED,
                )
            }
            return
        }
        if (locatingLabel != null) {
            _uiState.update { it.copy(locationStatus = locatingLabel) }
        }
        activeLocationCancelSignal?.cancel()
        activeLocationCancelSignal = null
        activeLocationJob?.cancel()

        val stateSnap = _uiState.value
        activeLocationJob = viewModelScope.launch {
            val result = LiveLocationTimeZone.load(
                context = app,
                method = stateSnap.calcMethod,
                asrMethod = stateSnap.asrMethod,
                offsets = stateSnap.prayerOffsets,
            )
            if (result == null) {
                _uiState.update {
                    val keepManual = it.locationSource == LocationSource.MANUAL && it.latitude != null
                    it.copy(
                        locationStatus = fallbackLabel ?: "Unable to obtain a fresh GPS fix.",
                        isLiveLocation = false,
                        locationSource = when {
                            keepManual -> LocationSource.MANUAL
                            it.latitude != null -> LocationSource.CACHED
                            else -> LocationSource.NONE
                        },
                        isTimetableStale = if (keepManual) false else it.cachedTimetable != null,
                    )
                }
                return@launch
            }
            val loc = result.location
            if (!LiveLocationHelper.isValidCoordinate(loc.lat, loc.lon)) return@launch

            val hasVerifiedName = !rawCoordPattern.matches(loc.cityName.trim())
            val source = if (hasVerifiedName) LocationSource.LIVE_GPS else LocationSource.UNVERIFIED
            val statusMsg = if (hasVerifiedName) doneLabel else "Location unverified · retry GPS"
            val countryCode = if (LiveLocationHelper.isWithinIndia(loc.lat, loc.lon)) "IN" else null

            applyLiveLocationResult(
                result = result,
                cityName = loc.cityName,
                source = source,
                countryCode = countryCode,
                statusMessage = statusMsg,
                persist = hasVerifiedName,
            )
        }
    }

    private fun handleVerifiedFix(fix: VerifiedLocationResult.Fix, doneLabel: String?) {
        val loc = fix.location
        if (!LiveLocationHelper.isValidCoordinate(loc.latitude, loc.longitude)) return

        // Never treat mock or emulator virtual GPS (e.g., cloud US-West coordinates) as real Live GPS.
        // Keep the user's chosen manual city intact, or leave location unset prompting city selection.
        if (fix.isMock) {
            _uiState.update { current ->
                val hasManual = current.locationSource == LocationSource.MANUAL && current.latitude != null
                val msg = if (LiveLocationHelper.isRunningOnEmulator()) {
                    "Emulator GPS · Tap Location set"
                } else {
                    "Simulated GPS · Tap Location set"
                }
                current.copy(
                    locationStatus = msg,
                    isLiveLocation = false,
                    locationSource = if (hasManual) LocationSource.MANUAL else LocationSource.UNVERIFIED,
                )
            }
            return
        }

        val app = getApplication<Application>()
        val stateSnap = _uiState.value
        activeLocationJob?.cancel()
        activeLocationJob = viewModelScope.launch {
            val result = LiveLocationTimeZone.load(
                context = app,
                method = stateSnap.calcMethod,
                asrMethod = stateSnap.asrMethod,
                offsets = stateSnap.prayerOffsets,
                manualLat = loc.latitude,
                manualLon = loc.longitude,
            ) ?: return@launch

            val hasVerifiedName = !rawCoordPattern.matches(result.location.cityName.trim())
            val source = if (hasVerifiedName) LocationSource.LIVE_GPS else LocationSource.UNVERIFIED
            val statusMsg = if (hasVerifiedName) doneLabel else "Location unverified · retry GPS"
            val countryCode = if (LiveLocationHelper.isWithinIndia(loc.latitude, loc.longitude)) "IN" else null
            val gpsAccuracy = if (loc.hasAccuracy() && loc.accuracy.isFinite() && loc.accuracy > 0f) loc.accuracy else null
            val altitude = if (loc.hasAltitude() && loc.altitude.isFinite()) loc.altitude else null
            val declination = computeMagneticDeclination(loc.latitude, loc.longitude, altitude ?: 0.0)

            _uiState.update {
                it.copy(
                    gpsAccuracyMeters = gpsAccuracy,
                    userAltitudeMeters = altitude,
                    magneticDeclinationDeg = declination,
                )
            }

            applyLiveLocationResult(
                result = result,
                cityName = result.location.cityName,
                source = source,
                countryCode = countryCode,
                statusMessage = statusMsg,
                persist = hasVerifiedName,
            )
        }
    }

    fun setPrayerTimeZone(timeZoneId: String) {
        val tz = TimeZone.getTimeZone(timeZoneId)
        if (tz.id != timeZoneId) return
        val now = System.currentTimeMillis()
        val dateKey = IslamicCalculations.localDateKey(now, tz)
        _uiState.update { current ->
            val updated = current.copy(
                timeZoneId = tz.id,
                cachedTimetable = null, // Force clean recalculation in the new timezone
            )
            reconcileTimetableState(updated, now, tz, dateKey, persistIfRecomputed = true)
        }
        viewModelScope.launch { repository.saveTimeZoneId(tz.id) }
    }

    fun selectManualCity(city: ManualCity, statusMessage: String? = null) {
        val app = getApplication<Application>()
        val stateSnap = _uiState.value
        activeLocationJob?.cancel()
        activeLocationJob = viewModelScope.launch {
            val result = LiveLocationTimeZone.load(
                context = app,
                method = stateSnap.calcMethod,
                asrMethod = stateSnap.asrMethod,
                offsets = stateSnap.prayerOffsets,
                manualLat = city.lat,
                manualLon = city.lon,
            ) ?: return@launch
            val resolvedCityName = result.location.cityName
                .takeIf { it.isNotBlank() && !rawCoordPattern.matches(it.trim()) }
                ?: city.displayName
            applyLiveLocationResult(
                result = result,
                cityName = resolvedCityName,
                source = LocationSource.MANUAL,
                countryCode = city.countryCode,
                statusMessage = statusMessage,
                persist = true,
            )
        }
    }

    fun setLocation(lat: Double, lon: Double, statusMessage: String? = null) {
        if (!LiveLocationHelper.isValidCoordinate(lat, lon)) return
        val app = getApplication<Application>()
        val stateSnap = _uiState.value
        activeLocationJob?.cancel()
        activeLocationJob = viewModelScope.launch {
            val result = LiveLocationTimeZone.load(
                context = app,
                method = stateSnap.calcMethod,
                asrMethod = stateSnap.asrMethod,
                offsets = stateSnap.prayerOffsets,
                manualLat = lat,
                manualLon = lon,
            ) ?: return@launch
            val countryCode = if (LiveLocationHelper.isWithinIndia(lat, lon)) "IN" else null
            applyLiveLocationResult(
                result = result,
                cityName = result.location.cityName,
                source = LocationSource.MANUAL,
                countryCode = countryCode,
                statusMessage = statusMessage,
                persist = true,
            )
        }
    }

    fun confirmLiveLocation(live: LiveLocation, statusMessage: String? = null) {
        if (!LiveLocationHelper.isValidCoordinate(live.lat, live.lon)) return
        activeLocationJob?.cancel()
        activeLocationCancelSignal?.cancel()
        activeLocationCancelSignal = null

        val now = System.currentTimeMillis()
        val stateSnap = _uiState.value
        val tz = live.timeZone
        val table = IslamicCalculations.buildCachedTimetable(
            dateMillis = now,
            lat = live.lat,
            lon = live.lon,
            method = stateSnap.calcMethod,
            asrMethod = stateSnap.asrMethod,
            offsets = stateSnap.prayerOffsets,
            timeZone = tz,
        )
        val hasVerifiedName = live.cityName.isNotBlank() && !rawCoordPattern.matches(live.cityName.trim())
        val isRealDevice = !LiveLocationHelper.isRunningOnEmulator()
        val source = if (hasVerifiedName && isRealDevice) LocationSource.LIVE_GPS else LocationSource.UNVERIFIED
        val countryCode = if (LiveLocationHelper.isWithinIndia(live.lat, live.lon)) "IN" else null

        applyLiveLocationResult(
            result = LiveLocationResult(location = live, timetable = table),
            cityName = live.cityName,
            source = source,
            countryCode = countryCode,
            statusMessage = statusMessage,
            persist = true,
        )
    }

    private fun applyLiveLocationResult(
        result: LiveLocationResult,
        cityName: String,
        source: LocationSource,
        countryCode: String?,
        statusMessage: String?,
        persist: Boolean,
    ) {
        val now = System.currentTimeMillis()
        val loc = result.location
        val tz = loc.timeZone
        val table = result.timetable
        val next = IslamicCalculations.resolveNextPrayerFromCache(now, table)

        _uiState.update { current ->
            current.copy(
                latitude = loc.lat,
                longitude = loc.lon,
                locationName = cityName,
                locationCountryCode = countryCode,
                locationSource = source,
                isLiveLocation = source == LocationSource.LIVE_GPS,
                isCustomLocation = true,
                timeZoneId = tz.id,
                cachedTimetable = table,
                todayPrayers = table.toPrayerEntries(),
                nextPrayer = next,
                isTimetableStale = source == LocationSource.UNVERIFIED || source == LocationSource.CACHED,
                locationStatus = statusMessage,
                nowMillis = now,
            )
        }

        if (persist) {
            val app = getApplication<Application>()
            val stateSnap = _uiState.value
            viewModelScope.launch {
                repository.saveLocation(
                    lat = loc.lat,
                    lon = loc.lon,
                    locationName = cityName,
                    countryCode = countryCode,
                    timeZoneId = tz.id,
                    source = source,
                )
                repository.saveCachedTimetable(table)
            }
            runCatching {
                AzaanScheduler.saveConfig(
                    context = app,
                    lat = loc.lat,
                    lon = loc.lon,
                    timeZone = tz,
                    method = stateSnap.calcMethod,
                    asr = stateSnap.asrMethod,
                    offsets = stateSnap.prayerOffsets,
                )
                AzaanScheduler.rescheduleFromSaved(app)
            }
        }
    }

    fun setLocationStatus(message: String?) {
        _uiState.update { it.copy(locationStatus = message) }
    }

    fun applyPreset(preset: NoorPreset) {
        if (!preset.colors.isDark) {
            lastLightColors = preset.colors
        }
        _uiState.update { it.copy(colors = preset.colors) }
        viewModelScope.launch { repository.saveColors(preset.colors) }
    }

    fun toggleDayNight() {
        val current = _uiState.value.colors
        val paired = pairedDayNightVariant(current)
        val target = when {
            paired != null -> {
                if (!current.isDark) lastLightColors = current
                paired
            }
            current.isDark -> if (!lastLightColors.isDark) lastLightColors else NoorColors()
            else -> {
                lastLightColors = current
                NoorPresets.firstOrNull { it.colors.isDark }?.colors ?: current
            }
        }
        _uiState.update { it.copy(colors = target) }
        viewModelScope.launch { repository.saveColors(target) }
    }

    fun updateColorSlot(key: String, hex: String) {
        val updated = _uiState.value.colors.withValue(key, hex)
        if (!updated.isDark) {
            lastLightColors = updated
        }
        _uiState.update { it.copy(colors = updated) }
        viewModelScope.launch { repository.saveColorSlot(key, updated.valueOf(key)) }
    }

    fun setShadowDepth(depth: Float) {
        val clamped = depth.coerceIn(0.3f, 1.8f)
        _uiState.update { it.copy(shadowDepth = clamped) }
        viewModelScope.launch { repository.saveShadowDepth(clamped) }
    }

    fun setCornerRadius(radiusDp: Float) {
        val clamped = radiusDp.coerceIn(12f, 40f)
        _uiState.update { it.copy(cornerRadiusDp = clamped) }
        viewModelScope.launch { repository.saveCornerRadius(clamped) }
    }

    fun resetTheme() {
        _uiState.update {
            it.copy(
                colors = NoorColors(),
                shadowDepth = 1f,
                cornerRadiusDp = 26f,
            )
        }
        viewModelScope.launch { repository.resetTheme() }
    }

    fun incrementTasbeeh() {
        val current = _uiState.value
        val nextCount = if (current.tasbeehCount + 1 > current.tasbeehTarget) 1 else current.tasbeehCount + 1
        pendingTasbeehCount = nextCount
        pendingTasbeehTarget = current.tasbeehTarget
        _uiState.update { it.copy(tasbeehCount = nextCount) }
        triggerTasbeehHaptic(completedTarget = nextCount == current.tasbeehTarget)
        viewModelScope.launch { repository.saveTasbeeh(nextCount, current.tasbeehTarget) }
    }

    fun resetTasbeeh() {
        val target = _uiState.value.tasbeehTarget
        pendingTasbeehCount = 0
        pendingTasbeehTarget = target
        _uiState.update { it.copy(tasbeehCount = 0) }
        viewModelScope.launch { repository.saveTasbeeh(0, target) }
    }

    fun setTasbeehTarget(target: Int) {
        val safeTarget = target.coerceIn(1, 99_999)
        pendingTasbeehCount = 0
        pendingTasbeehTarget = safeTarget
        _uiState.update { it.copy(tasbeehTarget = safeTarget, tasbeehCount = 0) }
        viewModelScope.launch { repository.saveTasbeeh(0, safeTarget) }
    }

    fun selectDhikr(dhikr: DhikrPreset) {
        pendingDhikr = dhikr
        hasPendingDuroodOverride = true
        pendingDuroodId = null
        _uiState.update { it.copy(selectedDhikr = dhikr, selectedDuroodId = null) }
        viewModelScope.launch { repository.saveSelectedDhikr(dhikr) }
    }

    fun selectDurood(duroodId: String) {
        val item = DuroodShareefCollection.fromId(duroodId) ?: return
        hasPendingDuroodOverride = true
        pendingDuroodId = item.id
        _uiState.update { it.copy(selectedDuroodId = item.id) }
        viewModelScope.launch { repository.saveSelectedDuroodId(item.id) }
    }

    fun selectTasbeehModel(modelId: String) {
        val safeId = TasbeehCounterModel.fromId(modelId).id
        pendingTasbeehModelId = safeId
        _uiState.update { it.copy(tasbeehModelId = safeId) }
        viewModelScope.launch { repository.saveTasbeehModelId(safeId) }
    }

    fun selectLastReadAyah(ayah: Int) {
        val clamped = ayah.coerceIn(1, 7)
        _uiState.update { it.copy(lastReadAyah = clamped) }
        viewModelScope.launch { repository.saveLastReadAyah(clamped) }
    }

    private fun triggerTasbeehHaptic(completedTarget: Boolean) {
        try {
            val app = getApplication<Application>()
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = app.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator == null || !vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (completedTarget) {
                    vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0L, 60L, 40L, 60L), -1))
                } else {
                    vibrator.vibrate(VibrationEffect.createOneShot(15L, VibrationEffect.DEFAULT_AMPLITUDE))
                }
            } else {
                @Suppress("DEPRECATION")
                if (completedTarget) {
                    vibrator.vibrate(longArrayOf(0L, 60L, 40L, 60L), -1)
                } else {
                    vibrator.vibrate(15L)
                }
            }
        } catch (_: Throwable) {
            // Gracefully ignore if vibration unavailable
        }
    }

    fun toggleCompass(unavailableMessage: String) {
        if (_uiState.value.compassEnabled) {
            unregisterCompass()
            smoothedHeading = null
            _uiState.update {
                it.copy(
                    compassEnabled = false,
                    compassError = null,
                    compassHeadingDeg = null,
                    compassAccuracy = null,
                )
            }
            return
        }

        smoothedHeading = null
        if (registerCompassListeners()) {
            _uiState.update { it.copy(compassEnabled = true, compassError = null) }
        } else {
            _uiState.update { it.copy(compassEnabled = false, compassError = unavailableMessage) }
        }
    }

    fun resumeCompassIfEnabled() {
        val state = _uiState.value
        if (state.currentScreen == NoorScreen.QIBLA && state.compassEnabled) {
            registerCompassListeners()
        }
    }

    private fun registerCompassListeners(): Boolean = when {
        rotationSensor != null -> sensorManager.registerListener(
            this,
            rotationSensor,
            SensorManager.SENSOR_DELAY_UI,
        )
        accelSensor != null && magnetSensor != null -> {
            val a = sensorManager.registerListener(this, accelSensor, SensorManager.SENSOR_DELAY_UI)
            val m = sensorManager.registerListener(this, magnetSensor, SensorManager.SENSOR_DELAY_UI)
            a && m
        }
        else -> false
    }

    fun unregisterCompass() {
        sensorManager.unregisterListener(this)
    }

    private fun computeMagneticDeclination(lat: Double, lon: Double, altitudeMeters: Double): Float {
        val key = (lat * 10).toInt() to (lon * 10).toInt()
        val cached = cachedDeclinationDeg
        if (cached != null && cachedDeclinationKey == key) return cached
        val declination = try {
            GeomagneticField(
                lat.toFloat(),
                lon.toFloat(),
                altitudeMeters.toFloat(),
                System.currentTimeMillis(),
            ).declination
        } catch (_: Throwable) {
            0f
        }
        cachedDeclinationKey = key
        cachedDeclinationDeg = declination
        return declination
    }

    private fun azimuthFromRotationMatrix(rawMatrix: FloatArray): Float? {
        val rotation = try {
            displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
        } catch (_: Throwable) {
            Surface.ROTATION_0
        }
        val (axisX, axisY) = when (rotation) {
            Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
            Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
            Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
            else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
        }
        val remappedOk = SensorManager.remapCoordinateSystem(rawMatrix, axisX, axisY, remappedRotationMatrix)
        val matrixToUse = if (remappedOk) remappedRotationMatrix else rawMatrix
        SensorManager.getOrientation(matrixToUse, orientationAngles)
        val deg = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
        return if (deg.isFinite()) deg else null
    }

    override fun onSensorChanged(event: SensorEvent) {
        val rawMagneticDeg: Float? = when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                azimuthFromRotationMatrix(rotationMatrix)
            }
            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, accelReading, 0, 3)
                hasAccel = true
                computeFallbackHeading()
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                System.arraycopy(event.values, 0, magnetReading, 0, 3)
                hasMagnet = true
                computeFallbackHeading()
            }
            else -> null
        }

        if (rawMagneticDeg != null && rawMagneticDeg.isFinite()) {
            val stateSnap = _uiState.value
            val declination = if (stateSnap.latitude != null && stateSnap.longitude != null) {
                computeMagneticDeclination(
                    stateSnap.latitude,
                    stateSnap.longitude,
                    stateSnap.userAltitudeMeters ?: 0.0,
                )
            } else {
                0f
            }
            val trueNorthDeg = ((rawMagneticDeg + declination) % 360f + 360f) % 360f
            val prev = smoothedHeading
            val next = if (prev == null) {
                trueNorthDeg
            } else {
                var diff = trueNorthDeg - prev
                if (diff > 180f) diff -= 360f
                if (diff < -180f) diff += 360f
                ((prev + diff * 0.22f) % 360f + 360f) % 360f
            }
            smoothedHeading = next
            _uiState.update {
                it.copy(
                    compassHeadingDeg = next,
                    magneticDeclinationDeg = if (it.latitude != null && it.longitude != null) declination else null,
                    compassAccuracy = if (it.compassAccuracy == null && event.accuracy >= 0) event.accuracy else it.compassAccuracy,
                )
            }
        }
    }

    private fun computeFallbackHeading(): Float? {
        if (!hasAccel || !hasMagnet) return null
        val ok = SensorManager.getRotationMatrix(rotationMatrix, null, accelReading, magnetReading)
        if (!ok) return null
        return azimuthFromRotationMatrix(rotationMatrix)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor == null) return
        val relevant = sensor.type == Sensor.TYPE_ROTATION_VECTOR ||
            sensor.type == Sensor.TYPE_MAGNETIC_FIELD
        if (!relevant) return
        _uiState.update { it.copy(compassAccuracy = accuracy) }
    }

    override fun onCleared() {
        activeLocationJob?.cancel()
        activeLocationJob = null
        activeLocationCancelSignal?.cancel()
        activeLocationCancelSignal = null
        stopLiveLocationTracking()
        unregisterCompass()
        releaseMediaPlayer()
        super.onCleared()
    }
}
