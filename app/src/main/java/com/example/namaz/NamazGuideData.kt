package com.example.namaz

/**
 * Supported reading languages inside the Namaz section so users can read
 * Sunnatein, Namaz Ka Tarika, Arkan, Hidayat, and Jumu'ah tips in their preferred script.
 */
enum class GuideLanguage(val label: String, val isRtl: Boolean, val testTag: String) {
    URDU("اردو", true, "namaz_guide_lang_ur"),
    HINDI("हिन्दी", false, "namaz_guide_lang_hi"),
    ROMAN("Roman Urdu", false, "namaz_guide_lang_ro"),
}

data class LocalizedText(
    val ur: String,
    val hi: String,
    val ro: String,
) {
    fun get(lang: GuideLanguage): String = when (lang) {
        GuideLanguage.URDU -> ur
        GuideLanguage.HINDI -> hi
        GuideLanguage.ROMAN -> ro
    }
}

enum class PrayerPosture {
    TAKBEER,
    QIYAM,
    RUKU,
    SAJDAH,
    JALSA,
    SECOND_RAKAT,
    QADAH,
    TASHAHHUD,
    SALAM,
}

data class SunnatRow(
    val emoji: String,
    val name: LocalizedText,
    val parts: List<LocalizedText>,
    val total: Int,
    val typeKeys: List<RakatType>,
)

enum class RakatType {
    FARD,
    SUNNAT_MUAKKADA,
    SUNNAT_GHAIR,
    NAFL,
    WITR,
}

data class NamazStep(
    val no: Int,
    val posture: PrayerPosture,
    val title: LocalizedText,
    val arabic: String,
    val translitHi: String,
    val translitRo: String,
    val detail: LocalizedText,
    val wide: Boolean = false,
)

data class Tip(
    val emoji: String,
    val title: LocalizedText,
    val detail: LocalizedText,
)

val TASHAHHUD_AR =
    "اَلتَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ، السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ، " +
        "السَّلَامُ عَلَيْنَا وَعَلَى عِبَادِ اللَّهِ الصَّالِحِينَ، أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ"

val TASHAHHUD_HI =
    "अत्तहिय्यातु लिल्लाहि वस्सलवातु वत्तय्यिबातु, अस्सलामु अलैका अय्युहन्नबिय्यु व रहमतुल्लाहि व बरकातुहू, " +
        "अस्सलामु अलैना व अला इबादिल्लाहिस्सालिहीन, अशहदु अल्ला इलाहा इल्लल्लाहु व अशहदु अन्ना मुहम्मदन अब्दुहू व रसूलुहू"

val TASHAHHUD_RO =
    "At-tahiyyaatu lillaahi was-salawaatu wat-tayyibaat, as-salaamu 'alaika ayyuhan-nabiyyu wa rahmatullaahi wa barakaatuh, " +
        "as-salaamu 'alainaa wa 'alaa 'ibaadillaahis-saaliheen, ash-hadu an laa ilaaha illallaahu wa ash-hadu anna Muhammadan 'abduhu wa rasooluh."

val DUROOD_AR =
    "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ، " +
        "اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ"

val DUROOD_HI =
    "अल्लाहुम्मा सल्लि अला मुहम्मदिन व अला आलि मुहम्मदिन कमा सल्लैता अला इब्राहीमा व अला आलि इब्राहीमा इन्नका हमीदुम मजीद। " +
        "अल्लाहुम्मा बारिक अला मुहम्मदिन व अला आलि मुहम्मदिन कमा बारक्ता अला इब्राहीमा व अला आलि इब्राहीमा इन्नका हमीदुम मजीद।"

val DUROOD_RO =
    "Allaahumma salli 'alaa Muhammadin wa 'alaa aali Muhammadin kamaa sallaita 'alaa Ibraaheema wa 'alaa aali Ibraaheema innaka hameedum majeed. " +
        "Allaahumma baarik 'alaa Muhammadin wa 'alaa aali Muhammadin kamaa baarakta 'alaa Ibraaheema wa 'alaa aali Ibraaheema innaka hameedum majeed."

