package com.example.data

import com.example.domain.CachedPrayerTimetable
import com.example.domain.INDIA_DEFAULT_HIJRI_ADJ
import com.example.domain.NextPrayerInfo
import com.example.domain.PrayerTimeEntry
import com.example.ui.theme.NoorColors
import java.util.TimeZone

enum class NoorScreen(val isTopLevel: Boolean) {
    HOME(true),
    NAMAZ(true),
    QURAN(true),
    QIBLA(true),
    MORE(true),
    STUDIO(false),
    HIJRI(false),
    RAMADAN(false),
    TASBEEH(false),
    DUA(false),
}

enum class AppLanguage(val code: String, val displayLabel: String, val isRtl: Boolean) {
    EN("en", "EN", false),
    UR("ur", "اردو", true),
    AR("ar", "عربي", true),
    HI("hi", "हिन्दी", false);

    companion object {
        fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code == code } ?: EN
    }
}

enum class DhikrPreset(
    val arabic: String,
    val labelEn: String,
    val transliteration: String,
    val meaning: String,
) {
    SUBHANALLAH(
        arabic = "سُبْحَانَ اللّٰهِ",
        labelEn = "SubhanAllah",
        transliteration = "Subhānallāh",
        meaning = "Glory be to Allah.",
    ),
    ALHAMDULILLAH(
        arabic = "الْحَمْدُ لِلّٰهِ",
        labelEn = "Alhamdulillah",
        transliteration = "Alhamdulillāh",
        meaning = "All praise is due to Allah.",
    ),
    ALLAHU_AKBAR(
        arabic = "اللّٰهُ أَكْبَرُ",
        labelEn = "Allahu Akbar",
        transliteration = "Allāhu Akbar",
        meaning = "Allah is the Greatest.",
    );

    companion object {
        fun fromName(name: String): DhikrPreset = entries.firstOrNull { it.name == name } ?: SUBHANALLAH
    }
}

enum class CalcMethod(
    val code: String,
    val label: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
) {
    KARACHI("khi", "Karachi", 18.0, 18.0),
    MWL("mwl", "MWL", 18.0, 17.0),
    ISNA("isna", "ISNA", 15.0, 15.0),
    EGYPTIAN("egypt", "Egyptian", 19.5, 17.5),
    UMM_AL_QURA("makkah", "Umm al-Qura", 18.5, 0.0);

    companion object {
        fun fromCode(code: String): CalcMethod = entries.firstOrNull { it.code == code } ?: KARACHI
    }
}

enum class AsrMethod(val factor: Int, val label: String) {
    HANAFI(2, "Hanafi"),
    SHAFI(1, "Shafi");

    companion object {
        fun fromFactor(factor: Int): AsrMethod = entries.firstOrNull { it.factor == factor } ?: HANAFI
    }
}

enum class LocationSource(val code: String) {
    NONE("none"),
    LIVE_GPS("gps"),
    MANUAL("manual"),
    CACHED("cached"),
    UNVERIFIED("unverified");

    companion object {
        fun fromCode(code: String): LocationSource = entries.firstOrNull { it.code == code } ?: NONE
    }
}

data class PrayerOffsets(
    val fajr: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0,
) {
    fun get(index: Int): Int = when (index) {
        0 -> fajr
        1 -> dhuhr
        2 -> asr
        3 -> maghrib
        4 -> isha
        else -> 0
    }

    fun withOffset(index: Int, minutes: Int): PrayerOffsets {
        val c = minutes.coerceIn(-30, 30)
        return when (index) {
            0 -> copy(fajr = c)
            1 -> copy(dhuhr = c)
            2 -> copy(asr = c)
            3 -> copy(maghrib = c)
            4 -> copy(isha = c)
            else -> this
        }
    }

    val isZero: Boolean
        get() = fajr == 0 && dhuhr == 0 && asr == 0 && maghrib == 0 && isha == 0

    fun encode(): String = "$fajr,$dhuhr,$asr,$maghrib,$isha"

    companion object {
        fun decode(raw: String?): PrayerOffsets {
            if (raw.isNullOrBlank()) return PrayerOffsets()
            val p = raw.split(',').mapNotNull { it.trim().toIntOrNull() }
            if (p.size != 5) return PrayerOffsets()
            return PrayerOffsets(
                fajr = p[0].coerceIn(-30, 30),
                dhuhr = p[1].coerceIn(-30, 30),
                asr = p[2].coerceIn(-30, 30),
                maghrib = p[3].coerceIn(-30, 30),
                isha = p[4].coerceIn(-30, 30),
            )
        }
    }
}

