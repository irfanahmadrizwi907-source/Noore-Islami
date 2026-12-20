package com.example.ui

/*
 * AutoLocationTab.kt  (Noor-e-Islam)
 *
 * Alag file hai, aapka koi purana code nahi badalta.
 * Zaroori: LiveLocationTimeZone.kt (com.example.domain) pehle se project me ho,
 * aur AndroidManifest me ACCESS_FINE_LOCATION + ACCESS_COARSE_LOCATION permission ho.
 *
 * Use:
 *   AutoLocationTab(onConfirm = { live ->
 *       // live.lat, live.lon, live.cityName, live.timeZone
 *       // yahan apni purani location save wali call karo aur prayer times refresh karo
 *   })
 */

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.domain.LiveLocation
import com.example.domain.LiveLocationTimeZone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone

private object AutoLocationAddress {
    /** Poora address: Area, City, State PIN, Country */
    @Suppress("DEPRECATION")
    suspend fun full(context: Context, lat: Double, lon: Double): String =
        withContext(Dispatchers.IO) {
            val fallback = String.format(Locale.US, "%.4f, %.4f", lat, lon)
            runCatching {
                val a = Geocoder(context, Locale.ENGLISH).getFromLocation(lat, lon, 1)?.firstOrNull()
                    ?: return@runCatching fallback
                val city = a.locality ?: a.subAdminArea
                val statePin = listOfNotNull(a.adminArea, a.postalCode).joinToString(" ")
                listOfNotNull(
                    a.subLocality,
                    city,
                    statePin.ifBlank { null },
                    a.countryName,
                ).joinToString(", ").ifBlank { fallback }
            }.getOrDefault(fallback)
        }
}

private fun gmtLabel(tz: TimeZone): String {
    val h = tz.getOffset(System.currentTimeMillis()) / 3_600_000.0
    return String.format(Locale.US, "GMT %+.1f", h).replace(".0", "")
}

@Composable
fun AutoLocationTab(
    modifier: Modifier = Modifier,
    onConfirm: (LiveLocation) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var loading by remember { mutableStateOf(false) }
    var found by remember { mutableStateOf<LiveLocation?>(null) }
    var address by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    fun fetch() {
        scope.launch {
            loading = true
            error = null
            val live = try {
                LiveLocationTimeZone.fetchLive(context)
            } catch (_: SecurityException) {
                null
            }
            if (live == null) {
                error = "Location nahi mili. GPS on karke dobara try karo."
            } else {
                found = live
                address = AutoLocationAddress.full(context, live.lat, live.lon)
            }
            loading = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        if (result.values.any { it }) fetch()
        else error = "Location permission allow karo (Allow while using the app)."
    }

    fun onGetLocation() {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED) {
            fetch()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (found == null) {
            Text(
                text = "Your phone's GPS will be used to automatically get the most accurate location.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        } else {
            Text(
                text = address.orEmpty(),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "${found!!.timeZone.id} · ${gmtLabel(found!!.timeZone)}",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )
        }

        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(Modifier.height(4.dp))

        if (loading) {
            CircularProgressIndicator()
        } else if (found == null) {
            Button(onClick = { onGetLocation() }, modifier = Modifier.fillMaxWidth()) {
                Text("Get Location")
            }
        } else {
            Button(
                onClick = { found?.let(onConfirm) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Done") }
            Button(onClick = { onGetLocation() }, modifier = Modifier.fillMaxWidth()) {
                Text("Refresh Location")
            }
        }
    }
}
