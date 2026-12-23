package com.example.data

enum class Hissa2Category(val titleUrdu: String, val subtitleEng: String) {
    ALL("تمام ابواب", "All Chapters"),
    SUNNAT("باب 1: سنتیں و آداب", "Sunnah & Etiquette"),
    DUAS("باب 2: مسنون دعائیں", "Masnoon Duas"),
    ISLAHI("باب 3: اصلاحی تعلیمات", "Moral Reformation"),
    ADVICE("روزانہ نصیحتیں", "Daily Action Points"),
}

data class SunnatAdaabItem(
    val id: String,
    val number: Int,
    val title: String,
    val points: List<String> = emptyList(),
    val paragraph: String? = null,
)

data class MasnoonDuaItem(
    val id: String,
    val number: Int,
    val title: String,
    val arabic: String,
    val translationUrdu: String,
)

data class IslahiTaleemItem(
    val id: String,
    val number: Int,
    val title: String,
    val content: String,
)

data class DailyAdviceItem(
    val number: Int,
    val text: String,
)

object Hissa2Collection {
    val sunnatList: List<SunnatAdaabItem> = listOf(
        SunnatAdaabItem(id = "sunnat_1", number = 1, title = "سلام کرنے کے آداب", points = listOf("مسلمان آپس میں ملاقات کے وقت سلام کو عام کریں۔", "سلام میں پہل کرنا اچھی عادت ہے؛ جواب دینا بھی اسلامی حق ہے۔", "سلام کے الفاظ واضح اور محبت بھرے ہوں۔", "گھر میں داخل ہوتے وقت گھر والوں کو سلام کیا جائے، خواہ گھر خالی ہو تو بھی اللہ کا ذکر کیا جائے۔"), paragraph = null),
        SunnatAdaabItem(id = "sunnat_2", number = 2, title = "مصافحہ کرنے کے آداب", points = listOf("ملاقات کے وقت خوش دلی سے مصافحہ کیا جائے۔", "مصافحہ میں تکلف، سختی یا دوسرے کو تکلیف نہ دی جائے۔", "دل میں کینہ اور بغض رکھنے کے بجائے معافی اور خیرخواہی اختیار کی جائے۔"), paragraph = null),
        SunnatAdaabItem(id = "sunnat_3", number = 3, title = "بات چیت کے آداب", points = listOf("بات سچ، نرم اور ضرورت کے مطابق ہو۔", "کسی کی بات کاٹنے، مذاق اڑانے، غیبت اور بہتان سے بچیں۔", "بڑوں کا ادب اور چھوٹوں پر شفقت کریں۔", "غصے میں زبان کو قابو میں رکھیں اور بلا ضرورت بحث نہ کریں۔"), paragraph = null),
        SunnatAdaabItem(id = "sunnat_4", number = 4, title = "گھر میں داخل ہونے اور باہر جانے کے آداب", points = listOf("گھر میں داخل ہوتے وقت سلام اور اللہ کا ذکر کریں۔", "گھر سے نکلتے وقت دعا پڑھیں، اللہ پر بھروسا رکھیں اور گناہ کے کام سے بچیں۔", "دوسروں کے آرام، پردے اور نجی جگہ کا احترام کریں۔"), paragraph = null),
        SunnatAdaabItem(id = "sunnat_5", number = 5, title = "سننے، چلنے اور بیٹھنے کے آداب", points = listOf("کسی کی بات توجہ سے سنیں اور درمیان میں بلا ضرورت مداخلت نہ کریں۔", "راستے میں تکبر، دھکم پیل اور لوگوں کو تکلیف دینے سے بچیں۔", "مجلس میں جگہ ملے تو بیٹھیں، دوسروں کے لیے جگہ بنائیں اور کسی کو اٹھا کر خود نہ بیٹھیں۔", "مجلس سے اٹھتے وقت ذکر و دعا کا اہتمام کریں۔"), paragraph = null),
        SunnatAdaabItem(id = "sunnat_6", number = 6, title = "کھانے پینے کے آداب", points = listOf("کھانے سے پہلے ہاتھ صاف کریں اور بسم اللہ پڑھیں۔", "دائیں ہاتھ سے کھائیں اور اپنے سامنے سے کھائیں۔", "کھانے میں عیب نہ نکالیں؛ پسند ہو تو کھائیں، ناپسند ہو تو خاموشی سے چھوڑ دیں۔", "اسراف نہ کریں، کھانے کی قدر کریں اور اللہ کا شکر ادا کریں۔", "پانی بیٹھ کر، وقفے سے اور اعتدال کے ساتھ پئیں؛ برتن میں سانس نہ لیں۔", "کھانے کے بعد الحمدللہ کہیں۔"), paragraph = null),
        SunnatAdaabItem(id = "sunnat_7", number = 7, title = "پانی پینے کے آداب", points = listOf("پینے سے پہلے بسم اللہ پڑھیں۔", "آرام سے اور وقفوں کے ساتھ پانی پئیں۔", "پانی میں پھونک نہ ماریں اور برتن میں سانس نہ لیں۔", "پینے کے بعد اللہ تعالیٰ کی حمد کریں۔"), paragraph = null),
        SunnatAdaabItem(id = "sunnat_8", number = 8, title = "لباس اور صفائی کے آداب", points = listOf("لباس پاک، صاف، باوقار اور ستر ڈھانپنے والا ہو۔", "صفائی، وضو، مسواک اور جسم و ماحول کی پاکیزگی کا اہتمام کریں۔", "لباس میں تکبر، دکھاوا اور فضول خرچی سے بچیں۔"), paragraph = null),
        SunnatAdaabItem(id = "sunnat_9", number = 9, title = "مسواک کے آداب", points = emptyList(), paragraph = "مسواک منہ کی صفائی اور عبادت کے لیے تیاری کا اچھا ذریعہ ہے۔ اسے صفائی کے ساتھ استعمال کریں اور دوسروں کو تکلیف نہ پہنچائیں۔"),
        SunnatAdaabItem(id = "sunnat_10", number = 10, title = "چھینک اور جمائی کے آداب", points = listOf("چھینک آنے پر اللہ کی حمد کریں؛ سننے والا مناسب دعا دے۔", "جمائی کو حتی الامکان روکیں اور منہ ڈھانپیں۔", "مجلس میں آواز اور انداز سے دوسروں کو پریشان نہ کریں۔"), paragraph = null),
        SunnatAdaabItem(id = "sunnat_11", number = 11, title = "بیمار کی عیادت اور تعزیت", points = listOf("بیمار کی عیادت محبت، دعا اور حوصلہ دینے کے لیے کریں۔", "عیادت مختصر اور مریض کی سہولت کے مطابق ہو۔", "مصیبت زدہ کو صبر کی تلقین اور نرمی سے تسلی دیں۔", "میت کے اہلِ خانہ کے ساتھ ہمدردی کریں اور غیر ضروری سوالات سے بچیں۔"), paragraph = null),
    )

