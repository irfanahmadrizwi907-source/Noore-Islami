package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.CachedPrayerTimetable
import com.example.domain.INDIA_DEFAULT_HIJRI_ADJ
import com.example.ui.theme.ColorSlots
import com.example.ui.theme.NoorColors
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.TimeZone

private val Context.noorDataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_preferences")

/**
 * Bump when location verification rules change so old unverified/stale/emulator coordinates
 * cached on disk are purged instead of silently masquerading as the user's current location.
 */
private const val CURRENT_LOCATION_SCHEMA_VERSION = 3

data class StoredNoorPrefs(
    val colors: NoorColors = NoorColors(),
    val shadowDepth: Float = 1f,
    val cornerRadiusDp: Float = 26f,
    val language: AppLanguage = AppLanguage.EN,
    val volume: Float = 60f,
    val hijriAdjustment: Int = INDIA_DEFAULT_HIJRI_ADJ,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationName: String? = null,
    val locationCountryCode: String? = null,
    val locationTimeZoneId: String? = null,
    val locationSource: LocationSource = LocationSource.NONE,
    val isLiveLocation: Boolean = false,
    val isCustomLocation: Boolean = false,
    val calcMethod: CalcMethod = CalcMethod.KARACHI,
    val asrMethod: AsrMethod = AsrMethod.HANAFI,
    val prayerOffsets: PrayerOffsets = PrayerOffsets(),
    val cachedTimetable: CachedPrayerTimetable? = null,
    val tasbeehCount: Int = 0,
    val tasbeehTarget: Int = 33,
    val selectedDhikr: DhikrPreset = DhikrPreset.SUBHANALLAH,
    val selectedDuroodId: String? = null,
    val tasbeehModelId: String = DEFAULT_TASBEEH_MODEL_ID,
    val lastReadAyah: Int = 1,
    val is24HourFormat: Boolean = false,
    val selectedWatchDialId: String = WatchDial.DEFAULT.id,
    val customDialName: String = DEFAULT_CUSTOM_DIAL_NAME,
    val customDialTopLabel: String = DEFAULT_CUSTOM_DIAL_TOP_LABEL,
    val customDialFontId: String = DEFAULT_CUSTOM_DIAL_FONT_ID,
    val customDialImagePath: String? = null,
    val customDialImageVersion: Long = 0L,
    val watchShowBezelCrown: Boolean = true,
    val watchShowGlass: Boolean = true,
    val watchShowMarkers: Boolean = true,
)

class NoorPreferencesRepository(context: Context) {
    private val dataStore = context.applicationContext.noorDataStore

    private object Keys {
        val SHADOW_DEPTH = floatPreferencesKey("shadow_depth")
        val CORNER_RADIUS = floatPreferencesKey("corner_radius")
        val LANGUAGE = stringPreferencesKey("language")
        val VOLUME = floatPreferencesKey("volume")
        val HIJRI_ADJ = intPreferencesKey("hijri_adj")
        val LOCATION_SCHEMA_VERSION = intPreferencesKey("location_schema_version")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val LOCATION_NAME = stringPreferencesKey("location_name")
        val LOCATION_COUNTRY_CODE = stringPreferencesKey("location_country_code")
        val LOCATION_TIMEZONE_ID = stringPreferencesKey("location_timezone_id")
        val LOCATION_SOURCE = stringPreferencesKey("location_source")
        val IS_LIVE_LOCATION = booleanPreferencesKey("is_live_location")
        val IS_CUSTOM_LOCATION = booleanPreferencesKey("is_custom_location")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_METHOD = intPreferencesKey("asr_method")
        val PRAYER_OFFSETS = stringPreferencesKey("prayer_offsets")
        val CACHED_TIMETABLE = stringPreferencesKey("cached_timetable")
        val TASBEEH_COUNT = intPreferencesKey("tasbeeh_count")
        val TASBEEH_TARGET = intPreferencesKey("tasbeeh_target")
        val SELECTED_DHIKR = stringPreferencesKey("selected_dhikr")
        val SELECTED_DUROOD_ID = stringPreferencesKey("selected_durood_id")
        val TASBEEH_MODEL_ID = stringPreferencesKey("tasbeeh_model_id")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val IS_24_HOUR_FORMAT = booleanPreferencesKey("is_24_hour_format")
        val WATCH_DIAL_ID = stringPreferencesKey("watch_dial_id")
        val CUSTOM_DIAL_NAME = stringPreferencesKey("custom_dial_name")
        val CUSTOM_DIAL_TOP_LABEL = stringPreferencesKey("custom_dial_top_label")
        val CUSTOM_DIAL_FONT_ID = stringPreferencesKey("custom_dial_font_id")
        val CUSTOM_DIAL_IMAGE_PATH = stringPreferencesKey("custom_dial_image_path")
        val CUSTOM_DIAL_IMAGE_VERSION = stringPreferencesKey("custom_dial_image_version")
        val WATCH_SHOW_BEZEL_CROWN = booleanPreferencesKey("watch_show_bezel_crown")
        val WATCH_SHOW_GLASS = booleanPreferencesKey("watch_show_glass")
        val WATCH_SHOW_MARKERS = booleanPreferencesKey("watch_show_markers")

