package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Section grouping for the authentic Hadith book pages from reference:
 * - HISSA_1: 40 Ahadees (Safha 7, 8, 9)
 * - HISSA_2: Ahadees (Safha 10 to 23)
 * - AQSAM: Aqsam-e-Hadees aur Deeni Maloomat (Safha 24, 25, 26)
 */
enum class HadithSection(
    val id: String,
    val titleUrdu: String,
    val titleEn: String,
    val hint: String,
    val pageRange: IntRange,
) {
    HISSA_1(
        id = "h1",
        titleUrdu = "حصہ اول",
        titleEn = "Hissa 1 — 40 Ahadees",
        hint = "Is hissa mein pehle 40 ahadees ki fehrist aur unka Arabi matn / Urdu mafhoom diya gaya hai.",
        pageRange = 7..9,
    ),
    HISSA_2(
        id = "h2",
        titleUrdu = "حصہ دوم",
        titleEn = "Hissa 2 — Ahadees",
        hint = "Is hissa ke tamam mutaliqa safhat shamil hain. Arabi hadees aur kitab mein diya gaya Urdu tarjuma asal scan se parhein.",
        pageRange = 10..23,
    ),
    AQSAM(
        id = "aqsam",
        titleUrdu = "اقسامِ حدیث",
        titleEn = "Aqsam-e-Hadees",
        hint = "Hadees ki taqseemat, istilahat, kutub-e-hadees aur unki mukhtasar tashreeh.",
        pageRange = 24..26,
    );

    companion object {
        fun forPage(pageNumber: Int): HadithSection {
            return entries.firstOrNull { pageNumber in it.pageRange } ?: HISSA_1
        }
    }
}

data class HadithPage(
    val pageNumber: Int,
    val section: HadithSection,
    val titleUrdu: String = "کتاب کا صفحہ $pageNumber",
    val titleEn: String = "Kitab ka Safha $pageNumber",
    val assetFilename: String = String.format("hadith/hadith_page_%02d.webp", pageNumber),
)

object HadithCollection {
    val allPages: List<HadithPage> = (7..26).map { pageNum ->
        HadithPage(
            pageNumber = pageNum,
            section = HadithSection.forPage(pageNum),
        )
    }

    val hissa1Pages: List<HadithPage> = allPages.filter { it.section == HadithSection.HISSA_1 }
    val hissa2Pages: List<HadithPage> = allPages.filter { it.section == HadithSection.HISSA_2 }
    val aqsamPages: List<HadithPage> = allPages.filter { it.section == HadithSection.AQSAM }

    fun pagesForSection(section: HadithSection): List<HadithPage> = when (section) {
        HadithSection.HISSA_1 -> hissa1Pages
        HadithSection.HISSA_2 -> hissa2Pages
        HadithSection.AQSAM -> aqsamPages
    }

    fun getPage(pageNumber: Int): HadithPage? = allPages.firstOrNull { it.pageNumber == pageNumber }
}

/**
 * Thread-safe memory-cached Bitmap loader for Hadith pages from assets.
 */
object HadithPageLoader {
    private val memoryCache = object : android.util.LruCache<String, Bitmap>(8) {
        override fun sizeOf(key: String, bitmap: Bitmap): Int {
            return bitmap.byteCount / 1024
        }
    }

    suspend fun loadBitmap(context: Context, pageNumber: Int, maxDimension: Int = 1800): Bitmap? =
        withContext(Dispatchers.IO) {
            val assetPath = String.format("hadith/hadith_page_%02d.webp", pageNumber)
            val cacheKey = "$assetPath@$maxDimension"

            synchronized(memoryCache) {
                memoryCache.get(cacheKey)?.let {
                    if (!it.isRecycled) return@withContext it
                }
            }

            runCatching {
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.assets.open(assetPath).use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOpts)
                }

                var sampleSize = 1
                val maxSrc = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
                while (maxSrc / sampleSize > maxDimension * 1.5) {
                    sampleSize *= 2
                }

                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.RGB_565 // Memory-efficient for crisp document scans
                }

                val decoded = context.assets.open(assetPath).use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: return@runCatching null

                synchronized(memoryCache) {
                    memoryCache.put(cacheKey, decoded)
                }
                decoded
            }.getOrNull()
        }

    suspend fun loadImageBitmap(context: Context, pageNumber: Int, maxDimension: Int = 1800): ImageBitmap? {
        return loadBitmap(context, pageNumber, maxDimension)?.asImageBitmap()
    }
}
