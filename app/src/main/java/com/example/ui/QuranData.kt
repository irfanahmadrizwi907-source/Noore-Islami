package com.example.ui

/*
 * QuranData.kt  (Noor-e-Islam)
 *
 * Complete 114 Surah & 30 Parah index with exact voweled Arabic names (tashkeel),
 * English transliterations, meanings, Makki/Madani flags, verse counts, and Ruku counts.
 *
 * Bundled offline PDF:
 *   - app/src/main/assets/quran.pdf  (578 pages, complete 16-line Maktaba-tul-Madina /
 *     Dawateislami Quran: all 30 Paras with ornate green cover pages + all 114 Surahs)
 *   - Total Rukus verified: 558 across both 30 Paras and 114 Surahs.
 *   - Total Verses verified: 6,236.
 *   - Every Surah startPage & Para startPage verified directly against quran.pdf headers.
 */

data class SurahInfo(
    val number: Int,
    val arabic: String,
    val englishName: String,
    val meaning: String,
    val verses: Int,
    val ruku: Int,
    val madani: Boolean, // false = Makki
    val startPage: Int,  // 1-based page inside assetName
    val assetName: String = QuranIndex.FULL_QURAN_PDF,
)

data class ParaInfo(
    val number: Int,
    val arabic: String,
    val ruku: Int,       // 0 = hidden in UI
    val startPage: Int,  // 1-based page inside assetName
    val assetName: String = QuranIndex.FULL_QURAN_PDF,
)

object QuranIndex {
    const val FULL_QURAN_PDF = "quran.pdf"
    const val FULL_QURAN_PAGES = 578
    const val PAGE_OFFSET = 0

    fun pdfIndex(page: Int): Int = (page - 1 + PAGE_OFFSET).coerceAtLeast(0)

    val surahs: List<SurahInfo> = buildSurahsPartOne() + buildSurahsPartTwo()

    val paras: List<ParaInfo> = buildParas()

