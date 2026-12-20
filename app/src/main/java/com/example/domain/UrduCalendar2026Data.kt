package com.example.domain

/**
 * Verified 2026 Urdu Islamic Calendar (1447–1448 AH) data extracted directly
 * from the bundled 12-month Urdu Calendar PDF, plus recurring major Hijri
 * occasions so 2027 (1448–1449 AH) and other years also highlight key dates.
 */
enum class CalendarEventType {
    FESTIVAL,
    CHAND_RAAT,
    URS_WISAAL,
    NATIONAL,
}

data class UrduCalendarEvent(
    val titleUr: String,
    val titleEn: String,
    val type: CalendarEventType,
    val gregorianDay: Int? = null,
    val hijriDay: Int? = null,
    val hijriMonth: Int? = null,
)

private data class PdfMonthStart(
    val gregYear: Int,
    val gregMonth: Int, // 1..12
    val gregDay: Int,   // 1..31
    val hijriYear: Int,
    val hijriMonth: Int, // 1..12
    val hijriDay: Int,   // 1..30
)

object UrduCalendarData {

    val URDU_GREGORIAN_MONTHS = listOf(
        "جنوری",
        "فروری",
        "مارچ",
        "اپریل",
        "مئی",
        "جون",
        "جولائی",
        "اگست",
        "ستمبر",
        "اکتوبر",
        "نومبر",
        "دسمبر",
    )

    /**
     * Exact first-day-of-month Hijri anchors from the uploaded 2026 Urdu Calendar PDF.
     * Verified continuous across all 12 months (Rajab 1447 -> Rajab 1448):
     *   Rajab(30), Shaban(29), Ramadan(30), Shawwal(29), Zil-Qadah(30), Zil-Hijjah(29),
     *   Muharram(29), Safar(30), Rabi-ul-Awwal(29), Rabi-us-Sani(30), Jumada-I(30), Jumada-II(29).
     */
    private val MONTH_STARTS_2026 = listOf(
        PdfMonthStart(2026, 1, 1, 1447, 7, 12),   // Jan 1 = 12 Rajab 1447
        PdfMonthStart(2026, 1, 20, 1447, 8, 1),   // Jan 20 = 1 Shaban 1447
        PdfMonthStart(2026, 2, 18, 1447, 9, 1),   // Feb 18 = 1 Ramadan 1447
        PdfMonthStart(2026, 3, 20, 1447, 10, 1),  // Mar 20 = 1 Shawwal 1447
        PdfMonthStart(2026, 4, 18, 1447, 11, 1),  // Apr 18 = 1 Zil-Qadah 1447
        PdfMonthStart(2026, 5, 18, 1447, 12, 1),  // May 18 = 1 Zil-Hijjah 1447
        PdfMonthStart(2026, 6, 16, 1448, 1, 1),   // Jun 16 = 1 Muharram 1448
        PdfMonthStart(2026, 7, 15, 1448, 2, 1),   // Jul 15 = 1 Safar 1448
        PdfMonthStart(2026, 8, 14, 1448, 3, 1),   // Aug 14 = 1 Rabi-ul-Awwal 1448
        PdfMonthStart(2026, 9, 12, 1448, 4, 1),   // Sep 12 = 1 Rabi-us-Sani 1448
        PdfMonthStart(2026, 10, 12, 1448, 5, 1),  // Oct 12 = 1 Jumada-al-Ula 1448
        PdfMonthStart(2026, 11, 11, 1448, 6, 1),  // Nov 11 = 1 Jumada-al-Akhira 1448
        PdfMonthStart(2026, 12, 10, 1448, 7, 1),  // Dec 10 = 1 Rajab 1448
    )

    private fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    private fun daysInGregorianMonth(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> 30
    }

    private fun dayOfYear(year: Int, month: Int, day: Int): Int {
        var total = day
        for (m in 1 until month) {
            total += daysInGregorianMonth(year, m)
        }
        return total
    }

    /**
     * Returns the exact PDF Hijri date (month 1..12, day 1..30, year 1447/1448) for any date in 2026,
     * applying any delta from [INDIA_DEFAULT_HIJRI_ADJ] so the user's moon-sighting stepper still works.
     */
    fun pdfHijriDateFor2026(
        gregYear: Int,
        gregMonth: Int,
        gregDay: Int,
        deltaFromIndiaDefault: Int = 0,
    ): Triple<Int, Int, Int>? {
        if (gregYear != 2026 || deltaFromIndiaDefault != 0) return null
        val targetDoy = dayOfYear(gregYear, gregMonth, gregDay)
        var active = MONTH_STARTS_2026.first()
        for (anchor in MONTH_STARTS_2026) {
            if (dayOfYear(anchor.gregYear, anchor.gregMonth, anchor.gregDay) <= targetDoy) {
                active = anchor
            } else {
                break
            }
        }
        val offset = targetDoy - dayOfYear(active.gregYear, active.gregMonth, active.gregDay)
        return Triple(active.hijriYear, active.hijriMonth, active.hijriDay + offset)
    }