data class ManualCity(
    val city: String,
    val region: String,
    val lat: Double,
    val lon: Double,
    val timeZoneId: String = "Asia/Kolkata",
    val countryCode: String = "IN",
) {
    val displayName: String
        get() = if (countryCode == "IN") "$city, $region, India" else "$city, $region"
}

data class LocalizedLabels(
    val home: String,
    val namaz: String,
    val quran: String,
    val qibla: String,
    val more: String,
    val settings: String,
    val language: String,
    val volume: String,
    val back: String,
    val hijri: String,
    val ramadan: String,
    val tasbeeh: String,
    val dua: String,
    val islamicLibrary: String,
    val colourStudio: String,
    val colourStudioDesc: String,
    val presets: String,
    val shadowDepth: String,
    val cornerRoundness: String,
    val resetAll: String,
    val reset: String,
    val calculated: String,
    val next: String,
    val nextPrayerUpper: String,
    val dailyReminder: String,
    val dailyPlan: String,
    val searchAyah: String,
    val setLocation: String,
    val setLocationPrompt: String,
    val iftarIn: String,
    val sehriEndsIn: String,
    val ramadanNotInProgress: String,
    val ramadanDay: (Int) -> String,
    val calculation: String,
    val asr: String,
    val location: String,
    val useMyLocation: String,
    val locating: String,
    val locationSet: String,
    val allowLocationHint: String,
    val latitude: String,
    val longitude: String,
    val fromNorth: (String) -> String,
    val setLocationInNamaz: String,
    val qiblaNoHeading: String,
    val qiblaRotateUp: String,
    val turnOnCompass: String,
    val stopCompass: String,
    val compassUnavailable: String,
    val hijriAdjustment: String,
    val dayUnit: String,
    val calculatedFor: (String) -> String,
)