private fun sunnatM(n: Int) = LocalizedText(
    ur = "$n × سنت مؤکدہ",
    hi = "$n × सुन्नत मुअक्कदा",
    ro = "$n × Sunnat Mu'akkadah",
)

private fun sunnatG(n: Int) = LocalizedText(
    ur = "$n × سنت غیر مؤکدہ",
    hi = "$n × सुन्नत ग़ैर मुअक्कदा",
    ro = "$n × Sunnat Ghair Mu'akkadah",
)

private fun fard(n: Int) = LocalizedText(
    ur = "$n × فرض",
    hi = "$n × फ़र्ज़",
    ro = "$n × Fard",
)

private fun nafl(n: Int) = LocalizedText(
    ur = "$n × نفل",
    hi = "$n × नफ़्ल",
    ro = "$n × Nafl",
)

private fun witr(n: Int) = LocalizedText(
    ur = "$n × وتر",
    hi = "$n × वित्र",
    ro = "$n × Witr",
)

val SUNNAT_ROWS = listOf(
    SunnatRow(
        emoji = "🌅",
        name = LocalizedText("فجر", "फ़ज्र", "Fajr"),
        parts = listOf(sunnatM(2), fard(2)),
        typeKeys = listOf(RakatType.SUNNAT_MUAKKADA, RakatType.FARD),
        total = 4,
    ),
    SunnatRow(
        emoji = "☀️",
        name = LocalizedText("ظہر", "ज़ुहर", "Zuhr"),
        parts = listOf(sunnatM(4), fard(4), sunnatM(2), nafl(2)),
        typeKeys = listOf(RakatType.SUNNAT_MUAKKADA, RakatType.FARD, RakatType.SUNNAT_MUAKKADA, RakatType.NAFL),
        total = 12,
    ),
    SunnatRow(
        emoji = "🌤️",
        name = LocalizedText("عصر", "अस्र", "Asr"),
        parts = listOf(sunnatG(4), fard(4)),
        typeKeys = listOf(RakatType.SUNNAT_GHAIR, RakatType.FARD),
        total = 8,
    ),
    SunnatRow(
        emoji = "🌇",
        name = LocalizedText("مغرب", "मग़रिब", "Maghrib"),
        parts = listOf(fard(3), sunnatM(2), nafl(2)),
        typeKeys = listOf(RakatType.FARD, RakatType.SUNNAT_MUAKKADA, RakatType.NAFL),
        total = 7,
    ),
    SunnatRow(
        emoji = "🌙",
        name = LocalizedText("عشاء", "इशा", "Isha"),
        parts = listOf(sunnatG(4), fard(4), sunnatM(2), nafl(2), witr(3), nafl(2)),
        typeKeys = listOf(
            RakatType.SUNNAT_GHAIR,
            RakatType.FARD,
            RakatType.SUNNAT_MUAKKADA,
            RakatType.NAFL,
            RakatType.WITR,
            RakatType.NAFL,
        ),
        total = 17,
    ),
    SunnatRow(
        emoji = "🕌",
        name = LocalizedText("جمعہ", "जुमुआ", "Jumu'ah"),
        parts = listOf(sunnatM(4), fard(2), sunnatM(4), sunnatG(2), nafl(2)),
        typeKeys = listOf(
            RakatType.SUNNAT_MUAKKADA,
            RakatType.FARD,
            RakatType.SUNNAT_MUAKKADA,
            RakatType.SUNNAT_GHAIR,
            RakatType.NAFL,
        ),
        total = 14,
    ),
)