    /**
     * All verified events from the uploaded 12-month 2026 Urdu Calendar PDF.
     * Key = Pair(month 1..12, day 1..31).
     */
    private val EVENTS_2026: Map<Pair<Int, Int>, List<UrduCalendarEvent>> = mapOf(
        // January 2026
        (1 to 2) to listOf(UrduCalendarEvent("ولادت امیر المومنین حضرت علی المرتضیٰؓ", "Wiladat Hazrat Ali (RA)", CalendarEventType.FESTIVAL, 2, 13, 7)),
        (1 to 3) to listOf(UrduCalendarEvent("عرس سید سالار مسعود غازیؒ", "Urs Syed Salar Masood Ghazi (RH)", CalendarEventType.URS_WISAAL, 3, 14, 7)),
        (1 to 4) to listOf(UrduCalendarEvent("وصال امام جعفر صادقؓ", "Wisaal Imam Jafar Sadiq (RA)", CalendarEventType.URS_WISAAL, 4, 15, 7)),
        (1 to 7) to listOf(UrduCalendarEvent("وصال حضرت علامہ تحسین رضا خانؒ", "Wisaal Allama Tahseen Raza Khan (RH)", CalendarEventType.URS_WISAAL, 7, 18, 7)),
        (1 to 11) to listOf(UrduCalendarEvent("وصال حضرت امیر معاویہؓ", "Wisaal Hazrat Amir Muawiyah (RA)", CalendarEventType.URS_WISAAL, 11, 22, 7)),
        (1 to 14) to listOf(UrduCalendarEvent("مکر سنکرانتی", "Makar Sankranti", CalendarEventType.NATIONAL, 14, 25, 7)),
        (1 to 15) to listOf(UrduCalendarEvent("شب معراج", "Shab-e-Miraj", CalendarEventType.FESTIVAL, 15, 26, 7)),
        (1 to 16) to listOf(UrduCalendarEvent("وصال حضرت خواجہ جنید بغدادیؒ", "Wisaal Khwaja Junaid Baghdadi (RH)", CalendarEventType.URS_WISAAL, 16, 27, 7)),
        (1 to 19) to listOf(UrduCalendarEvent("چاند رات", "Chand Raat (Shaban)", CalendarEventType.CHAND_RAAT, 19, 30, 7)),
        (1 to 20) to listOf(UrduCalendarEvent("عرس محدث اعظم مولانا سردار احمدؒ", "1 Shaban · Urs Muhaddis-e-Azam", CalendarEventType.URS_WISAAL, 20, 1, 8)),
        (1 to 25) to listOf(UrduCalendarEvent("وصال حضرت ناصر سید محمد کالپی شریف", "Wisaal Hazrat Nasir Syed Muhammad", CalendarEventType.URS_WISAAL, 25, 6, 8)),
        (1 to 26) to listOf(UrduCalendarEvent("یوم جمہوریہ", "Republic Day", CalendarEventType.NATIONAL, 26, 7, 8)),

        // February 2026
        (2 to 2) to listOf(UrduCalendarEvent("شب برأت", "Shab-e-Barat", CalendarEventType.FESTIVAL, 2, 14, 8)),
        (2 to 17) to listOf(
            UrduCalendarEvent("چاند رات", "Chand Raat (Ramadan)", CalendarEventType.CHAND_RAAT, 17, 29, 8),
            UrduCalendarEvent("ولادت حضور غوث اعظمؓ", "Wiladat Huzoor Ghaus-e-Azam (RA)", CalendarEventType.FESTIVAL, 17, 29, 8),
        ),
        (2 to 18) to listOf(UrduCalendarEvent("آغاز رمضان المبارک", "1st Ramadan", CalendarEventType.FESTIVAL, 18, 1, 9)),
        (2 to 20) to listOf(UrduCalendarEvent("وصال خاتون جنت حضرت فاطمہ الزہراؓ", "Wisaal Hazrat Fatima Zahra (RA)", CalendarEventType.URS_WISAAL, 20, 3, 9)),
        (2 to 22) to listOf(UrduCalendarEvent("وصال علامہ عبدالمصطفیٰ اعظمی گھوسیؒ", "Wisaal Allama Abdul Mustafa Azmi", CalendarEventType.URS_WISAAL, 22, 5, 9)),
        (2 to 24) to listOf(UrduCalendarEvent("وصال علامہ بدرالدین قادریؒ", "Wisaal Allama Badruddin Qadri", CalendarEventType.URS_WISAAL, 24, 7, 9)),
        (2 to 27) to listOf(UrduCalendarEvent("وصال ام المومنین حضرت خدیجۃ الکبریٰؓ", "Wisaal Hazrat Khadijah (RA)", CalendarEventType.URS_WISAAL, 27, 10, 9)),

        // March 2026
        (3 to 2) to listOf(UrduCalendarEvent("وصال حضرت سیدنا شیخ احمد سرہندیؒ", "Wisaal Shaikh Ahmad Sirhindi (RH)", CalendarEventType.URS_WISAAL, 2, 13, 9)),
        (3 to 3) to listOf(UrduCalendarEvent("وصال حضرت بایزید بسطامیؒ", "Wisaal Hazrat Bayazid Bastami (RH)", CalendarEventType.URS_WISAAL, 3, 14, 9)),
        (3 to 4) to listOf(UrduCalendarEvent("ہولی", "Holi", CalendarEventType.NATIONAL, 4, 15, 9)),
        (3 to 5) to listOf(UrduCalendarEvent("وصال حضرت سیدنا ابوالبرکات سید آل محمدؒ", "Wisaal Syed Abul Barakat (RH)", CalendarEventType.URS_WISAAL, 5, 16, 9)),
        (3 to 6) to listOf(
            UrduCalendarEvent("جنگ بدر", "Jang-e-Badr", CalendarEventType.FESTIVAL, 6, 17, 9),
            UrduCalendarEvent("وصال ام المومنین عائشہ صدیقہؓ", "Wisaal Hazrat Aisha Siddiqua (RA)", CalendarEventType.URS_WISAAL, 6, 17, 9),
        ),
        (3 to 9) to listOf(UrduCalendarEvent("فتح مکہ", "Fath-e-Makkah", CalendarEventType.FESTIVAL, 9, 20, 9)),
        (3 to 13) to listOf(UrduCalendarEvent("جمعۃ الوداع", "Jumat-ul-Wida", CalendarEventType.FESTIVAL, 13, 24, 9)),
        (3 to 15) to listOf(UrduCalendarEvent("شب قدر", "Shab-e-Qadr", CalendarEventType.FESTIVAL, 15, 26, 9)),
        (3 to 19) to listOf(UrduCalendarEvent("چاند رات", "Chand Raat (Shawwal)", CalendarEventType.CHAND_RAAT, 19, 30, 9)),
        (3 to 20) to listOf(UrduCalendarEvent("عید الفطر", "Eid-ul-Fitr", CalendarEventType.FESTIVAL, 20, 1, 10)),
        (3 to 22) to listOf(UrduCalendarEvent("وصال حضرت مولانا حسن رضا بریلویؒ", "Wisaal Maulana Hasan Raza Barelvi", CalendarEventType.URS_WISAAL, 22, 3, 10)),
        (3 to 24) to listOf(UrduCalendarEvent("وصال حضرت شیخ سعدی و مخدوم یحییٰ منیریؒ", "Wisaal Shaikh Saadi & Makhdoom Yahya", CalendarEventType.URS_WISAAL, 24, 5, 10)),
        (3 to 25) to listOf(UrduCalendarEvent("عرس خواجہ عثمان ہارونیؒ", "Urs Khwaja Usman Harooni (RH)", CalendarEventType.URS_WISAAL, 25, 6, 10)),
        (3 to 29) to listOf(UrduCalendarEvent("ولادت اعلیٰ حضرت امام احمد رضا خانؒ", "Wiladat Imam Ahmad Raza Khan (RH)", CalendarEventType.FESTIVAL, 29, 10, 10)),

        // April 2026
        (4 to 2) to listOf(UrduCalendarEvent("وصال علامہ عبدالرؤف مبارکپورؒ", "Wisaal Allama Abdur Rauf", CalendarEventType.URS_WISAAL, 2, 14, 10)),
        (4 to 3) to listOf(UrduCalendarEvent("جنگ احد / شہادت حضرت امیر حمزہؓ", "Jang-e-Uhud & Hazrat Hamza (RA)", CalendarEventType.URS_WISAAL, 3, 15, 10)),
        (4 to 5) to listOf(UrduCalendarEvent("عرس حضرت امیر خسروؒ", "Urs Hazrat Amir Khusrau (RH)", CalendarEventType.URS_WISAAL, 5, 17, 10)),
        (4 to 9) to listOf(UrduCalendarEvent("شہادت امیر المومنین حضرت علیؓ", "Shahadat Hazrat Ali (RA)", CalendarEventType.URS_WISAAL, 9, 21, 10)),
        (4 to 14) to listOf(UrduCalendarEvent("امبیڈکر جینتی", "Ambedkar Jayanti", CalendarEventType.NATIONAL, 14, 26, 10)),
        (4 to 17) to listOf(UrduCalendarEvent("چاند رات", "Chand Raat (Zil-Qadah)", CalendarEventType.CHAND_RAAT, 17, 29, 10)),
        (4 to 19) to listOf(UrduCalendarEvent("عرس حضور صدر الشریعہؒ", "Urs Huzoor Sadr-ush-Sharia (RH)", CalendarEventType.URS_WISAAL, 19, 2, 11)),
        (4 to 23) to listOf(UrduCalendarEvent("عرس حضور تاج الشریعہؒ", "Urs Huzoor Taj-ush-Sharia (RH)", CalendarEventType.URS_WISAAL, 23, 6, 11)),

        // May 2026
        (5 to 2) to listOf(UrduCalendarEvent("عرس خواجہ بندہ نواز گیسو درازؒ", "Urs Khwaja Banda Nawaz (RH)", CalendarEventType.URS_WISAAL, 2, 15, 11)),
        (5 to 8) to listOf(UrduCalendarEvent("عرس بابا بہاء الدین اصفہانیؒ", "Urs Baba Bahauddin Isfahani (RH)", CalendarEventType.URS_WISAAL, 8, 21, 11)),
        (5 to 15) to listOf(UrduCalendarEvent("وصال حضرت عالمگیر اورنگ زیبؒ", "Wisaal Hazrat Aurangzeb Alamgir", CalendarEventType.URS_WISAAL, 15, 28, 11)),
        (5 to 16) to listOf(UrduCalendarEvent("وصال حضرت مولانا نقی علی خانؒ", "Wisaal Maulana Naqi Ali Khan", CalendarEventType.URS_WISAAL, 16, 29, 11)),
        (5 to 17) to listOf(UrduCalendarEvent("چاند رات", "Chand Raat (Zil-Hijjah)", CalendarEventType.CHAND_RAAT, 17, 30, 11)),
        (5 to 20) to listOf(UrduCalendarEvent("عرس مولانا ضیاء الدین مدنیؒ", "Urs Maulana Ziauddin Madani (RH)", CalendarEventType.URS_WISAAL, 20, 3, 12)),
        (5 to 24) to listOf(UrduCalendarEvent("وصال سیدنا محمد بن علی باقرؓ", "Wisaal Imam Muhammad Baqir (RA)", CalendarEventType.URS_WISAAL, 24, 7, 12)),
        (5 to 26) to listOf(UrduCalendarEvent("یوم الحج", "Youm-e-Hajj (Arafah)", CalendarEventType.FESTIVAL, 26, 9, 12)),
        (5 to 27) to listOf(UrduCalendarEvent("عید الاضحیٰ", "Eid-ul-Azha", CalendarEventType.FESTIVAL, 27, 10, 12)),

        // June 2026
        (6 to 3) to listOf(UrduCalendarEvent("عرس مولانا شاہ نعیم الدین مراد آبادیؒ", "Urs Maulana Naeemuddin Muradabadi", CalendarEventType.URS_WISAAL, 3, 17, 12)),
        (6 to 4) to listOf(UrduCalendarEvent("شہادت امیر المومنین حضرت عثمان غنیؓ", "Shahadat Hazrat Usman Ghani (RA)", CalendarEventType.URS_WISAAL, 4, 18, 12)),
        (6 to 5) to listOf(UrduCalendarEvent("عرس حضرت خالد میاںؒ بریلی شریف", "Urs Hazrat Khalid Miyan (RH)", CalendarEventType.URS_WISAAL, 5, 19, 12)),
        (6 to 8) to listOf(UrduCalendarEvent("ولادت حضور مفتی اعظم ہندؒ", "Wiladat Mufti-e-Azam Hind (RH)", CalendarEventType.FESTIVAL, 8, 22, 12)),
        (6 to 12) to listOf(UrduCalendarEvent("شہادت امیر المومنین حضرت عمر فاروقؓ", "Shahadat Hazrat Umar Farooq (RA)", CalendarEventType.URS_WISAAL, 12, 26, 12)),
        (6 to 13) to listOf(UrduCalendarEvent("وصال حضرت سیدنا جعفر ابو بکر شبلیؒ", "Wisaal Hazrat Abu Bakr Shibli (RH)", CalendarEventType.URS_WISAAL, 13, 27, 12)),
        (6 to 15) to listOf(UrduCalendarEvent("چاند رات", "Chand Raat (Muharram)", CalendarEventType.CHAND_RAAT, 15, 29, 12)),
        (6 to 16) to listOf(UrduCalendarEvent("محرم الحرام · اسلامی نیا سال ۱۴۴۸", "Islamic New Year 1448 AH", CalendarEventType.FESTIVAL, 16, 1, 1)),
        (6 to 17) to listOf(UrduCalendarEvent("وصال حضرت معروف کرخیؒ", "Wisaal Hazrat Maroof Karkhi (RH)", CalendarEventType.URS_WISAAL, 17, 2, 1)),
        (6 to 18) to listOf(UrduCalendarEvent("وصال حضرت سید شاہ تراب الحق قادریؒ", "Wisaal Shah Turab-ul-Haq Qadri", CalendarEventType.URS_WISAAL, 18, 3, 1)),
        (6 to 19) to listOf(UrduCalendarEvent("وصال حضرت خواجہ حسن بصریؒ", "Wisaal Khwaja Hasan Basri (RH)", CalendarEventType.URS_WISAAL, 19, 4, 1)),
        (6 to 20) to listOf(UrduCalendarEvent("عرس بابا فرید گنج شکرؒ", "Urs Baba Farid Ganjshakar (RH)", CalendarEventType.URS_WISAAL, 20, 5, 1)),
        (6 to 23) to listOf(UrduCalendarEvent("عرس شیر بیشہ اہلسنت حشمت علی خانؒ", "Urs Hashmat Ali Khan (RH)", CalendarEventType.URS_WISAAL, 23, 8, 1)),
        (6 to 25) to listOf(UrduCalendarEvent("یوم عاشورہ · شہادت امام حسینؓ", "Yaum-e-Ashura", CalendarEventType.FESTIVAL, 25, 10, 1)),
        (6 to 28) to listOf(UrduCalendarEvent("عرس حضور مفتی اعظم ہندؒ", "Urs Mufti-e-Azam Hind (RH)", CalendarEventType.URS_WISAAL, 28, 13, 1)),
        (6 to 29) to listOf(UrduCalendarEvent("وصال بحر العلوم مفتی عبد المنان اعظمیؒ", "Wisaal Mufti Abdul Mannan Azmi", CalendarEventType.URS_WISAAL, 29, 14, 1)),

        // July 2026
        (7 to 3) to listOf(UrduCalendarEvent("وصال امام زین العابدینؓ", "Wisaal Imam Zain-ul-Abideen (RA)", CalendarEventType.URS_WISAAL, 3, 18, 1)),
        (7 to 5) to listOf(UrduCalendarEvent("وصال حضرت بلال حبشیؓ", "Wisaal Hazrat Bilal Habshi (RA)", CalendarEventType.URS_WISAAL, 5, 20, 1)),
        (7 to 10) to listOf(UrduCalendarEvent("عرس امین شریعتؒ", "Urs Amin-e-Shariat (RH)", CalendarEventType.URS_WISAAL, 10, 25, 1)),
        (7 to 11) to listOf(UrduCalendarEvent("عرس تاج الدین بابا ناگپورؒ", "Urs Tajuddin Baba Nagpur (RH)", CalendarEventType.URS_WISAAL, 11, 26, 1)),
        (7 to 13) to listOf(UrduCalendarEvent("عرس مخدوم اشرف سمنانیؒ", "Urs Makhdoom Ashraf Simnani (RH)", CalendarEventType.URS_WISAAL, 13, 28, 1)),
        (7 to 14) to listOf(UrduCalendarEvent("چاند رات", "Chand Raat (Safar)", CalendarEventType.CHAND_RAAT, 14, 29, 1)),
        (7 to 15) to listOf(UrduCalendarEvent("عرس حاجی وارث علی بارہ بنکیؒ", "1 Safar · Urs Haji Waris Ali (RH)", CalendarEventType.URS_WISAAL, 15, 1, 2)),
        (7 to 17) to listOf(UrduCalendarEvent("عرس خواجہ داتا سورتؒ", "Urs Khwaja Data Surat (RH)", CalendarEventType.URS_WISAAL, 17, 3, 2)),
        (7 to 19) to listOf(UrduCalendarEvent("عرس قاضی مقبول بانگل شریفؒ", "Urs Qazi Maqbool (RH)", CalendarEventType.URS_WISAAL, 19, 5, 2)),
        (7 to 20) to listOf(UrduCalendarEvent("عرس حضور شارح بخاری گھوسیؒ", "Urs Sharih-e-Bukhari (RH)", CalendarEventType.URS_WISAAL, 20, 6, 2)),
        (7 to 25) to listOf(UrduCalendarEvent("عرس مفسر اعظم بریلی شریفؒ", "Urs Mufassir-e-Azam (RH)", CalendarEventType.URS_WISAAL, 25, 11, 2)),
        (7 to 26) to listOf(UrduCalendarEvent("وصال علامہ فضل حق خیر آبادیؒ", "Wisaal Allama Fazl-e-Haq Khairabadi", CalendarEventType.URS_WISAAL, 26, 12, 2)),
        (7 to 29) to listOf(UrduCalendarEvent("عرس علامہ ارشد القادریؒ", "Urs Allama Arshad-ul-Qadri (RH)", CalendarEventType.URS_WISAAL, 29, 15, 2)),

        // August 2026
        (8 to 1) to listOf(UrduCalendarEvent("عرس داتا گنج بخش لاہوریؒ", "Urs Data Ganj Bakhsh (RH)", CalendarEventType.URS_WISAAL, 1, 18, 2)),
        (8 to 5) to listOf(UrduCalendarEvent("عرس حضرت شاہ مینا لکھنؤؒ", "Urs Hazrat Shah Mina (RH)", CalendarEventType.URS_WISAAL, 5, 22, 2)),
        (8 to 8) to listOf(UrduCalendarEvent("عرس حضور سیدنا اعلیٰ حضرتؒ", "Urs Ala Hazrat (RH)", CalendarEventType.FESTIVAL, 8, 25, 2)),
        (8 to 10) to listOf(UrduCalendarEvent("وصال حضرت صلاح الدین ایوبیؒ", "Wisaal Salahuddin Ayyubi (RH)", CalendarEventType.URS_WISAAL, 10, 27, 2)),
        (8 to 11) to listOf(UrduCalendarEvent("شہادت امام حسنؓ / عرس مجدد الف ثانیؒ", "Imam Hasan (RA) & Mujaddid Alf Sani", CalendarEventType.URS_WISAAL, 11, 28, 2)),
        (8 to 13) to listOf(UrduCalendarEvent("چاند رات", "Chand Raat (Rabi-ul-Awwal)", CalendarEventType.CHAND_RAAT, 13, 30, 2)),
        (8 to 15) to listOf(
            UrduCalendarEvent("یوم آزادی", "Independence Day", CalendarEventType.NATIONAL, 15, 2, 3),
            UrduCalendarEvent("عرس خواجہ بہاء الدین نقشبندیؒ", "Urs Khwaja Bahauddin Naqshband", CalendarEventType.URS_WISAAL, 15, 2, 3),
        ),
        (8 to 19) to listOf(UrduCalendarEvent("وصال حضور شیخ العلماء گھوسیؒ", "Wisaal Shaikh-ul-Ulama (RH)", CalendarEventType.URS_WISAAL, 19, 6, 3)),
        (8 to 25) to listOf(UrduCalendarEvent("جشن عید میلاد النبی ﷺ", "Eid Milad-un-Nabi (SAW)", CalendarEventType.FESTIVAL, 25, 12, 3)),
        (8 to 26) to listOf(UrduCalendarEvent("عرس حضرت علاء الدین صابر کلیریؒ", "Urs Alauddin Sabir Kaliyari (RH)", CalendarEventType.URS_WISAAL, 26, 13, 3)),
        (8 to 27) to listOf(UrduCalendarEvent("وصال خواجہ قطب الدین بختیار کاکیؒ", "Wisaal Qutbuddin Bakhtiyar Kaki", CalendarEventType.URS_WISAAL, 27, 14, 3)),
        (8 to 28) to listOf(UrduCalendarEvent("رکشا بندھن", "Raksha Bandhan", CalendarEventType.NATIONAL, 28, 15, 3)),
        (8 to 30) to listOf(UrduCalendarEvent("وصال حضور اچھے میاںؒ", "Wisaal Huzoor Achhe Miyan (RH)", CalendarEventType.URS_WISAAL, 30, 17, 3)),

        // September 2026
        (9 to 4) to listOf(
            UrduCalendarEvent("جنم اشٹمی", "Janmashtami", CalendarEventType.NATIONAL, 4, 22, 3),
            UrduCalendarEvent("وصال شیخ عبد الحق محدث دہلویؒ", "Wisaal Shaikh Abdul Haq Dehlawi", CalendarEventType.URS_WISAAL, 4, 22, 3),
        ),
        (9 to 9) to listOf(UrduCalendarEvent("عرس حضرت بو علی شاہ قلندرؒ", "Urs Bu Ali Shah Qalandar (RH)", CalendarEventType.URS_WISAAL, 9, 27, 3)),
        (9 to 11) to listOf(UrduCalendarEvent("چاند رات", "Chand Raat (Rabi-us-Sani)", CalendarEventType.CHAND_RAAT, 11, 29, 3)),
        (9 to 14) to listOf(UrduCalendarEvent("گنیش چترتھی", "Ganesh Chaturthi", CalendarEventType.NATIONAL, 14, 3, 4)),
        (9 to 18) to listOf(UrduCalendarEvent("وصال حضرت امام مالکؓ", "Wisaal Imam Malik (RA)", CalendarEventType.URS_WISAAL, 18, 7, 4)),
        (9 to 20) to listOf(UrduCalendarEvent("وصال امام احمد بن حنبلؓ و علامہ مشتاق نظامیؒ", "Wisaal Imam Ahmad bin Hanbal", CalendarEventType.URS_WISAAL, 20, 9, 4)),
        (9 to 22) to listOf(UrduCalendarEvent("گیارہویں شریف", "Gyarhwin Sharif", CalendarEventType.FESTIVAL, 22, 11, 4)),
        (9 to 24) to listOf(UrduCalendarEvent("عرس حاجی ملنگ بابا کلیانؒ", "Urs Haji Malang Baba (RH)", CalendarEventType.URS_WISAAL, 24, 13, 4)),
        (9 to 26) to listOf(UrduCalendarEvent("وصال حضور احسن العلماءؒ", "Wisaal Huzoor Ahsan-ul-Ulama", CalendarEventType.URS_WISAAL, 26, 15, 4)),
        (9 to 27) to listOf(UrduCalendarEvent("عرس حضرت حاجی علی بابا ممبئیؒ", "Urs Haji Ali Baba Mumbai (RH)", CalendarEventType.URS_WISAAL, 27, 16, 4)),
        (9 to 28) to listOf(UrduCalendarEvent("عرس حضرت نظام الدین اولیاءؒ", "Urs Nizamuddin Auliya (RH)", CalendarEventType.URS_WISAAL, 28, 17, 4)),

        // October 2026
        (10 to 2) to listOf(UrduCalendarEvent("گاندھی جینتی", "Gandhi Jayanti", CalendarEventType.NATIONAL, 2, 21, 4)),
        (10 to 11) to listOf(UrduCalendarEvent("چاند رات", "Chand Raat (Jumada-al-Ula)", CalendarEventType.CHAND_RAAT, 11, 30, 4)),
        (10 to 12) to listOf(UrduCalendarEvent("عرس حضور خطیب البراہینؒ", "1 Jumada-I · Urs Khateeb-ul-Baraheen", CalendarEventType.URS_WISAAL, 12, 1, 5)),
        (10 to 17) to listOf(UrduCalendarEvent("عرس حضور مجاہد ملتؒ", "Urs Mujahid-e-Millat (RH)", CalendarEventType.URS_WISAAL, 17, 6, 5)),
        (10 to 19) to listOf(UrduCalendarEvent("عرس حضور محدث سورتیؒ", "Urs Muhaddis-e-Surti (RH)", CalendarEventType.URS_WISAAL, 19, 8, 5)),
        (10 to 20) to listOf(UrduCalendarEvent("دسہرہ", "Dussehra", CalendarEventType.NATIONAL, 20, 9, 5)),
        (10 to 24) to listOf(UrduCalendarEvent("عرس حضور برہان ملتؒ", "Urs Burhan-e-Millat (RH)", CalendarEventType.URS_WISAAL, 24, 13, 5)),
        (10 to 26) to listOf(UrduCalendarEvent("وصال امام زین العابدینؓ", "Wisaal Imam Zain-ul-Abideen (RA)", CalendarEventType.URS_WISAAL, 26, 15, 5)),
        (10 to 28) to listOf(UrduCalendarEvent("عرس حجۃ الاسلام بریلی شریفؒ", "Urs Hujjat-ul-Islam (RH)", CalendarEventType.URS_WISAAL, 28, 17, 5)),
        (10 to 29) to listOf(UrduCalendarEvent("عرس تاج الفحول بدایوں شریفؒ", "Urs Taj-ul-Fuhool (RH)", CalendarEventType.URS_WISAAL, 29, 18, 5)),
        (10 to 31) to listOf(UrduCalendarEvent("وصال مولانا رضا علی خان بریلی شریفؒ", "Wisaal Maulana Raza Ali Khan", CalendarEventType.URS_WISAAL, 31, 20, 5)),

        // November 2026
        (11 to 2) to listOf(UrduCalendarEvent("وصال سلطان سید احمد کبیر رفاعیؒ", "Wisaal Syed Ahmad Kabir Rifai", CalendarEventType.URS_WISAAL, 2, 22, 5)),
        (11 to 7) to listOf(UrduCalendarEvent("عرس حضور امام ربانی فاتح ملائی گھوسیؒ", "Urs Imam Rabbani Ghosi (RH)", CalendarEventType.URS_WISAAL, 7, 27, 5)),
        (11 to 8) to listOf(UrduCalendarEvent("دیوالی", "Diwali", CalendarEventType.NATIONAL, 8, 28, 5)),
        (11 to 10) to listOf(UrduCalendarEvent("چاند رات", "Chand Raat (Jumada-al-Akhira)", CalendarEventType.CHAND_RAAT, 10, 30, 5)),
        (11 to 12) to listOf(UrduCalendarEvent("عرس حضور حافظ ملت مبارکپورؒ", "Urs Hafiz-e-Millat (RH)", CalendarEventType.URS_WISAAL, 12, 2, 6)),
        (11 to 13) to listOf(UrduCalendarEvent("عرس حضور فقیہ ملت اوجھانجھؒ", "Urs Faqih-e-Millat (RH)", CalendarEventType.URS_WISAAL, 13, 3, 6)),
        (11 to 14) to listOf(UrduCalendarEvent("شہادت بابری مسجد ۱۹۹۲ء", "Babri Masjid Day (1992)", CalendarEventType.URS_WISAAL, 14, 4, 6)),
        (11 to 15) to listOf(
            UrduCalendarEvent("وصال مولانا جلال الدین رومیؒ", "Wisaal Maulana Jalaluddin Rumi", CalendarEventType.URS_WISAAL, 15, 5, 6),
            UrduCalendarEvent("چھٹھ پوجا", "Chhat Puja", CalendarEventType.NATIONAL, 15, 5, 6),
        ),
        (11 to 17) to listOf(UrduCalendarEvent("وصال حضرت مخدوم ماہی مئیؒ", "Wisaal Makhdoom Mahimi (RH)", CalendarEventType.URS_WISAAL, 17, 7, 6)),
        (11 to 21) to listOf(UrduCalendarEvent("عرس حضور سید العلماء مارہرہ شریفؒ", "Urs Syed-ul-Ulama (RH)", CalendarEventType.URS_WISAAL, 21, 11, 6)),
        (11 to 25) to listOf(UrduCalendarEvent("وصال مادر اہلسنتؒ", "Wisaal Madar-e-Ahlesunnat (RH)", CalendarEventType.URS_WISAAL, 25, 15, 6)),
        (11 to 29) to listOf(UrduCalendarEvent("عرس ملک العلماء علامہ ظفر الدین بہاریؒ", "Urs Malik-ul-Ulama (RH)", CalendarEventType.URS_WISAAL, 29, 19, 6)),

        // December 2026
        (12 to 2) to listOf(UrduCalendarEvent("وصال امیر المومنین حضرت ابوبکر صدیقؓ", "Wisaal Hazrat Abu Bakr Siddiq (RA)", CalendarEventType.URS_WISAAL, 2, 22, 6)),
        (12 to 5) to listOf(UrduCalendarEvent("عرس خواجہ باقی باللہؒ", "Urs Khwaja Baqi Billah (RH)", CalendarEventType.URS_WISAAL, 5, 25, 6)),
        (12 to 9) to listOf(UrduCalendarEvent("چاند رات", "Chand Raat (Rajab)", CalendarEventType.CHAND_RAAT, 9, 29, 6)),
        (12 to 10) to listOf(UrduCalendarEvent("آغاز رجب المرجب ۱۴۴۸", "1st Rajab 1448 AH", CalendarEventType.FESTIVAL, 10, 1, 7)),
        (12 to 13) to listOf(UrduCalendarEvent("وصال حضرت امام شافعیؒ", "Wisaal Imam Shafi (RA)", CalendarEventType.URS_WISAAL, 13, 4, 7)),
        (12 to 15) to listOf(UrduCalendarEvent("عرس خواجہ غریب نوازؒ", "Urs Khwaja Gharib Nawaz (RH)", CalendarEventType.FESTIVAL, 15, 6, 7)),
        (12 to 22) to listOf(UrduCalendarEvent("ولادت امیر المومنین حضرت علی المرتضیٰؓ", "Wiladat Hazrat Ali (RA)", CalendarEventType.FESTIVAL, 22, 13, 7)),
        (12 to 23) to listOf(UrduCalendarEvent("عرس سید سالار مسعود غازیؒ", "Urs Syed Salar Masood Ghazi (RH)", CalendarEventType.URS_WISAAL, 23, 14, 7)),
        (12 to 24) to listOf(UrduCalendarEvent("وصال امام جعفر صادقؓ", "Wisaal Imam Jafar Sadiq (RA)", CalendarEventType.URS_WISAAL, 24, 15, 7)),
        (12 to 25) to listOf(UrduCalendarEvent("کرسمس ڈے", "Christmas Day", CalendarEventType.NATIONAL, 25, 16, 7)),
        (12 to 27) to listOf(UrduCalendarEvent("وصال حضرت علامہ تحسین رضا خانؒ", "Wisaal Allama Tahseen Raza Khan", CalendarEventType.URS_WISAAL, 27, 18, 7)),
        (12 to 31) to listOf(UrduCalendarEvent("وصال حضرت امیر معاویہؓ", "Wisaal Hazrat Amir Muawiyah (RA)", CalendarEventType.URS_WISAAL, 31, 22, 7)),
    )

