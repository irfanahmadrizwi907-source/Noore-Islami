package com.example.ui

/*
 * QuranData.kt  (Noor-e-Islam)
 *
 * 114 Surah aur 30 Parah ki verified index.
 * Mapped directly to the bundled 578-page 16-line Dawateislami Quran PDF
 * (app/src/main/assets/quran.pdf).
 *
 *   - startPage = exact 1-based PDF page number in quran.pdf.
 *   - PAGE_OFFSET = 0 (since startPage already includes every Para cover page).
 *   - Surah ruku & madani flags match the printed Surah headers in the PDF.
 *   - Para ruku counts are shown for Paras 1-6; Paras 7-30 are 0 (hidden in UI).
 */

data class SurahInfo(
    val number: Int,
    val arabic: String,
    val verses: Int,
    val ruku: Int,        // 0 = pata nahi, screen par nahi dikhega
    val madani: Boolean,  // false = Makki
    val startPage: Int,   // mushaf page (1-based)
)

data class ParaInfo(
    val number: Int,
    val arabic: String,
    val ruku: Int,        // 0 = pata nahi
    val startPage: Int,   // mushaf page (1-based)
)

object QuranIndex {
    /** PDF me mushaf page 1 se pehle kitne extra pages hain (cover etc.) */
    const val PAGE_OFFSET = 0

    /** Mushaf page (1-based) -> PDF page index (0-based) */
    fun pdfIndex(mushafPage: Int): Int = (mushafPage - 1 + PAGE_OFFSET).coerceAtLeast(0)

    val surahs: List<SurahInfo> = buildSurahsPartOne() + buildSurahsPartTwo()

    val paras: List<ParaInfo> = buildParas()

