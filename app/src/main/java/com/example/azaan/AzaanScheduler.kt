package com.example.azaan

/*
 * AzaanScheduler.kt  (Noor-e-Islam)
 *
 * Har namaz ke waqt azaan + Sehri ki Niyat aur Iftar ki Dua voice alerts:
 *   AzaanScheduler  -> alarms lagata hai:
 *                        - Azaan (codes 0..5): Fajr, Dhuhr, Asr, Maghrib, Isha, Tomorrow Fajr
 *                        - Sehri ki Niyat (codes 6..7): Fajr se 45 sec pehle (1 min - 30 sec window)
 *                        - Iftar ki Dua (codes 8..9): Maghrib se 45 sec pehle (1 min - 30 sec window)
 *                      Digital Namaz Board ke custom Azan times ko bhi sync karta hai.
 *   AzaanReceiver   -> alarm bajte hi service chalata hai aur agla alarm laga deta hai.
 *   AzaanService    -> R.raw.azaan / R.raw.sehri_ki_niyat / R.raw.iftar_ki_dua bajata hai
 *                      (high-priority notification + Stop button + WakeLock + volume sync).
 *   BootReceiver    -> phone restart ke baad alarms wapas lagata hai.
 *
 * Audio files:
 *   app/src/main/res/raw/azaan.m4a           (R.raw.azaan)
 *   app/src/main/res/raw/sehri_ki_niyat.mp3  (R.raw.sehri_ki_niyat)
 *   app/src/main/res/raw/iftar_ki_dua.mp3    (R.raw.iftar_ki_dua)
 */

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AsrMethod
import com.example.data.CalcMethod
import com.example.data.PrayerOffsets
import com.example.domain.CachedPrayerTimetable
import com.example.domain.IslamicCalculations
import com.example.namaz.LedBoardStorage
import java.util.Calendar
import java.util.TimeZone

object AzaanScheduler {
    private const val PREFS = "azaan_prefs"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_SEHRI_IFTAR_ENABLED = "sehri_iftar_enabled"
    private const val KEY_VOLUME = "azaan_volume"

    /** Fire Sehri ki Niyat & Iftar ki Dua 45s before Fajr/Maghrib (midpoint of 1 min–30 sec window). */
    const val SEHRI_IFTAR_LEAD_MS = 45_000L

    private const val CODE_SEHRI_TODAY = 6
    private const val CODE_SEHRI_TOMORROW = 7
    private const val CODE_IFTAR_TODAY = 8
    private const val CODE_IFTAR_TOMORROW = 9

