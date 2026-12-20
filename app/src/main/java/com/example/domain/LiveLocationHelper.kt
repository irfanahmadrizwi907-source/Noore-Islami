package com.example.domain

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.data.ManualCity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

data class GeocodedPlace(
    val displayName: String,
    val countryCode: String?,
    val verified: Boolean,
)

sealed class VerifiedLocationResult {
    data class Fix(
        val location: Location,
        val isMock: Boolean,
        val provider: String,
    ) : VerifiedLocationResult()

    data class Unavailable(val reason: String) : VerifiedLocationResult()
}

object LiveLocationHelper {

    private const val MAX_CACHE_AGE_MS = 10L * 60L * 1000L // 10 minutes
    private const val MAX_ACCEPTABLE_ACCURACY_METERS = 5_000f

    /**
     * User-selectable fallback cities shown ONLY when the user opens manual city selection
     * (e.g., when GPS is disabled/unavailable). Never applied automatically as a default location.
     */
    val MANUAL_CITY_OPTIONS: List<ManualCity> = listOf(
        // India
        ManualCity("Mumbai", "Maharashtra", 19.0760, 72.8777, "Asia/Kolkata", "IN"),
        ManualCity("New Delhi", "Delhi", 28.6139, 77.2090, "Asia/Kolkata", "IN"),
        ManualCity("Bengaluru", "Karnataka", 12.9716, 77.5946, "Asia/Kolkata", "IN"),
        ManualCity("Hyderabad", "Telangana", 17.3850, 78.4867, "Asia/Kolkata", "IN"),
        ManualCity("Kolkata", "West Bengal", 22.5726, 88.3639, "Asia/Kolkata", "IN"),
        ManualCity("Chennai", "Tamil Nadu", 13.0827, 80.2707, "Asia/Kolkata", "IN"),
        ManualCity("Ahmedabad", "Gujarat", 23.0225, 72.5714, "Asia/Kolkata", "IN"),
        ManualCity("Pune", "Maharashtra", 18.5204, 73.8567, "Asia/Kolkata", "IN"),
        ManualCity("Lucknow", "Uttar Pradesh", 26.8467, 80.9462, "Asia/Kolkata", "IN"),
        ManualCity("Jaipur", "Rajasthan", 26.9124, 75.7873, "Asia/Kolkata", "IN"),
        ManualCity("Patna", "Bihar", 25.5941, 85.1376, "Asia/Kolkata", "IN"),
        ManualCity("Bhopal", "Madhya Pradesh", 23.2599, 77.4126, "Asia/Kolkata", "IN"),
        ManualCity("Indore", "Madhya Pradesh", 22.7196, 75.8577, "Asia/Kolkata", "IN"),
        ManualCity("Kanpur", "Uttar Pradesh", 26.4499, 80.3319, "Asia/Kolkata", "IN"),
        ManualCity("Nagpur", "Maharashtra", 21.1458, 79.0882, "Asia/Kolkata", "IN"),
        ManualCity("Surat", "Gujarat", 21.1702, 72.8311, "Asia/Kolkata", "IN"),
        ManualCity("Srinagar", "Jammu & Kashmir", 34.0837, 74.7973, "Asia/Kolkata", "IN"),
        ManualCity("Guwahati", "Assam", 26.1445, 91.7362, "Asia/Kolkata", "IN"),
        ManualCity("Kochi", "Kerala", 9.9312, 76.2673, "Asia/Kolkata", "IN"),
        ManualCity("Ranchi", "Jharkhand", 23.3441, 85.3096, "Asia/Kolkata", "IN"),
        ManualCity("Bareilly", "Uttar Pradesh", 28.3670, 79.4304, "Asia/Kolkata", "IN"),
        ManualCity("Aligarh", "Uttar Pradesh", 27.8974, 78.0880, "Asia/Kolkata", "IN"),
        ManualCity("Ajmer", "Rajasthan", 26.4499, 74.6399, "Asia/Kolkata", "IN"),
        // Worldwide
        ManualCity("Makkah", "Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh", "SA"),
        ManualCity("Madinah", "Saudi Arabia", 24.4672, 39.6111, "Asia/Riyadh", "SA"),
        ManualCity("Riyadh", "Saudi Arabia", 24.7136, 46.6753, "Asia/Riyadh", "SA"),
        ManualCity("Dubai", "UAE", 25.2048, 55.2708, "Asia/Dubai", "AE"),
        ManualCity("Doha", "Qatar", 25.2854, 51.5310, "Asia/Qatar", "QA"),
        ManualCity("Kuwait City", "Kuwait", 29.3759, 47.9774, "Asia/Kuwait", "KW"),
        ManualCity("Karachi", "Pakistan", 24.8607, 67.0011, "Asia/Karachi", "PK"),
        ManualCity("Lahore", "Pakistan", 31.5204, 74.3587, "Asia/Karachi", "PK"),
        ManualCity("Dhaka", "Bangladesh", 23.8103, 90.4125, "Asia/Dhaka", "BD"),
        ManualCity("Kuala Lumpur", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur", "MY"),
        ManualCity("Jakarta", "Indonesia", -6.2088, 106.8456, "Asia/Jakarta", "ID"),
        ManualCity("Singapore", "Singapore", 1.3521, 103.8198, "Asia/Singapore", "SG"),
        ManualCity("Istanbul", "Turkey", 41.0082, 28.9784, "Europe/Istanbul", "TR"),
        ManualCity("Cairo", "Egypt", 30.0444, 31.2357, "Africa/Cairo", "EG"),
        ManualCity("London", "UK", 51.5074, -0.1278, "Europe/London", "GB"),
        ManualCity("Paris", "France", 48.8566, 2.3522, "Europe/Paris", "FR"),
        ManualCity("Berlin", "Germany", 52.5200, 13.4050, "Europe/Berlin", "DE"),
        ManualCity("New York", "USA", 40.7128, -74.0060, "America/New_York", "US"),
        ManualCity("Toronto", "Canada", 43.6532, -79.3832, "America/Toronto", "CA"),
        ManualCity("Tokyo", "Japan", 35.6762, 139.6503, "Asia/Tokyo", "JP"),
        ManualCity("Sydney", "Australia", -33.8688, 151.2093, "Australia/Sydney", "AU"),
        ManualCity("Cape Town", "South Africa", -33.9249, 18.4241, "Africa/Johannesburg", "ZA"),
    )

    val WORLD_TIMEZONE_OPTIONS: List<Pair<String, String>> = listOf(
        "India (IST)" to "Asia/Kolkata",
        "Pakistan (PKT)" to "Asia/Karachi",
        "Bangladesh (BST)" to "Asia/Dhaka",
        "Saudi Arabia" to "Asia/Riyadh",
        "UAE / Oman" to "Asia/Dubai",
        "Malaysia / SG" to "Asia/Kuala_Lumpur",
        "Indonesia (WIB)" to "Asia/Jakarta",
        "Turkey" to "Europe/Istanbul",
        "Egypt" to "Africa/Cairo",
        "UK (GMT/BST)" to "Europe/London",
        "Europe (CET)" to "Europe/Paris",
        "US Eastern" to "America/New_York",
        "US Pacific" to "America/Los_Angeles",
        "Japan (JST)" to "Asia/Tokyo",
        "Australia (Sydney)" to "Australia/Sydney",
    )

    private val COUNTRY_TIMEZONE_MAP: Map<String, String> = mapOf(
        "IN" to "Asia/Kolkata",
        "PK" to "Asia/Karachi",
        "BD" to "Asia/Dhaka",
        "LK" to "Asia/Colombo",
        "NP" to "Asia/Kathmandu",
        "AF" to "Asia/Kabul",
        "MV" to "Indian/Maldives",
        "SA" to "Asia/Riyadh",
        "AE" to "Asia/Dubai",
        "QA" to "Asia/Qatar",
        "KW" to "Asia/Kuwait",
        "BH" to "Asia/Bahrain",
        "OM" to "Asia/Muscat",
        "YE" to "Asia/Aden",
        "JO" to "Asia/Amman",
        "IQ" to "Asia/Baghdad",
        "IR" to "Asia/Tehran",
        "SY" to "Asia/Damascus",
        "LB" to "Asia/Beirut",
        "TR" to "Europe/Istanbul",
        "EG" to "Africa/Cairo",
        "MA" to "Africa/Casablanca",
        "DZ" to "Africa/Algiers",
        "TN" to "Africa/Tunis",
        "LY" to "Africa/Tripoli",
        "SD" to "Africa/Khartoum",
        "NG" to "Africa/Lagos",
        "KE" to "Africa/Nairobi",
        "ZA" to "Africa/Johannesburg",
        "MY" to "Asia/Kuala_Lumpur",
        "SG" to "Asia/Singapore",
        "BN" to "Asia/Brunei",
        "PH" to "Asia/Manila",
        "TH" to "Asia/Bangkok",
        "VN" to "Asia/Ho_Chi_Minh",
        "CN" to "Asia/Shanghai",
        "HK" to "Asia/Hong_Kong",
        "JP" to "Asia/Tokyo",
        "KR" to "Asia/Seoul",
        "GB" to "Europe/London",
        "IE" to "Europe/Dublin",
        "FR" to "Europe/Paris",
        "DE" to "Europe/Berlin",
        "IT" to "Europe/Rome",
        "ES" to "Europe/Madrid",
        "NL" to "Europe/Amsterdam",
        "BE" to "Europe/Brussels",
        "CH" to "Europe/Zurich",
        "SE" to "Europe/Stockholm",
        "NO" to "Europe/Oslo",
        "NZ" to "Pacific/Auckland",
    )

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isLocationServiceEnabled(context: Context): Boolean {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return runCatching {
            val gps = manager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            val net = manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            gps || net
        }.getOrDefault(false)
    }

    fun isValidCoordinate(lat: Double, lon: Double): Boolean =
        lat.isFinite() && lon.isFinite() && lat in -90.0..90.0 && lon in -180.0..180.0 && !(lat == 0.0 && lon == 0.0)

    fun isRunningOnEmulator(): Boolean {
        val fingerprint = Build.FINGERPRINT.orEmpty().lowercase(Locale.ROOT)
        val model = Build.MODEL.orEmpty().lowercase(Locale.ROOT)
        val hardware = Build.HARDWARE.orEmpty().lowercase(Locale.ROOT)
        val product = Build.PRODUCT.orEmpty().lowercase(Locale.ROOT)
        val manufacturer = Build.MANUFACTURER.orEmpty().lowercase(Locale.ROOT)
        return fingerprint.startsWith("generic") ||
            fingerprint.startsWith("unknown") ||
            fingerprint.contains("emulator") ||
            model.contains("google_sdk") ||
            model.contains("emulator") ||
            model.contains("android sdk built for") ||
            hardware.contains("goldfish") ||
            hardware.contains("ranchu") ||
            product.contains("sdk_gphone") ||
            product.contains("emulator") ||
            product.contains("vbox86p") ||
            manufacturer.contains("genymotion")
    }

    fun isMockLocation(location: Location): Boolean {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                location.isMock
            } else {
                @Suppress("DEPRECATION")
                location.isFromMockProvider
            }
        }.getOrDefault(false)
    }

    fun isWithinIndia(lat: Double, lon: Double): Boolean =
        lat in 6.4..37.6 && lon in 68.1..97.4

    /**
     * Resolves the authoritative IANA time zone for coordinates anywhere in the world.
     * Supports explicit override, India (Asia/Kolkata), major country codes, multi-zone
     * countries by longitude (US/CA/ID/AU), and solar-longitude fallback with Etc/GMT.
     */
    fun resolveTimeZoneId(
        lat: Double,
        lon: Double,
        countryCode: String? = null,
        explicitTimeZoneId: String? = null,
    ): String {
        if (!explicitTimeZoneId.isNullOrBlank()) {
            val tz = TimeZone.getTimeZone(explicitTimeZoneId)
            if (tz.id == explicitTimeZoneId) return tz.id
        }
        val code = countryCode?.uppercase(Locale.ROOT)
        if (code == "IN" || (code == null && isWithinIndia(lat, lon))) {
            return "Asia/Kolkata"
        }
        if (code != null) {
            COUNTRY_TIMEZONE_MAP[code]?.let { return it }
            when (code) {
                "ID" -> return when {
                    lon < 114.5 -> "Asia/Jakarta"
                    lon < 126.5 -> "Asia/Makassar"
                    else -> "Asia/Jayapura"
                }
                "AU" -> return when {
                    lon < 129.0 -> "Australia/Perth"
                    lon < 141.0 -> "Australia/Adelaide"
                    else -> "Australia/Sydney"
                }
                "US" -> return when {
                    lon < -114.5 -> "America/Los_Angeles"
                    lon < -102.0 -> "America/Denver"
                    lon < -86.0 -> "America/Chicago"
                    else -> "America/New_York"
                }
                "CA" -> return when {
                    lon < -114.5 -> "America/Vancouver"
                    lon < -101.5 -> "America/Edmonton"
                    lon < -88.0 -> "America/Winnipeg"
                    else -> "America/Toronto"
                }
            }
        }
        // Check if the device's default timezone roughly agrees with solar longitude (within ±2h)
        val estimatedHours = kotlin.math.round(lon / 15.0).toInt().coerceIn(-12, 14)
        val deviceTz = TimeZone.getDefault()
        val deviceHours = deviceTz.getOffset(System.currentTimeMillis()) / 3_600_000.0
        if (kotlin.math.abs(deviceHours - estimatedHours) <= 2.0) {
            return deviceTz.id
        }
        // Etc/GMT uses inverted POSIX sign: Etc/GMT-5 == UTC+5, Etc/GMT+5 == UTC-5
        return when {
            estimatedHours == 0 -> "UTC"
            estimatedHours > 0 -> "Etc/GMT-$estimatedHours"
            else -> "Etc/GMT+${-estimatedHours}"
        }
    }

    /**
     * Requests a fresh, verified foreground GPS/Network location fix.
     * Deliberately excludes PASSIVE_PROVIDER and rejects stale (>10m) or invalid fixes
     * so old/unrelated cached coordinates (e.g., US emulator coordinates) never masquerade as Live GPS.
     */
    @SuppressLint("MissingPermission")
    fun requestLiveLocation(
        context: Context,
        cancellationSignal: CancellationSignal,
        preferFresh: Boolean = false,
        onResult: (VerifiedLocationResult) -> Unit,
    ) {
        if (!hasLocationPermission(context)) {
            onResult(VerifiedLocationResult.Unavailable("Location permission denied"))
            return
        }

        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (manager == null) {
            onResult(VerifiedLocationResult.Unavailable("Location service unavailable"))
            return
        }

        val enabledProviders = runCatching { manager.getProviders(true) }.getOrDefault(emptyList())
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

        // Never use PASSIVE_PROVIDER — only active GPS or Network providers
        val preferredProvider = when {
            hasFine && enabledProviders.contains(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            enabledProviders.contains(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            enabledProviders.contains(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            else -> null
        }

        if (preferredProvider == null) {
            onResult(VerifiedLocationResult.Unavailable("GPS is disabled. Enable location or select city manually."))
            return
        }

        val recentValid = readRecentVerifiedLastKnown(manager)
        val emulatorEnv = isRunningOnEmulator()
        if (!preferFresh && recentValid != null && !isMockLocation(recentValid) && !emulatorEnv) {
            onResult(
                VerifiedLocationResult.Fix(
                    location = recentValid,
                    isMock = false,
                    provider = recentValid.provider ?: preferredProvider,
                ),
            )
            return
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                manager.getCurrentLocation(
                    preferredProvider,
                    cancellationSignal,
                    ContextCompat.getMainExecutor(context),
                ) { location ->
                    if (location != null && isValidCoordinate(location.latitude, location.longitude)) {
                        onResult(
                            VerifiedLocationResult.Fix(
                                location = location,
                                isMock = isMockLocation(location) || emulatorEnv,
                                provider = location.provider ?: preferredProvider,
                            ),
                        )
                    } else if (recentValid != null) {
                        onResult(
                            VerifiedLocationResult.Fix(
                                location = recentValid,
                                isMock = isMockLocation(recentValid) || emulatorEnv,
                                provider = recentValid.provider ?: preferredProvider,
                            ),
                        )
                    } else {
                        onResult(VerifiedLocationResult.Unavailable("Unable to obtain a fresh GPS fix."))
                    }
                }
            } else {
                var delivered = false
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        if (!delivered && isValidCoordinate(location.latitude, location.longitude)) {
                            delivered = true
                            onResult(
                                VerifiedLocationResult.Fix(
                                    location = location,
                                    isMock = isMockLocation(location) || emulatorEnv,
                                    provider = location.provider ?: preferredProvider,
                                ),
                            )
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                    override fun onProviderEnabled(provider: String) = Unit
                    override fun onProviderDisabled(provider: String) {
                        if (!delivered) {
                            delivered = true
                            onResult(VerifiedLocationResult.Unavailable("GPS provider disabled."))
                        }
                    }
                }
                cancellationSignal.setOnCancelListener {
                    runCatching { manager.removeUpdates(listener) }
                }
                @Suppress("DEPRECATION")
                manager.requestSingleUpdate(preferredProvider, listener, Looper.getMainLooper())
            }
        } catch (_: Throwable) {
            onResult(VerifiedLocationResult.Unavailable("GPS request failed."))
        }
    }

    /**
     * Subscribes to foreground GPS/Network location updates so prayer timings automatically update
     * when the user moves to another city or location (1.5 km distance / 60 s interval).
     */
    @SuppressLint("MissingPermission")
    fun startForegroundUpdates(
        context: Context,
        listener: LocationListener,
        minTimeMs: Long = 60_000L,
        minDistanceM: Float = 1_500f,
    ): Boolean {
        if (!hasLocationPermission(context)) return false
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        val enabled = runCatching { manager.getProviders(true) }.getOrDefault(emptyList())
        var registered = false
        for (provider in listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)) {
            if (enabled.contains(provider)) {
                runCatching {
                    manager.requestLocationUpdates(provider, minTimeMs, minDistanceM, listener, Looper.getMainLooper())
                    registered = true
                }
            }
        }
        return registered
    }

    fun stopForegroundUpdates(context: Context, listener: LocationListener) {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return
        runCatching { manager.removeUpdates(listener) }
    }

    /**
     * Reads only active GPS/Network fixes that are fresh (<10 min) and reasonably accurate (<5 km).
     * Never returns stale days-old cached fixes or PASSIVE_PROVIDER entries.
     */
    @SuppressLint("MissingPermission")
    private fun readRecentVerifiedLastKnown(manager: LocationManager): Location? {
        val now = System.currentTimeMillis()
        return try {
            var best: Location? = null
            for (provider in listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)) {
                if (!manager.isProviderEnabled(provider)) continue
                val loc = manager.getLastKnownLocation(provider) ?: continue
                if (!isValidCoordinate(loc.latitude, loc.longitude)) continue
                val ageMs = now - loc.time
                if (ageMs < 0L || ageMs > MAX_CACHE_AGE_MS) continue
                if (loc.hasAccuracy() && loc.accuracy > MAX_ACCEPTABLE_ACCURACY_METERS) continue
                if (best == null || loc.time > best.time + 2 * 60_000L || loc.accuracy < best.accuracy) {
                    best = loc
                }
            }
            best
        } catch (_: SecurityException) {
            null
        }
    }

    /**
     * Reverse-geocodes coordinates into "City, State, Country".
     * Reports verified = false if Geocoder is unavailable or fails so unverified coordinates
     * are never falsely presented as a verified Live GPS city name.
     */
    suspend fun reverseGeocodePlace(context: Context, lat: Double, lon: Double): GeocodedPlace {
        val fallbackCoords = String.format(Locale.US, "%.4f°, %.4f°", lat, lon)
        if (!runCatching { Geocoder.isPresent() }.getOrDefault(false)) {
            return GeocodedPlace(displayName = fallbackCoords, countryCode = null, verified = false)
        }

        val geocoder = runCatching { Geocoder(context, Locale.ENGLISH) }.getOrNull()
            ?: return GeocodedPlace(displayName = fallbackCoords, countryCode = null, verified = false)

        val address: Address? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withContext(Dispatchers.IO) {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        geocoder.getFromLocation(lat, lon, 1) { list ->
                            if (cont.isActive) cont.resume(list.firstOrNull())
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
                }.getOrNull()
            }
        }

        if (address == null) {
            return GeocodedPlace(displayName = fallbackCoords, countryCode = null, verified = false)
        }

        val city = sequenceOf(
            address.locality,
            address.subAdminArea,
            address.featureName?.takeIf { it.length > 2 && !it.all { ch -> ch.isDigit() } },
        ).firstOrNull { !it.isNullOrBlank() }

        val state = address.adminArea?.takeIf { it.isNotBlank() && !it.equals(city, ignoreCase = true) }
        val country = address.countryName?.takeIf { it.isNotBlank() }
        val parts = listOfNotNull(city, state, country).distinctBy { it.lowercase(Locale.ROOT) }
        return if (parts.isNotEmpty()) {
            GeocodedPlace(
                displayName = parts.joinToString(", "),
                countryCode = address.countryCode,
                verified = true,
            )
        } else {
            GeocodedPlace(displayName = fallbackCoords, countryCode = address.countryCode, verified = false)
        }
    }

    /**
     * Searches cities anywhere in the world by combining instant built-in matching
     * with live Android Geocoder lookup (no API key required).
     */
    suspend fun searchCitiesWorldwide(context: Context, query: String): List<ManualCity> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return MANUAL_CITY_OPTIONS

        val localMatches = MANUAL_CITY_OPTIONS.filter {
            it.city.contains(trimmed, ignoreCase = true) ||
                it.region.contains(trimmed, ignoreCase = true) ||
                it.displayName.contains(trimmed, ignoreCase = true)
        }
        if (trimmed.length < 2 || !runCatching { Geocoder.isPresent() }.getOrDefault(false)) {
            return localMatches
        }

        val geocoder = runCatching { Geocoder(context, Locale.ENGLISH) }.getOrNull() ?: return localMatches
        val remoteAddresses: List<Address> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withContext(Dispatchers.IO) {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        geocoder.getFromLocationName(trimmed, 6) { list ->
                            if (cont.isActive) cont.resume(list)
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resume(emptyList())
                    }
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocationName(trimmed, 6).orEmpty()
                }.getOrDefault(emptyList())
            }
        }

        val remoteCities = remoteAddresses.mapNotNull { addr ->
            val lat = addr.latitude
            val lon = addr.longitude
            if (!isValidCoordinate(lat, lon)) return@mapNotNull null
            val city = sequenceOf(
                addr.locality,
                addr.subAdminArea,
                addr.featureName?.takeIf { it.length > 2 && !it.all { ch -> ch.isDigit() } },
            ).firstOrNull { !it.isNullOrBlank() } ?: return@mapNotNull null
            val region = sequenceOf(
                addr.adminArea?.takeIf { it.isNotBlank() && !it.equals(city, ignoreCase = true) },
                addr.countryName?.takeIf { it.isNotBlank() },
            ).filterNotNull().distinctBy { it.lowercase(Locale.ROOT) }.joinToString(", ")
            val countryCode = addr.countryCode ?: if (isWithinIndia(lat, lon)) "IN" else ""
            val tzId = resolveTimeZoneId(lat, lon, countryCode.ifBlank { null })
            ManualCity(
                city = city,
                region = region.ifBlank { addr.countryName ?: "World" },
                lat = lat,
                lon = lon,
                timeZoneId = tzId,
                countryCode = countryCode,
            )
        }

        return (localMatches + remoteCities)
            .distinctBy { "${it.city.lowercase(Locale.ROOT)}_${it.countryCode.lowercase(Locale.ROOT)}" }
    }

    /** Short city-only label for tight bento cards (e.g. "Mumbai" from "Mumbai, Maharashtra, India"). */
    fun shortCityName(fullName: String?): String =
        fullName?.substringBefore(',')?.trim()?.takeIf { it.isNotBlank() } ?: "Location"
}