    private fun buildSurahsPartOne(): List<SurahInfo> = listOf(
        SurahInfo(number = 1, arabic = "الفاتحة", verses = 7, ruku = 1, madani = false, startPage = 2),
        SurahInfo(number = 2, arabic = "البقرة", verses = 286, ruku = 40, madani = true, startPage = 3),
        SurahInfo(number = 3, arabic = "آل عمران", verses = 200, ruku = 20, madani = true, startPage = 48),
        SurahInfo(number = 4, arabic = "النساء", verses = 176, ruku = 24, madani = true, startPage = 73),
        SurahInfo(number = 5, arabic = "المائدة", verses = 120, ruku = 16, madani = true, startPage = 102),
        SurahInfo(number = 6, arabic = "الأنعام", verses = 165, ruku = 20, madani = false, startPage = 122),
        SurahInfo(number = 7, arabic = "الأعراف", verses = 206, ruku = 24, madani = false, startPage = 144),
        SurahInfo(number = 8, arabic = "الأنفال", verses = 75, ruku = 10, madani = true, startPage = 168),
        SurahInfo(number = 9, arabic = "التوبة", verses = 129, ruku = 16, madani = true, startPage = 178),
        SurahInfo(number = 10, arabic = "يونس", verses = 109, ruku = 11, madani = false, startPage = 198),
        SurahInfo(number = 11, arabic = "هود", verses = 123, ruku = 10, madani = false, startPage = 210),
        SurahInfo(number = 12, arabic = "يوسف", verses = 111, ruku = 12, madani = false, startPage = 224),
        SurahInfo(number = 13, arabic = "الرعد", verses = 43, ruku = 6, madani = true, startPage = 237),
        SurahInfo(number = 14, arabic = "إبراهيم", verses = 52, ruku = 7, madani = false, startPage = 243),
        SurahInfo(number = 15, arabic = "الحجر", verses = 99, ruku = 6, madani = false, startPage = 248),
        SurahInfo(number = 16, arabic = "النحل", verses = 128, ruku = 16, madani = false, startPage = 254),
        SurahInfo(number = 17, arabic = "الإسراء", verses = 111, ruku = 12, madani = false, startPage = 269),
        SurahInfo(number = 18, arabic = "الكهف", verses = 110, ruku = 12, madani = false, startPage = 279),
        SurahInfo(number = 19, arabic = "مريم", verses = 98, ruku = 6, madani = false, startPage = 291),
        SurahInfo(number = 20, arabic = "طه", verses = 135, ruku = 8, madani = false, startPage = 297),
        SurahInfo(number = 21, arabic = "الأنبياء", verses = 112, ruku = 7, madani = false, startPage = 307),
        SurahInfo(number = 22, arabic = "الحج", verses = 78, ruku = 10, madani = true, startPage = 316),
        SurahInfo(number = 23, arabic = "المؤمنون", verses = 118, ruku = 6, madani = false, startPage = 326),
        SurahInfo(number = 24, arabic = "النور", verses = 64, ruku = 9, madani = true, startPage = 333),
        SurahInfo(number = 25, arabic = "الفرقان", verses = 77, ruku = 6, madani = false, startPage = 342),
        SurahInfo(number = 26, arabic = "الشعراء", verses = 227, ruku = 11, madani = false, startPage = 349),
        SurahInfo(number = 27, arabic = "النمل", verses = 93, ruku = 7, madani = false, startPage = 358),
        SurahInfo(number = 28, arabic = "القصص", verses = 88, ruku = 9, madani = false, startPage = 367),
        SurahInfo(number = 29, arabic = "العنكبوت", verses = 69, ruku = 7, madani = false, startPage = 377),
        SurahInfo(number = 30, arabic = "الروم", verses = 60, ruku = 6, madani = false, startPage = 385),
        SurahInfo(number = 31, arabic = "لقمان", verses = 34, ruku = 4, madani = false, startPage = 391),
        SurahInfo(number = 32, arabic = "السجدة", verses = 30, ruku = 3, madani = false, startPage = 394),
        SurahInfo(number = 33, arabic = "الأحزاب", verses = 73, ruku = 9, madani = true, startPage = 397),
        SurahInfo(number = 34, arabic = "سبأ", verses = 54, ruku = 6, madani = false, startPage = 407),
        SurahInfo(number = 35, arabic = "فاطر", verses = 45, ruku = 5, madani = false, startPage = 413),
        SurahInfo(number = 36, arabic = "يس", verses = 83, ruku = 5, madani = false, startPage = 418),
        SurahInfo(number = 37, arabic = "الصافات", verses = 182, ruku = 5, madani = false, startPage = 424),
        SurahInfo(number = 38, arabic = "ص", verses = 88, ruku = 5, madani = false, startPage = 431),
        SurahInfo(number = 39, arabic = "الزمر", verses = 75, ruku = 8, madani = false, startPage = 435),
        SurahInfo(number = 40, arabic = "غافر", verses = 85, ruku = 9, madani = false, startPage = 444),
        SurahInfo(number = 41, arabic = "فصلت", verses = 54, ruku = 6, madani = false, startPage = 453),
        SurahInfo(number = 42, arabic = "الشورى", verses = 53, ruku = 5, madani = false, startPage = 459),
        SurahInfo(number = 43, arabic = "الزخرف", verses = 89, ruku = 7, madani = false, startPage = 465),
        SurahInfo(number = 44, arabic = "الدخان", verses = 59, ruku = 3, madani = false, startPage = 471),
        SurahInfo(number = 45, arabic = "الجاثية", verses = 37, ruku = 4, madani = false, startPage = 473),
        SurahInfo(number = 46, arabic = "الأحقاف", verses = 35, ruku = 4, madani = false, startPage = 478),
        SurahInfo(number = 47, arabic = "محمد", verses = 38, ruku = 4, madani = true, startPage = 482),
        SurahInfo(number = 48, arabic = "الفتح", verses = 29, ruku = 4, madani = true, startPage = 486),
        SurahInfo(number = 49, arabic = "الحجرات", verses = 18, ruku = 2, madani = true, startPage = 489),
        SurahInfo(number = 50, arabic = "ق", verses = 45, ruku = 3, madani = false, startPage = 492),
        SurahInfo(number = 51, arabic = "الذاريات", verses = 60, ruku = 3, madani = false, startPage = 494),
        SurahInfo(number = 52, arabic = "الطور", verses = 49, ruku = 2, madani = false, startPage = 498),
        SurahInfo(number = 53, arabic = "النجم", verses = 62, ruku = 3, madani = false, startPage = 500),
        SurahInfo(number = 54, arabic = "القمر", verses = 55, ruku = 3, madani = false, startPage = 502),
        SurahInfo(number = 55, arabic = "الرحمن", verses = 78, ruku = 3, madani = true, startPage = 505),
        SurahInfo(number = 56, arabic = "الواقعة", verses = 96, ruku = 3, madani = false, startPage = 508),
        SurahInfo(number = 57, arabic = "الحديد", verses = 29, ruku = 4, madani = true, startPage = 511),
    )

