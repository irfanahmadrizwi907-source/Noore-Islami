package com.example.namaz

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Persisted settings for the Digital Mosque Namaz Timetable Board.
 *
 * - [customAzanTimes]: 5 entries (Fajr, Zuhr, Asr, Maghrib, Isha) in 24H "H:mm" format.
 *   Empty string means use live astronomical calculated Azan time.
 * - [customJamaatTimes]: 5 entries in 24H "H:mm" format.
 *   Empty string means use (effective Azan + jamaatOffsetsMin[i]).
 */
data class MasjidBoardConfig(
    val mosqueName: String = "",
    val jamaatOffsetsMin: List<Int> = listOf(20, 15, 15, 5, 15),
    val customAzanTimes: List<String> = listOf("", "", "", "", ""),
    val customJamaatTimes: List<String> = listOf("", "", "", "", ""),
    val jumuahAzan: String = "12:45",
    val jumuahJamaat: String = "13:30",
)

object LedBoardStorage {
    private const val PREFS = "noor_masjid_board"
    private const val KEY_MOSQUE_NAME = "mosque_name"
    private const val KEY_JUMUAH_AZAN = "jumuah_azan"
    private const val KEY_JUMUAH_JAMAAT = "jumuah_jamaat"
    private const val KEY_OFFSETS = "jamaat_offsets"
    private const val KEY_CUSTOM_AZAN = "custom_azan_times"
    private const val KEY_CUSTOM_JAMAAT = "custom_jamaat_times"
    private const val KEY_CONNECTED_MASJID_ID = "connected_masjid_id"
    private const val KEY_CONNECTED_MASJID_OWNER = "connected_masjid_owner"

    private val DEFAULT_OFFSETS = listOf(20, 15, 15, 5, 15)
    private val EMPTY_FIVE = listOf("", "", "", "", "")

    fun load(context: Context): MasjidBoardConfig {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val rawOffsets = prefs.getString(KEY_OFFSETS, null)
        val offsets = rawOffsets
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull()?.coerceIn(0, 90) }
            ?.takeIf { it.size == 5 }
            ?: DEFAULT_OFFSETS

        val customAzan = prefs.getString(KEY_CUSTOM_AZAN, null)
            ?.split("|")
            ?.takeIf { it.size == 5 }
            ?.map { it.trim() }
            ?: EMPTY_FIVE

        val customJamaat = prefs.getString(KEY_CUSTOM_JAMAAT, null)
            ?.split("|")
            ?.takeIf { it.size == 5 }
            ?.map { it.trim() }
            ?: EMPTY_FIVE

        return MasjidBoardConfig(
            mosqueName = prefs.getString(KEY_MOSQUE_NAME, "").orEmpty(),
            jamaatOffsetsMin = offsets,
            customAzanTimes = customAzan,
            customJamaatTimes = customJamaat,
            jumuahAzan = normalizeStoredTime(prefs.getString(KEY_JUMUAH_AZAN, "12:45")) ?: "12:45",
            jumuahJamaat = normalizeStoredTime(prefs.getString(KEY_JUMUAH_JAMAAT, "13:30")) ?: "13:30",
        )
    }

    fun connectedMasjidId(context: Context): String = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_CONNECTED_MASJID_ID, "").orEmpty()\n\n    fun isConnectedMasjidOwner(context: Context): Boolean = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_CONNECTED_MASJID_OWNER, false)\n\n    fun saveConnection(context: Context, masjidId: String, isOwner: Boolean) {\n        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()\n            .putString(KEY_CONNECTED_MASJID_ID, masjidId)\n            .putBoolean(KEY_CONNECTED_MASJID_OWNER, isOwner)\n            .apply()\n    }\n\n    fun clearConnection(context: Context) {\n        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()\n            .remove(KEY_CONNECTED_MASJID_ID).remove(KEY_CONNECTED_MASJID_OWNER).apply()\n    }\n\n    fun save(context: Context, config: MasjidBoardConfig) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_MOSQUE_NAME, config.mosqueName.trim())
            .putString(KEY_JUMUAH_AZAN, config.jumuahAzan.trim().ifBlank { "12:45" })
            .putString(KEY_JUMUAH_JAMAAT, config.jumuahJamaat.trim().ifBlank { "13:30" })
            .putString(KEY_OFFSETS, config.jamaatOffsetsMin.joinToString(",") { it.coerceIn(0, 90).toString() })
            .putString(KEY_CUSTOM_AZAN, config.customAzanTimes.take(5).joinToString("|") { it.trim() })
            .putString(KEY_CUSTOM_JAMAAT, config.customJamaatTimes.take(5).joinToString("|") { it.trim() })
            .apply()
    }

    private fun normalizeStoredTime(raw: String?): String? {
        val parts = raw?.trim()?.split(":") ?: return null
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return String.format(Locale.US, "%d:%02d", h, m)
    }

    fun parseHourMinute(raw: String): Pair<Int, Int>? {
        val parts = raw.trim().split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h to m
    }

    /** Formats a 24H "H:mm" string into 12H "h:mm" LED display format (no AM/PM suffix). */
    fun formatTo12H(raw: String): String {
        val (h24, m) = parseHourMinute(raw) ?: return raw.ifBlank { "--:--" }
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%d:%02d", h12, m)
    }

    /** Formats a 24H "H:mm" string into 12H "h:mm AM/PM" for editing buttons. */
    fun formatTo12HWithPeriod(raw: String): String {
        val (h24, m) = parseHourMinute(raw) ?: return "--:--"
        val period = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%d:%02d %s", h12, m, period)
    }

    /** Converts a 24H "H:mm" string to today's epoch millis in [tz]. */
    fun resolveTodayMillis(raw: String, nowMillis: Long, tz: TimeZone): Long? {
        val (h, m) = parseHourMinute(raw) ?: return null
        return Calendar.getInstance(tz).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /** Extracts 24H (hour, minute) from an epoch millis value in [tz]. */
    fun hourMinuteFromMillis(millis: Long?, tz: TimeZone): Pair<Int, Int> {
        val cal = Calendar.getInstance(tz).apply {
            timeInMillis = millis ?: System.currentTimeMillis()
        }
        return cal.get(Calendar.HOUR_OF_DAY) to cal.get(Calendar.MINUTE)
    }
}