val NAMAZ_STEPS = listOf(
    NamazStep(
        no = 1,
        posture = PrayerPosture.TAKBEER,
        title = LocalizedText("نیت و تکبیر تحریمہ", "नियत व तकबीर-ए-तहरीमा", "Niyat o Takbeer-e-Tahreema"),
        arabic = "اللَّهُ أَكْبَرُ",
        translitHi = "अल्लाहु अकबर",
        translitRo = "Allaahu Akbar",
        detail = LocalizedText(
            ur = "دل میں نیت کریں، دونوں ہاتھ کانوں تک اٹھا کر اللہ اکبر کہیں اور ہاتھ باندھ لیں۔",
            hi = "दिल में नियत करें, दोनों हाथ कानों तक उठा कर अल्लाहु अकबर कहें और हाथ बाँध लें।",
            ro = "Dil mein niyat karein, dono haath kaanon tak utha kar Allahu Akbar kahein aur haath baandh lein.",
        ),
    ),
    NamazStep(
        no = 2,
        posture = PrayerPosture.QIYAM,
        title = LocalizedText("قیام (سورۃ الفاتحہ)", "क़ियाम (सूरह फ़ातिहा)", "Qiyam (Surah Fatihah)"),
        arabic = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
        translitHi = "अलहम्दु लिल्लाहि रब्बिल आलमीन",
        translitRo = "Al-hamdu lillaahi rabbil 'aalameen",
        detail = LocalizedText(
            ur = "سورۃ الفاتحہ اور اس کے ساتھ کوئی ایک سورت پڑھیں (پہلی دو رکعتوں میں)۔",
            hi = "सूरह फ़ातिहा और उसके साथ कोई एक सूरत पढ़ें (पहली दो रकअतों में)।",
            ro = "Surah Fatihah aur uske saath koi ek surat padhein (pehli do rakaton mein).",
        ),
    ),
    NamazStep(
        no = 3,
        posture = PrayerPosture.RUKU,
        title = LocalizedText("رکوع", "रुकू", "Ruku"),
        arabic = "سُبْحَانَ رَبِّيَ الْعَظِيمِ",
        translitHi = "सुब्हान रब्बियल अज़ीम (3 बार)",
        translitRo = "Subhaana Rabbiyal 'Azeem (3 baar)",
        detail = LocalizedText(
            ur = "اللہ اکبر کہہ کر کمر سیدھی رکھتے ہوئے رکوع میں جائیں، ہاتھ گھٹنوں پر رکھیں اور 3 بار تسبیح پڑھیں۔",
            hi = "अल्लाहु अकबर कह कर कमर सीधी रखते हुए रुकू में जाएँ, हाथ घुटनों पर रखें और 3 बार तस्बीह पढ़ें।",
            ro = "Allahu Akbar keh kar kamar seedhi rakhte hue ruku mein jayein, haath ghutnon par rakhein aur 3 baar tasbeeh padhein.",
        ),
    ),
    NamazStep(
        no = 4,
        posture = PrayerPosture.SAJDAH,
        title = LocalizedText("پہلا سجدہ", "पहला सज्दा", "Pehla Sajdah"),
        arabic = "سُبْحَانَ رَبِّيَ الْأَعْلَىٰ",
        translitHi = "सुब्हान रब्बियल आ'ला (3 बार)",
        translitRo = "Subhaana Rabbiyal A'laa (3 baar)",
        detail = LocalizedText(
            ur = "رکوع سے سیدھے کھڑے ہو کر \"سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ\" کہیں، پھر اللہ اکبر کہہ کر سجدے میں جائیں اور پیشانی و ناک زمین پر رکھیں۔",
            hi = "रुकू से सीधे खड़े होकर \"समिअल्लाहु लिमन हमिदह\" कहें, फिर अल्लाहु अकबर कह कर सज्दे में जाएँ और पेशानी व नाक ज़मीन पर रखें।",
            ro = "Ruku se seedhe khade ho kar \"Sami'Allaahu liman hamidah\" kahein, phir Allahu Akbar keh kar sajdah mein jayein aur peshani o naak zameen par rakhein.",
        ),
    ),
    NamazStep(
        no = 5,
        posture = PrayerPosture.JALSA,
        title = LocalizedText("جلسہ (دو سجدوں کے درمیان)", "जल्सा (दो सज्दों के बीच)", "Jalsa (Do Sajdon Ke Darmiyan)"),
        arabic = "رَبِّ اغْفِرْ لِي",
        translitHi = "रब्बिग़फ़िर ली",
        translitRo = "Rabbighfir lee",
        detail = LocalizedText(
            ur = "اللہ اکبر کہہ کر سجدے سے اٹھیں، سیدھے بیٹھ جائیں اور یہ دعا پڑھیں۔",
            hi = "अल्लाहु अकबर कह कर सज्दे से उठें, सीधे बैठ जाएँ और यह दुआ पढ़ें।",
            ro = "Allahu Akbar keh kar sajde se uthein, seedhe baith jayein aur yeh dua padhein.",
        ),
    ),
    NamazStep(
        no = 6,
        posture = PrayerPosture.SAJDAH,
        title = LocalizedText("دوسرا سجدہ", "दूसरा सज्दा", "Doosra Sajdah"),
        arabic = "سُبْحَانَ رَبِّيَ الْأَعْلَىٰ",
        translitHi = "सुब्हान रब्बियल आ'ला (3 बार)",
        translitRo = "Subhaana Rabbiyal A'laa (3 baar)",
        detail = LocalizedText(
            ur = "دوبارہ اللہ اکبر کہہ کر سجدہ کریں۔ پہلی رکعت یہاں مکمل ہو گئی۔",
            hi = "दोबारा अल्लाहु अकबर कह कर सज्दा करें। पहली रकअत यहाँ मुकम्मल हुई।",
            ro = "Dobara Allahu Akbar keh kar sajdah karein. Pehli rakat yahan mukammal ho gayi.",
        ),
    ),
    NamazStep(
        no = 7,
        posture = PrayerPosture.SECOND_RAKAT,
        title = LocalizedText("دوسری رکعت کے لیے قیام", "दूसरी रकअत के लिए क़ियाम", "Doosri Rakat Ke Liye Qiyam"),
        arabic = "اللَّهُ أَكْبَرُ",
        translitHi = "अल्लाहु अकबर",
        translitRo = "Allaahu Akbar",
        detail = LocalizedText(
            ur = "اللہ اکبر کہہ کر کھڑے ہوں اور سورۃ الفاتحہ اور کوئی سورت پڑھیں۔",
            hi = "अल्लाहु अकबर कह कर खड़े हों और सूरह फ़ातिहा व कोई सूरत पढ़ें।",
            ro = "Allahu Akbar keh kar khade hon aur Surah Fatihah aur koi surat padhein.",
        ),
    ),
    NamazStep(
        no = 8,
        posture = PrayerPosture.RUKU,
        title = LocalizedText("دوسری رکعت کا رکوع اور سجدے", "दूसरी रकअत का रुकू और सज्दे", "Doosri Rakat Ka Ruku aur Sajde"),
        arabic = "سُبْحَانَ رَبِّيَ الْعَظِيمِ · الْأَعْلَىٰ",
        translitHi = "सुब्हान रब्बियल अज़ीम · आ'ला",
        translitRo = "Subhaana Rabbiyal 'Azeem · A'laa",
        detail = LocalizedText(
            ur = "پہلی رکعت کی طرح رکوع، قومہ اور دونوں سجدے ادا کریں۔",
            hi = "पहली रकअत की तरह रुकू, क़ौमा और दोनों सज्दे अदा करें।",
            ro = "Pehli rakat ki tarah ruku, qauma aur dono sajde ada karein.",
        ),
    ),
    NamazStep(
        no = 9,
        posture = PrayerPosture.QADAH,
        title = LocalizedText("قعدہ (بیٹھنا)", "क़अदा (बैठना)", "Qa'dah (Baithna)"),
        arabic = "",
        translitHi = "",
        translitRo = "",
        detail = LocalizedText(
            ur = "دوسری رکعت کے سجدوں کے بعد سیدھے بیٹھ جائیں۔ 3 یا 4 رکعت والی نماز میں تشہد کے بعد کھڑے ہو کر باقی رکعتیں پڑھیں اور آخر میں پھر بیٹھیں۔",
            hi = "दूसरी रकअत के सज्दों के बाद सीधे बैठ जाएँ। 3 या 4 रकअत वाली नमाज़ में तशह्हुद के बाद खड़े हो कर बाक़ी रकअतें पढ़ें और आख़िर में फिर बैठें।",
            ro = "Doosri rakat ke sajdon ke baad seedhe baith jayein. 3 ya 4 rakat wali namaz mein tashahhud ke baad khade ho kar baqi rakatein padhein aur aakhir mein phir baithein.",
        ),
    ),
    NamazStep(
        no = 10,
        posture = PrayerPosture.TASHAHHUD,
        title = LocalizedText("تشہد (التحیات)", "तशह्हुद (अत्तहिय्यात)", "Tashahhud (At-Tahiyyat)"),
        arabic = TASHAHHUD_AR,
        translitHi = TASHAHHUD_HI,
        translitRo = TASHAHHUD_RO,
        detail = LocalizedText(
            ur = "بیٹھ کر تشہد پڑھیں اور \"لَا إِلَٰهَ\" پر شہادت کی انگلی اٹھا کر اشارہ کریں، پھر \"إِلَّا اللَّهُ\" پر گرا دیں۔",
            hi = "बैठ कर तशह्हुद पढ़ें और \"ला इलाहा\" पर शहादत की उँगली उठा कर इशारा करें, फिर \"इल्लल्लाहु\" पर गिरा दें।",
            ro = "Baith kar tashahhud padhein aur \"Laa ilaaha\" par shahadat ki ungli utha kar ishara karein, phir \"illallaahu\" par gira dein.",
        ),
        wide = true,
    ),
    NamazStep(
        no = 11,
        posture = PrayerPosture.TASHAHHUD,
        title = LocalizedText("درود شریف (درود ابراہیمی)", "दुरूद शरीफ़ (दुरूद इब्राहीमी)", "Durood Sharif (Durood Ibrahimi)"),
        arabic = DUROOD_AR,
        translitHi = DUROOD_HI,
        translitRo = DUROOD_RO,
        detail = LocalizedText(
            ur = "تشہد کے بعد درود ابراہیمی پڑھیں۔ اس کے بعد دعا ماثورہ یا اپنی دعا مانگ سکتے ہیں۔",
            hi = "तशह्हुद के बाद दुरूद इब्राहीमी पढ़ें। इसके बाद दुआ-ए-मासूरा या अपनी दुआ माँग सकते हैं।",
            ro = "Tashahhud ke baad Durood Ibrahimi padhein. Iske baad Dua-e-Masoora ya apni dua maang sakte hain.",
        ),
        wide = true,
    ),
    NamazStep(
        no = 12,
        posture = PrayerPosture.SALAM,
        title = LocalizedText("سلام پھیرنا", "सलाम फेरना", "Salam Pherne Ka Tarika"),
        arabic = "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
        translitHi = "अस्सलामु अलैकुम व रहमतुल्लाह",
        translitRo = "As-salaamu 'alaikum wa rahmatullaah",
        detail = LocalizedText(
            ur = "پہلے دائیں طرف چہرہ پھیر کر سلام پھیریں، پھر بائیں طرف چہرہ پھیر کر سلام پھیریں۔",
            hi = "पहले दाईं तरफ़ चेहरा फेर कर सलाम फेरें, फिर बाईं तरफ़ चेहरा फेर कर सलाम फेरें।",
            ro = "Pehle daayein taraf chehra pher kar salam pherein, phir baayein taraf chehra pher kar salam pherein.",
        ),
        wide = true,
    ),
)

