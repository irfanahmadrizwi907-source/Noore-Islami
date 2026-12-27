package com.example.launcher

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Launcher ki chhoti settings (SharedPreferences). Changes turant Compose mein dikhti hain. */
class LauncherSettings(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("noor_launcher_prefs", Context.MODE_PRIVATE)

    private var _islamicGreeting by mutableStateOf(prefs.getBoolean(KEY_GREETING, true))
    val islamicGreeting: Boolean get() = _islamicGreeting

    private var _showAppLabels by mutableStateOf(prefs.getBoolean(KEY_LABELS, true))
    val showAppLabels: Boolean get() = _showAppLabels

    private var _quickAccess by mutableStateOf(prefs.getBoolean(KEY_QUICK, true))
    val quickAccess: Boolean get() = _quickAccess

    private var _zikrCount by mutableStateOf(prefs.getInt(KEY_ZIKR, 0))
    val zikrCount: Int get() = _zikrCount

    fun setIslamicGreeting(value: Boolean) {
        _islamicGreeting = value
        prefs.edit().putBoolean(KEY_GREETING, value).apply()
    }

    fun setShowAppLabels(value: Boolean) {
        _showAppLabels = value
        prefs.edit().putBoolean(KEY_LABELS, value).apply()
    }

    fun setQuickAccess(value: Boolean) {
        _quickAccess = value
        prefs.edit().putBoolean(KEY_QUICK, value).apply()
    }

    fun incrementZikr() {
        _zikrCount += 1
        prefs.edit().putInt(KEY_ZIKR, _zikrCount).apply()
    }

    fun resetZikr() {
        _zikrCount = 0
        prefs.edit().putInt(KEY_ZIKR, 0).apply()
    }

    private var _onboardingDone by mutableStateOf(prefs.getBoolean(KEY_ONBOARDING_DONE, false))
    val onboardingDone: Boolean get() = _onboardingDone

    fun setOnboardingDone(value: Boolean) {
        _onboardingDone = value
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, value).apply()
    }

    companion object {
        private const val PREFS_NAME = "noor_launcher_prefs"
        private const val KEY_GREETING = "islamic_greeting"
        private const val KEY_LABELS = "show_app_labels"
        const val KEY_QUICK = "quick_access"
        private const val KEY_ZIKR = "zikr_count"
        const val KEY_ONBOARDING_DONE = "onboarding_done"

        fun isOnboardingDone(context: Context): Boolean =
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_ONBOARDING_DONE, false)

        fun setOnboardingDone(context: Context, done: Boolean) {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_ONBOARDING_DONE, done)
                .apply()
        }
    }
}