    private fun buildSurahsPartTwo(): List<SurahInfo> = listOf(
        SurahInfo(number = 58, arabic = "المجادلة", verses = 22, ruku = 3, madani = true, startPage = 516),
        SurahInfo(number = 59, arabic = "الحشر", verses = 24, ruku = 3, madani = true, startPage = 519),
        SurahInfo(number = 60, arabic = "الممتحنة", verses = 13, ruku = 2, madani = true, startPage = 523),
        SurahInfo(number = 61, arabic = "الصف", verses = 14, ruku = 2, madani = true, startPage = 525),
        SurahInfo(number = 62, arabic = "الجمعة", verses = 11, ruku = 2, madani = true, startPage = 527),
        SurahInfo(number = 63, arabic = "المنافقون", verses = 11, ruku = 2, madani = true, startPage = 528),
        SurahInfo(number = 64, arabic = "التغابن", verses = 18, ruku = 2, madani = true, startPage = 530),
        SurahInfo(number = 65, arabic = "الطلاق", verses = 12, ruku = 2, madani = true, startPage = 532),
        SurahInfo(number = 66, arabic = "التحريم", verses = 12, ruku = 2, madani = true, startPage = 534),
        SurahInfo(number = 67, arabic = "الملك", verses = 30, ruku = 2, madani = false, startPage = 537),
        SurahInfo(number = 68, arabic = "القلم", verses = 52, ruku = 2, madani = false, startPage = 539),
        SurahInfo(number = 69, arabic = "الحاقة", verses = 52, ruku = 2, madani = false, startPage = 541),
        SurahInfo(number = 70, arabic = "المعارج", verses = 44, ruku = 2, madani = false, startPage = 543),
        SurahInfo(number = 71, arabic = "نوح", verses = 28, ruku = 2, madani = false, startPage = 545),
        SurahInfo(number = 72, arabic = "الجن", verses = 28, ruku = 2, madani = false, startPage = 547),
        SurahInfo(number = 73, arabic = "المزمل", verses = 20, ruku = 2, madani = false, startPage = 549),
        SurahInfo(number = 74, arabic = "المدثر", verses = 56, ruku = 2, madani = false, startPage = 550),
        SurahInfo(number = 75, arabic = "القيامة", verses = 40, ruku = 2, madani = false, startPage = 552),
        SurahInfo(number = 76, arabic = "الإنسان", verses = 31, ruku = 2, madani = true, startPage = 553),
        SurahInfo(number = 77, arabic = "المرسلات", verses = 50, ruku = 2, madani = false, startPage = 555),
        SurahInfo(number = 78, arabic = "النبأ", verses = 40, ruku = 2, madani = false, startPage = 558),
        SurahInfo(number = 79, arabic = "النازعات", verses = 46, ruku = 2, madani = false, startPage = 559),
        SurahInfo(number = 80, arabic = "عبس", verses = 42, ruku = 1, madani = false, startPage = 560),
        SurahInfo(number = 81, arabic = "التكوير", verses = 29, ruku = 1, madani = false, startPage = 562),
        SurahInfo(number = 82, arabic = "الانفطار", verses = 19, ruku = 1, madani = false, startPage = 562),
        SurahInfo(number = 83, arabic = "المطففين", verses = 36, ruku = 1, madani = false, startPage = 563),
        SurahInfo(number = 84, arabic = "الانشقاق", verses = 25, ruku = 1, madani = false, startPage = 564),
        SurahInfo(number = 85, arabic = "البروج", verses = 22, ruku = 1, madani = false, startPage = 565),
        SurahInfo(number = 86, arabic = "الطارق", verses = 17, ruku = 1, madani = false, startPage = 566),
        SurahInfo(number = 87, arabic = "الأعلى", verses = 19, ruku = 1, madani = false, startPage = 567),
        SurahInfo(number = 88, arabic = "الغاشية", verses = 26, ruku = 1, madani = false, startPage = 567),
        SurahInfo(number = 89, arabic = "الفجر", verses = 30, ruku = 1, madani = false, startPage = 568),
        SurahInfo(number = 90, arabic = "البلد", verses = 20, ruku = 1, madani = false, startPage = 569),
        SurahInfo(number = 91, arabic = "الشمس", verses = 15, ruku = 1, madani = false, startPage = 570),
        SurahInfo(number = 92, arabic = "الليل", verses = 21, ruku = 1, madani = false, startPage = 570),
        SurahInfo(number = 93, arabic = "الضحى", verses = 11, ruku = 1, madani = false, startPage = 571),
        SurahInfo(number = 94, arabic = "الشرح", verses = 8, ruku = 1, madani = false, startPage = 571),
        SurahInfo(number = 95, arabic = "التين", verses = 8, ruku = 1, madani = false, startPage = 572),
        SurahInfo(number = 96, arabic = "العلق", verses = 19, ruku = 1, madani = false, startPage = 572),
        SurahInfo(number = 97, arabic = "القدر", verses = 5, ruku = 1, madani = false, startPage = 573),
        SurahInfo(number = 98, arabic = "البينة", verses = 8, ruku = 1, madani = true, startPage = 573),
        SurahInfo(number = 99, arabic = "الزلزلة", verses = 8, ruku = 1, madani = true, startPage = 574),
        SurahInfo(number = 100, arabic = "العاديات", verses = 11, ruku = 1, madani = false, startPage = 574),
        SurahInfo(number = 101, arabic = "القارعة", verses = 11, ruku = 1, madani = false, startPage = 574),
        SurahInfo(number = 102, arabic = "التكاثر", verses = 8, ruku = 1, madani = false, startPage = 575),
        SurahInfo(number = 103, arabic = "العصر", verses = 3, ruku = 1, madani = false, startPage = 575),
        SurahInfo(number = 104, arabic = "الهمزة", verses = 9, ruku = 1, madani = false, startPage = 575),
        SurahInfo(number = 105, arabic = "الفيل", verses = 5, ruku = 1, madani = false, startPage = 576),
        SurahInfo(number = 106, arabic = "قريش", verses = 4, ruku = 1, madani = false, startPage = 576),
        SurahInfo(number = 107, arabic = "الماعون", verses = 7, ruku = 1, madani = false, startPage = 576),
        SurahInfo(number = 108, arabic = "الكوثر", verses = 3, ruku = 1, madani = false, startPage = 577),
        SurahInfo(number = 109, arabic = "الكافرون", verses = 6, ruku = 1, madani = false, startPage = 577),
        SurahInfo(number = 110, arabic = "النصر", verses = 3, ruku = 1, madani = true, startPage = 577),
        SurahInfo(number = 111, arabic = "المسد", verses = 5, ruku = 1, madani = false, startPage = 577),
        SurahInfo(number = 112, arabic = "الإخلاص", verses = 4, ruku = 1, madani = false, startPage = 578),
        SurahInfo(number = 113, arabic = "الفلق", verses = 5, ruku = 1, madani = false, startPage = 578),
        SurahInfo(number = 114, arabic = "الناس", verses = 6, ruku = 1, madani = false, startPage = 578),
    )