val GRID_ROWS: List<List<NamazStep>> = run {
    val rows = mutableListOf<List<NamazStep>>()
    val buf = mutableListOf<NamazStep>()
    NAMAZ_STEPS.forEach { s ->
        if (s.wide) {
            if (buf.isNotEmpty()) {
                rows += buf.toList()
                buf.clear()
            }
            rows += listOf(s)
        } else {
            buf += s
            if (buf.size == 2) {
                rows += buf.toList()
                buf.clear()
            }
        }
    }
    if (buf.isNotEmpty()) rows += buf.toList()
    rows
}

val ARKAN = listOf(
    LocalizedText("نیت", "नियत", "Niyat"),
    LocalizedText("تکبیر تحریمہ", "तकबीर-ए-तहरीमा", "Takbeer-e-Tahreema"),
    LocalizedText("قیام (سورۃ الفاتحہ پڑھنا)", "क़ियाम (सूरह फ़ातिहा पढ़ना)", "Qiyam (Surah Fatihah)"),
    LocalizedText("رکوع", "रुकू", "Ruku"),
    LocalizedText("سجدہ (دو سجدے)", "सज्दा (दो सज्दे)", "Sajdah (Do Sajde)"),
    LocalizedText("قعدہ", "क़अदा", "Qa'dah"),
    LocalizedText("درود شریف", "दुरूद शरीफ़", "Durood Sharif"),
    LocalizedText("سلام پھیرنا", "सलाम फेरना", "Salam Pherna"),
)