fun stringsFor(lang: AppLanguage): LocalizedLabels = when (lang) {
    AppLanguage.EN -> LocalizedLabels(
        home = "Home",
        namaz = "Namaz",
        quran = "Quran",
        qibla = "Qibla",
        more = "More",
        settings = "Settings",
        language = "Language",
        volume = "Volume",
        back = "Back",
        hijri = "Hijri",
        ramadan = "Ramadan",
        tasbeeh = "Tasbeeh",
        dua = "Library",
        islamicLibrary = "Islamic Library",
        colourStudio = "Colour Studio",
        colourStudioDesc = "12 colours, presets, shadow, corners",
        presets = "Presets",
        shadowDepth = "Shadow depth",
        cornerRoundness = "Corner roundness",
        resetAll = "Reset all",
        reset = "Reset",
        calculated = "Calculated",
        next = "Next",
        nextPrayerUpper = "NEXT PRAYER",
        dailyReminder = "DAILY REMINDER",
        dailyPlan = "DAILY PLAN",
        searchAyah = "Search ayah (Arabic or English)",
        setLocation = "Set location",
        setLocationPrompt = "Set your location to see namaz times.",
        iftarIn = "Iftar in",
        sehriEndsIn = "Sehri ends in",
        ramadanNotInProgress = "Ramadan is not in progress",
        ramadanDay = { "Ramadan day $it" },
        calculation = "Calculation",
        asr = "Asr",
        location = "Location",
        useMyLocation = "Use my location",
        locating = "Locating…",
        locationSet = "Location set",
        allowLocationHint = "Allow location or type it below",
        latitude = "Latitude",
        longitude = "Longitude",
        fromNorth = { "$it° from north" },
        setLocationInNamaz = "Set your location in Namaz first.",
        qiblaNoHeading = "Turn on the compass, or face north and follow the needle.",
        qiblaRotateUp = "Rotate until the gold needle points up.",
        turnOnCompass = "Turn on compass",
        stopCompass = "Stop compass",
        compassUnavailable = "Compass sensor not available on this device.",
        hijriAdjustment = "Hijri adjustment",
        dayUnit = "day",
        calculatedFor = { "India (IST) · $it" },
    )
    AppLanguage.UR -> LocalizedLabels(
        home = "ہوم",
        namaz = "نماز",
        quran = "قرآن",
        qibla = "قبلہ",
        more = "مزید",
        settings = "ترتیبات",
        language = "زبان",
        volume = "آواز",
        back = "واپس",
        hijri = "ہجری",
        ramadan = "رمضان",
        tasbeeh = "تسبیح",
        dua = "لائبریری",
        islamicLibrary = "اسلامی لائبریری",
        colourStudio = "کلر اسٹوڈیو",
        colourStudioDesc = "12 رنگ، تھیمز، سایہ، کونے",
        presets = "تھیمز",
        shadowDepth = "سائے کی گہرائی",
        cornerRoundness = "کونوں کی گولائی",
        resetAll = "سب ری سیٹ",
        reset = "ری سیٹ",
        calculated = "حسابی",
        next = "اگلی",
        nextPrayerUpper = "اگلی نماز",
        dailyReminder = "روزانہ یاد دہانی",
        dailyPlan = "یومیہ معمول",
        searchAyah = "آیت تلاش کریں",
        setLocation = "مقام منتخب کریں",
        setLocationPrompt = "نماز کے اوقات کے لیے اپنا مقام منتخب کریں۔",
        iftarIn = "افطار میں باقی",
        sehriEndsIn = "سحری ختم ہونے میں",
        ramadanNotInProgress = "رمضان المبارک جاری نہیں ہے",
        ramadanDay = { "رمضان کا دن $it" },
        calculation = "طریقہ حساب",
        asr = "عصر",
        location = "مقام",
        useMyLocation = "میرا مقام استعمال کریں",
        locating = "تلاش جاری…",
        locationSet = "مقام محفوظ ہوگیا",
        allowLocationHint = "مقام کی اجازت دیں یا نیچے لکھیں",
        latitude = "عرض البلد",
        longitude = "طول البلد",
        fromNorth = { "شمال سے $it°" },
        setLocationInNamaz = "پہلے نماز ٹیب میں مقام منتخب کریں۔",
        qiblaNoHeading = "کمپاس آن کریں یا شمال کی طرف رخ کریں۔",
        qiblaRotateUp = "سنہری سوئی کے اوپر آنے تک گھمائیں۔",
        turnOnCompass = "کمپاس آن کریں",
        stopCompass = "کمپاس بند کریں",
        compassUnavailable = "اس ڈیوائس میں کمپاس سینسر دستیاب نہیں ہے۔",
        hijriAdjustment = "ہجری ترتیب",
        dayUnit = "دن",
        calculatedFor = { "ہندوستان (IST) · $it" },
    )
    AppLanguage.AR -> LocalizedLabels(
        home = "الرئيسية",
        namaz = "الصلاة",
        quran = "القرآن",
        qibla = "القبلة",
        more = "المزيد",
        settings = "الإعدادات",
        language = "اللغة",
        volume = "الصوت",
        back = "رجوع",
        hijri = "هجري",
        ramadan = "رمضان",
        tasbeeh = "تسبيح",
        dua = "المكتبة",
        islamicLibrary = "المكتبة الإسلامية",
        colourStudio = "استوديو الألوان",
        colourStudioDesc = "١٢ لوناً، سمات، الظل، الزوايا",
        presets = "السمات",
        shadowDepth = "عمق الظل",
        cornerRoundness = "استدارة الزوايا",
        resetAll = "إعادة ضبط الكل",
        reset = "إعادة",
        calculated = "محسوب",
        next = "التالية",
        nextPrayerUpper = "الصلاة التالية",
        dailyReminder = "تذكير يومي",
        dailyPlan = "الخطة اليومية",
        searchAyah = "ابحث عن آية",
        setLocation = "تحديد الموقع",
        setLocationPrompt = "حدد موقعك لعرض مواقيت الصلاة.",
        iftarIn = "الإفطار بعد",
        sehriEndsIn = "ينتهي السحور بعد",
        ramadanNotInProgress = "رمضان ليس جارياً الآن",
        ramadanDay = { "يوم $it من رمضان" },
        calculation = "طريقة الحساب",
        asr = "العصر",
        location = "الموقع",
        useMyLocation = "استخدم موقعي",
        locating = "جارٍ التحديد…",
        locationSet = "تم تحديد الموقع",
        allowLocationHint = "اسمح بالموقع أو أدخله أدناه",
        latitude = "خط العرض",
        longitude = "خط الطول",
        fromNorth = { "$it° من الشمال" },
        setLocationInNamaz = "حدد موقعك في قسم الصلاة أولاً.",
        qiblaNoHeading = "شغّل البوصلة أو اتجه شمالاً واتبع الإبرة.",
        qiblaRotateUp = "در حتى تشير الإبرة الذهبية للأعلى.",
        turnOnCompass = "تشغيل البوصلة",
        stopCompass = "إيقاف البوصلة",
        compassUnavailable = "مستشعر البوصلة غير متوفر على هذا الجهاز.",
        hijriAdjustment = "تعديل الهجري",
        dayUnit = "يوم",
        calculatedFor = { "الهند (IST) · $it" },
    )
    AppLanguage.HI -> LocalizedLabels(
        home = "होम",
        namaz = "नमाज़",
        quran = "क़ुरआन",
        qibla = "क़िब्ला",
        more = "अधिक",
        settings = "सेटिंग्स",
        language = "भाषा",
        volume = "आवाज़",
        back = "वापस",
        hijri = "हिजरी",
        ramadan = "रमज़ान",
        tasbeeh = "तस्बीह",
        dua = "लाइब्रेरी",
        islamicLibrary = "इस्लामिक लाइब्रेरी",
        colourStudio = "कलर स्टूडियो",
        colourStudioDesc = "12 रंग, थीम्स, परछाई, कोने",
        presets = "थीम्स",
        shadowDepth = "परछाई की गहराई",
        cornerRoundness = "कोनों की गोलाई",
        resetAll = "सब रीसेट",
        reset = "रीसेट",
        calculated = "गणना",
        next = "अगली",
        nextPrayerUpper = "अगली नमाज़",
        dailyReminder = "दैनिक अनुस्मारक",
        dailyPlan = "दैनिक योजना",
        searchAyah = "आयत खोजें",
        setLocation = "स्थान चुनें",
        setLocationPrompt = "नमाज़ के समय के लिए स्थान चुनें।",
        iftarIn = "इफ़्तार में",
        sehriEndsIn = "सहरी समाप्त होने में",
        ramadanNotInProgress = "रमज़ान अभी जारी नहीं है",
        ramadanDay = { "रमज़ान का दिन $it" },
        calculation = "गणना विधि",
        asr = "अस्र",
        location = "स्थान",
        useMyLocation = "मेरा स्थान उपयोग करें",
        locating = "खोज रहे हैं…",
        locationSet = "स्थान सेट हो गया",
        allowLocationHint = "अनुमति दें या नीचे लिखें",
        latitude = "अक्षांश",
        longitude = "देशांतर",
        fromNorth = { "उत्तर से $it°" },
        setLocationInNamaz = "पहले नमाज़ टैब में स्थान चुनें।",
        qiblaNoHeading = "कंपास चालू करें या उत्तर की ओर मुख करें।",
        qiblaRotateUp = "सुनहरी सुई ऊपर आने तक घुमाएँ।",
        turnOnCompass = "कंपास चालू करें",
        stopCompass = "कंपास बंद करें",
        compassUnavailable = "इस डिवाइस में कंपास सेंसर उपलब्ध नहीं है।",
        hijriAdjustment = "हिजरी समायोजन",
        dayUnit = "दिन",
        calculatedFor = { "भारत (IST) · $it" },
    )
}