    private fun buildSurahsPartOne(): List<SurahInfo> = listOf(
        SurahInfo(1, "الْفَاتِحَة", "Al-Fatihah", "The Opening", 7, 1, false, 2),
        SurahInfo(2, "الْبَقَرَة", "Al-Baqarah", "The Cow", 286, 40, true, 3),
        SurahInfo(3, "آلِ عِمْرَانَ", "Ali-Imran", "The Family of Imran", 200, 20, true, 48),
        SurahInfo(4, "النِّسَاء", "An-Nisa", "The Women", 176, 24, true, 73),
        SurahInfo(5, "الْمَائِدَة", "Al-Ma'idah", "The Table Spread", 120, 16, true, 102),
        SurahInfo(6, "الْأَنْعَام", "Al-An'am", "The Cattle", 165, 20, false, 122),
        SurahInfo(7, "الْأَعْرَاف", "Al-A'raf", "The Heights", 206, 24, false, 144),
        SurahInfo(8, "الْأَنْفَال", "Al-Anfal", "The Spoils of War", 75, 10, true, 168),
        SurahInfo(9, "التَّوْبَة", "At-Tawbah", "The Repentance", 129, 16, true, 178),
        SurahInfo(10, "يُونُس", "Yunus", "Jonah", 109, 11, false, 198),
        SurahInfo(11, "هُود", "Hud", "Hud", 123, 10, false, 210),
        SurahInfo(12, "يُوسُف", "Yusuf", "Joseph", 111, 12, false, 224),
        SurahInfo(13, "الرَّعْد", "Ar-Ra'd", "The Thunder", 43, 6, true, 237),
        SurahInfo(14, "إِبْرَاهِيم", "Ibrahim", "Abraham", 52, 7, false, 243),
        SurahInfo(15, "الْحِجْر", "Al-Hijr", "The Rocky Tract", 99, 6, false, 248),
        SurahInfo(16, "النَّحْل", "An-Nahl", "The Bee", 128, 16, false, 254),
        SurahInfo(17, "الْإِسْرَاء", "Al-Isra", "The Night Journey", 111, 12, false, 269),
        SurahInfo(18, "الْكَهْف", "Al-Kahf", "The Cave", 110, 12, false, 279),
        SurahInfo(19, "مَرْيَم", "Maryam", "Mary", 98, 6, false, 291),
        SurahInfo(20, "طه", "Ta-Ha", "Ta-Ha", 135, 8, false, 297),
        SurahInfo(21, "الْأَنْبِيَاء", "Al-Anbiya", "The Prophets", 112, 7, false, 307),
        SurahInfo(22, "الْحَجّ", "Al-Hajj", "The Pilgrimage", 78, 10, true, 316),
        SurahInfo(23, "الْمُؤْمِنُون", "Al-Mu'minun", "The Believers", 118, 6, false, 326),
        SurahInfo(24, "النُّور", "An-Nur", "The Light", 64, 9, true, 333),
        SurahInfo(25, "الْفُرْقَان", "Al-Furqan", "The Criterion", 77, 6, false, 342),
        SurahInfo(26, "الشُّعَرَاء", "Ash-Shu'ara", "The Poets", 227, 11, false, 349),
        SurahInfo(27, "النَّمْل", "An-Naml", "The Ant", 93, 7, false, 358),
        SurahInfo(28, "الْقَصَص", "Al-Qasas", "The Stories", 88, 9, false, 367),
        SurahInfo(29, "الْعَنْكَبُوت", "Al-Ankabut", "The Spider", 69, 7, false, 377),
        SurahInfo(30, "الرُّوم", "Ar-Rum", "The Romans", 60, 6, false, 385),
        SurahInfo(31, "لُقْمَان", "Luqman", "Luqman", 34, 4, false, 391),
        SurahInfo(32, "السَّجْدَة", "As-Sajdah", "The Prostration", 30, 3, false, 394),
        SurahInfo(33, "الْأَحْزَاب", "Al-Ahzab", "The Confederates", 73, 9, true, 397),
        SurahInfo(34, "سَبَأ", "Saba", "Sheba", 54, 6, false, 407),
        SurahInfo(35, "فَاطِر", "Fatir", "The Originator", 45, 5, false, 413),
        SurahInfo(36, "يس", "Ya-Sin", "Ya-Sin", 83, 5, false, 418),
        SurahInfo(37, "الصَّافَّات", "As-Saffat", "Those Ranged in Ranks", 182, 5, false, 424),
        SurahInfo(38, "ص", "Sad", "Sad", 88, 5, false, 431),
        SurahInfo(39, "الزُّمَر", "Az-Zumar", "The Groups", 75, 8, false, 435),
        SurahInfo(40, "غَافِر", "Ghafir", "The Forgiver", 85, 9, false, 444),
        SurahInfo(41, "فُصِّلَتْ", "Fussilat", "Explained in Detail", 54, 6, false, 453),
        SurahInfo(42, "الشُّورَى", "Ash-Shura", "The Consultation", 53, 5, false, 459),
        SurahInfo(43, "الزُّخْرُف", "Az-Zukhruf", "The Gold Adornments", 89, 7, false, 465),
        SurahInfo(44, "الدُّخَان", "Ad-Dukhan", "The Smoke", 59, 3, false, 471),
        SurahInfo(45, "الْجَاثِيَة", "Al-Jathiyah", "The Kneeling", 37, 4, false, 473),
        SurahInfo(46, "الْأَحْقَاف", "Al-Ahqaf", "The Sand Dunes", 35, 4, false, 478),
        SurahInfo(47, "مُحَمَّد", "Muhammad", "Muhammad", 38, 4, true, 482),
        SurahInfo(48, "الْفَتْح", "Al-Fath", "The Victory", 29, 4, true, 486),
        SurahInfo(49, "الْحُجُرَات", "Al-Hujurat", "The Rooms", 18, 2, true, 489),
        SurahInfo(50, "ق", "Qaf", "Qaf", 45, 3, false, 492),
        SurahInfo(51, "الذَّارِيَات", "Adh-Dhariyat", "The Winnowing Winds", 60, 3, false, 494),
        SurahInfo(52, "الطُّور", "At-Tur", "The Mount", 49, 2, false, 498),
        SurahInfo(53, "النَّجْم", "An-Najm", "The Star", 62, 3, false, 500),
        SurahInfo(54, "الْقَمَر", "Al-Qamar", "The Moon", 55, 3, false, 502),
        SurahInfo(55, "الرَّحْمٰن", "Ar-Rahman", "The Most Merciful", 78, 3, true, 505),
        SurahInfo(56, "الْوَاقِعَة", "Al-Waqi'ah", "The Inevitable Event", 96, 3, false, 508),
        SurahInfo(57, "الْحَدِيد", "Al-Hadid", "The Iron", 29, 4, true, 511),
    )