val HIDAYAT = listOf(
    LocalizedText(
        "نماز پاک و پاکیزہ جگہ پر ادا کریں۔",
        "नमाज़ पाक व पाकीज़ा जगह पर अदा करें।",
        "Namaz paak o paakeeza jagah par ada karein.",
    ),
    LocalizedText(
        "قبلہ کی طرف منہ کر کے نماز پڑھیں۔",
        "क़िब्ला की तरफ़ मुँह कर के नमाज़ पढ़ें।",
        "Qibla ki taraf munh kar ke namaz padhein.",
    ),
    LocalizedText(
        "ستر ڈھانپ کر نماز ادا کریں۔",
        "सत्र ढाँप कर नमाज़ अदा करें।",
        "Satar dhaanp kar namaz ada karein.",
    ),
    LocalizedText(
        "خشوع و خضوع کے ساتھ نماز پڑھیں۔",
        "ख़ुशू व ख़ुज़ू के साथ नमाज़ पढ़ें।",
        "Khushu o khuzu ke saath namaz padhein.",
    ),
)

val JUMUAH_TIPS = listOf(
    Tip(
        "🛁",
        LocalizedText("غسل کا اہتمام", "ग़ुस्ल का एहतिमाम", "Ghusl Ka Ehtimaam"),
        LocalizedText(
            "جمعہ کے دن پاکیزگی اختیار کرنا سنت ہے۔",
            "जुमुआ के दिन पाकीज़गी इख़्तियार करना सुन्नत है।",
            "Jumu'ah ke din paakeezgi ikhtiyaar karna Sunnat hai.",
        ),
    ),
    Tip(
        "👕",
        LocalizedText("صاف اور بہترین لباس", "साफ़ और बेहतरीन लिबास", "Saaf aur Behtareen Libaas"),
        LocalizedText(
            "صاف لباس پہنیں، خوشبو لگائیں اور مسواک کریں۔",
            "साफ़ लिबास पहनें, ख़ुशबू लगाएँ और मिस्वाक करें।",
            "Saaf libaas pehnein, khushbu lagayein aur miswaak karein.",
        ),
    ),
    Tip(
        "🕌",
        LocalizedText("جلد مسجد جانا", "जल्द मस्जिद जाना", "Jald Masjid Jana"),
        LocalizedText(
            "اذان سے پہلے مسجد پہنچنے کی کوشش کریں۔",
            "अज़ान से पहले मस्जिद पहुँचने की कोशिश करें।",
            "Azaan se pehle masjid pahunchne ki koshish karein.",
        ),
    ),
    Tip(
        "🤫",
        LocalizedText("خاموشی سے خطبہ سننا", "ख़ामोशी से ख़ुत्बा सुनना", "Khamoshi Se Khutbah Sunna"),
        LocalizedText(
            "خطبے کے دوران مکمل سکون اختیار کریں۔",
            "ख़ुत्बे के दौरान मुकम्मल सुकून इख़्तियार करें।",
            "Khutbe ke dauran mukammal sukoon ikhtiyaar karein.",
        ),
    ),
    Tip(
        "🤲",
        LocalizedText("درود شریف اور دعا", "दुरूद शरीफ़ और दुआ", "Durood Sharif aur Dua"),
        LocalizedText(
            "جمعہ کے دن درود کی کثرت کریں، قبولیت دعا کی امید ہے۔",
            "जुमुआ के दिन दुरूद की कसरत करें, क़ुबूलियत-ए-दुआ की उम्मीद है।",
            "Jumu'ah ke din Durood ki kasrat karein, qubooliyat-e-dua ki umeed hai.",
        ),
    ),
    Tip(
        "📌",
        LocalizedText("جمعہ کی سنتیں", "जुमुआ की सुन्नतें", "Jumu'ah Ki Sunnatein"),
        LocalizedText(
            "جمعہ کی سنت مؤکدہ چھوڑنی نہیں چاہیے۔",
            "जुमुआ की सुन्नत मुअक्कदा छोड़नी नहीं चाहिए।",
            "Jumu'ah ki Sunnat Mu'akkadah chhodni nahi chahiye.",
        ),
    ),
)

