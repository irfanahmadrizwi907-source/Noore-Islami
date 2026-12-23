package com.example

import com.example.data.AsrMethod
import com.example.data.CalcMethod
import com.example.data.ManualCity
import com.example.data.PrayerOffsets
import com.example.domain.CachedPrayerTimetable
import com.example.domain.IslamicCalculations
import com.example.domain.LiveLocationHelper
import com.example.ui.theme.NoorColors
import com.example.ui.theme.NoorPresets
import com.example.ui.theme.normalizeHex
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IslamicCalculationsTest {

    @Test
    fun prayerTimes_karachiOrderedChronologically() {
        val tz = TimeZone.getTimeZone("Asia/Kolkata")
        val cal = Calendar.getInstance(tz).apply {
            clear()
            set(2026, Calendar.MARCH, 15, 12, 0, 0)
        }
        val prayers = IslamicCalculations.calculatePrayerTimes(
            dateMillis = cal.timeInMillis,
            lat = 28.6139,
            lon = 77.2090,
            method = CalcMethod.KARACHI,
            asrMethod = AsrMethod.HANAFI,
            timeZone = tz,
        )
        assertNotNull(prayers)
        val times = prayers!!.map { it.timeMillis }
        assertTrue(times.all { it != null })
        for (i in 0 until times.size - 1) {
            assertTrue("Expected prayer $i < prayer ${i + 1}", times[i]!! < times[i + 1]!!)
        }
    }

    @Test
    fun mumbaiDec19_matchesPublishedIndianKarachiHanafiTimetable() {
        val ist = TimeZone.getTimeZone("Asia/Kolkata")
        val cal = Calendar.getInstance(ist).apply {
            clear()
            set(2026, Calendar.DECEMBER, 19, 12, 0, 0)
        }
        val table = IslamicCalculations.buildCachedTimetable(
            dateMillis = cal.timeInMillis,
            lat = 19.0760,
            lon = 72.8777,
            method = CalcMethod.KARACHI,
            asrMethod = AsrMethod.HANAFI,
            timeZone = ist,
        )

        fun assertCloseToHM(actualMillis: Long?, expectedH: Int, expectedM: Int, label: String, tolMin: Int = 3) {
            assertNotNull("$label was null", actualMillis)
            val c = Calendar.getInstance(ist).apply { timeInMillis = actualMillis!! }
            val actualMin = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
            val expectedMin = expectedH * 60 + expectedM
            val diff = abs(actualMin - expectedMin)
            assertTrue(
                "$label expected ~$expectedH:${expectedM.toString().padStart(2, '0')}, got ${IslamicCalculations.formatTimeHM(actualMillis, ist)} (diff ${diff}m)",
                diff <= tolMin,
            )
        }

        // Published benchmark for Mumbai Dec 19 (Karachi, Hanafi): 05:48, 12:35, 16:29, 18:05, 19:23
        assertCloseToHM(table.todayFajrMillis, 5, 48, "Fajr")
        assertCloseToHM(table.todayDhuhrMillis, 12, 35, "Dhuhr")
        assertCloseToHM(table.todayAsrMillis, 16, 29, "Asr (Hanafi)")
        assertCloseToHM(table.todayMaghribMillis, 18, 5, "Maghrib")
        assertCloseToHM(table.todayIshaMillis, 19, 23, "Isha")
    }

    @Test
    fun allCalculationMethods_produceValidOrderedTimings() {
        val ist = TimeZone.getTimeZone("Asia/Kolkata")
        val cal = Calendar.getInstance(ist).apply {
            clear()
            set(2026, Calendar.APRIL, 10, 12, 0, 0)
        }
        CalcMethod.entries.forEach { method ->
            val prayers = IslamicCalculations.calculatePrayerTimes(
                cal.timeInMillis, 26.8467, 80.9462, method, AsrMethod.HANAFI, ist,
            )!!
            for (i in 0 until 4) {
                assertTrue("Method $method prayer $i order", prayers[i].timeMillis!! < prayers[i + 1].timeMillis!!)
            }
        }
    }

    @Test
    fun hanafiAsr_isLaterThanShafiAsr() {
        val tz = TimeZone.getTimeZone("Asia/Kolkata")
        val cal = Calendar.getInstance(tz).apply {
            clear()
            set(2026, Calendar.JUNE, 21, 12, 0, 0)
        }
        val hanafi = IslamicCalculations.calculatePrayerTimes(
            cal.timeInMillis, 26.8467, 80.9462, CalcMethod.KARACHI, AsrMethod.HANAFI, tz,
        )!![2].timeMillis!!
        val shafi = IslamicCalculations.calculatePrayerTimes(
            cal.timeInMillis, 26.8467, 80.9462, CalcMethod.KARACHI, AsrMethod.SHAFI, tz,
        )!![2].timeMillis!!
        assertTrue("Hanafi ($hanafi) should be >30 min later than Shafi ($shafi)", hanafi - shafi > 30 * 60_000L)
    }

    @Test
    fun mosqueOffsets_shiftEachPrayerExactly() {
        val ist = TimeZone.getTimeZone("Asia/Kolkata")
        val cal = Calendar.getInstance(ist).apply {
            clear()
            set(2026, Calendar.DECEMBER, 19, 12, 0, 0)
        }
        val base = IslamicCalculations.calculatePrayerTimes(
            cal.timeInMillis, 19.0760, 72.8777, CalcMethod.KARACHI, AsrMethod.HANAFI, ist, PrayerOffsets(),
        )!!
        val offsets = PrayerOffsets(fajr = 3, dhuhr = 2, asr = -1, maghrib = 2, isha = 5)
        val adjusted = IslamicCalculations.calculatePrayerTimes(
            cal.timeInMillis, 19.0760, 72.8777, CalcMethod.KARACHI, AsrMethod.HANAFI, ist, offsets,
        )!!
        fun assertOffsetMinutes(actual: Long?, baseMs: Long?, expectedMinutes: Int, name: String) {
            val diffMs = actual!! - baseMs!!
            val expectedMs = expectedMinutes * 60_000L
            assertTrue("$name expected ~$expectedMs ms, got $diffMs ms", abs(diffMs - expectedMs) <= 1000L)
        }
        assertOffsetMinutes(adjusted[0].timeMillis, base[0].timeMillis, 3, "Fajr")
        assertOffsetMinutes(adjusted[1].timeMillis, base[1].timeMillis, 2, "Dhuhr")
        assertOffsetMinutes(adjusted[2].timeMillis, base[2].timeMillis, -1, "Asr")
        assertOffsetMinutes(adjusted[3].timeMillis, base[3].timeMillis, 2, "Maghrib")
        assertOffsetMinutes(adjusted[4].timeMillis, base[4].timeMillis, 5, "Isha")
    }

    @Test
    fun nextPrayerSwitching_handlesExactTransitionMidnightAndAfterIsha() {
        val ist = TimeZone.getTimeZone("Asia/Kolkata")
        val cal = Calendar.getInstance(ist).apply {
            clear()
            set(2026, Calendar.DECEMBER, 19, 12, 0, 0)
        }
        val table = IslamicCalculations.buildCachedTimetable(
            cal.timeInMillis, 19.0760, 72.8777, CalcMethod.KARACHI, AsrMethod.HANAFI, timeZone = ist,
        )

        // Before Fajr (00:01 AM) -> next is today's Fajr, prev is yesterday's Isha
        val earlyMorning = Calendar.getInstance(ist).apply {
            clear()
            set(2026, Calendar.DECEMBER, 19, 0, 1, 0)
        }.timeInMillis
        val beforeFajr = IslamicCalculations.resolveNextPrayerFromCache(earlyMorning, table)!!
        assertEquals(0, beforeFajr.index)
        assertEquals(table.todayFajrMillis, beforeFajr.targetMillis)
        assertEquals(table.yesterdayIshaMillis, beforeFajr.prevMillis)

        // 1 second before Fajr -> Fajr; AT exact Fajr millis -> switches immediately to Dhuhr!
        val justBeforeFajr = IslamicCalculations.resolveNextPrayerFromCache(table.todayFajrMillis!! - 1000L, table)!!
        assertEquals(0, justBeforeFajr.index)
        val atFajr = IslamicCalculations.resolveNextPrayerFromCache(table.todayFajrMillis, table)!!
        assertEquals(1, atFajr.index)
        assertEquals("Dhuhr", atFajr.entry.nameEn)

        // After Isha (23:55 PM) -> next is TOMORROW's Fajr
        val lateNight = Calendar.getInstance(ist).apply {
            clear()
            set(2026, Calendar.DECEMBER, 19, 23, 55, 0)
        }.timeInMillis
        val afterIsha = IslamicCalculations.resolveNextPrayerFromCache(lateNight, table)!!
        assertEquals(0, afterIsha.index)
        assertEquals(table.tomorrowFajrMillis, afterIsha.targetMillis)
        assertEquals(table.todayIshaMillis, afterIsha.prevMillis)
        assertTrue(afterIsha.targetMillis > lateNight)
    }

    @Test
    fun locationChange_shiftsTimingsBetweenEastAndWestIndia() {
        val ist = TimeZone.getTimeZone("Asia/Kolkata")
        val cal = Calendar.getInstance(ist).apply {
            clear()
            set(2026, Calendar.MARCH, 20, 12, 0, 0)
        }
        val mumbai = IslamicCalculations.calculatePrayerTimes(
            cal.timeInMillis, 19.0760, 72.8777, CalcMethod.KARACHI, AsrMethod.HANAFI, ist,
        )!!
        val kolkata = IslamicCalculations.calculatePrayerTimes(
            cal.timeInMillis, 22.5726, 88.3639, CalcMethod.KARACHI, AsrMethod.HANAFI, ist,
        )!!
        // Kolkata is ~15.5° east of Mumbai, so solar noon / Dhuhr arrives ~1 hour earlier
        val diffMin = (mumbai[1].timeMillis!! - kolkata[1].timeMillis!!) / 60_000L
        assertTrue("Expected Kolkata Dhuhr ~60 min earlier than Mumbai, diff=$diffMin min", diffMin in 50..72)
    }

    @Test
    fun dstTimeZone_londonSummerVsWinter() {
        val london = TimeZone.getTimeZone("Europe/London")
        val winter = Calendar.getInstance(london).apply {
            clear()
            set(2026, Calendar.JANUARY, 15, 12, 0, 0)
        }
        val summer = Calendar.getInstance(london).apply {
            clear()
            set(2026, Calendar.JULY, 15, 12, 0, 0)
        }
        val wDhuhr = IslamicCalculations.calculatePrayerTimes(
            winter.timeInMillis, 51.5074, -0.1278, CalcMethod.MWL, AsrMethod.HANAFI, london,
        )!![1].timeMillis!!
        val sDhuhr = IslamicCalculations.calculatePrayerTimes(
            summer.timeInMillis, 51.5074, -0.1278, CalcMethod.MWL, AsrMethod.HANAFI, london,
        )!![1].timeMillis!!
        // In BST (UTC+1), local Dhuhr clock hour should be ~13:06 vs GMT ~12:10
        val wHour = Calendar.getInstance(london).apply { timeInMillis = wDhuhr }.get(Calendar.HOUR_OF_DAY)
        val sHour = Calendar.getInstance(london).apply { timeInMillis = sDhuhr }.get(Calendar.HOUR_OF_DAY)
        assertEquals(12, wHour)
        assertEquals(13, sHour)
    }

    @Test
    fun cachedTimetable_roundTripAndStaleDetection() {
        val ist = TimeZone.getTimeZone("Asia/Kolkata")
        val cal = Calendar.getInstance(ist).apply {
            clear()
            set(2026, Calendar.DECEMBER, 19, 12, 0, 0)
        }
        val table = IslamicCalculations.buildCachedTimetable(
            cal.timeInMillis, 19.0760, 72.8777, CalcMethod.KARACHI, AsrMethod.HANAFI,
            offsets = PrayerOffsets(fajr = 2, maghrib = 1), timeZone = ist,
        )
        val decoded = CachedPrayerTimetable.decode(table.encode())
        assertEquals(table, decoded)
        assertFalse(table.isStaleFor(cal.timeInMillis + 60_000L, "2026-12-19", "Asia/Kolkata"))
        // Next day -> marked stale automatically
        assertTrue(table.isStaleFor(cal.timeInMillis + 14 * 3_600_000L, "2026-12-20", "Asia/Kolkata"))
        // Timezone change -> marked stale automatically
        assertTrue(table.isStaleFor(cal.timeInMillis + 60_000L, "2026-12-19", "Europe/London"))
    }

    @Test
    fun countdownFormatting_usesCeilingSeconds() {
        assertEquals("00:00:00", IslamicCalculations.formatCountdownHMS(0L))
        assertEquals("00:00:00", IslamicCalculations.formatCountdownHMS(-500L))
        assertEquals("00:00:01", IslamicCalculations.formatCountdownHMS(1L))
        assertEquals("00:00:01", IslamicCalculations.formatCountdownHMS(999L))
        assertEquals("00:00:01", IslamicCalculations.formatCountdownHMS(1000L))
        assertEquals("00:00:02", IslamicCalculations.formatCountdownHMS(1001L))
        assertEquals("01:05:09", IslamicCalculations.formatCountdownHMS((3600 + 300 + 9) * 1000L))
    }

    @Test
    fun coordinateValidation_rejectsNullIslandAndOutOfRange() {
        assertFalse(LiveLocationHelper.isValidCoordinate(0.0, 0.0))
        assertFalse(LiveLocationHelper.isValidCoordinate(Double.NaN, 72.0))
        assertFalse(LiveLocationHelper.isValidCoordinate(95.0, 72.0))
        assertFalse(LiveLocationHelper.isValidCoordinate(19.0, 190.0))
        assertTrue(LiveLocationHelper.isValidCoordinate(19.0760, 72.8777))
    }

    @Test
    fun resolveTimeZoneId_usesAsiaKolkataForIndiaCoordinates() {
        assertTrue(LiveLocationHelper.isWithinIndia(19.0760, 72.8777))
        assertTrue(LiveLocationHelper.isWithinIndia(28.6139, 77.2090))
        assertFalse(LiveLocationHelper.isWithinIndia(39.2373, -123.1500))
        assertEquals(
            "Asia/Kolkata",
            LiveLocationHelper.resolveTimeZoneId(19.0760, 72.8777, countryCode = null),
        )
        assertEquals(
            "Asia/Kolkata",
            LiveLocationHelper.resolveTimeZoneId(19.0760, 72.8777, countryCode = "IN"),
        )
        assertEquals(
            "Asia/Karachi",
            LiveLocationHelper.resolveTimeZoneId(24.8607, 67.0011, countryCode = "PK"),
        )
        assertEquals(
            "Asia/Dhaka",
            LiveLocationHelper.resolveTimeZoneId(23.8103, 90.4125, countryCode = "BD"),
        )
        assertEquals(
            "Asia/Riyadh",
            LiveLocationHelper.resolveTimeZoneId(21.4225, 39.8262, countryCode = "SA"),
        )
        assertEquals(
            "Asia/Dubai",
            LiveLocationHelper.resolveTimeZoneId(25.2048, 55.2708, countryCode = "AE"),
        )
        assertEquals(
            "Asia/Jakarta",
            LiveLocationHelper.resolveTimeZoneId(-6.2088, 106.8456, countryCode = "ID"),
        )
        assertEquals(
            "Asia/Makassar",
            LiveLocationHelper.resolveTimeZoneId(-5.1477, 119.4327, countryCode = "ID"),
        )
        assertEquals(
            "Asia/Tokyo",
            LiveLocationHelper.resolveTimeZoneId(35.6762, 139.6503, countryCode = "JP"),
        )
        assertEquals(
            "Europe/London",
            LiveLocationHelper.resolveTimeZoneId(51.5074, -0.1278, countryCode = "GB", explicitTimeZoneId = "Europe/London"),
        )
    }

    @Test
    fun manualCity_displayNameIncludesIndia() {
        val mumbai = ManualCity("Mumbai", "Maharashtra", 19.0760, 72.8777)
        assertEquals("Mumbai, Maharashtra, India", mumbai.displayName)
        assertEquals("Asia/Kolkata", mumbai.timeZoneId)
        assertEquals("IN", mumbai.countryCode)
    }

    @Test
    fun qiblaBearing_knownCities() {
        val mumbai = IslamicCalculations.qiblaBearingDegrees(19.0760, 72.8777)
        assertTrue("Mumbai bearing was $mumbai", mumbai in 275.0..285.0)
        val karachi = IslamicCalculations.qiblaBearingDegrees(24.8607, 67.0011)
        assertTrue("Karachi bearing was $karachi", karachi in 260.0..275.0)
        val london = IslamicCalculations.qiblaBearingDegrees(51.5074, -0.1278)
        assertTrue("London bearing was $london", london in 115.0..123.0)
    }

    @Test
    fun urduDigitsAndThemeHelpers() {
        assertEquals("۱۴۴۷", IslamicCalculations.toUrduDigits(1447))
        assertEquals("#aabbcc", normalizeHex("#AbC"))
        assertEquals("#1f2923", normalizeHex("1F2923"))
        assertNull(normalizeHex("invalid"))
        assertTrue(!NoorColors().isDark)
        val nightEmerald = NoorPresets.first { it.name == "Night Emerald" }
        assertTrue(nightEmerald.colors.isDark)
        val aquaPulse = NoorPresets.first { it.name == "Aqua Pulse" }
        assertTrue(!aquaPulse.colors.isDark)
        val auroraPastel = NoorPresets.first { it.name == "Aurora Pastel" }
        assertTrue(!auroraPastel.colors.isDark)
        val midnightDusk = NoorPresets.first { it.name == "Midnight Dusk" }
        assertTrue(midnightDusk.colors.isDark)
        val sunsetCosmic = NoorPresets.first { it.name == "Sunset Cosmic" }
        assertTrue(sunsetCosmic.colors.isDark)
        assertTrue(!NoorPresets.first { it.name == "Linen Sage" }.colors.isDark)
        assertTrue(!NoorPresets.first { it.name == "Cloud Periwinkle" }.colors.isDark)
        assertTrue(!NoorPresets.first { it.name == "Cloud Blush" }.colors.isDark)
        assertTrue(!NoorPresets.first { it.name == "Mint Amber" }.colors.isDark)
        assertTrue(!NoorPresets.first { it.name == "Amber Sky" }.colors.isDark)
        assertEquals(7, com.example.ui.theme.NoorMulticolorPalettes.size)
        assertEquals(30, com.example.ui.theme.NoorMulticolorPalettes.sumOf { it.swatches.size })
        assertEquals(10, com.example.ui.theme.NoorSoftUiThemes.size)
        com.example.ui.theme.NoorSoftUiThemes.forEach { pair ->
            assertTrue("${pair.name} light must not be dark", !pair.light.colors.isDark)
            assertTrue("${pair.name} dark must be dark", pair.dark.colors.isDark)
            assertTrue(pair.light.colors.shadowLightHex != null && pair.light.colors.shadowDarkHex != null)
            assertTrue(pair.dark.colors.shadowLightHex != null && pair.dark.colors.shadowDarkHex != null)
            assertEquals(pair.dark.colors, com.example.ui.theme.pairedDayNightVariant(pair.light.colors))
            assertEquals(pair.light.colors, com.example.ui.theme.pairedDayNightVariant(pair.dark.colors))
        }
    }

    @Test
    fun urduCalendar2026And2027_matchPdfAndEvents() {
        val ist = TimeZone.getTimeZone("Asia/Kolkata")
        fun hijriAt(year: Int, monthZero: Int, day: Int) = IslamicCalculations.toHijri(
            dateMillis = Calendar.getInstance(ist).apply {
                clear()
                set(year, monthZero, day, 12, 0, 0)
            }.timeInMillis,
            adjustmentDays = com.example.domain.INDIA_DEFAULT_HIJRI_ADJ,
            timeZone = ist,
        )!!

        // Spot-check all key 2026 PDF transitions
        val jan1 = hijriAt(2026, Calendar.JANUARY, 1)
        assertEquals(Triple(1447, 7, 12), Triple(jan1.year, jan1.month, jan1.day))
        val ramadan1 = hijriAt(2026, Calendar.FEBRUARY, 18)
        assertEquals(Triple(1447, 9, 1), Triple(ramadan1.year, ramadan1.month, ramadan1.day))
        val eidFitr = hijriAt(2026, Calendar.MARCH, 20)
        assertEquals(Triple(1447, 10, 1), Triple(eidFitr.year, eidFitr.month, eidFitr.day))
        val eidAzha = hijriAt(2026, Calendar.MAY, 27)
        assertEquals(Triple(1447, 12, 10), Triple(eidAzha.year, eidAzha.month, eidAzha.day))
        val newYear1448 = hijriAt(2026, Calendar.JUNE, 16)
        assertEquals(Triple(1448, 1, 1), Triple(newYear1448.year, newYear1448.month, newYear1448.day))
        val dec10 = hijriAt(2026, Calendar.DECEMBER, 10)
        assertEquals(Triple(1448, 7, 1), Triple(dec10.year, dec10.month, dec10.day))
        val dec20 = hijriAt(2026, Calendar.DECEMBER, 20)
        assertEquals(Triple(1448, 7, 11), Triple(dec20.year, dec20.month, dec20.day))

        // Verify December 2026 events from PDF
        val (_, decCells) = IslamicCalculations.buildMonthCalendarFor(
            year = 2026,
            monthZeroBased = Calendar.DECEMBER,
            todayYear = 2026,
            todayMonthZeroBased = Calendar.DECEMBER,
            todayDay = 20,
            adjustmentDays = com.example.domain.INDIA_DEFAULT_HIJRI_ADJ,
            timeZone = ist,
        )
        assertEquals(31, decCells.size)
        assertTrue(decCells.first { it.gregorianDay == 9 }.events.any { it.titleEn.contains("Chand Raat") })
        assertTrue(decCells.first { it.gregorianDay == 15 }.events.any { it.titleEn.contains("Gharib Nawaz") })
        assertTrue(decCells.first { it.gregorianDay == 25 }.events.any { it.titleEn.contains("Christmas") })

        // Verify 2027 January builds cleanly with Republic Day and Hijri dates
        val (_, jan2027) = IslamicCalculations.buildMonthCalendarFor(
            year = 2027,
            monthZeroBased = Calendar.JANUARY,
            todayYear = 2026,
            todayMonthZeroBased = Calendar.DECEMBER,
            todayDay = 20,
            adjustmentDays = com.example.domain.INDIA_DEFAULT_HIJRI_ADJ,
            timeZone = ist,
        )
        assertEquals(31, jan2027.size)
        assertTrue(jan2027.first { it.gregorianDay == 26 }.events.any { it.titleEn.contains("Republic Day") })
        assertTrue(jan2027.all { it.hijriYear >= 1448 })
    }

    @Test
    fun tasbeehZikrPresetsAnd3dModels_completeAndValid() {
        assertEquals(18, com.example.data.DhikrPreset.entries.size)
        assertTrue(com.example.data.DhikrPreset.entries.all { it.arabic.isNotBlank() && it.labelEn.isNotBlank() })
        assertEquals(26, com.example.data.TasbeehCounterModel.ALL_MODELS.size)
        assertEquals(4, com.example.data.TasbeehModelFamily.entries.size)
        com.example.data.TasbeehModelFamily.entries.forEach { family ->
            assertTrue(
                "Family $family must have at least 1 finish",
                com.example.data.TasbeehCounterModel.byFamily(family).isNotEmpty(),
            )
        }
        assertEquals(1, com.example.data.TasbeehCounterModel.byFamily(com.example.data.TasbeehModelFamily.WOOD_BRASS).size)
        assertEquals(10, com.example.data.TasbeehCounterModel.byFamily(com.example.data.TasbeehModelFamily.CLASSIC_GLOSSY).size)
        assertEquals(10, com.example.data.TasbeehCounterModel.byFamily(com.example.data.TasbeehModelFamily.CRYSTAL_JEWEL).size)
        assertEquals(5, com.example.data.TasbeehCounterModel.byFamily(com.example.data.TasbeehModelFamily.TASBIH_WAND).size)
        assertEquals(35, com.example.data.DuroodShareefCollection.ALL.size)
        assertEquals(4, com.example.data.DuroodCategory.entries.size)
        assertTrue(com.example.data.DuroodShareefCollection.ALL.all { it.arabic.isNotBlank() && it.title.isNotBlank() })
        assertNotNull(com.example.data.DuroodShareefCollection.fromId("durood_10"))
    }
}
