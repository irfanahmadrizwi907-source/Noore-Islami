package com.example.data

data class HadithItem(
    val number: Int,
    val arabic: String,
    val translationUrdu: String,
    val reference: String,
)

object FortyHadithCollection {
    val items: List<HadithItem> = listOf(
        HadithItem(number = 1, arabic = "اِنّمَا الْاَعْمَالُ بِالنّیَّاتِ", translationUrdu = "اعمال کا دارومدار یعنی اعمال کی بنیاد نیتوں پر ھے۔", reference = "(صحیح بخاری، رقم الحدیث 01)"),
        HadithItem(number = 2, arabic = "اَلصّلٰوةُ نُوْرٌ", translationUrdu = "نماز (مومن کا) نور ھے", reference = "(مسند ابی یعلی الموصلی، رقم الحدیث 3655)"),
        HadithItem(number = 3, arabic = "اَلصّیَامُ جُنَّةٌ", translationUrdu = "روزہ ڈھال ھے", reference = "(صحیح بخاری، رقم الحدیث 1894)"),
        HadithItem(number = 4, arabic = "اِنَّ الدِّینَ یُسْرٌ", translationUrdu = "بیشک دین آسان ھے۔", reference = "(صحیح بخاری، رقم الحدیث 39)"),
        HadithItem(number = 5, arabic = "اَلدِّینُ النَّصِيحَةُ", translationUrdu = "دین خیرخواھی کا نام ھے۔", reference = "(صحیح مسلم، رقم الحدیث 55)"),
        HadithItem(number = 6, arabic = "اَلعَیْنُ حَقٌّ", translationUrdu = "نظر لگنا حق ھے۔", reference = "(صحیح بخاری، رقم الحدیث 5740)"),
        HadithItem(number = 7, arabic = "طَلَبُ العِلْمِ فَرِيْضَةٌ عَلٰی کُلِّ مُسْلِمٍ", translationUrdu = "علم دین حاصل کرنا ھر مسلمان پر فرض ھے۔", reference = "(سنن ابن ماجہ، رقم الحدیث 224)"),
        HadithItem(number = 8, arabic = "خَیْرُ الْحَدِیْثِ کِتَابُ اللّٰہِ", translationUrdu = "بہترین بات اللّٰہ تعالیٰ کی کتاب ھے", reference = "(صحیح مسلم، رقم الحدیث 867)"),
        HadithItem(number = 9, arabic = "وَ خَیْرُ الھَدْیِ ھَدْیُ مُحَمَّدٍﷺ", translationUrdu = "اور بہترین ہدایت محمدﷺ کی ہدایت ھے", reference = "(سنن ابن ماجہ، رقم الحدیث 45)"),
        HadithItem(number = 10, arabic = "اَلحَیَاءُ مِنَ الْاِیْمَانِ", translationUrdu = "حیا ایمان میں سے ھے", reference = "(صحیح بخاری، رقم الحدیث 24)"),
        HadithItem(number = 11, arabic = "اَلعَجَلَةُ مِنَ الشَّيْطَانِ", translationUrdu = "جلد بازی شیطان کا کام ھے", reference = "(جامع ترمذی، رقم الحدیث 2012)"),
        HadithItem(number = 12, arabic = "اَلبِرُّ حُسْنُ الخُلْقِ", translationUrdu = "نیکی اچھّے اخلاق کا نام ھے", reference = "(صحیح مسلم، رقم الحدیث 2553)"),
        HadithItem(number = 13, arabic = "اَلطُّھُوْرُ شَطْرُ الْاِیْمَانِ", translationUrdu = "پاکی ایمان کا حصہ ھے", reference = "(صحیح مسلم، رقم الحدیث 223)"),
        HadithItem(number = 14, arabic = "مَنْ صَمَتَ نَجَا", translationUrdu = "جو خاموش رہا اس نے نجات پائی", reference = "(جامع ترمذی، رقم الحدیث 2501)"),
        HadithItem(number = 15, arabic = "لَا تَسُبُّوْا الْاَمْوَاتَ", translationUrdu = "وفات پائے ہوئے لوگوں کی بُرائی مت کرو۔", reference = "(صحیح بخاری، رقم الحدیث 1393)"),
        HadithItem(number = 16, arabic = "لَا تَسْئَلِ النَّاسَ شَیْئاً", translationUrdu = "تم لوگوں سے کسی چیز کا سوال نہ کرو", reference = "(سن ابن ماجہ، رقم الحدیث 1837)"),
        HadithItem(number = 17, arabic = "سَمِّ اللّٰہَ وَ کُلْ بِیَمِیْنِکْ", translationUrdu = "اللّٰہ کا نام لو یعنی بسم اللہ پڑھ کر دائیں ہاتھ سے کھاؤ", reference = "(مشکوۃ المصابیح، رقم الحدیث 4159)"),
        HadithItem(number = 18, arabic = "کُلْ مِمَّا یَلِیْکَ", translationUrdu = "اپنی جانب سے کھاؤ یعنی برتن میں اپنی طرف سے کھاؤ", reference = "(مشکوۃ المصابیح، رقم الحدیث 4159)"),
        HadithItem(number = 19, arabic = "لاَ یَشْرِبَنَّ اَحَدٌ مِنْکُمْ قَائِماً", translationUrdu = "تم میں کوئی شخص کھڑے ہوکر ہرگز نہ پیئے", reference = "(صحیح بخاری، رقم الحدیث 2026)"),
        HadithItem(number = 20, arabic = "اَلسِّوَاکُ مَطْهَرَةٌ لِلْفَمِ وِ مَرْضَاةٌ لِلرِّبِّ", translationUrdu = "مسواک کرنا منہ کی صفائی اور رب کی خوشنودی کا سبب ھے", reference = "(سنن ابن ماجہ، رقم الحدیث 289)"),
        HadithItem(number = 21, arabic = "اَلسَّلامُ قَبْلَ الْکَلَامِ", translationUrdu = "سلام گفتگو سے پہلے ھے", reference = "(جامع ترمذی، رقم الحدیث 2699)"),
        HadithItem(number = 22, arabic = "اَفْشُوْا السَّلَامَ بَیْنَکُمْ", translationUrdu = "آپس میں سلام عام کرو۔", reference = "(صحیح مسلم، رقم الحدیث 54)"),
        HadithItem(number = 23, arabic = "كُلُّ مَعْرُوْفٍ صَدَقَةٌ", translationUrdu = "ھر نیک کام صدقہ ھے۔", reference = "(صحیح بخاری، رقم الحدیث 6021)"),
        HadithItem(number = 24, arabic = "اِنَّ اللّٰہَ رَفِیْقٌ یُحِبُّ الرِّفْقَ", translationUrdu = "بیشک اللّٰہ تعالیٰ مہربان ھے، مہربانی کو پسند کرتا ھے۔", reference = "(صحیح مسلم، رقم الحدیث 2593)"),
        HadithItem(number = 25, arabic = "لَا تُقْبَلُ صَلوٰةٌ بِغَيرِطُهُوْرٍ", translationUrdu = "کوئی نماز پاکی کے بغیر قبول نھیں کی جاتی۔", reference = "(صحیح مسلم، رقم الحدیث 224)"),
        HadithItem(number = 26, arabic = "اَحَبُّ الْبِلَادِ اِلیٰ اللّٰہِ مَسَاجِدُھَا", translationUrdu = "اللّٰہ کے نزدیک بہترین جگہیں مسجدیں ہیں", reference = "(صحیح مسلم، رقم الحدیث 288)"),
        HadithItem(number = 27, arabic = "اَبْغَضُ الْبِلَادِ اِلٰی اللّٰہِ اَسْوَاقُھَا", translationUrdu = "بدترین جگھیں اللّٰہ کے نزدیک بازار ھیں", reference = "(صحیح مسلم، رقم الحدیث 288)"),
        HadithItem(number = 28, arabic = "تُحْفَةُ الْمُؤْمِنِ اَلْمَوْتُ", translationUrdu = "موت مومن کا تحفہ ھے", reference = "(المستدرک للحاکم، رقم الحدیث 7900)"),
        HadithItem(number = 29, arabic = "اَنْزِلُوْا النَّاسَ مَنَازِلَھُمْ", translationUrdu = "لوگوں کو ان کے مرتبوں میں اتارو یعنی ھر ایک کا مرتبہ نگاہ میں رکھو اور حسب مرتبہ معاملہ کرو", reference = "(سنن ابی داؤد، رقم الحدیث 4842)"),
        HadithItem(number = 30, arabic = "لَا یَرْحَمُ اللّٰہُ مَنْ لَا یَرْحَمُ النَّاسَ", translationUrdu = "اللّٰہ تعالیٰ اس شخص پر مہربانی نھیں فرماتا، جو لوگوں پر مہربانی نہیں کرتا", reference = "(صحیح بخاری، رقم الحدیث 7376)"),
        HadithItem(number = 31, arabic = "لَا يَدْخُلُ الْجَنَّةَ قَاطِعٌ", translationUrdu = "قطع تعلق کرنے والا جنت میں نہیں جائے گا", reference = "(صحیح بخاری، رقم الحدیث 5984)"),
        HadithItem(number = 32, arabic = "لَا یَحِلُّ لِمُسْلِمٍ اَنْ یُرَوِّعَ مُسْلِماً", translationUrdu = "کسی مسلمان کے لئے جائز نھیں ھے کہ کسی مسلمان کو ڈرائے", reference = "(سنن ابی داؤد، رقم الحدیث 5004)"),
        HadithItem(number = 33, arabic = "لَا تَحْقِرَنَّ شَیْئاً مِّنَ الْمَعْرُوْفِ", translationUrdu = "کسی بھی نیکی کو حقیر نہ سمجھو", reference = "(سنن ابی داؤد، رقم الحدیث 4084)"),
        HadithItem(number = 34, arabic = "بَلِّغُوْا عَنِّیْ وَلَوْ آیَۃً", translationUrdu = "پہنچا دو میری طرف سے اگر چہ ایک آیت ہو یعنی جتنا علم ہو آگے دوسروں تک پہنچا دو", reference = "(جامع ترمذی، رقم الحدیث 2669)"),
        HadithItem(number = 35, arabic = "لَا اِیْمَانَ لِمَنْ لَا اَمَانَةَ لَهٗ", translationUrdu = "اس شخص کا ایمان نھیں جس میں امانت داری نہ ھو", reference = "(مسند امام احمد، رقم الحدیث 12383)"),
        HadithItem(number = 36, arabic = "وَلَا دِیْنَ لِمَنْ لَا عَھْدَ لَہٗ", translationUrdu = "اور اس شخص کا دین نھیں جسے وعدے کا پاس نھیں", reference = "(مسند امام احمد، رقم الحدیث 12383)"),
        HadithItem(number = 37, arabic = "اَلتّائِبُ مِنَ الذَّنْبِ کَمَنْ لَا ذَنْبَ لَہٗ", translationUrdu = "گناھوں سے توبہ کرنے والا اس شخص کیطرح ھے جس نے گناہ کیا ہی نہ ھو", reference = "(سنن ابن ماجہ، رقم الحدیث 4250)"),
        HadithItem(number = 38, arabic = "مَنْ لَمْ یَشْکُرِ النَّاسَ لَمْ یَشْکُرِ اللّٰہَ", translationUrdu = "جو شخص لوگوں کا شکر گزار نھیں ھوتا وہ اللّٰہ کا بھی شکر گزار نھیں ھوتا", reference = "(جامع ترمذی، رقم الحدیث 1955)"),
        HadithItem(number = 39, arabic = "زیِّنُوْا القُرْآنَ بِاَصْوَاتِکُمْ", translationUrdu = "قرآن پاک کو اپنی آوازوں سے مُزین کرو یعنی خوبصورت آواز میں اس کی تلاوت کیا کرو", reference = "(سنن ابن ماجہ، رقم الحدیث 1342)"),
        HadithItem(number = 40, arabic = "خَیْرُکُمْ مَنْ تَعَلَّمَ القُرْآنْ و عَلَّمَہٗ", translationUrdu = "تم میں بہترین وہ شخص ھے جس نے قرآن سیکھا اور اسے دوسروں کو سکھایا.", reference = "(صحیح بخاری، رقم الحدیث 5027)"),
    )

    fun search(query: String): List<HadithItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return items
        return items.filter { item ->
            item.number.toString() == q ||
                item.arabic.contains(q, ignoreCase = true) ||
                item.translationUrdu.contains(q, ignoreCase = true) ||
                item.reference.contains(q, ignoreCase = true)
        }
    }
}