    private fun buildSurahsPartTwo(): List<SurahInfo> = listOf(
        SurahInfo(58, "الْمُجَادَلَة", "Al-Mujadilah", "The Pleading Woman", 22, 3, true, 516),
        SurahInfo(59, "الْحَشْر", "Al-Hashr", "The Gathering", 24, 3, true, 519),
        SurahInfo(60, "الْمُمْتَحَنَة", "Al-Mumtahanah", "The Woman to Be Examined", 13, 2, true, 523),
        SurahInfo(61, "الصَّفّ", "As-Saff", "The Ranks", 14, 2, true, 525),
        SurahInfo(62, "الْجُمُعَة", "Al-Jumu'ah", "Friday", 11, 2, true, 527),
        SurahInfo(63, "الْمُنَافِقُون", "Al-Munafiqun", "The Hypocrites", 11, 2, true, 528),
        SurahInfo(64, "التَّغَابُن", "At-Taghabun", "Mutual Loss and Gain", 18, 2, true, 530),
        SurahInfo(65, "الطَّلَاق", "At-Talaq", "Divorce", 12, 2, true, 532),
        SurahInfo(66, "التَّحْرِيم", "At-Tahrim", "The Prohibition", 12, 2, true, 534),
        SurahInfo(67, "الْمُلْك", "Al-Mulk", "The Sovereignty", 30, 2, false, 537),
        SurahInfo(68, "الْقَلَم", "Al-Qalam", "The Pen", 52, 2, false, 539),
        SurahInfo(69, "الْحَاقَّة", "Al-Haqqah", "The Inevitable Reality", 52, 2, false, 541),
        SurahInfo(70, "الْمَعَارِج", "Al-Ma'arij", "The Ascending Stairways", 44, 2, false, 543),
        SurahInfo(71, "نُوح", "Nuh", "Noah", 28, 2, false, 545),
        SurahInfo(72, "الْجِنّ", "Al-Jinn", "The Jinn", 28, 2, false, 547),
        SurahInfo(73, "الْمُزَّمِّل", "Al-Muzzammil", "The Enshrouded One", 20, 2, false, 549),
        SurahInfo(74, "الْمُدَّثِّر", "Al-Muddaththir", "The Cloaked One", 56, 2, false, 550),
        SurahInfo(75, "الْقِيَامَة", "Al-Qiyamah", "The Resurrection", 40, 2, false, 552),
        SurahInfo(76, "الْإِنْسَان", "Al-Insan", "The Human", 31, 2, true, 553),
        SurahInfo(77, "الْمُرْسَلَات", "Al-Mursalat", "Those Sent Forth", 50, 2, false, 555),
        SurahInfo(78, "النَّبَأ", "An-Naba", "The Great News", 40, 2, false, 558),
        SurahInfo(79, "النَّازِعَات", "An-Nazi'at", "Those Who Pull Out", 46, 2, false, 559),
        SurahInfo(80, "عَبَسَ", "Abasa", "He Frowned", 42, 1, false, 560),
        SurahInfo(81, "التَّكْوِير", "At-Takwir", "The Folding Up", 29, 1, false, 562),
        SurahInfo(82, "الْإِنْفِطَار", "Al-Infitar", "The Cleaving", 19, 1, false, 562),
        SurahInfo(83, "الْمُطَفِّفِين", "Al-Mutaffifin", "Those Who Give Less", 36, 1, false, 563),
        SurahInfo(84, "الْإِنْشِقَاق", "Al-Inshiqaq", "The Splitting Open", 25, 1, false, 564),
        SurahInfo(85, "الْبُرُوج", "Al-Buruj", "The Constellations", 22, 1, false, 565),
        SurahInfo(86, "الطَّارِق", "At-Tariq", "The Nightcomer", 17, 1, false, 566),
        SurahInfo(87, "الْأَعْلَى", "Al-A'la", "The Most High", 19, 1, false, 567),
        SurahInfo(88, "الْغَاشِيَة", "Al-Ghashiyah", "The Overwhelming Event", 26, 1, false, 567),
        SurahInfo(89, "الْفَجْر", "Al-Fajr", "The Dawn", 30, 1, false, 568),
        SurahInfo(90, "الْبَلَد", "Al-Balad", "The City", 20, 1, false, 569),
        SurahInfo(91, "الشَّمْس", "Ash-Shams", "The Sun", 15, 1, false, 570),
        SurahInfo(92, "اللَّيْل", "Al-Layl", "The Night", 21, 1, false, 570),
        SurahInfo(93, "الضُّحَى", "Ad-Duha", "The Morning Brightness", 11, 1, false, 571),
        SurahInfo(94, "الشَّرْح", "Ash-Sharh", "The Relief", 8, 1, false, 571),
        SurahInfo(95, "التِّين", "At-Tin", "The Fig", 8, 1, false, 572),
        SurahInfo(96, "الْعَلَق", "Al-Alaq", "The Clinging Clot", 19, 1, false, 572),
        SurahInfo(97, "الْقَدْر", "Al-Qadr", "The Decree", 5, 1, false, 573),
        SurahInfo(98, "الْبَيِّنَة", "Al-Bayyinah", "The Clear Proof", 8, 1, true, 573),
        SurahInfo(99, "الزَّلْزَلَة", "Az-Zalzalah", "The Earthquake", 8, 1, true, 574),
        SurahInfo(100, "الْعَادِيَات", "Al-Adiyat", "The Charging Horses", 11, 1, false, 574),
        SurahInfo(101, "الْقَارِعَة", "Al-Qari'ah", "The Striking Calamity", 11, 1, false, 574),
        SurahInfo(102, "التَّكَاثُر", "At-Takathur", "Competition in Worldly Increase", 8, 1, false, 575),
        SurahInfo(103, "الْعَصْر", "Al-Asr", "Time", 3, 1, false, 575),
        SurahInfo(104, "الْهُمَزَة", "Al-Humazah", "The Slanderer", 9, 1, false, 575),
        SurahInfo(105, "الْفِيل", "Al-Fil", "The Elephant", 5, 1, false, 576),
        SurahInfo(106, "قُرَيْش", "Quraysh", "Quraysh", 4, 1, false, 576),
        SurahInfo(107, "الْمَاعُون", "Al-Ma'un", "Small Kindnesses", 7, 1, false, 576),
        SurahInfo(108, "الْكَوْثَر", "Al-Kawthar", "Abundance", 3, 1, false, 577),
        SurahInfo(109, "الْكَافِرُون", "Al-Kafirun", "The Disbelievers", 6, 1, false, 577),
        SurahInfo(110, "النَّصْر", "An-Nasr", "The Divine Help", 3, 1, true, 577),
        SurahInfo(111, "الْمَسَد", "Al-Masad", "The Palm Fibre", 5, 1, false, 577),
        SurahInfo(112, "الْإِخْلَاص", "Al-Ikhlas", "Sincerity", 4, 1, false, 578),
        SurahInfo(113, "الْفَلَق", "Al-Falaq", "The Daybreak", 5, 1, false, 578),
        SurahInfo(114, "النَّاس", "An-Nas", "Mankind", 6, 1, false, 578),
    )