/**
 * Glowing Green Dome (Gumbad-e-Khazra) drawn purely with Compose Canvas.
 */
@Composable
fun GreenDomeIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x6600FF66), Color.Transparent),
                center = Offset(w * 0.50f, h * 0.55f),
                radius = w * 0.58f,
            ),
            radius = w * 0.58f,
            center = Offset(w * 0.50f, h * 0.55f),
        )
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF007A1F), Color(0xFF1EFF4F), Color(0xFF006A1A))),
            topLeft = Offset(w * 0.14f, h * 0.78f),
            size = Size(w * 0.72f, h * 0.14f),
            cornerRadius = CornerRadius(4f, 4f),
        )
        val dome = Path().apply {
            moveTo(w * 0.16f, h * 0.79f)
            cubicTo(w * 0.16f, h * 0.42f, w * 0.42f, h * 0.28f, w * 0.50f, h * 0.18f)
            cubicTo(w * 0.58f, h * 0.28f, w * 0.84f, h * 0.42f, w * 0.84f, h * 0.79f)
            close()
        }
        drawPath(
            path = dome,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF66FF77), Color(0xFF00D62E), Color(0xFF006B17)),
                start = Offset(w * 0.25f, h * 0.25f),
                end = Offset(w * 0.80f, h * 0.82f),
            ),
        )
        drawPath(dome, Color(0xAA9EFFA8), style = Stroke(width = 1.6f))
        drawLine(Color(0xFFFFD84D), Offset(w * 0.50f, h * 0.18f), Offset(w * 0.50f, h * 0.05f), strokeWidth = 2.6f)
        drawCircle(Color(0xFFFFD84D), radius = w * 0.048f, center = Offset(w * 0.50f, h * 0.13f))
        drawCircle(Color(0xFFFFE57F), radius = w * 0.04f, center = Offset(w * 0.50f, h * 0.055f))
        drawLine(Color(0xFF9BFF9F), Offset(w * 0.14f, h * 0.79f), Offset(w * 0.86f, h * 0.79f), strokeWidth = 2.0f)
    }
}

/**
 * Glowing Kaaba Sharif icon in an arched electric-blue frame drawn with Compose Canvas.
 */
@Composable
fun KaabaIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val arch = Path().apply {
            moveTo(w * 0.08f, h * 0.90f)
            lineTo(w * 0.08f, h * 0.44f)
            cubicTo(w * 0.08f, h * 0.08f, w * 0.92f, h * 0.08f, w * 0.92f, h * 0.44f)
            lineTo(w * 0.92f, h * 0.90f)
            close()
        }
        drawPath(
            arch,
            brush = Brush.verticalGradient(listOf(Color(0xFF0088FF), Color(0xFF0B357A), Color(0xFF05132E))),
        )
        drawPath(arch, Color(0xFF33E1FF), style = Stroke(width = 2.2f))

        drawRect(
            color = Color(0xFFD6E4F0),
            topLeft = Offset(w * 0.11f, h * 0.76f),
            size = Size(w * 0.78f, h * 0.13f),
        )

        val top = Path().apply {
            moveTo(w * 0.50f, h * 0.23f)
            lineTo(w * 0.77f, h * 0.31f)
            lineTo(w * 0.50f, h * 0.37f)
            lineTo(w * 0.23f, h * 0.31f)
            close()
        }
        val leftFace = Path().apply {
            moveTo(w * 0.23f, h * 0.31f)
            lineTo(w * 0.50f, h * 0.37f)
            lineTo(w * 0.50f, h * 0.78f)
            lineTo(w * 0.23f, h * 0.74f)
            close()
        }
        val rightFace = Path().apply {
            moveTo(w * 0.50f, h * 0.37f)
            lineTo(w * 0.77f, h * 0.31f)
            lineTo(w * 0.77f, h * 0.74f)
            lineTo(w * 0.50f, h * 0.78f)
            close()
        }
        drawPath(top, Color(0xFF282E3A))
        drawPath(leftFace, Color(0xFF0F131A))
        drawPath(rightFace, Color(0xFF191F29))

        val beltLeft = Path().apply {
            moveTo(w * 0.23f, h * 0.42f)
            lineTo(w * 0.50f, h * 0.47f)
            lineTo(w * 0.50f, h * 0.53f)
            lineTo(w * 0.23f, h * 0.48f)
            close()
        }
        val beltRight = Path().apply {
            moveTo(w * 0.50f, h * 0.47f)
            lineTo(w * 0.77f, h * 0.42f)
            lineTo(w * 0.77f, h * 0.48f)
            lineTo(w * 0.50f, h * 0.53f)
            close()
        }
        drawPath(beltLeft, Color(0xFFE6BA3C))
        drawPath(beltRight, Color(0xFFFFD966))

        val door = Path().apply {
            moveTo(w * 0.57f, h * 0.55f)
            lineTo(w * 0.66f, h * 0.535f)
            lineTo(w * 0.66f, h * 0.71f)
            lineTo(w * 0.57f, h * 0.725f)
            close()
        }
        drawPath(door, Color(0xFFFFCE4B))
    }
}