data class AudioTrackItem(
    val uriString: String,
    val title: String,
)

data class NoorUiState(
    val colors: NoorColors = NoorColors(),
    val shadowDepth: Float = 1f,
    val cornerRadiusDp: Float = 26f,
    val language: AppLanguage = AppLanguage.EN,
    val volume: Float = 60f,
    val hijriAdjustment: Int = INDIA_DEFAULT_HIJRI_ADJ,
    val is24HourFormat: Boolean = true,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationName: String? = null,
    val locationCountryCode: String? = null,
    val locationSource: LocationSource = LocationSource.NONE,
    val isLiveLocation: Boolean = false,
    val isCustomLocation: Boolean = false,
    val timeZoneId: String = TimeZone.getDefault().id,
    val calcMethod: CalcMethod = CalcMethod.KARACHI,
    val asrMethod: AsrMethod = AsrMethod.HANAFI,
    val prayerOffsets: PrayerOffsets = PrayerOffsets(),
    val cachedTimetable: CachedPrayerTimetable? = null,
    val todayPrayers: List<PrayerTimeEntry>? = null,
    val nextPrayer: NextPrayerInfo? = null,
    val isTimetableStale: Boolean = false,
    val tasbeehCount: Int = 0,
    val tasbeehTarget: Int = 33,
    val selectedDhikr: DhikrPreset = DhikrPreset.SUBHANALLAH,
    val lastReadAyah: Int = 1,
    val currentScreen: NoorScreen = NoorScreen.HOME,
    val previousScreen: NoorScreen = NoorScreen.HOME,
    val nowMillis: Long = System.currentTimeMillis(),
    val locationStatus: String? = null,
    val hasRequestedLocationOnLaunch: Boolean = false,
    val compassEnabled: Boolean = false,
    val compassHeadingDeg: Float? = null,
    val compassError: String? = null,
    val audioPlaylist: List<AudioTrackItem> = emptyList(),
    val currentTrackIndex: Int = -1,
    val isAudioPlaying: Boolean = false,
    val audioPositionMs: Int = 0,
    val audioDurationMs: Int = 0,
)