        fun colorKey(slot: String) = stringPreferencesKey("color_$slot")
        val SHADOW_LIGHT_HEX = stringPreferencesKey("color_shadow_light_hex")
        val SHADOW_DARK_HEX = stringPreferencesKey("color_shadow_dark_hex")
    }

    val preferencesFlow: Flow<StoredNoorPrefs> = dataStore.data.map { prefs ->
        var colors = NoorColors()
        for (slot in ColorSlots) {
            prefs[Keys.colorKey(slot.key)]?.let { hex ->
                colors = colors.withValue(slot.key, hex)
            }
        }
        colors = colors.copy(
            shadowLightHex = prefs[Keys.SHADOW_LIGHT_HEX]?.takeIf { it.isNotBlank() },
            shadowDarkHex = prefs[Keys.SHADOW_DARK_HEX]?.takeIf { it.isNotBlank() },
        )

        val schemaVersion = prefs[Keys.LOCATION_SCHEMA_VERSION] ?: 0
        val locationSchemaValid = schemaVersion >= CURRENT_LOCATION_SCHEMA_VERSION
        val savedLat = if (locationSchemaValid) prefs[Keys.LATITUDE] else null
        val savedLon = if (locationSchemaValid) prefs[Keys.LONGITUDE] else null
        val hasCoords = savedLat != null && savedLon != null
        val rawSource = if (locationSchemaValid) prefs[Keys.LOCATION_SOURCE] else null
        val parsedSource = when {
            !hasCoords -> LocationSource.NONE
            rawSource != null -> LocationSource.fromCode(rawSource)
            else -> LocationSource.CACHED
        }
        val savedTable = if (locationSchemaValid) {
            CachedPrayerTimetable.decode(prefs[Keys.CACHED_TIMETABLE])
        } else {
            null
        }

        StoredNoorPrefs(
            colors = colors,
            shadowDepth = prefs[Keys.SHADOW_DEPTH] ?: 1f,
            cornerRadiusDp = prefs[Keys.CORNER_RADIUS] ?: 26f,
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: "en"),
            volume = prefs[Keys.VOLUME] ?: 60f,
            hijriAdjustment = (prefs[Keys.HIJRI_ADJ] ?: INDIA_DEFAULT_HIJRI_ADJ).coerceIn(-2, 2),
            latitude = savedLat,
            longitude = savedLon,
            locationName = if (locationSchemaValid) prefs[Keys.LOCATION_NAME]?.takeIf { it.isNotBlank() } else null,
            locationCountryCode = if (locationSchemaValid) prefs[Keys.LOCATION_COUNTRY_CODE]?.takeIf { it.isNotBlank() } else null,
            locationTimeZoneId = if (locationSchemaValid) prefs[Keys.LOCATION_TIMEZONE_ID]?.takeIf { it.isNotBlank() } else null,
            locationSource = parsedSource,
            isLiveLocation = parsedSource == LocationSource.LIVE_GPS,
            isCustomLocation = hasCoords,
            calcMethod = CalcMethod.fromCode(prefs[Keys.CALC_METHOD] ?: "khi"),
            asrMethod = AsrMethod.fromFactor(prefs[Keys.ASR_METHOD] ?: 2),
            prayerOffsets = PrayerOffsets.decode(prefs[Keys.PRAYER_OFFSETS]),
            cachedTimetable = savedTable,
            tasbeehCount = prefs[Keys.TASBEEH_COUNT] ?: 0,
            tasbeehTarget = prefs[Keys.TASBEEH_TARGET] ?: 33,
            selectedDhikr = DhikrPreset.fromName(prefs[Keys.SELECTED_DHIKR] ?: DhikrPreset.SUBHANALLAH.name),
            selectedDuroodId = DuroodShareefCollection.fromId(prefs[Keys.SELECTED_DUROOD_ID])?.id,
            tasbeehModelId = TasbeehCounterModel.fromId(prefs[Keys.TASBEEH_MODEL_ID]).id,
            lastReadAyah = (prefs[Keys.LAST_READ_AYAH] ?: 1).coerceIn(1, 7),
            is24HourFormat = false,
            selectedWatchDialId = prefs[Keys.WATCH_DIAL_ID] ?: WatchDial.DEFAULT.id,
            customDialName = prefs[Keys.CUSTOM_DIAL_NAME] ?: DEFAULT_CUSTOM_DIAL_NAME,
            customDialTopLabel = prefs[Keys.CUSTOM_DIAL_TOP_LABEL] ?: DEFAULT_CUSTOM_DIAL_TOP_LABEL,
            customDialFontId = CustomDialFont.fromId(prefs[Keys.CUSTOM_DIAL_FONT_ID]).id,
            customDialImagePath = prefs[Keys.CUSTOM_DIAL_IMAGE_PATH]?.takeIf { it.isNotBlank() },
            customDialImageVersion = prefs[Keys.CUSTOM_DIAL_IMAGE_VERSION]?.toLongOrNull() ?: 0L,
            watchShowBezelCrown = prefs[Keys.WATCH_SHOW_BEZEL_CROWN] ?: true,
            watchShowGlass = prefs[Keys.WATCH_SHOW_GLASS] ?: true,
            watchShowMarkers = prefs[Keys.WATCH_SHOW_MARKERS] ?: true,
        )
    }

    /**
     * Purges any previously saved unverified/stale location and prayer timetable
     * when upgrading from older schema versions (e.g., stale emulator/US coordinates).
     */
    suspend fun purgeLegacyUnverifiedLocationIfNeeded() {
        dataStore.edit { prefs ->
            val currentVersion = prefs[Keys.LOCATION_SCHEMA_VERSION] ?: 0
            if (currentVersion < CURRENT_LOCATION_SCHEMA_VERSION) {
                prefs.remove(Keys.LATITUDE)
                prefs.remove(Keys.LONGITUDE)
                prefs.remove(Keys.LOCATION_NAME)
                prefs.remove(Keys.LOCATION_COUNTRY_CODE)
                prefs.remove(Keys.LOCATION_TIMEZONE_ID)
                prefs.remove(Keys.LOCATION_SOURCE)
                prefs.remove(Keys.IS_LIVE_LOCATION)
                prefs.remove(Keys.IS_CUSTOM_LOCATION)
                prefs.remove(Keys.CACHED_TIMETABLE)
                prefs[Keys.LOCATION_SCHEMA_VERSION] = CURRENT_LOCATION_SCHEMA_VERSION
            }
        }
    }

    suspend fun clearLocationAndTimetableCache() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.LATITUDE)
            prefs.remove(Keys.LONGITUDE)
            prefs.remove(Keys.LOCATION_NAME)
            prefs.remove(Keys.LOCATION_COUNTRY_CODE)
            prefs.remove(Keys.LOCATION_TIMEZONE_ID)
            prefs.remove(Keys.LOCATION_SOURCE)
            prefs.remove(Keys.IS_LIVE_LOCATION)
            prefs.remove(Keys.IS_CUSTOM_LOCATION)
            prefs.remove(Keys.CACHED_TIMETABLE)
            prefs[Keys.LOCATION_SCHEMA_VERSION] = CURRENT_LOCATION_SCHEMA_VERSION
        }
    }

    suspend fun saveColors(colors: NoorColors) {
        dataStore.edit { prefs ->
            for (slot in ColorSlots) {
                prefs[Keys.colorKey(slot.key)] = colors.valueOf(slot.key)
            }
            if (colors.shadowLightHex != null) {
                prefs[Keys.SHADOW_LIGHT_HEX] = colors.shadowLightHex
            } else {
                prefs.remove(Keys.SHADOW_LIGHT_HEX)
            }
            if (colors.shadowDarkHex != null) {
                prefs[Keys.SHADOW_DARK_HEX] = colors.shadowDarkHex
            } else {
                prefs.remove(Keys.SHADOW_DARK_HEX)
            }
        }
    }

    suspend fun saveColorSlot(key: String, hex: String) {
        dataStore.edit { prefs ->
            prefs[Keys.colorKey(key)] = hex
            if (key == "bg") {
                prefs.remove(Keys.SHADOW_LIGHT_HEX)
                prefs.remove(Keys.SHADOW_DARK_HEX)
            }
        }
    }

    suspend fun saveShadowDepth(value: Float) {
        dataStore.edit { it[Keys.SHADOW_DEPTH] = value.coerceIn(0.3f, 1.8f) }
    }

    suspend fun saveCornerRadius(value: Float) {
        dataStore.edit { it[Keys.CORNER_RADIUS] = value.coerceIn(12f, 40f) }
    }

    suspend fun resetTheme() {
        val def = NoorColors()
        dataStore.edit { prefs ->
            for (slot in ColorSlots) {
                prefs[Keys.colorKey(slot.key)] = def.valueOf(slot.key)
            }
            prefs.remove(Keys.SHADOW_LIGHT_HEX)
            prefs.remove(Keys.SHADOW_DARK_HEX)
            prefs[Keys.SHADOW_DEPTH] = 1f
            prefs[Keys.CORNER_RADIUS] = 26f
        }
    }

    suspend fun saveLanguage(language: AppLanguage) {
        dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun saveVolume(volume: Float) {
        dataStore.edit { it[Keys.VOLUME] = volume.coerceIn(0f, 100f) }
    }

    suspend fun saveHijriAdjustment(days: Int) {
        dataStore.edit { it[Keys.HIJRI_ADJ] = days.coerceIn(-2, 2) }
    }

    suspend fun saveLocation(
        lat: Double,
        lon: Double,
        locationName: String? = null,
        countryCode: String? = null,
        timeZoneId: String = TimeZone.getDefault().id,
        source: LocationSource = LocationSource.MANUAL,
    ) {
        dataStore.edit {
            it[Keys.LOCATION_SCHEMA_VERSION] = CURRENT_LOCATION_SCHEMA_VERSION
            it[Keys.LATITUDE] = lat
            it[Keys.LONGITUDE] = lon
            it[Keys.IS_CUSTOM_LOCATION] = true
            it[Keys.LOCATION_SOURCE] = source.code
            it[Keys.IS_LIVE_LOCATION] = source == LocationSource.LIVE_GPS
            it[Keys.LOCATION_TIMEZONE_ID] = timeZoneId
            if (!locationName.isNullOrBlank()) {
                it[Keys.LOCATION_NAME] = locationName
            } else {
                it.remove(Keys.LOCATION_NAME)
            }
            if (!countryCode.isNullOrBlank()) {
                it[Keys.LOCATION_COUNTRY_CODE] = countryCode
            } else {
                it.remove(Keys.LOCATION_COUNTRY_CODE)
            }
        }
    }

    suspend fun saveTimeZoneId(timeZoneId: String) {
        dataStore.edit {
            it[Keys.LOCATION_TIMEZONE_ID] = timeZoneId
        }
    }

    suspend fun savePrayerOffsets(offsets: PrayerOffsets) {
        dataStore.edit { it[Keys.PRAYER_OFFSETS] = offsets.encode() }
    }

    suspend fun saveCachedTimetable(timetable: CachedPrayerTimetable) {
        dataStore.edit {
            it[Keys.LOCATION_SCHEMA_VERSION] = CURRENT_LOCATION_SCHEMA_VERSION
            it[Keys.CACHED_TIMETABLE] = timetable.encode()
        }
    }

    suspend fun saveCalcMethod(method: CalcMethod) {
        dataStore.edit { it[Keys.CALC_METHOD] = method.code }
    }

    suspend fun saveAsrMethod(method: AsrMethod) {
        dataStore.edit { it[Keys.ASR_METHOD] = method.factor }
    }

    suspend fun saveTasbeeh(count: Int, target: Int) {
        dataStore.edit {
            it[Keys.TASBEEH_COUNT] = count
            it[Keys.TASBEEH_TARGET] = target
        }
    }

    suspend fun saveSelectedDhikr(dhikr: DhikrPreset) {
        dataStore.edit {
            it[Keys.SELECTED_DHIKR] = dhikr.name
            it.remove(Keys.SELECTED_DUROOD_ID)
        }
    }

    suspend fun saveSelectedDuroodId(duroodId: String?) {
        val valid = DuroodShareefCollection.fromId(duroodId)?.id
        dataStore.edit {
            if (valid != null) {
                it[Keys.SELECTED_DUROOD_ID] = valid
            } else {
                it.remove(Keys.SELECTED_DUROOD_ID)
            }
        }
    }

    suspend fun saveTasbeehModelId(modelId: String) {
        val safeId = TasbeehCounterModel.fromId(modelId).id
        dataStore.edit { it[Keys.TASBEEH_MODEL_ID] = safeId }
    }

    suspend fun saveLastReadAyah(ayah: Int) {
        dataStore.edit { it[Keys.LAST_READ_AYAH] = ayah.coerceIn(1, 7) }
    }

    suspend fun saveClockFormat(is24Hour: Boolean) {
        dataStore.edit { it[Keys.IS_24_HOUR_FORMAT] = is24Hour }
    }

    suspend fun saveWatchDial(dialId: String) {
        dataStore.edit { it[Keys.WATCH_DIAL_ID] = dialId }
    }

    suspend fun saveCustomDialName(name: String) {
        dataStore.edit { it[Keys.CUSTOM_DIAL_NAME] = name }
    }

    suspend fun saveCustomDialTopLabel(label: String) {
        dataStore.edit { it[Keys.CUSTOM_DIAL_TOP_LABEL] = label }
    }

    suspend fun saveCustomDialFontId(fontId: String) {
        val safeId = CustomDialFont.fromId(fontId).id
        dataStore.edit { it[Keys.CUSTOM_DIAL_FONT_ID] = safeId }
    }

    suspend fun saveCustomDialImage(path: String?, version: Long) {
        dataStore.edit {
            if (path.isNullOrBlank()) {
                it.remove(Keys.CUSTOM_DIAL_IMAGE_PATH)
            } else {
                it[Keys.CUSTOM_DIAL_IMAGE_PATH] = path
            }
            it[Keys.CUSTOM_DIAL_IMAGE_VERSION] = version.toString()
        }
    }

    suspend fun saveWatchShowBezelCrown(enabled: Boolean) {
        dataStore.edit { it[Keys.WATCH_SHOW_BEZEL_CROWN] = enabled }
    }

    suspend fun saveWatchShowGlass(enabled: Boolean) {
        dataStore.edit { it[Keys.WATCH_SHOW_GLASS] = enabled }
    }

    suspend fun saveWatchShowMarkers(enabled: Boolean) {
        dataStore.edit { it[Keys.WATCH_SHOW_MARKERS] = enabled }
    }
}
