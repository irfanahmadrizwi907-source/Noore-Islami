package com.example.data

enum class AqsamCategory(val id: String, val titleUrdu: String, val shortTitle: String) {
    ALL("all", "تمام اصطلاحات", "All"),
    AUTHENTICITY("authenticity", "۱۔ صحت و قبولیت کے اعتبار سے", "صحت و قبولیت"),
    NARRATORS("narrators", "۲۔ راویوں کی تعداد کے اعتبار سے", "تعدادِ راوی"),
    ATTRIBUTION("attribution", "۳۔ نسبت کے اعتبار سے", "نسبت"),
    CHAIN("chain", "۴۔ سند کے اتصال و انقطاع کے اعتبار سے", "اتصال و انقطاع"),
    OTHER("other", "۵۔ دیگر اہم اصطلاحات", "دیگر اصطلاحات"),
}

data class AqsamHadeesItem(
    val id: String,
    val number: Int,
    val category: AqsamCategory,
    val title: String,
    val definition: String,
)

object AqsamHadeesCollection {
    const val EXPLANATION_NOTE: String =
        "حدیث کی یہ تقسیمات معروف علمی اصطلاحات ہیں اور مختلف اعتبارات سے کی جاتی ہیں۔ اس لیے ایک ہی حدیث ایک سے زیادہ قسموں میں آسکتی ہے۔ ہر روایت کی صحت کا فیصلہ سند، متن اور اصولِ حدیث کی تحقیق سے ہوتا ہے۔"

    const val CAUTION_NOTE: String =
        "یہ صفحہ بنیادی تعارف کے لیے ہے، فتویٰ یا کسی مخصوص روایت کی تخریج نہیں۔ کسی حدیث کو صحیح، ضعیف یا موضوع قرار دینے سے پہلے مستند کتبِ حدیث اور اہلِ علم کی تحقیق کی طرف رجوع کیا جائے۔"