    private fun buildParas(): List<ParaInfo> = listOf(
        ParaInfo(1, "الٓمّٓ", 17, 1),
        ParaInfo(2, "سَيَقُولُ", 16, 21),
        ParaInfo(3, "تِلْكَ الرُّسُلُ", 17, 40),
        ParaInfo(4, "لَنْ تَنَالُوا", 14, 59),
        ParaInfo(5, "وَالْمُحْصَنٰتُ", 17, 78),
        ParaInfo(6, "لَا يُحِبُّ اللّٰهُ", 14, 97),
        ParaInfo(7, "وَاِذَا سَمِعُوْا", 19, 116),
        ParaInfo(8, "وَلَوْ اَنَّنَا", 17, 135),
        ParaInfo(9, "قَالَ الْمَلَاُ", 18, 154),
        ParaInfo(10, "وَاعْلَمُوْا", 17, 173),
        ParaInfo(11, "يَعْتَذِرُوْنَ", 16, 192),
        ParaInfo(12, "وَمَا مِنْ دَآبَّةٍ", 16, 211),
        ParaInfo(13, "وَمَآ اُبَرِّئُ", 19, 230),
        ParaInfo(14, "رُبَمَا", 22, 249),
        ParaInfo(15, "سُبْحٰنَ الَّذِيْ", 21, 268),
        ParaInfo(16, "قَالَ اَلَمْ", 17, 287),
        ParaInfo(17, "اِقْتَرَبَ", 17, 306),
        ParaInfo(18, "قَدْ اَفْلَحَ", 17, 325),
        ParaInfo(19, "وَقَالَ الَّذِيْنَ", 19, 344),
        ParaInfo(20, "اَمَّنْ خَلَقَ", 16, 363),
        ParaInfo(21, "اُتْلُ مَآ اُوْحِيَ", 19, 382),
        ParaInfo(22, "وَمَنْ يَّقْنُتْ", 18, 401),
        ParaInfo(23, "وَمَا لِيَ", 17, 420),
        ParaInfo(24, "فَمَنْ اَظْلَمُ", 19, 439),
        ParaInfo(25, "اِلَيْهِ يُرَدُّ", 20, 458),
        ParaInfo(26, "حٰمٓ", 18, 477),
        ParaInfo(27, "قَالَ فَمَا خَطْبُكُمْ", 20, 496),
        ParaInfo(28, "قَدْ سَمِعَ اللّٰهُ", 20, 515),
        ParaInfo(29, "تَبٰرَكَ الَّذِيْ", 22, 536),
        ParaInfo(30, "عَمَّ", 39, 557),
    )
}