    /**
     * Recurring Islamic calendar occasions by (hijriMonth 1..12, hijriDay 1..30)
     * used for 2027 (1448–1449 AH) and any year outside the 2026 PDF table.
     */
    private val RECURRING_HIJRI_EVENTS: Map<Pair<Int, Int>, List<UrduCalendarEvent>> = mapOf(
        (1 to 1) to listOf(UrduCalendarEvent("اسلامی نیا سال", "Islamic New Year", CalendarEventType.FESTIVAL, hijriDay = 1, hijriMonth = 1)),
        (1 to 10) to listOf(UrduCalendarEvent("یوم عاشورہ · شہادت امام حسینؓ", "Yaum-e-Ashura", CalendarEventType.FESTIVAL, hijriDay = 10, hijriMonth = 1)),
        (2 to 25) to listOf(UrduCalendarEvent("عرس حضور سیدنا اعلیٰ حضرتؒ", "Urs Ala Hazrat (RH)", CalendarEventType.FESTIVAL, hijriDay = 25, hijriMonth = 2)),
        (3 to 12) to listOf(UrduCalendarEvent("جشن عید میلاد النبی ﷺ", "Eid Milad-un-Nabi (SAW)", CalendarEventType.FESTIVAL, hijriDay = 12, hijriMonth = 3)),
        (4 to 11) to listOf(UrduCalendarEvent("گیارہویں شریف", "Gyarhwin Sharif", CalendarEventType.FESTIVAL, hijriDay = 11, hijriMonth = 4)),
        (7 to 1) to listOf(UrduCalendarEvent("آغاز رجب المرجب", "1st Rajab", CalendarEventType.FESTIVAL, hijriDay = 1, hijriMonth = 7)),
        (7 to 6) to listOf(UrduCalendarEvent("عرس خواجہ غریب نوازؒ", "Urs Khwaja Gharib Nawaz (RH)", CalendarEventType.FESTIVAL, hijriDay = 6, hijriMonth = 7)),
        (7 to 13) to listOf(UrduCalendarEvent("ولادت حضرت علی المرتضیٰؓ", "Wiladat Hazrat Ali (RA)", CalendarEventType.FESTIVAL, hijriDay = 13, hijriMonth = 7)),
        (7 to 26) to listOf(UrduCalendarEvent("شب معراج", "Shab-e-Miraj", CalendarEventType.FESTIVAL, hijriDay = 26, hijriMonth = 7)),
        (8 to 14) to listOf(UrduCalendarEvent("شب برأت", "Shab-e-Barat", CalendarEventType.FESTIVAL, hijriDay = 14, hijriMonth = 8)),
        (9 to 1) to listOf(UrduCalendarEvent("آغاز رمضان المبارک", "1st Ramadan", CalendarEventType.FESTIVAL, hijriDay = 1, hijriMonth = 9)),
        (9 to 17) to listOf(UrduCalendarEvent("جنگ بدر", "Jang-e-Badr", CalendarEventType.FESTIVAL, hijriDay = 17, hijriMonth = 9)),
        (9 to 20) to listOf(UrduCalendarEvent("فتح مکہ", "Fath-e-Makkah", CalendarEventType.FESTIVAL, hijriDay = 20, hijriMonth = 9)),
        (9 to 26) to listOf(UrduCalendarEvent("شب قدر", "Shab-e-Qadr", CalendarEventType.FESTIVAL, hijriDay = 26, hijriMonth = 9)),
        (10 to 1) to listOf(UrduCalendarEvent("عید الفطر", "Eid-ul-Fitr", CalendarEventType.FESTIVAL, hijriDay = 1, hijriMonth = 10)),
        (10 to 10) to listOf(UrduCalendarEvent("ولادت اعلیٰ حضرت امام احمد رضا خانؒ", "Wiladat Imam Ahmad Raza Khan", CalendarEventType.FESTIVAL, hijriDay = 10, hijriMonth = 10)),
        (12 to 9) to listOf(UrduCalendarEvent("یوم الحج", "Youm-e-Hajj (Arafah)", CalendarEventType.FESTIVAL, hijriDay = 9, hijriMonth = 12)),
        (12 to 10) to listOf(UrduCalendarEvent("عید الاضحیٰ", "Eid-ul-Azha", CalendarEventType.FESTIVAL, hijriDay = 10, hijriMonth = 12)),
    )

