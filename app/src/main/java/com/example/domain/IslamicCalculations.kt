package com.example.domain

import android.icu.util.IslamicCalendar
import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.HighLatitudeRule
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.PrayerAdjustments
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.Qibla
import com.batoulapps.adhan.data.DateComponents
import com.example.data.AsrMethod
import com.example.data.CalcMethod
import com.example.data.PrayerOffsets
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.floor

private const val DAY_MS = 86_400_000L

const val INDIA_DEFAULT_HIJRI_ADJ = -1

data class PrayerTimeEntry(
    val nameEn: String,
    val nameUr: String,
    val timeMillis: Long?,
)

data class NextPrayerInfo(
    val index: Int, // 0..4
    val entry: PrayerTimeEntry,
    val targetMillis: Long,
    val prevMillis: Long,
    val progressRemaining: Float, // 0..1 remaining arc ratio
)

data class RamadanCountdownInfo(
    val isRamadan: Boolean,
    val ramadanDay: Int,
    val isIftarCountdown: Boolean,
    val targetMillis: Long?,
    val sehriMillis: Long?,
    val iftarMillis: Long?,
)

data class CalendarDayCell(
    val gregorianDay: Int,
    val hijriDayUrdu: String,
    val isToday: Boolean,
    val hijriDay: Int = 0,
    val hijriMonth: Int = 0,
    val hijriYear: Int = 0,
    val hijriMonthUrdu: String = "",
    val hijriYearUrdu: String = "",
    val dayOfWeek: Int = Calendar.SUNDAY, // 1 = Sun .. 7 = Sat
    val events: List<UrduCalendarEvent> = emptyList(),
)

data class HijriDateInfo(
    val day: Int,
    val month: Int, // 1..12
    val year: Int,
    val urduDay: String,
    val urduMonth: String,
    val urduYear: String,
)

/**
 * Immutable cached timetable for yesterday Isha, today's 5 prayers, and tomorrow Fajr.
 * Allows the 1-second UI countdown ticker to perform pure O(1) timestamp comparisons
 * without recalculating solar astronomy every second.
 */
data class CachedPrayerTimetable(
    val dateKey: String,
    val timeZoneId: String,
    val lat: Double,
    val lon: Double,
    val methodCode: String,
    val asrFactor: Int,
    val offsets: PrayerOffsets,
    val calculatedAtMillis: Long,
    val yesterdayIshaMillis: Long?,
    val todayFajrMillis: Long?,
    val todayDhuhrMillis: Long?,
    val todayAsrMillis: Long?,
    val todayMaghribMillis: Long?,
    val todayIshaMillis: Long?,
    val tomorrowFajrMillis: Long?,
) {
    fun toPrayerEntries(): List<PrayerTimeEntry> = listOf(
        PrayerTimeEntry("Fajr", "فجر", todayFajrMillis),
        PrayerTimeEntry("Dhuhr", "ظہر", todayDhuhrMillis),
        PrayerTimeEntry("Asr", "عصر", todayAsrMillis),
        PrayerTimeEntry("Maghrib", "مغرب", todayMaghribMillis),
        PrayerTimeEntry("Isha", "عشاء", todayIshaMillis),
    )

    fun matches(
        expectedDateKey: String,
        expectedTimeZoneId: String,
        expectedLat: Double,
        expectedLon: Double,
        method: CalcMethod,
        asr: AsrMethod,
        expectedOffsets: PrayerOffsets,
    ): Boolean {
        return dateKey == expectedDateKey &&
            timeZoneId == expectedTimeZoneId &&
            abs(lat - expectedLat) < 0.001 &&
            abs(lon - expectedLon) < 0.001 &&
            methodCode == method.code &&
            asrFactor == asr.factor &&
            offsets == expectedOffsets
    }

    fun isStaleFor(nowMillis: Long, currentDateKey: String, currentTimeZoneId: String): Boolean {
        val ageMs = nowMillis - calculatedAtMillis
        return dateKey != currentDateKey || timeZoneId != currentTimeZoneId || ageMs > 24L * 3_600_000L
    }

    fun encode(): String = listOf(
        dateKey,
        timeZoneId,
        lat.toString(),
        lon.toString(),
        methodCode,
        asrFactor.toString(),
        offsets.encode(),
        calculatedAtMillis.toString(),
        yesterdayIshaMillis?.toString().orEmpty(),
        todayFajrMillis?.toString().orEmpty(),
        todayDhuhrMillis?.toString().orEmpty(),
        todayAsrMillis?.toString().orEmpty(),
        todayMaghribMillis?.toString().orEmpty(),
        todayIshaMillis?.toString().orEmpty(),
        tomorrowFajrMillis?.toString().orEmpty(),
    ).joinToString("|")

    companion object {
        fun decode(raw: String?): CachedPrayerTimetable? {
            if (raw.isNullOrBlank()) return null
            val parts = raw.split('|')
            if (parts.size != 15) return null
            return runCatching {
                CachedPrayerTimetable(
                    dateKey = parts[0],
                    timeZoneId = parts[1],
                    lat = parts[2].toDouble(),
                    lon = parts[3].toDouble(),
                    methodCode = parts[4],
                    asrFactor = parts[5].toInt(),
                    offsets = PrayerOffsets.decode(parts[6]),
                    calculatedAtMillis = parts[7].toLong(),
                    yesterdayIshaMillis = parts[8].toLongOrNull(),
                    todayFajrMillis = parts[9].toLongOrNull(),
                    todayDhuhrMillis = parts[10].toLongOrNull(),
                    todayAsrMillis = parts[11].toLongOrNull(),
                    todayMaghribMillis = parts[12].toLongOrNull(),
                    todayIshaMillis = parts[13].toLongOrNull(),
                    tomorrowFajrMillis = parts[14].toLongOrNull(),
                )
            }.getOrNull()
        }
    }
}