object NamazCopy {
    val headerTitle = LocalizedText("نماز کی رہنمائی", "नमाज़ की रहनुमाई", "Namaz Ki Rahnumai")
    val headerSub = LocalizedText(
        "✦  سنتیں  •  طریقہ  •  جمعہ  ✦",
        "✦  सुन्नतें  •  तरीक़ा  •  जुमुआ  ✦",
        "✦  Sunnatein  •  Tarika  •  Jumu'ah  ✦",
    )
    val sunnatHeader = LocalizedText("🤲 نمازوں کی سنتیں", "🤲 नमाज़ों की सुन्नतें", "🤲 Namazon Ki Sunnatein")
    val totalPrefix = LocalizedText("کل", "कुल", "Kul")
    val posterTitle = LocalizedText("نماز پڑھنے کا طریقہ", "नमाज़ पढ़ने का तरीक़ा", "Namaz Padhne Ka Tarika")
    val posterSub = LocalizedText(
        "اردو ہدایات کے ساتھ مکمل نقشہ",
        "हिन्दी हिदायतों के साथ मुकम्मल नक़्शा",
        "Roman Urdu Hidayat Ke Sath Mukammal Naqsha",
    )
    val ayahRef = LocalizedText("(النساء : 103)", "(अन-निसा : 103)", "(An-Nisa : 103)")
    val ayahMeaning = LocalizedText(
        "بیشک نماز مؤمنوں پر مقررہ وقت پر فرض ہے۔",
        "बेशक नमाज़ मोमिनों पर मुक़र्ररा वक़्त पर फ़र्ज़ है।",
        "Beshak namaz mominon par muqarrara waqt par farz hai.",
    )
    val niyatLabel = LocalizedText("نماز کی نیت", "नमाज़ की नियत", "Namaz Ki Niyat")
    val niyatBody = LocalizedText(
        "نیت دل میں کریں کہ میں اللہ تعالیٰ کی رضا کے لیے (فلاں) نماز ادا کر رہا / رہی ہوں۔",
        "नियत दिल में करें कि मैं अल्लाह तआला की रज़ा के लिए (फ़लाँ) नमाज़ अदा कर रहा / रही हूँ।",
        "Niyat dil mein karein ke main Allah Ta'ala ki raza ke liye (falaan) namaz ada kar raha / rahi hoon.",
    )
    val arkanHeader = LocalizedText("نماز کے اہم ارکان", "नमाज़ के अहम अरकान", "Namaz Ke Ahem Arkan")
    val hidayatHeader = LocalizedText("اہم ہدایات", "अहम हिदायतें", "Ahem Hidayat")
    val jumuahHeader = LocalizedText("🕋 جمعہ کی تیاری اور اہتمام", "🕋 जुमुआ की तैयारी और एहतिमाम", "🕋 Jumu'ah Ki Taiyari")
    val footerNote = LocalizedText(
        "⚠️  یہ رہنمائی صرف یاددہانی کے لیے ہے۔ نماز کا صحیح طریقہ اپنے امام یا مستند کتاب سے سیکھیں۔",
        "⚠️  यह रहनुमाई सिर्फ़ याददिहानी के लिए है। नमाज़ का सही तरीक़ा अपने इमाम या मुस्तनद किताब से सीखें।",
        "⚠️  Yeh rahnumai sirf yaaddihani ke liye hai. Namaz ka sahih tarika apne Imam ya mustanad kitaab se seekhein.",
    )
}