    val masnoonDuasList: List<MasnoonDuaItem> = listOf(
        MasnoonDuaItem(id = "dua_1", number = 1, title = "بیت الخلا میں داخل ہونے سے پہلے", arabic = "اللّٰهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْخُبُثِ وَالْخَبَائِثِ", translationUrdu = "ترجمہ: اے اللہ! میں ناپاک جنوں اور جنّیوں سے تیری پناہ مانگتا ہوں۔"),
        MasnoonDuaItem(id = "dua_2", number = 2, title = "بیت الخلا سے باہر آنے کے بعد", arabic = "غُفْرَانَكَ", translationUrdu = "ترجمہ: اے اللہ! میں تیری بخشش چاہتا ہوں۔"),
        MasnoonDuaItem(id = "dua_3", number = 3, title = "مسجد میں داخل ہوتے وقت", arabic = "اللّٰهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ", translationUrdu = "ترجمہ: اے اللہ! میرے لیے اپنی رحمت کے دروازے کھول دے۔"),
        MasnoonDuaItem(id = "dua_4", number = 4, title = "مسجد سے نکلتے وقت", arabic = "بِسْمِ اللّٰهِ وَالصَّلَاةُ وَالسَّلَامُ عَلَى رَسُولِ اللّٰهِ، اللّٰهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ", translationUrdu = "ترجمہ: اللہ کے نام سے، اللہ کے رسول پر درود و سلام ہو۔ اے اللہ! میں تجھ سے تیرا فضل مانگتا ہوں۔"),
        MasnoonDuaItem(id = "dua_5", number = 5, title = "کھانے سے پہلے", arabic = "بِسْمِ اللّٰهِ", translationUrdu = "ترجمہ: اللہ کے نام سے شروع کرتا ہوں۔"),
        MasnoonDuaItem(id = "dua_6", number = 6, title = "کھانے کے بعد", arabic = "الْحَمْدُ لِلّٰهِ الَّذِي أَطْعَمَنِي هَذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ", translationUrdu = "ترجمہ: تمام تعریفیں اللہ کے لیے ہیں جس نے مجھے یہ کھانا کھلایا اور میری کسی قوت و طاقت کے بغیر مجھے عطا فرمایا۔"),
        MasnoonDuaItem(id = "dua_7", number = 7, title = "چھینک آنے پر", arabic = "الْحَمْدُ لِلّٰهِ", translationUrdu = "ترجمہ: تمام تعریفیں اللہ کے لیے ہیں۔"),
        MasnoonDuaItem(id = "dua_8", number = 8, title = "چھینکنے والے کو جواب", arabic = "يَرْحَمُكَ اللّٰهُ", translationUrdu = "ترجمہ: اللہ تم پر رحم فرمائے۔"),
        MasnoonDuaItem(id = "dua_9", number = 9, title = "جواب دینے والے کے لیے دعا", arabic = "يَغْفِرُ اللّٰهُ لَنَا وَلَكُمْ", translationUrdu = "ترجمہ: اللہ ہماری اور تمہاری مغفرت فرمائے۔"),
        MasnoonDuaItem(id = "dua_10", number = 10, title = "گھر سے نکلتے وقت", arabic = "بِسْمِ اللّٰهِ، تَوَكَّلْتُ عَلَى اللّٰهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللّٰهِ", translationUrdu = "ترجمہ: اللہ کے نام سے، میں نے اللہ پر بھروسا کیا، اور گناہ سے بچنے اور نیکی کرنے کی طاقت اللہ ہی کی مدد سے ہے۔"),
        MasnoonDuaItem(id = "dua_11", number = 11, title = "سواری پر بیٹھتے وقت", arabic = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَىٰ رَبِّنَا لَمُنقَلِبُونَ", translationUrdu = "ترجمہ: پاک ہے وہ ذات جس نے اسے ہمارے قابو میں کردیا، ورنہ ہم اسے قابو میں کرنے والے نہ تھے، اور بے شک ہمیں اپنے رب ہی کی طرف لوٹنا ہے۔"),
        MasnoonDuaItem(id = "dua_12", number = 12, title = "سفر سے واپسی پر", arabic = "آيِبُونَ تَائِبُونَ عَابِدُونَ لِرَبِّنَا حَامِدُونَ", translationUrdu = "ترجمہ: ہم واپس آنے والے، توبہ کرنے والے، عبادت کرنے والے اور اپنے رب کی حمد کرنے والے ہیں۔"),
        MasnoonDuaItem(id = "dua_13", number = 13, title = "بارش کے وقت", arabic = "اللّٰهُمَّ صَيِّبًا نَافِعًا", translationUrdu = "ترجمہ: اے اللہ! اسے نفع دینے والی بارش بنا۔"),
        MasnoonDuaItem(id = "dua_14", number = 14, title = "علم میں اضافے کی دعا", arabic = "رَبِّ زِدْنِي عِلْمًا", translationUrdu = "ترجمہ: اے میرے رب! میرے علم میں اضافہ فرما۔"),
        MasnoonDuaItem(id = "dua_15", number = 15, title = "مصیبت یا پریشانی کے وقت", arabic = "إِنَّا لِلّٰهِ وَإِنَّا إِلَيْهِ رَاجِعُونَ", translationUrdu = "ترجمہ: ہم اللہ ہی کے ہیں اور اسی کی طرف لوٹ کر جانے والے ہیں۔"),
    )

    val islahiList: List<IslahiTaleemItem> = listOf(
        IslahiTaleemItem(id = "islahi_1", number = 1, title = "نماز کے فضائل", content = "نماز دین کا بنیادی فریضہ اور بندے کا اپنے رب سے تعلق مضبوط کرنے کا ذریعہ ہے۔ پانچوں نمازوں کی پابندی کریں، وضو اور طہارت درست رکھیں، نماز اطمینان سے ادا کریں اور خشوع و خضوع پیدا کرنے کی کوشش کریں۔ نماز انسان کو بے حیائی اور برے کاموں سے روکتی ہے۔ جماعت، وقت کی پابندی اور نماز کے بعد دعا و ذکر کا اہتمام کریں۔"),
        IslahiTaleemItem(id = "islahi_2", number = 2, title = "توبہ کے فضائل", content = "انسان سے غلطی ہو سکتی ہے، مگر اسے گناہ پر اصرار نہیں کرنا چاہیے۔ سچی توبہ میں گناہ چھوڑنا، دل سے ندامت، آئندہ نہ کرنے کا پختہ ارادہ اور اگر کسی بندے کا حق مارا ہو تو اسے ادا کرنا یا معافی مانگنا شامل ہے۔ اللہ تعالیٰ کی رحمت سے مایوس نہ ہوں اور نیکیوں کی طرف لوٹ آئیں۔"),
        IslahiTaleemItem(id = "islahi_3", number = 3, title = "حسنِ اخلاق", content = "اچھا اخلاق ایمان کی خوبصورتی ہے۔ سچ بولنا، وعدہ پورا کرنا، امانت ادا کرنا، نرمی سے گفتگو کرنا، غصہ ضبط کرنا اور دوسروں کی عزت کرنا حسنِ اخلاق میں شامل ہیں۔ بدزبانی، حسد، تکبر، غیبت، چغلی اور دھوکے سے بچیں۔ بہترین انسان وہ ہے جس کے اخلاق اچھے ہوں اور جس سے دوسروں کو امن ملے۔"),
        IslahiTaleemItem(id = "islahi_4", number = 4, title = "صبر اور شکر", content = "آزمائش میں صبر، نعمت پر شکر اور ہر حال میں اللہ کی طرف رجوع مؤمن کی صفات ہیں۔ مصیبت کے وقت ناشکری اور بے صبری سے بچیں۔ خوش حالی میں اللہ کی نعمتوں کو پہچانیں، حلال طریقے سے فائدہ اٹھائیں اور محتاجوں کی مدد کریں۔"),
        IslahiTaleemItem(id = "islahi_5", number = 5, title = "معافی، درگزر اور باہمی تعلقات", content = "مسلمانوں کے درمیان محبت، خیرخواہی اور اتحاد ہونا چاہیے۔ ذاتی رنجشوں کو بڑھانے کے بجائے صلح کی کوشش کریں۔ کسی کی غلطی پر مناسب انداز سے نصیحت کریں، معاف کرنے کی عادت اپنائیں اور قطع تعلقی سے بچیں۔"),
        IslahiTaleemItem(id = "islahi_6", number = 6, title = "احترامِ مسلم اور حقوق العباد", content = "کسی مسلمان کی جان، مال، عزت اور آبرو کا احترام لازم ہے۔ کسی کو زبان یا ہاتھ سے تکلیف نہ دیں۔ دھوکا، ظلم، حق تلفی، ناحق الزام اور لوگوں کا مال دبانا سخت گناہ ہیں۔ والدین، رشتہ داروں، پڑوسیوں، یتیموں، مسکینوں اور کمزوروں کے حقوق ادا کریں۔"),
        IslahiTaleemItem(id = "islahi_7", number = 7, title = "گناہوں سے بچنے کی اہمیت", content = "گناہ دل کو کمزور کرتے اور نیکی سے دور کرتے ہیں۔ نگاہ، زبان، کان، ہاتھ اور قدم سب کی حفاظت کریں۔ حرام کمائی، جھوٹ، غیبت، حسد، فحش گفتگو اور ظلم سے بچیں۔ بری صحبت سے دور رہیں اور نیک لوگوں کی مجلس اختیار کریں۔"),
        IslahiTaleemItem(id = "islahi_8", number = 8, title = "علمِ دین کی اہمیت", content = "ضروری دینی علم حاصل کرنا ہر مسلمان کے لیے نہایت اہم ہے۔ قرآنِ کریم کی تلاوت، عقائد کی درستگی، نماز و طہارت کے مسائل اور حلال و حرام کی پہچان سیکھیں۔ علم پر عمل کریں، اخلاص کے ساتھ سیکھیں اور جو بات یقینی طور پر درست معلوم ہو اسے حکمت اور نرمی سے دوسروں تک پہنچائیں۔"),
        IslahiTaleemItem(id = "islahi_9", number = 9, title = "والدین کے حقوق", content = "والدین کے ساتھ ادب، نرمی اور احسان کا معاملہ کریں۔ ان کی جائز بات مانیں، خدمت کریں، ان کے لیے دعا کریں اور ان کے سامنے سخت لہجہ اختیار نہ کریں۔ اگر اختلاف ہو تو بھی بدتمیزی نہ کریں۔ والدین کے انتقال کے بعد بھی ان کے لیے دعا، صدقہ اور جائز صلہ رحمی کا اہتمام کریں۔"),
        IslahiTaleemItem(id = "islahi_10", number = 10, title = "آخرت کی تیاری", content = "دنیا عارضی ہے اور آخرت کی زندگی اصل ہے۔ موت کو یاد رکھنا انسان کو گناہوں سے روکتا اور نیکی کی طرف متوجہ کرتا ہے۔ اپنے اعمال کا محاسبہ کریں، حقوق العباد ادا کریں، حلال روزی کمائیں، نماز و عبادت کی پابندی کریں اور اللہ تعالیٰ سے حسنِ خاتمہ کی دعا مانگیں۔"),
    )

    val dailyAdviceList: List<DailyAdviceItem> = listOf(
        DailyAdviceItem(number = 1, text = "ہر کام اللہ کی رضا اور درست نیت کے ساتھ کریں۔"),
        DailyAdviceItem(number = 2, text = "پانچوں نمازیں وقت پر ادا کریں۔"),
        DailyAdviceItem(number = 3, text = "روزانہ قرآنِ کریم کی تلاوت اور ذکر کا معمول بنائیں۔"),
        DailyAdviceItem(number = 4, text = "صبح و شام مسنون اذکار اور دعائیں پڑھیں۔"),
        DailyAdviceItem(number = 5, text = "والدین اور گھر والوں کے ساتھ حسنِ سلوک کریں۔"),
        DailyAdviceItem(number = 6, text = "حلال روزی، سچائی اور امانت داری اختیار کریں۔"),
        DailyAdviceItem(number = 7, text = "غیبت، جھوٹ، بدگمانی اور فضول گفتگو سے بچیں۔"),
        DailyAdviceItem(number = 8, text = "روزانہ اپنے اعمال کا جائزہ لیں اور غلطی پر فوراً توبہ کریں۔"),
        DailyAdviceItem(number = 9, text = "ضرورت مندوں کی مدد کریں اور کسی کو تکلیف نہ دیں۔"),
        DailyAdviceItem(number = 10, text = "اللہ تعالیٰ سے ہدایت، عافیت اور ثابت قدمی مانگتے رہیں۔"),
    )

    fun searchSunnat(query: String): List<SunnatAdaabItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return sunnatList
        return sunnatList.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.points.any { p -> p.contains(q, ignoreCase = true) } ||
                (it.paragraph?.contains(q, ignoreCase = true) == true)
        }
    }

    fun searchDuas(query: String): List<MasnoonDuaItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return masnoonDuasList
        return masnoonDuasList.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.arabic.contains(q, ignoreCase = true) ||
                it.translationUrdu.contains(q, ignoreCase = true) ||
                it.number.toString() == q
        }
    }

    fun searchIslahi(query: String): List<IslahiTaleemItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return islahiList
        return islahiList.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.content.contains(q, ignoreCase = true) ||
                it.number.toString() == q
        }
    }

    fun searchAdvice(query: String): List<DailyAdviceItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return dailyAdviceList
        return dailyAdviceList.filter {
            it.text.contains(q, ignoreCase = true) ||
                it.number.toString() == q
        }
    }
}