object IslamicCalculations {

    private val URDU_MONTHS = listOf(
        "محرم الحرام",
        "صفر المظفر",
        "ربیع الاول",
        "ربیع الثانی",
        "جمادی الاول",
        "جمادی الثانی",
        "رجب المرجب",
        "شعبان المعظم",
        "رمضان المبارک",
        "شوال المکرم",
        "ذوالقعدہ",
        "ذوالحجہ",
    )

    private val URDU_WEEKDAYS = listOf(
        "اتوار",
        "پیر",
        "منگل",
        "بدھ",
        "جمعرات",
        "جمعہ",
        "ہفتہ",
    )

    private val URDU_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toUrduDigits(value: Int): String =
        value.toString().map { ch ->
            if (ch in '0'..'9') URDU_DIGITS[ch - '0'] else ch
        }.joinToString("")

    fun localDateKey(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    private fun buildParameters(
        method: CalcMethod,
        asrMethod: AsrMethod,
        offsets: PrayerOffsets,
    ) = when (method) {
        CalcMethod.KARACHI -> CalculationMethod.KARACHI.parameters
        CalcMethod.MWL -> CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters
        CalcMethod.ISNA -> CalculationMethod.NORTH_AMERICA.parameters
        CalcMethod.EGYPTIAN -> CalculationMethod.EGYPTIAN.parameters
        CalcMethod.UMM_AL_QURA -> CalculationMethod.UMM_AL_QURA.parameters
    }.apply {
        madhab = if (asrMethod == AsrMethod.HANAFI) Madhab.HANAFI else Madhab.SHAFI
        highLatitudeRule = HighLatitudeRule.MIDDLE_OF_THE_NIGHT
        adjustments = PrayerAdjustments(
            offsets.fajr,
            0, // sunrise
            offsets.dhuhr,
            offsets.asr,
            offsets.maghrib,
            offsets.isha,
        )
    }

    private fun computeAdhanDay(
        year: Int,
        monthZeroBased: Int,
        dayOfMonth: Int,
        lat: Double,
        lon: Double,
        method: CalcMethod,
        asrMethod: AsrMethod,
        offsets: PrayerOffsets,
    ): PrayerTimes {
        val coords = Coordinates(lat, lon)
        val dateComponents = DateComponents(year, monthZeroBased + 1, dayOfMonth)
        val params = buildParameters(method, asrMethod, offsets)
        return PrayerTimes(coords, dateComponents, params)
    }

    /**
     * Builds a complete cached timetable for yesterday's Isha, today's 5 prayers,
     * and tomorrow's Fajr using the Batoul Apps Adhan astronomical library
     * (Jean Meeus solar algorithms) and the device's actual IANA time zone.
     * DST transitions in non-IST regions are handled automatically by Adhan UTC instants.
     */
    fun buildCachedTimetable(
        dateMillis: Long,
        lat: Double,
        lon: Double,
        method: CalcMethod,
        asrMethod: AsrMethod,
        offsets: PrayerOffsets = PrayerOffsets(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): CachedPrayerTimetable {
        val todayCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = dateMillis
        }
        val year = todayCal.get(Calendar.YEAR)
        val month = todayCal.get(Calendar.MONTH)
        val day = todayCal.get(Calendar.DAY_OF_MONTH)

        val yestCal = Calendar.getInstance(timeZone).apply {
            clear()
            set(year, month, day, 12, 0, 0)
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val tomCal = Calendar.getInstance(timeZone).apply {
            clear()
            set(year, month, day, 12, 0, 0)
            add(Calendar.DAY_OF_YEAR, 1)
        }

        val yesterday = computeAdhanDay(
            yestCal.get(Calendar.YEAR),
            yestCal.get(Calendar.MONTH),
            yestCal.get(Calendar.DAY_OF_MONTH),
            lat,
            lon,
            method,
            asrMethod,
            offsets,
        )
        val today = computeAdhanDay(year, month, day, lat, lon, method, asrMethod, offsets)
        val tomorrow = computeAdhanDay(
            tomCal.get(Calendar.YEAR),
            tomCal.get(Calendar.MONTH),
            tomCal.get(Calendar.DAY_OF_MONTH),
            lat,
            lon,
            method,
            asrMethod,
            offsets,
        )

        val dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)
        return CachedPrayerTimetable(
            dateKey = dateKey,
            timeZoneId = timeZone.id,
            lat = lat,
            lon = lon,
            methodCode = method.code,
            asrFactor = asrMethod.factor,
            offsets = offsets,
            calculatedAtMillis = dateMillis,
            yesterdayIshaMillis = yesterday.isha?.time,
            todayFajrMillis = today.fajr?.time,
            todayDhuhrMillis = today.dhuhr?.time,
            todayAsrMillis = today.asr?.time,
            todayMaghribMillis = today.maghrib?.time,
            todayIshaMillis = today.isha?.time,
            tomorrowFajrMillis = tomorrow.fajr?.time,
        )
    }

    /**
     * O(1) resolution of the next upcoming prayer from a cached timetable.
     * Safe to invoke every second with zero astronomical overhead.
     */
    fun resolveNextPrayerFromCache(
        nowMillis: Long,
        timetable: CachedPrayerTimetable?,
    ): NextPrayerInfo? {
        if (timetable == null) return null
        val entries = timetable.toPrayerEntries()
        val foundIdx = entries.indexOfFirst { it.timeMillis != null && it.timeMillis > nowMillis }

        val idx: Int
        val targetMillis: Long?
        val prevMillis: Long?
        if (foundIdx < 0) {
            // After Isha (or late night before midnight): count down to tomorrow's Fajr
            idx = 0
            targetMillis = timetable.tomorrowFajrMillis
            prevMillis = timetable.todayIshaMillis
        } else {
            idx = foundIdx
            targetMillis = entries[idx].timeMillis
            prevMillis = if (idx > 0) entries[idx - 1].timeMillis else timetable.yesterdayIshaMillis
        }

        if (targetMillis == null || targetMillis <= nowMillis) return null
        val safePrev = prevMillis?.takeIf { it < targetMillis } ?: (targetMillis - 6L * 3_600_000L)
        val span = (targetMillis - safePrev).coerceAtLeast(1L).toDouble()
        val ratio = ((targetMillis - nowMillis).toDouble() / span)
            .coerceIn(0.0, 1.0)
            .toFloat()

        return NextPrayerInfo(
            index = idx,
            entry = entries[idx],
            targetMillis = targetMillis,
            prevMillis = safePrev,
            progressRemaining = ratio,
        )
    }

    fun calculatePrayerTimes(
        dateMillis: Long,
        lat: Double?,
        lon: Double?,
        method: CalcMethod,
        asrMethod: AsrMethod,
        timeZone: TimeZone = TimeZone.getDefault(),
        offsets: PrayerOffsets = PrayerOffsets(),
    ): List<PrayerTimeEntry>? {
        if (lat == null || lon == null || !lat.isFinite() || !lon.isFinite()) return null
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = dateMillis }
        val pt = computeAdhanDay(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH),
            lat,
            lon,
            method,
            asrMethod,
            offsets,
        )
        return listOf(
            PrayerTimeEntry("Fajr", "فجر", pt.fajr?.time),
            PrayerTimeEntry("Dhuhr", "ظہر", pt.dhuhr?.time),
            PrayerTimeEntry("Asr", "عصر", pt.asr?.time),
            PrayerTimeEntry("Maghrib", "مغرب", pt.maghrib?.time),
            PrayerTimeEntry("Isha", "عشاء", pt.isha?.time),
        )
    }

    fun nextPrayer(
        nowMillis: Long,
        lat: Double?,
        lon: Double?,
        method: CalcMethod,
        asrMethod: AsrMethod,
        timeZone: TimeZone = TimeZone.getDefault(),
        offsets: PrayerOffsets = PrayerOffsets(),
    ): NextPrayerInfo? {
        if (lat == null || lon == null || !lat.isFinite() || !lon.isFinite()) return null
        val table = buildCachedTimetable(nowMillis, lat, lon, method, asrMethod, offsets, timeZone)
        return resolveNextPrayerFromCache(nowMillis, table)
    }

    fun ramadanCountdown(
        nowMillis: Long,
        hijri: HijriDateInfo?,
        timetable: CachedPrayerTimetable?,
    ): RamadanCountdownInfo {
        val isRamadan = hijri?.month == 9
        val fajr = timetable?.todayFajrMillis
        val maghrib = timetable?.todayMaghribMillis
        val tomorrowFajr = timetable?.tomorrowFajrMillis

        if (fajr == null || maghrib == null) {
            return RamadanCountdownInfo(
                isRamadan = isRamadan,
                ramadanDay = hijri?.day ?: 0,
                isIftarCountdown = false,
                targetMillis = null,
                sehriMillis = fajr,
                iftarMillis = maghrib,
            )
        }

        val useIftar = nowMillis >= fajr && nowMillis < maghrib
        val target = when {
            useIftar -> maghrib
            nowMillis < fajr -> fajr
            else -> tomorrowFajr
        }

        return RamadanCountdownInfo(
            isRamadan = isRamadan,
            ramadanDay = hijri?.day ?: 0,
            isIftarCountdown = useIftar,
            targetMillis = target,
            sehriMillis = fajr,
            iftarMillis = maghrib,
        )
    }

    fun toHijri(
        dateMillis: Long,
        adjustmentDays: Int,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): HijriDateInfo? {
        val localCal = Calendar.getInstance(timeZone).apply { timeInMillis = dateMillis }
        val pdfMatch = UrduCalendarData.pdfHijriDateFor2026(
            gregYear = localCal.get(Calendar.YEAR),
            gregMonth = localCal.get(Calendar.MONTH) + 1,
            gregDay = localCal.get(Calendar.DAY_OF_MONTH),
            deltaFromIndiaDefault = adjustmentDays - INDIA_DEFAULT_HIJRI_ADJ,
        )
        if (pdfMatch != null) {
            val (y, m, d) = pdfMatch
            return HijriDateInfo(
                day = d,
                month = m,
                year = y,
                urduDay = toUrduDigits(d),
                urduMonth = URDU_MONTHS.getOrElse(m - 1) { "" },
                urduYear = toUrduDigits(y),
            )
        }
        val adjusted = dateMillis + adjustmentDays * DAY_MS
        return try {
            val islamic = IslamicCalendar(android.icu.util.TimeZone.getTimeZone(timeZone.id)).apply {
                calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
                timeInMillis = adjusted
            }
            val d = islamic.get(android.icu.util.Calendar.DAY_OF_MONTH)
            val m = islamic.get(android.icu.util.Calendar.MONTH) + 1
            val y = islamic.get(android.icu.util.Calendar.YEAR)
            HijriDateInfo(
                day = d,
                month = m,
                year = y,
                urduDay = toUrduDigits(d),
                urduMonth = URDU_MONTHS.getOrElse(m - 1) { "" },
                urduYear = toUrduDigits(y),
            )
        } catch (_: Throwable) {
            tabularHijriFallback(adjusted)
        }
    }

    private fun tabularHijriFallback(millis: Long): HijriDateInfo {
        val jd = floor(millis / 86_400_000.0 + 2440587.5) + 0.5
        val l0 = (jd + 0.5).toLong() - 1948440L + 10632L
        val n = (l0 - 1) / 10631L
        val l1 = l0 - 10631L * n + 354L
        val j = ((10985L - l1) / 5316L) * ((50L * l1) / 17719L) + (l1 / 5670L) * ((43L * l1) / 15238L)
        val l2 = l1 - ((30L - j) / 15L) * ((17719L * j) / 50L) - (j / 16L) * ((15238L * j) / 43L) + 29L
        val m = ((24L * l2) / 709L).toInt().coerceIn(1, 12)
        val d = (l2 - (709L * m) / 24L).toInt().coerceIn(1, 30)
        val y = (30L * n + j - 30L).toInt()
        return HijriDateInfo(
            day = d,
            month = m,
            year = y,
            urduDay = toUrduDigits(d),
            urduMonth = URDU_MONTHS.getOrElse(m - 1) { "" },
            urduYear = toUrduDigits(y),
        )
    }

    fun buildMonthCalendar(
        nowMillis: Long,
        adjustmentDays: Int,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Pair<Int, List<CalendarDayCell>> {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        val todayDay = cal.get(Calendar.DAY_OF_MONTH)
        return buildMonthCalendarFor(
            year = year,
            monthZeroBased = month,
            todayYear = year,
            todayMonthZeroBased = month,
            todayDay = todayDay,
            adjustmentDays = adjustmentDays,
            timeZone = timeZone,
        )
    }

    fun buildMonthCalendarFor(
        year: Int,
        monthZeroBased: Int,
        todayYear: Int,
        todayMonthZeroBased: Int,
        todayDay: Int,
        adjustmentDays: Int,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Pair<Int, List<CalendarDayCell>> {
        val firstOfMonth = Calendar.getInstance(timeZone).apply {
            clear()
            set(year, monthZeroBased, 1, 12, 0, 0)
        }
        val leadingEmpty = firstOfMonth.get(Calendar.DAY_OF_WEEK) - 1 // 0 = Sun
        val daysInMonth = firstOfMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
        val useExact2026Pdf = (year == 2026 && adjustmentDays == INDIA_DEFAULT_HIJRI_ADJ)
        val isCurrentMonth = (year == todayYear && monthZeroBased == todayMonthZeroBased)

        val cells = ArrayList<CalendarDayCell>(daysInMonth)
        for (d in 1..daysInMonth) {
            val dayCal = Calendar.getInstance(timeZone).apply {
                clear()
                set(year, monthZeroBased, d, 12, 0, 0)
            }
            val hijri = toHijri(dayCal.timeInMillis, adjustmentDays, timeZone)
            val events = UrduCalendarData.eventsForDate(
                gregYear = year,
                gregMonth = monthZeroBased + 1,
                gregDay = d,
                hijriMonth = hijri?.month,
                hijriDay = hijri?.day,
                useExact2026Pdf = useExact2026Pdf,
            )
            cells.add(
                CalendarDayCell(
                    gregorianDay = d,
                    hijriDayUrdu = hijri?.urduDay.orEmpty(),
                    isToday = isCurrentMonth && d == todayDay,
                    hijriDay = hijri?.day ?: 0,
                    hijriMonth = hijri?.month ?: 0,
                    hijriYear = hijri?.year ?: 0,
                    hijriMonthUrdu = hijri?.urduMonth.orEmpty(),
                    hijriYearUrdu = hijri?.urduYear.orEmpty(),
                    dayOfWeek = dayCal.get(Calendar.DAY_OF_WEEK),
                    events = events,
                ),
            )
        }
        return leadingEmpty to cells
    }

    const val KAABA_LAT = 21.422487
    const val KAABA_LON = 39.826206

    fun qiblaBearingDegrees(lat: Double, lon: Double): Double {
        val phi1 = Math.toRadians(lat)
        val phi2 = Math.toRadians(KAABA_LAT)
        val deltaLambda = Math.toRadians(KAABA_LON - lon)
        val y = kotlin.math.sin(deltaLambda)
        val x = kotlin.math.cos(phi1) * kotlin.math.tan(phi2) -
            kotlin.math.sin(phi1) * kotlin.math.cos(deltaLambda)
        val deg = Math.toDegrees(kotlin.math.atan2(y, x))
        return (deg % 360.0 + 360.0) % 360.0
    }

    fun formatTimeHM(millis: Long?, timeZone: TimeZone = TimeZone.getDefault()): String {
        if (millis == null) return "—"
        val fmt = SimpleDateFormat("h:mm a", Locale.US).apply { this.timeZone = timeZone }
        return fmt.format(millis)
    }

    /**
     * Returns 12-hour time split into digits (e.g. "5:48") and period ("AM" / "PM")
     * for compact 5-column prayer strips where wrapping must be avoided.
     */
    fun formatTime12HParts(
        millis: Long?,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Pair<String, String> {
        if (millis == null) return "—" to ""
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        val h12Raw = cal.get(Calendar.HOUR)
        val h12 = if (h12Raw == 0) 12 else h12Raw
        val min = String.format(Locale.US, "%02d", cal.get(Calendar.MINUTE))
        val period = if (cal.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
        return "$h12:$min" to period
    }

    /**
     * Rounds remaining milliseconds UP to the next whole second so countdown transitions
     * happen accurately without displaying "00:00:00" prematurely for nearly a full second.
     */
    fun formatCountdownHMS(diffMillis: Long): String {
        if (diffMillis <= 0L) return "00:00:00"
        val totalSeconds = (diffMillis + 999L) / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun formatFullDate(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): String =
        SimpleDateFormat("d MMMM yyyy", Locale.getDefault()).apply { this.timeZone = timeZone }.format(millis)

    fun formatWeekdayEn(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): String =
        SimpleDateFormat("EEEE", Locale.ENGLISH).apply { this.timeZone = timeZone }.format(millis)

    fun formatWeekdayUr(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        val idx = (cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
        return URDU_WEEKDAYS[idx]
    }

    fun formatShortDateEn(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): String =
        SimpleDateFormat("d MMM", Locale.ENGLISH).apply { this.timeZone = timeZone }.format(millis)

    fun formatClockParts(
        millis: Long,
        @Suppress("UNUSED_PARAMETER") is24Hour: Boolean = false,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Triple<String, String, String> {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        val min = String.format(Locale.US, "%02d", cal.get(Calendar.MINUTE))
        val h12Raw = cal.get(Calendar.HOUR)
        val h12 = if (h12Raw == 0) 12 else h12Raw
        val hour = String.format(Locale.US, "%02d", h12)
        val period = if (cal.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
        return Triple(hour, min, period)
    }

    fun yearRemainingPercent(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): Int {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val totalDays = cal.getActualMaximum(Calendar.DAY_OF_YEAR).coerceAtLeast(365)
        val remaining = ((totalDays - dayOfYear).toFloat() / totalDays.toFloat() * 100f).toInt()
        return remaining.coerceIn(1, 100)
    }

    fun dayRemainingPercent(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): Int {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        val minutesElapsed = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val remaining = ((1440 - minutesElapsed).toFloat() / 1440f * 100f).toInt()
        return remaining.coerceIn(1, 100)
    }
}
