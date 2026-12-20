package com.example.domain

/*
 * LiveLocationTimeZone.kt  (Noor-e-Islam)
 *
 * Kaam: Live GPS (ya manual lat/lon) se
 *   - city ka naam
 *   - sahi TimeZone (device/emulator ka timezone nahi)
 *   - us timezone ke hisab se prayer timetable
 * ek saath deta hai.
 *
 * Zaroori:
 *   1) AndroidManifest.xml me:
 *        <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
 *        <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
 *   2) build.gradle me:
 *        implementation("androidx.core:core-ktx:1.13.1")
 *        implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
 *   3) Runtime location permission app me pehle se maangni hogi.
 */

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.core.location.LocationManagerCompat
import androidx.core.os.CancellationSignal
import com.example.data.AsrMethod
import com.example.data.CalcMethod
import com.example.data.PrayerOffsets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.roundToInt

data class LiveLocation(
    val lat: Double,
    val lon: Double,
    val cityName: String,
    val timeZone: TimeZone,
)

data class LiveLocationResult(
    val location: LiveLocation,
    val timetable: CachedPrayerTimetable,
)

object LiveLocationTimeZone {

    /** Coordinates -> TimeZone. Device ka timezone use nahi hota. */
    fun timeZoneFor(lat: Double, lon: Double): TimeZone {
        val id: String? = when {
            // Chhote/specific regions pehle, bade baad me
            lat in 20.5..26.7 && lon in 88.0..92.7 -> "Asia/Dhaka"          // Bangladesh
            lat in 26.3..30.5 && lon in 80.0..88.3 -> "Asia/Kathmandu"      // Nepal
            lat in 23.5..37.1 && lon in 60.8..75.5 -> "Asia/Karachi"        // Pakistan
            lat in 6.5..35.7 && lon in 68.0..97.5 -> "Asia/Kolkata"         // India
            lat in 16.0..32.2 && lon in 34.5..55.7 -> "Asia/Riyadh"         // Saudi Arabia
            lat in 22.0..26.5 && lon in 51.5..59.9 -> "Asia/Dubai"          // UAE / Oman
            lat in 49.8..60.9 && lon in -8.7..1.8 -> "Europe/London"        // UK
            lat in 32.0..49.0 && lon in -124.8..-114.0 -> "America/Los_Angeles" // US West
            else -> null
        }
        if (id != null) return TimeZone.getTimeZone(id)

        // Fallback: longitude se approximate offset
        val h = (lon / 15.0).roundToInt().coerceIn(-12, 14)
        val sign = if (h >= 0) "+" else "-"
        return TimeZone.getTimeZone("GMT$sign${abs(h)}")
    }

    @SuppressLint("MissingPermission")
    private suspend fun currentLocation(context: Context): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val provider = when {
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> return lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
        }
        val executor = Executor { it.run() }
        return suspendCancellableCoroutine { cont ->
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }
            LocationManagerCompat.getCurrentLocation(lm, provider, signal, executor) { loc ->
                if (cont.isActive) cont.resume(loc ?: lm.getLastKnownLocation(provider))
            }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun cityName(context: Context, lat: Double, lon: Double): String =
        withContext(Dispatchers.IO) {
            val fallback = String.format(Locale.US, "%.2f, %.2f", lat, lon)
            runCatching {
                val a = Geocoder(context, Locale.ENGLISH).getFromLocation(lat, lon, 1)?.firstOrNull()
                listOfNotNull(a?.locality ?: a?.subAdminArea, a?.countryName)
                    .joinToString(", ")
                    .ifBlank { fallback }
            }.getOrDefault(fallback)
        }

    /** Live GPS se lat, lon, city aur timezone. Location na mile to null. */
    suspend fun fetchLive(context: Context): LiveLocation? {
        val loc = currentLocation(context) ?: return null
        return fromCoordinates(context, loc.latitude, loc.longitude)
    }

    /** Manual lat/lon boxes ya city select ke liye. */
    suspend fun fromCoordinates(context: Context, lat: Double, lon: Double): LiveLocation =
        LiveLocation(
            lat = lat,
            lon = lon,
            cityName = cityName(context, lat, lon),
            timeZone = timeZoneFor(lat, lon),
        )

    /**
     * Ek call me sab kuch: live location + uske timezone me prayer timetable.
     * Live GPS ke liye lat/lon = null do. Manual ke liye lat/lon do.
     */
    suspend fun load(
        context: Context,
        method: CalcMethod,
        asrMethod: AsrMethod,
        offsets: PrayerOffsets = PrayerOffsets(),
        manualLat: Double? = null,
        manualLon: Double? = null,
    ): LiveLocationResult? {
        val loc = if (manualLat != null && manualLon != null) {
            fromCoordinates(context, manualLat, manualLon)
        } else {
            fetchLive(context)
        } ?: return null

        val table = IslamicCalculations.buildCachedTimetable(
            dateMillis = System.currentTimeMillis(),
            lat = loc.lat,
            lon = loc.lon,
            method = method,
            asrMethod = asrMethod,
            offsets = offsets,
            timeZone = loc.timeZone,
        )
        return LiveLocationResult(loc, table)
    }
}

/*
 * ----------------- ViewModel me use -----------------
 *
 * viewModelScope.launch {
 *     val result = LiveLocationTimeZone.load(context, method, asr, offsets) ?: return@launch
 *     val tz = result.location.timeZone
 *
 *     // UI state me save karo:
 *     //   cityName = result.location.cityName
 *     //   lat/lon  = result.location.lat / result.location.lon
 *     //   timeZone = tz
 *     //   timetable = result.timetable
 * }
 *
 * Phir har jagah wahi tz pass karo:
 *   IslamicCalculations.formatTimeHM(millis, tz)
 *   IslamicCalculations.toHijri(now, hijriAdj, tz)
 *   IslamicCalculations.formatClockParts(now, is24h, tz)
 *   IslamicCalculations.formatFullDate(now, tz)
 *   IslamicCalculations.formatWeekdayEn(now, tz) / formatWeekdayUr(now, tz)
 *   IslamicCalculations.buildMonthCalendar(now, hijriAdj, tz)
 *
 * Manual lat/lon: LiveLocationTimeZone.load(context, method, asr, offsets, manualLat = 28.61, manualLon = 77.20)
 */