    /** Location ya settings badle to ye call karo (ViewModel me timetable banne ke baad). */
    fun saveConfig(
        context: Context,
        lat: Double,
        lon: Double,
        timeZone: TimeZone,
        method: CalcMethod,
        asr: AsrMethod,
        offsets: PrayerOffsets,
    ) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("lat", lat.toString())
            .putString("lon", lon.toString())
            .putString("tz", timeZone.id)
            .putString("method", method.name)
            .putString("asr", asr.name)
            .putString("offsets", offsets.encode())
            .apply()
    }

    fun saveVolume(context: Context, volume01: Float) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putFloat(KEY_VOLUME, volume01.coerceIn(0f, 1f))
            .apply()
    }

    fun savedVolume(context: Context): Float =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getFloat(KEY_VOLUME, 1f)
            .coerceIn(0f, 1f)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ENABLED, enabled).apply()
        if (enabled) rescheduleFromSaved(context) else cancelAzaanAlarms(context)
    }

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ENABLED, true)

    fun setSehriIftarEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_SEHRI_IFTAR_ENABLED, enabled).apply()
        if (enabled) rescheduleFromSaved(context) else cancelSehriIftarAlarms(context)
    }

    fun isSehriIftarEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_SEHRI_IFTAR_ENABLED, true)

    fun canScheduleExactAlarms(context: Context): Boolean {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
    }

    /** Saved location + Digital Namaz Board custom times se sab alarms lagao. */
    fun rescheduleFromSaved(context: Context) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val azaanOn = p.getBoolean(KEY_ENABLED, true)
        val sehriIftarOn = p.getBoolean(KEY_SEHRI_IFTAR_ENABLED, true)
        if (!azaanOn && !sehriIftarOn) return

        val lat = p.getString("lat", null)?.toDoubleOrNull() ?: return
        val lon = p.getString("lon", null)?.toDoubleOrNull() ?: return
        val tz = TimeZone.getTimeZone(p.getString("tz", null) ?: return)
        val method = runCatching { CalcMethod.valueOf(p.getString("method", "") ?: "") }.getOrNull() ?: return
        val asr = runCatching { AsrMethod.valueOf(p.getString("asr", "") ?: "") }.getOrNull() ?: return
        val offsets = PrayerOffsets.decode(p.getString("offsets", null) ?: return)

        val now = System.currentTimeMillis()
        val todayTable = IslamicCalculations.buildCachedTimetable(
            dateMillis = now,
            lat = lat, lon = lon,
            method = method, asrMethod = asr,
            offsets = offsets, timeZone = tz,
        )
        val tomorrowMillis = Calendar.getInstance(tz).apply {
            timeInMillis = now
            add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis
        val tomorrowTable = if (sehriIftarOn) {
            IslamicCalculations.buildCachedTimetable(
                dateMillis = tomorrowMillis,
                lat = lat, lon = lon,
                method = method, asrMethod = asr,
                offsets = offsets, timeZone = tz,
            )
        } else {
            null
        }
        schedule(
            context = context,
            t = todayTable,
            timeZone = tz,
            tomorrowMaghribMillis = tomorrowTable?.todayMaghribMillis,
        )
    }

    fun schedule(
        context: Context,
        t: CachedPrayerTimetable,
        timeZone: TimeZone = TimeZone.getTimeZone(t.timeZoneId),
        tomorrowMaghribMillis: Long? = null,
    ) {
        val now = System.currentTimeMillis()
        val board = LedBoardStorage.load(context)

        fun effectiveAt(index: Int, autoMillis: Long?, baseDayMillis: Long): Long? {
            val raw = board.customAzanTimes.getOrNull(index).orEmpty()
            return if (raw.isNotBlank()) {
                LedBoardStorage.resolveTodayMillis(raw, baseDayMillis, timeZone) ?: autoMillis
            } else {
                autoMillis
            }
        }

        val tomorrowBase = Calendar.getInstance(timeZone).apply {
            timeInMillis = now
            add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis

        val todayFajr = effectiveAt(0, t.todayFajrMillis, now)
        val todayDhuhr = effectiveAt(1, t.todayDhuhrMillis, now)
        val todayAsr = effectiveAt(2, t.todayAsrMillis, now)
        val todayMaghrib = effectiveAt(3, t.todayMaghribMillis, now)
        val todayIsha = effectiveAt(4, t.todayIshaMillis, now)
        val tomorrowFajr = effectiveAt(0, t.tomorrowFajrMillis, tomorrowBase)
        val tomorrowMaghrib = effectiveAt(3, tomorrowMaghribMillis, tomorrowBase)

        if (isEnabled(context)) {
            val azaanSlots = listOf(
                Triple(0, "Fajr", todayFajr),
                Triple(1, "Dhuhr", todayDhuhr),
                Triple(2, "Asr", todayAsr),
                Triple(3, "Maghrib", todayMaghrib),
                Triple(4, "Isha", todayIsha),
                Triple(5, "Fajr", tomorrowFajr),
            )
            for ((code, name, millis) in azaanSlots) {
                if (millis != null && millis > now) {
                    setAlarm(context, code, name, AzaanService.TYPE_AZAAN, millis)
                } else {
                    cancel(context, code)
                }
            }
        } else {
            cancelAzaanAlarms(context)
        }

        if (isSehriIftarEnabled(context)) {
            val sehriIftarSlots = listOf(
                Triple(CODE_SEHRI_TODAY, AzaanService.TYPE_SEHRI, todayFajr?.minus(SEHRI_IFTAR_LEAD_MS)),
                Triple(CODE_SEHRI_TOMORROW, AzaanService.TYPE_SEHRI, tomorrowFajr?.minus(SEHRI_IFTAR_LEAD_MS)),
                Triple(CODE_IFTAR_TODAY, AzaanService.TYPE_IFTAR, todayMaghrib?.minus(SEHRI_IFTAR_LEAD_MS)),
                Triple(CODE_IFTAR_TOMORROW, AzaanService.TYPE_IFTAR, tomorrowMaghrib?.minus(SEHRI_IFTAR_LEAD_MS)),
            )
            for ((code, type, millis) in sehriIftarSlots) {
                val label = if (type == AzaanService.TYPE_SEHRI) "Sehri" else "Iftar"
                if (millis != null && millis > now) {
                    setAlarm(context, code, label, type, millis)
                } else {
                    cancel(context, code)
                }
            }
        } else {
            cancelSehriIftarAlarms(context)
        }
    }

    fun cancelAzaanAlarms(context: Context) {
        for (code in 0..5) cancel(context, code)
    }

    fun cancelSehriIftarAlarms(context: Context) {
        for (code in CODE_SEHRI_TODAY..CODE_IFTAR_TOMORROW) cancel(context, code)
    }

    fun cancelAll(context: Context) {
        cancelAzaanAlarms(context)
        cancelSehriIftarAlarms(context)
    }

    private fun pendingIntent(
        context: Context,
        code: Int,
        name: String,
        alertType: String,
    ): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            code,
            Intent(context, AzaanReceiver::class.java)
                .putExtra(AzaanService.EXTRA_NAME, name)
                .putExtra(AzaanService.EXTRA_TYPE, alertType),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun setAlarm(
        context: Context,
        code: Int,
        name: String,
        alertType: String,
        millis: Long,
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pendingIntent(context, code, name, alertType)
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
        if (canExact) {
            try {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
            } catch (_: SecurityException) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
            }
        } else {
            // Exact alarm permission na ho to crash se bachne ke liye inexact Doze-safe alarm lagao
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
        }
    }

    private fun cancel(context: Context, code: Int) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pendingIntent(context, code, "", AzaanService.TYPE_AZAAN))
    }
}

class AzaanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val name = intent.getStringExtra(AzaanService.EXTRA_NAME) ?: "Namaz"
        val alertType = intent.getStringExtra(AzaanService.EXTRA_TYPE) ?: AzaanService.TYPE_AZAAN
        val svc = Intent(context, AzaanService::class.java)
            .putExtra(AzaanService.EXTRA_NAME, name)
            .putExtra(AzaanService.EXTRA_TYPE, alertType)
        runCatching {
            ContextCompat.startForegroundService(context, svc)
        }
        AzaanScheduler.rescheduleFromSaved(context) // agla alarm
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            AzaanScheduler.rescheduleFromSaved(context)
        }
    }
}

class AzaanService : Service() {
    companion object {
        const val EXTRA_NAME = "prayer_name"
        const val EXTRA_TYPE = "alert_type"
        const val TYPE_AZAAN = "azaan"
        const val TYPE_SEHRI = "sehri"
        const val TYPE_IFTAR = "iftar"
        const val ACTION_STOP = "com.example.azaan.STOP"
        private const val CHANNEL = "azaan_channel_v2"
        private const val NOTIF_ID = 4401
    }

    private var player: MediaPlayer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopAzaan()
            return START_NOT_STICKY
        }
        val name = intent?.getStringExtra(EXTRA_NAME) ?: "Namaz"
        val alertType = intent?.getStringExtra(EXTRA_TYPE) ?: TYPE_AZAAN
        createChannel()

        val (title, body, rawResId) = when (alertType) {
            TYPE_SEHRI -> Triple(
                "Sehri ki Niyat · Waqt khatam hone wala hai",
                "Wa bisawmi ghadin nawaytu min shahri Ramadan",
                R.raw.sehri_ki_niyat,
            )
            TYPE_IFTAR -> Triple(
                "Iftar ki Dua · Iftar ka waqt hone wala hai",
                "Allahumma inni laka sumtu wa bika aamantu...",
                R.raw.iftar_ki_dua,
            )
            else -> Triple(
                "$name ka waqt ho gaya",
                "Azaan ho rahi hai",
                R.raw.azaan,
            )
        }

        val stopPi = PendingIntent.getService(
            this, 99,
            Intent(this, AzaanService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setContentTitle(title)
            .setContentText(body)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .addAction(0, "Stop", stopPi)
            .build()

        ServiceCompat.startForeground(
            this, NOTIF_ID, notification,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            } else {
                0
            },
        )

        val volume = AzaanScheduler.savedVolume(this)
        runCatching {
            player?.release()
            player = MediaPlayer().apply {
                setWakeMode(this@AzaanService, PowerManager.PARTIAL_WAKE_LOCK)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                setVolume(volume, volume)
                resources.openRawResourceFd(rawResId).use { afd ->
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
                setOnPreparedListener { mp -> runCatching { mp.start() }.onFailure { stopAzaan() } }
                setOnCompletionListener { stopAzaan() }
                setOnErrorListener { _, _, _ ->
                    stopAzaan()
                    true
                }
                prepareAsync()
            }
        }.onFailure { stopAzaan() }
        return START_NOT_STICKY
    }

    private fun stopAzaan() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        runCatching { player?.release() }
        player = null
        super.onDestroy()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL) == null) {
                val ch = NotificationChannel(
                    CHANNEL,
                    "Azaan",
                    NotificationManager.IMPORTANCE_HIGH,
                )
                ch.description = "Namaz Azaan, Sehri ki Niyat aur Iftar ki Dua alerts"
                ch.setSound(null, null)
                nm.createNotificationChannel(ch)
            }
        }
    }
}