    val items: List<AqsamHadeesItem> = listOf(
        AqsamHadeesItem(id = "aqsam_1", number = 1, category = AqsamCategory.AUTHENTICITY, title = "حدیثِ صحیح", definition = "وہ حدیث جس کی سند متصل ہو، راوی عادل اور مضبوط حافظے والے ہوں، اور روایت شذوذ اور مؤثر پوشیدہ علت سے محفوظ ہو۔"),
        AqsamHadeesItem(id = "aqsam_2", number = 2, category = AqsamCategory.AUTHENTICITY, title = "حدیثِ حسن", definition = "وہ مقبول حدیث جس کی سند متصل ہو اور راوی قابلِ اعتماد ہوں، البتہ کسی راوی کا ضبط صحیح حدیث کے راوی کے مقابلے میں کچھ کم ہو، اور روایت شذوذ و مؤثر علت سے محفوظ ہو۔"),
        AqsamHadeesItem(id = "aqsam_3", number = 3, category = AqsamCategory.AUTHENTICITY, title = "حدیثِ ضعیف", definition = "وہ روایت جس میں صحیح یا حسن حدیث کی ایک یا زیادہ شرائط پوری نہ ہوں۔ ضعف کے درجات مختلف ہیں؛ ہر ضعیف روایت موضوع یا من گھڑت نہیں ہوتی۔"),
        AqsamHadeesItem(id = "aqsam_4", number = 4, category = AqsamCategory.AUTHENTICITY, title = "حدیثِ موضوع", definition = "وہ من گھڑت روایت جسے جھوٹ کے ساتھ رسول اللہ ﷺ کی طرف منسوب کیا گیا ہو۔ اسے حدیثِ نبوی سمجھ کر بیان نہیں کرنا چاہیے؛ ذکر کرتے وقت موضوع ہونے کی وضاحت ضروری ہے۔"),
        AqsamHadeesItem(id = "aqsam_5", number = 5, category = AqsamCategory.NARRATORS, title = "حدیثِ متواتر", definition = "وہ روایت جسے ہر طبقے میں اتنی بڑی جماعت نقل کرے کہ عادتاً ان سب کا جھوٹ پر متفق ہونا ناممکن سمجھا جائے، اور خبر کسی محسوس امر پر مبنی ہو۔"),
        AqsamHadeesItem(id = "aqsam_6", number = 6, category = AqsamCategory.NARRATORS, title = "حدیثِ آحاد", definition = "وہ روایت جو تواتر کی حد تک نہ پہنچے۔ اس کی معروف قسمیں مشہور، عزیز اور غریب ہیں۔"),
        AqsamHadeesItem(id = "aqsam_7", number = 7, category = AqsamCategory.NARRATORS, title = "حدیثِ مشہور", definition = "اصطلاحِ محدثین میں وہ خبرِ آحاد جسے سند کے طبقات میں کم از کم تین راوی نقل کریں، مگر وہ متواتر نہ ہو۔ دوسرے علوم میں اس لفظ کا استعمال مختلف ہوسکتا ہے۔"),
        AqsamHadeesItem(id = "aqsam_8", number = 8, category = AqsamCategory.NARRATORS, title = "حدیثِ عزیز", definition = "وہ روایت جس کے کسی طبقے میں راویوں کی تعداد دو سے کم نہ ہو۔"),
        AqsamHadeesItem(id = "aqsam_9", number = 9, category = AqsamCategory.NARRATORS, title = "حدیثِ غریب", definition = "وہ روایت جس کی سند کے کسی طبقے میں کسی مقام پر صرف ایک راوی منفرد ہو۔ غریب ہونا بذاتِ خود صحیح یا ضعیف ہونے کا فیصلہ نہیں کرتا۔"),
        AqsamHadeesItem(id = "aqsam_10", number = 10, category = AqsamCategory.ATTRIBUTION, title = "حدیثِ مرفوع", definition = "وہ روایت جس میں قول، فعل، تقریر یا وصف رسول اللہ ﷺ کی طرف منسوب ہو، خواہ سند متصل ہو یا منقطع۔"),
        AqsamHadeesItem(id = "aqsam_11", number = 11, category = AqsamCategory.ATTRIBUTION, title = "حدیثِ موقوف", definition = "وہ روایت جو کسی صحابی رضی اللہ عنہ کے قول یا فعل پر ختم ہو اور صراحتاً نبی کریم ﷺ کی طرف منسوب نہ ہو۔"),
        AqsamHadeesItem(id = "aqsam_12", number = 12, category = AqsamCategory.ATTRIBUTION, title = "حدیثِ مقطوع", definition = "وہ روایت جو تابعی یا اس کے بعد کے کسی بزرگ کے قول یا فعل پر ختم ہو۔ اسے موقوف سے الگ سمجھا جاتا ہے۔"),
        AqsamHadeesItem(id = "aqsam_13", number = 13, category = AqsamCategory.CHAIN, title = "حدیثِ متصل", definition = "وہ روایت جس کی سند شروع سے آخر تک متصل ہو اور ہر راوی نے اپنے اوپر والے راوی سے روایت حاصل کی ہو۔"),
        AqsamHadeesItem(id = "aqsam_14", number = 14, category = AqsamCategory.CHAIN, title = "حدیثِ مسند", definition = "وہ روایت جس کی سند متصل ہو اور اسے رسول اللہ ﷺ تک پہنچایا گیا ہو۔ اس اصطلاح کی بعض تفصیلات میں محدثین کے ہاں اختلافِ استعمال پایا جاتا ہے۔"),
        AqsamHadeesItem(id = "aqsam_15", number = 15, category = AqsamCategory.CHAIN, title = "حدیثِ مرسل", definition = "مشہور اصطلاح میں تابعی براہِ راست رسول اللہ ﷺ سے روایت کرے اور درمیان کے صحابی کا ذکر نہ کرے۔"),
        AqsamHadeesItem(id = "aqsam_16", number = 16, category = AqsamCategory.CHAIN, title = "حدیثِ منقطع", definition = "وہ روایت جس کی سند میں کسی مقام پر راوی ساقط ہو، مگر وہ معضل یا مرسل کی مخصوص صورت نہ ہو۔"),
        AqsamHadeesItem(id = "aqsam_17", number = 17, category = AqsamCategory.CHAIN, title = "حدیثِ معضل", definition = "وہ روایت جس کی سند سے مسلسل دو یا دو سے زیادہ راوی ساقط ہوں۔"),
        AqsamHadeesItem(id = "aqsam_18", number = 18, category = AqsamCategory.CHAIN, title = "حدیثِ معلّق", definition = "وہ روایت جس کی سند کے آغاز سے ایک یا زیادہ راوی حذف کردیے گئے ہوں۔"),
        AqsamHadeesItem(id = "aqsam_19", number = 19, category = AqsamCategory.CHAIN, title = "حدیثِ مدلّس", definition = "وہ روایت جس کی سند یا بیان میں تدلیس پائی جائے؛ مثلاً راوی اپنے ایسے شیخ سے روایت کرے جس سے سماع واضح نہ ہو، مگر اندازِ بیان سے سماع کا گمان ہو۔ تدلیس کی متعدد صورتیں ہیں۔"),
        AqsamHadeesItem(id = "aqsam_20", number = 20, category = AqsamCategory.OTHER, title = "حدیثِ قدسی", definition = "وہ روایت جس میں رسول اللہ ﷺ اللہ تعالیٰ کی طرف کوئی بات منسوب کرکے بیان فرمائیں۔ حدیثِ قدسی قرآنِ مجید نہیں؛ دونوں کے احکام و خصوصیات الگ ہیں۔"),
        AqsamHadeesItem(id = "aqsam_21", number = 21, category = AqsamCategory.OTHER, title = "حدیثِ معلّل", definition = "وہ روایت جس میں بظاہر صحت کی شرائط موجود ہوں، لیکن گہری تحقیق سے کوئی پوشیدہ مؤثر علت معلوم ہوجائے۔"),
        AqsamHadeesItem(id = "aqsam_22", number = 22, category = AqsamCategory.OTHER, title = "حدیثِ شاذ", definition = "ثقہ راوی کی ایسی روایت جو اس سے زیادہ مضبوط راویوں کی روایت کے خلاف ہو۔"),
        AqsamHadeesItem(id = "aqsam_23", number = 23, category = AqsamCategory.OTHER, title = "حدیثِ محفوظ", definition = "وہ روایت جو شاذ روایت کے مقابلے میں زیادہ مضبوط اور راجح راویوں سے ثابت ہو۔"),
        AqsamHadeesItem(id = "aqsam_24", number = 24, category = AqsamCategory.OTHER, title = "حدیثِ منکر", definition = "عام اصطلاح میں ضعیف راوی کی ایسی روایت جو ثقہ راویوں کی روایت کے خلاف ہو۔ اس اصطلاح کی تعریف میں محدثین کے ہاں کچھ فرق ملتا ہے۔"),
        AqsamHadeesItem(id = "aqsam_25", number = 25, category = AqsamCategory.OTHER, title = "حدیثِ متروک", definition = "وہ روایت جس کا راوی سخت ضعف کا شکار ہو، مثلاً اس پر جھوٹ کی تہمت ہو یا اس کی روایت انتہائی ناقابلِ اعتماد سمجھی گئی ہو۔"),
    )

    fun search(query: String, category: AqsamCategory = AqsamCategory.ALL): List<AqsamHadeesItem> {
        val q = query.trim().lowercase()
        return items.filter { item ->
            val matchesCat = category == AqsamCategory.ALL || item.category == category
            val matchesQuery = q.isEmpty() ||
                item.number.toString() == q ||
                item.title.contains(q, ignoreCase = true) ||
                item.definition.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }
}