    private val FIXED_NATIONAL_HOLIDAYS: Map<Pair<Int, Int>, List<UrduCalendarEvent>> = mapOf(
        (1 to 26) to listOf(UrduCalendarEvent("یوم جمہوریہ", "Republic Day", CalendarEventType.NATIONAL)),
        (4 to 14) to listOf(UrduCalendarEvent("امبیڈکر جینتی", "Ambedkar Jayanti", CalendarEventType.NATIONAL)),
        (8 to 15) to listOf(UrduCalendarEvent("یوم آزادی", "Independence Day", CalendarEventType.NATIONAL)),
        (10 to 2) to listOf(UrduCalendarEvent("گاندھی جینتی", "Gandhi Jayanti", CalendarEventType.NATIONAL)),
        (12 to 25) to listOf(UrduCalendarEvent("کرسمس ڈے", "Christmas Day", CalendarEventType.NATIONAL)),
    )

    fun eventsForDate(
        gregYear: Int,
        gregMonth: Int, // 1..12
        gregDay: Int,   // 1..31
        hijriMonth: Int?,
        hijriDay: Int?,
        useExact2026Pdf: Boolean,
    ): List<UrduCalendarEvent> {
        if (gregYear == 2026 && useExact2026Pdf) {
            return EVENTS_2026[gregMonth to gregDay].orEmpty()
        }
        val list = mutableListOf<UrduCalendarEvent>()
        if (hijriMonth != null && hijriDay != null) {
            RECURRING_HIJRI_EVENTS[hijriMonth to hijriDay]?.forEach { ev ->
                list.add(ev.copy(gregorianDay = gregDay))
            }
        }
        FIXED_NATIONAL_HOLIDAYS[gregMonth to gregDay]?.forEach { ev ->
            list.add(ev.copy(gregorianDay = gregDay, hijriDay = hijriDay, hijriMonth = hijriMonth))
        }
        return list
    }
}
