package com.example.azaan

/*
 * AzaanScheduler.kt  (Noor-e-Islam)
 *
 * Har namaz ke waqt azaan bajane ka poora system:
 *   AzaanScheduler  -> alarms lagata hai (Fajr, Dhuhr, Asr, Maghrib, Isha)
 *   AzaanReceiver   -> alarm bajte hi service chalata hai aur agla alarm laga deta hai
 *   AzaanService    -> res/raw/azaan.mp3 bajata hai (notification me Stop button)
 *   BootReceiver    -> phone restart ke baad alarms wapas lagata hai
 *
 * IFTAR = Maghrib ka waqt, SEHRI KHATAM = Fajr ka waqt.
 * Isliye Maghrib aur Fajr ki azaan hi Iftar aur Sehri wali azaan hai (alag alarm nahi chahiye).
 *
 * Zaroori files:
 *   app/src/main/res/raw/azaan.mp3   (naam chhote akshar, space nahi)
 *
 * Manifest me (neeche wala block) permissions aur 3 components add karo:
 *
 *   <uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" />
 *   <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
 *   <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
 *   <uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK" />
 *   <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
 *
 *   <application ...>
 *       <receiver android:name="com.example.azaan.AzaanReceiver" android:exported="false" />
 *       <receiver android:name="com.example.azaan.BootReceiver" android:exported="true">
 *           <intent-filter>
 *               <action android:name="android.intent.action.BOOT_COMPLETED" />
 *           </intent-filter>
 *       </receiver>
 *       <service
 *           android:name="com.example.azaan.AzaanService"
 *           android:exported="false"
 *           android:foregroundServiceType="mediaPlayback" />
 *   </application>
 *
 * Gradle: implementation("androidx.core:core-ktx:1.13.1")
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
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.data.AsrMethod
import com.example.data.CalcMethod
import com.example.data.PrayerOffsets
import com.example.domain.CachedPrayerTimetable
import com.example.domain.IslamicCalculations
import java.util.TimeZone

object AzaanScheduler {
    private const val PREFS = "azaan_prefs"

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

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("enabled", enabled).apply()
        if (enabled) rescheduleFromSaved(context) else cancelAll(context)
    }

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("enabled", true)

    /** Saved location se naya timetable bana kar alarms lagao. */
    fun rescheduleFromSaved(context: Context) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!p.getBoolean("enabled", true)) return
        val lat = p.getString("lat", null)?.toDoubleOrNull() ?: return
        val lon = p.getString("lon", null)?.toDoubleOrNull() ?: return
        val tz = TimeZone.getTimeZone(p.getString("tz", null) ?: return)
        val method = runCatching { CalcMethod.valueOf(p.getString("method", "") ?: "") }.getOrNull() ?: return
        val asr = runCatching { AsrMethod.valueOf(p.getString("asr", "") ?: "") }.getOrNull() ?: return
        val offsets = PrayerOffsets.decode(p.getString("offsets", null) ?: return)

        val table = IslamicCalculations.buildCachedTimetable(
            dateMillis = System.currentTimeMillis(),
            lat = lat, lon = lon,
            method = method, asrMethod = asr,
            offsets = offsets, timeZone = tz,
        )
        schedule(context, table)
    }

    fun schedule(context: Context, t: CachedPrayerTimetable) {
        val now = System.currentTimeMillis()
        val slots = listOf(
            Triple(0, "Fajr", t.todayFajrMillis),
            Triple(1, "Dhuhr", t.todayDhuhrMillis),
            Triple(2, "Asr", t.todayAsrMillis),
            Triple(3, "Maghrib", t.todayMaghribMillis),
            Triple(4, "Isha", t.todayIshaMillis),
            Triple(5, "Fajr", t.tomorrowFajrMillis),
        )
        for ((code, name, millis) in slots) {
            if (millis != null && millis > now) setAlarm(context, code, name, millis)
            else cancel(context, code)
        }
    }

    fun cancelAll(context: Context) {
        for (code in 0..5) cancel(context, code)
    }

    private fun pendingIntent(context: Context, code: Int, name: String): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            code,
            Intent(context, AzaanReceiver::class.java).putExtra(AzaanService.EXTRA_NAME, name),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun setAlarm(context: Context, code: Int, name: String, millis: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pendingIntent(context, code, name)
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
        am.cancel(pendingIntent(context, code, ""))
    }
}

class AzaanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val name = intent.getStringExtra(AzaanService.EXTRA_NAME) ?: "Namaz"
        val svc = Intent(context, AzaanService::class.java).putExtra(AzaanService.EXTRA_NAME, name)
        context.startForegroundService(svc)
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
        const val ACTION_STOP = "com.example.azaan.STOP"
        private const val CHANNEL = "azaan_channel"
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
        createChannel()

        val stopPi = PendingIntent.getService(
            this, 99,
            Intent(this, AzaanService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setContentTitle("$name ka waqt ho gaya")
            .setContentText("Azaan ho rahi hai")
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .addAction(0, "Stop", stopPi)
            .build()

        ServiceCompat.startForeground(
            this, NOTIF_ID, notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
        )

        val resId = resources.getIdentifier("azaan", "raw", packageName)
        if (resId == 0) {
            stopAzaan()
            return START_NOT_STICKY
        }
        runCatching {
            player?.release()
            player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                resources.openRawResourceFd(resId).use { afd ->
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
                setOnCompletionListener { stopAzaan() }
                prepare()
                start()
            }
        }.onFailure { stopAzaan() }
        return START_NOT_STICKY
    }

    private fun stopAzaan() {
        runCatching { player?.stop() }
        player?.release()
        player = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }

    private fun createChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL) == null) {
            val ch = NotificationChannel(CHANNEL, "Azaan", NotificationManager.IMPORTANCE_DEFAULT)
            ch.setSound(null, null)
            nm.createNotificationChannel(ch)
        }
    }
}

/*
 * ----------------- Kahan call karna hai -----------------
 *
 * 1) Location/timetable banne ke baad (ViewModel):
 *    AzaanScheduler.saveConfig(context, lat, lon, timeZone, method, asr, offsets)
 *    AzaanScheduler.rescheduleFromSaved(context)
 *
 * 2) App start par (MainActivity.onCreate) bhi ek baar:
 *    AzaanScheduler.rescheduleFromSaved(this)
 *
 * 3) Android 13+ par notification permission maango (POST_NOTIFICATIONS).
 *
 * 4) Settings me Azaan on/off switch ke liye:
 *    AzaanScheduler.setEnabled(context, true/false)
 */