    private fun buildParas(): List<ParaInfo> = listOf(
        ParaInfo(number = 1, arabic = "الم", ruku = 17, startPage = 1),
        ParaInfo(number = 2, arabic = "سيقول", ruku = 16, startPage = 21),
        ParaInfo(number = 3, arabic = "تلك الرسل", ruku = 17, startPage = 40),
        ParaInfo(number = 4, arabic = "لن تنالوا", ruku = 14, startPage = 59),
        ParaInfo(number = 5, arabic = "والمحصنات", ruku = 17, startPage = 78),
        ParaInfo(number = 6, arabic = "لا يحب الله", ruku = 14, startPage = 97),
        ParaInfo(number = 7, arabic = "وإذا سمعوا", ruku = 0, startPage = 116),
        ParaInfo(number = 8, arabic = "ولو أننا", ruku = 0, startPage = 135),
        ParaInfo(number = 9, arabic = "قال الملأ", ruku = 0, startPage = 154),
        ParaInfo(number = 10, arabic = "واعلموا", ruku = 0, startPage = 173),
        ParaInfo(number = 11, arabic = "يعتذرون", ruku = 0, startPage = 192),
        ParaInfo(number = 12, arabic = "وما من دابة", ruku = 0, startPage = 211),
        ParaInfo(number = 13, arabic = "وما أبرئ", ruku = 0, startPage = 230),
        ParaInfo(number = 14, arabic = "ربما", ruku = 0, startPage = 249),
        ParaInfo(number = 15, arabic = "سبحان الذي", ruku = 0, startPage = 268),
        ParaInfo(number = 16, arabic = "قال ألم", ruku = 0, startPage = 287),
        ParaInfo(number = 17, arabic = "اقترب للناس", ruku = 0, startPage = 306),
        ParaInfo(number = 18, arabic = "قد أفلح", ruku = 0, startPage = 325),
        ParaInfo(number = 19, arabic = "وقال الذين", ruku = 0, startPage = 344),
        ParaInfo(number = 20, arabic = "أمن خلق", ruku = 0, startPage = 363),
        ParaInfo(number = 21, arabic = "اتل ما أوحي", ruku = 0, startPage = 382),
        ParaInfo(number = 22, arabic = "ومن يقنت", ruku = 0, startPage = 401),
        ParaInfo(number = 23, arabic = "وما لي", ruku = 0, startPage = 420),
        ParaInfo(number = 24, arabic = "فمن أظلم", ruku = 0, startPage = 439),
        ParaInfo(number = 25, arabic = "إليه يرد", ruku = 0, startPage = 458),
        ParaInfo(number = 26, arabic = "حم", ruku = 0, startPage = 477),
        ParaInfo(number = 27, arabic = "قال فما خطبكم", ruku = 0, startPage = 496),
        ParaInfo(number = 28, arabic = "قد سمع الله", ruku = 0, startPage = 515),
        ParaInfo(number = 29, arabic = "تبارك الذي", ruku = 0, startPage = 536),
        ParaInfo(number = 30, arabic = "عم", ruku = 0, startPage = 557),
    )
}
