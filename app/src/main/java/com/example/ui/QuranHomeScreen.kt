package com.example.ui

/*
 * QuranHomeScreen.kt  (Noor-e-Islam)
 *
 * Premium "Recite Quran" screen matching the user's reference screenshots:
 *   Tab 1 "Quran"  : Sirat-ul-Jinan (online book link), Last Reading, Favorite, Bookmark,
 *                    Notes, Downloads (16-line Quran removed as requested)
 *   Tab 2 "Surah"  : 114 Surahs with crisp voweled Amiri Arabic names, Makki (Kaaba) /
 *                    Madani (Mosque) icons, Favorite star, Total Ruku & Total Verses pills
 *   Tab 3 "Parah"  : 30 Paras RTL 2-column grid with theme-matched floral corner flourishes,
 *                    exact voweled Amiri Arabic names, and Total Ruku badges
 *
 * Offline PDF bundled:
 *   app/src/main/assets/quran.pdf  -> Complete 30 Paras & 114 Surahs (578 pages) offline!
 */

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.NunitoFontFamily

private const val FULL_QURAN_PDF = QuranIndex.FULL_QURAN_PDF
private const val SIRAT_UL_JINAN_URL = "https://www.dawateislami.net/bookslibrary/ur/sirat-ul-jinan-jild-1"
private const val KANZUL_IMAN_URL = "https://www.dawateislami.net/bookslibrary/ur/al-quran-ul-kareem-kanzul-iman-ma-khazain-ul-irfan"

data class QuranNote(val id: Long, val page: Int, val text: String, val asset: String = FULL_QURAN_PDF)

/** Local storage for Favorites, Bookmarks, Notes, and Last Reading. */
object QuranStore {
    private fun sp(c: Context) = c.getSharedPreferences("quran_store", Context.MODE_PRIVATE)

    fun favorites(c: Context): Set<Int> =
        sp(c).getStringSet("fav", emptySet()).orEmpty().mapNotNull { it.toIntOrNull() }.toSet()

    fun toggleFavorite(c: Context, surah: Int) {
        val cur = sp(c).getStringSet("fav", emptySet()).orEmpty().toMutableSet()
        if (!cur.add(surah.toString())) cur.remove(surah.toString())
        sp(c).edit().putStringSet("fav", cur).apply()
    }

    fun bookmarks(c: Context): List<Int> =
        sp(c).getStringSet("bm", emptySet()).orEmpty().mapNotNull { it.toIntOrNull() }.sorted()

    fun addBookmark(c: Context, page: Int) {
        val cur = sp(c).getStringSet("bm", emptySet()).orEmpty().toMutableSet()
        cur.add(page.toString())
        sp(c).edit().putStringSet("bm", cur).apply()
    }

    fun removeBookmark(c: Context, page: Int) {
        val cur = sp(c).getStringSet("bm", emptySet()).orEmpty().toMutableSet()
        cur.remove(page.toString())
        sp(c).edit().putStringSet("bm", cur).apply()
    }

    fun notes(c: Context): List<QuranNote> =
        sp(c).getStringSet("notes", emptySet()).orEmpty().mapNotNull { s ->
            val p = s.split("|", limit = 3)
            if (p.size != 3) return@mapNotNull null
            val id = p[0].toLongOrNull() ?: return@mapNotNull null
            val page = p[1].toIntOrNull() ?: return@mapNotNull null
            QuranNote(id, page, p[2])
        }.sortedByDescending { it.id }

    fun addNote(c: Context, page: Int, text: String) {
        val cur = sp(c).getStringSet("notes", emptySet()).orEmpty().toMutableSet()
        cur.add("${System.currentTimeMillis()}|$page|${text.replace("\n", " ")}")
        sp(c).edit().putStringSet("notes", cur).apply()
    }

    fun deleteNote(c: Context, id: Long) {
        val cur = sp(c).getStringSet("notes", emptySet()).orEmpty().toMutableSet()
        cur.removeAll { it.startsWith("$id|") }
        sp(c).edit().putStringSet("notes", cur).apply()
    }

    fun lastAsset(c: Context): String {
        val saved = sp(c).getString("last_asset", null)
        return if (saved == FULL_QURAN_PDF) saved else FULL_QURAN_PDF
    }

    fun saveLastAsset(c: Context, asset: String) {
        sp(c).edit().putString("last_asset", asset).apply()
    }

    fun lastPage(c: Context, asset: String): Int? {
        val v = c.getSharedPreferences("quran_prefs", Context.MODE_PRIVATE).getInt("last_page_$asset", -1)
        return if (v >= 0) v else null
    }
}

private sealed interface QScreen {
    data object Home : QScreen
    data class Reader(val asset: String, val startPage: Int?, val title: String) : QScreen
    data class WebReader(val url: String, val title: String) : QScreen
    data object Bookmarks : QScreen
    data object Favorites : QScreen
    data object Notes : QScreen
}

@Composable
fun QuranHomeScreen(
    modifier: Modifier = Modifier,
    onExit: () -> Unit = {},
) {
    val context = LocalContext.current
    val palette = rememberQuranPalette()
    var screen by remember { mutableStateOf<QScreen>(QScreen.Home) }
    var showDownloadsDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = screen != QScreen.Home && screen !is QScreen.WebReader) {
        screen = QScreen.Home
    }

    fun assetExists(asset: String): Boolean =
        runCatching { context.assets.list("")?.contains(asset) == true }.getOrDefault(false)

    fun openPdf(asset: String, page: Int? = null, title: String = "Quran") {
        if (assetExists(asset)) {
            QuranStore.saveLastAsset(context, asset)
            screen = QScreen.Reader(asset, page, title)
        } else {
            val friendly = when (asset) {
                FULL_QURAN_PDF -> "Complete Quran PDF ($FULL_QURAN_PDF) abhi available nahi hai."
                else -> "$asset abhi available nahi hai."
            }
            Toast.makeText(context, friendly, Toast.LENGTH_LONG).show()
        }
    }

    fun openSiratUlJinan() {
        screen = QScreen.WebReader(SIRAT_UL_JINAN_URL, "صراط الجنان فی تفسیر القران")
    }

    fun openKanzulIman() {
        screen = QScreen.WebReader(KANZUL_IMAN_URL, "کنزالایمان مع خزائن العرفان")
    }

    if (showDownloadsDialog) {
        val fullQuranReady = assetExists(FULL_QURAN_PDF)
        AlertDialog(
            onDismissRequest = { showDownloadsDialog = false },
            containerColor = palette.cardBg,
            title = {
                Text(
                    "Quran & Tafseer Library",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LibraryStatusRow("Complete Quran (30 Paras · 114 Surahs)", if (fullQuranReady) "Ready" else null, palette)
                    LibraryStatusRow("Total Pages: ${QuranIndex.FULL_QURAN_PAGES} · 558 Rukus", if (fullQuranReady) "Offline" else null, palette)
                    LibraryStatusRow("Sirat-ul-Jinan (Online)", "Open", palette, onAction = {
                        showDownloadsDialog = false
                        openSiratUlJinan()
                    })
                    LibraryStatusRow("Kanzul Iman (Online)", "Open", palette, onAction = {
                        showDownloadsDialog = false
                        openKanzulIman()
                    })
                }
            },
            confirmButton = {
                if (fullQuranReady) {
                    Button(
                        onClick = {
                            showDownloadsDialog = false
                            openPdf(FULL_QURAN_PDF, 0, "Quran Majeed")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent,
                        ),
                    ) {
                        Text("Open Quran", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showDownloadsDialog = false }) {
                    Text("Close", color = palette.accent, fontWeight = FontWeight.Bold)
                }
            },
        )
    }

    IslamicLatticeBackground(
        modifier = modifier.fillMaxSize(),
        palette = palette,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            when (val s = screen) {
                QScreen.Home -> QuranTabs(
                    palette = palette,
                    onExit = onExit,
                    onOpenPdf = ::openPdf,
                    onOpenSirat = ::openSiratUlJinan,
                    onOpenKanzulIman = ::openKanzulIman,
                    onOpenScreen = { screen = it },
                    onOpenDownloads = { showDownloadsDialog = true },
                )

                is QScreen.Reader -> {
                    QuranTopBar(title = s.title, palette = palette) { screen = QScreen.Home }
                    QuranPdfScreen(
                        assetName = s.asset,
                        startPage = s.startPage,
                        onBookmark = { page ->
                            QuranStore.addBookmark(context, page)
                            Toast.makeText(context, "Page ${page + 1} bookmarked", Toast.LENGTH_SHORT).show()
                        },
                    )
                }

                is QScreen.WebReader -> SiratUlJinanScreen(
                    url = s.url,
                    title = s.title,
                    palette = palette,
                    onBack = { screen = QScreen.Home },
                )

                QScreen.Bookmarks -> BookmarksScreen(
                    palette = palette,
                    onBack = { screen = QScreen.Home },
                    onOpen = { page ->
                        openPdf(FULL_QURAN_PDF, page, "Page ${page + 1}")
                    },
                )

                QScreen.Favorites -> FavoritesScreen(
                    palette = palette,
                    onBack = { screen = QScreen.Home },
                    onOpen = { s ->
                        openPdf(s.assetName, QuranIndex.pdfIndex(s.startPage), s.englishName)
                    },
                )

                QScreen.Notes -> NotesScreen(
                    palette = palette,
                    onBack = { screen = QScreen.Home },
                    onOpen = { page ->
                        openPdf(FULL_QURAN_PDF, page, "Page ${page + 1}")
                    },
                )
            }
        }
    }
}

@Composable
private fun LibraryStatusRow(
    title: String,
    statusLabel: String?,
    palette: QuranPalette,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = palette.ink,
            modifier = Modifier.weight(1f),
        )
        when {
            onAction != null && statusLabel != null -> TextButton(onClick = onAction) {
                Text(
                    text = statusLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent,
                )
            }
            statusLabel != null -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = statusLabel,
                    tint = palette.readyColor,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    statusLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.readyColor,
                )
            }
            else -> Text("Not added", fontSize = 12.sp, color = palette.muted)
        }
    }
}

// ----------------------------------------------------------------------- Tabs

@Composable
private fun QuranTabs(
    palette: QuranPalette,
    onExit: () -> Unit,
    onOpenPdf: (String, Int?, String) -> Unit,
    onOpenSirat: () -> Unit,
    onOpenKanzulIman: () -> Unit,
    onOpenScreen: (QScreen) -> Unit,
    onOpenDownloads: () -> Unit,
) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }

    QuranTopBar(title = "Recite Quran", palette = palette, onBack = onExit)
    PillTabs(
        selected = tab,
        labels = listOf("Quran", "Surah", "Parah"),
        palette = palette,
        onSelect = { tab = it },
    )
    Spacer(modifier = Modifier.height(4.dp))

    when (tab) {
        0 -> QuranFeatureGrid(
            palette = palette,
            onSirat = onOpenSirat,
            onKanzulIman = onOpenKanzulIman,
            onLastReading = {
                val asset = QuranStore.lastAsset(context)
                val last = QuranStore.lastPage(context, asset)
                onOpenPdf(asset, last ?: 0, "Quran Majeed")
            },
            onFavorite = { onOpenScreen(QScreen.Favorites) },
            onBookmark = { onOpenScreen(QScreen.Bookmarks) },
            onNotes = { onOpenScreen(QScreen.Notes) },
            onDownloads = onOpenDownloads,
        )

        1 -> SurahList(
            palette = palette,
            onOpen = { s -> onOpenPdf(s.assetName, QuranIndex.pdfIndex(s.startPage), s.englishName) },
        )

        else -> ParaGrid(
            palette = palette,
            onOpen = { p -> onOpenPdf(p.assetName, QuranIndex.pdfIndex(p.startPage), "Para ${p.number}") },
        )
    }
}

private data class QuranFeatureItem(
    val tag: String,
    val label: String,
    val isUrduLabel: Boolean = false,
    val onClick: () -> Unit,
    val icon: @Composable () -> Unit,
)

@Composable
private fun QuranFeatureGrid(
    palette: QuranPalette,
    onSirat: () -> Unit,
    onKanzulIman: () -> Unit,
    onLastReading: () -> Unit,
    onFavorite: () -> Unit,
    onBookmark: () -> Unit,
    onNotes: () -> Unit,
    onDownloads: () -> Unit,
) {
    val accent = palette.accent
    val cardBg = palette.cardBg
    val border = palette.cardBorder
    val titleColor = palette.ink

    val items = listOf(
        QuranFeatureItem(
            tag = "quran_card_sirat",
            label = "صراط الجنان فی تفسیر القران",
            isUrduLabel = true,
            onClick = onSirat,
            icon = {
                Box(
                    modifier = Modifier
                        .size(width = 90.dp, height = 74.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.2.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.sirat_ul_jinan_cover),
                        contentDescription = "Sirat-ul-Jinan fi Tafsir-il-Quran cover",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            },
        ),
        QuranFeatureItem(
            tag = "quran_card_kanzul_iman",
            label = "کنزالایمان مع خزائن العرفان",
            isUrduLabel = true,
            onClick = onKanzulIman,
            icon = {
                Box(
                    modifier = Modifier
                        .size(width = 60.dp, height = 74.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.2.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.kanzul_iman_cover),
                        contentDescription = "Al-Quran-ul-Kareem Kanzul Iman ma Khazain-ul-Irfan cover",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = 1.24f
                                scaleY = 1.18f
                            },
                    )
                }
            },
        ),
        QuranFeatureItem(
            tag = "quran_card_last_reading",
            label = "Last Reading",
            onClick = onLastReading,
            icon = {
                LastReadingIcon(
                    color = accent,
                    detailColor = palette.onAccent,
                    modifier = Modifier.size(66.dp),
                )
            },
        ),
        QuranFeatureItem(
            tag = "quran_card_favorite",
            label = "Favorite",
            onClick = onFavorite,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "Favorite",
                    tint = accent,
                    modifier = Modifier.size(72.dp),
                )
            },
        ),
        QuranFeatureItem(
            tag = "quran_card_bookmark",
            label = "Bookmark",
            onClick = onBookmark,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = "Bookmark",
                    tint = accent,
                    modifier = Modifier.size(72.dp),
                )
            },
        ),
        QuranFeatureItem(
            tag = "quran_card_notes",
            label = "Notes",
            onClick = onNotes,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Assignment,
                    contentDescription = "Notes",
                    tint = accent,
                    modifier = Modifier.size(70.dp),
                )
            },
        ),
        QuranFeatureItem(
            tag = "quran_card_downloads",
            label = "Downloads",
            onClick = onDownloads,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = "Downloads",
                    tint = accent,
                    modifier = Modifier.size(70.dp),
                )
            },
        ),
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("quran_home_grid"),
    ) {
        items(items, key = { it.tag }) { item ->
            val shape = RoundedCornerShape(18.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.86f)
                    .shadow(elevation = if (palette.isDark) 0.dp else 3.dp, shape = shape, clip = false)
                    .clip(shape)
                    .background(cardBg)
                    .border(1.dp, border, shape)
                    .testTag(item.tag)
                    .clickable(onClick = item.onClick),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier.height(74.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        item.icon()
                    }
                    Spacer(Modifier.height(6.dp))
                    HorizontalDivider(
                        modifier = Modifier.width(88.dp),
                        thickness = 1.6.dp,
                        color = accent.copy(alpha = 0.78f),
                    )
                    Spacer(Modifier.height(8.dp))
                    if (item.isUrduLabel) {
                        val isLongUrdu = item.label.length > 14
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = item.label,
                                fontFamily = ArabicQuranFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (isLongUrdu) 14.sp else 18.sp,
                                lineHeight = if (isLongUrdu) 21.sp else 26.sp,
                                color = titleColor,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    } else {
                        Text(
                            text = item.label,
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = titleColor,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(accent),
                )
            }
        }
    }
}

// ------------------------------------------------------------------ Surah Tab

@Composable
private fun SurahList(
    palette: QuranPalette,
    onOpen: (SurahInfo) -> Unit,
) {
    val context = LocalContext.current
    var favs by remember { mutableStateOf(QuranStore.favorites(context)) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("quran_surah_list"),
    ) {
        items(QuranIndex.surahs, key = { it.number }) { s ->
            SurahRowCard(
                s = s,
                palette = palette,
                isFav = s.number in favs,
                onToggleFav = {
                    QuranStore.toggleFavorite(context, s.number)
                    favs = QuranStore.favorites(context)
                },
                onClick = { onOpen(s) },
            )
        }
    }
}

@Composable
private fun SurahRowCard(
    s: SurahInfo,
    palette: QuranPalette,
    isFav: Boolean,
    onToggleFav: () -> Unit,
    onClick: () -> Unit,
) {
    val accent = palette.accent
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = if (palette.isDark) 0.dp else 2.5.dp, shape = shape, clip = false)
            .clip(shape)
            .background(palette.cardBg)
            .border(1.dp, palette.cardBorder, shape)
            .testTag("surah_row_${s.number}")
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (s.madani) {
                    MosqueLineIcon(color = accent, modifier = Modifier.size(38.dp))
                } else {
                    KaabaLineIcon(color = accent, modifier = Modifier.size(36.dp))
                }

                Spacer(Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End,
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = s.arabic,
                            fontFamily = ArabicQuranFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 27.sp,
                            lineHeight = 36.sp,
                            color = palette.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                        )
                    }
                    Text(
                        text = "${s.englishName} · ${s.meaning}",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = palette.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                    )
                }

                Spacer(Modifier.width(12.dp))
                NumberBadge(n = s.number, palette = palette)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onToggleFav,
                    modifier = Modifier.testTag("surah_fav_${s.number}"),
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                        contentDescription = if (isFav) "Remove favorite" else "Add favorite",
                        tint = accent,
                        modifier = Modifier.size(28.dp),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (s.ruku > 0) {
                        MetricPillBadge(
                            count = s.ruku,
                            label = "Total Ruku",
                            palette = palette,
                        )
                    }
                    MetricPillBadge(
                        count = s.verses,
                        label = "Total Verses",
                        palette = palette,
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricPillBadge(
    count: Int,
    label: String,
    palette: QuranPalette,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = count.toString(),
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            color = palette.ink,
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(palette.accent)
                .padding(horizontal = 9.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = palette.onAccent,
                maxLines = 1,
            )
        }
        OpenQuranBookIcon(
            color = palette.accent,
            modifier = Modifier.size(18.dp),
        )
    }
}

// ------------------------------------------------------------------ Parah Tab

@Composable
private fun ParaGrid(
    palette: QuranPalette,
    onOpen: (ParaInfo) -> Unit,
) {
    // RTL 2-column grid: Para 1 on top-right, Para 2 on top-left
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("quran_para_grid"),
        ) {
            items(QuranIndex.paras, key = { it.number }) { p ->
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    val shape = RoundedCornerShape(18.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.95f)
                            .shadow(elevation = if (palette.isDark) 0.dp else 2.5.dp, shape = shape, clip = false)
                            .clip(shape)
                            .background(palette.cardBg)
                            .border(1.dp, palette.cardBorder, shape)
                            .testTag("para_card_${p.number}")
                            .clickable { onOpen(p) },
                    ) {
                        OrnateCornerFlourishes(color = palette.accent)

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp),
                        ) {
                            NumberBadge(n = p.number, palette = palette, size = 34.dp)
                        }

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = p.arabic,
                                fontFamily = ArabicQuranFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (p.arabic.length > 16) 20.sp else 25.sp,
                                lineHeight = 36.sp,
                                color = palette.ink,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = 16.dp),
                            )
                        }

                        if (p.ruku > 0) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 10.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = p.ruku.toString(),
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = palette.ink,
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(palette.accent)
                                        .padding(horizontal = 9.dp, vertical = 3.dp),
                                ) {
                                    Text(
                                        text = "Total Ruku",
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = palette.onAccent,
                                    )
                                }
                                OpenQuranBookIcon(
                                    color = palette.accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Sub screens

@Composable
private fun BookmarksScreen(
    palette: QuranPalette,
    onBack: () -> Unit,
    onOpen: (Int) -> Unit,
) {
    val context = LocalContext.current
    var pages by remember { mutableStateOf(QuranStore.bookmarks(context)) }

    QuranTopBar("Bookmark", palette, onBack)
    if (pages.isEmpty()) {
        EmptyStateMessage("No bookmarks yet. Tap 'Bookmark' while reading the Quran.", palette)
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(pages, key = { it }) { page ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.cardBg)
                        .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                        .clickable { onOpen(page) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = palette.accent)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Page ${page + 1}",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = palette.ink,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = {
                        QuranStore.removeBookmark(context, page)
                        pages = QuranStore.bookmarks(context)
                    }) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete bookmark",
                            tint = palette.accent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoritesScreen(
    palette: QuranPalette,
    onBack: () -> Unit,
    onOpen: (SurahInfo) -> Unit,
) {
    val context = LocalContext.current
    var favs by remember { mutableStateOf(QuranStore.favorites(context)) }
    val list = QuranIndex.surahs.filter { it.number in favs }

    QuranTopBar("Favorite", palette, onBack)
    if (list.isEmpty()) {
        EmptyStateMessage("No favorite Surahs yet. Tap the star icon in the Surah tab.", palette)
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(list, key = { it.number }) { s ->
                SurahRowCard(
                    s = s,
                    palette = palette,
                    isFav = true,
                    onToggleFav = {
                        QuranStore.toggleFavorite(context, s.number)
                        favs = QuranStore.favorites(context)
                    },
                    onClick = { onOpen(s) },
                )
            }
        }
    }
}

@Composable
private fun NotesScreen(
    palette: QuranPalette,
    onBack: () -> Unit,
    onOpen: (Int) -> Unit,
) {
    val context = LocalContext.current
    var notes by remember { mutableStateOf(QuranStore.notes(context)) }
    var text by remember { mutableStateOf("") }
    var pageText by remember { mutableStateOf("") }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.accent,
        unfocusedBorderColor = palette.cardBorder,
        focusedLabelColor = palette.accent,
        unfocusedLabelColor = palette.muted,
        focusedTextColor = palette.ink,
        unfocusedTextColor = palette.ink,
        cursorColor = palette.accent,
    )

    QuranTopBar("Notes", palette, onBack)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = pageText,
                onValueChange = { pageText = it.filter(Char::isDigit).take(4) },
                label = { Text("Page") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = fieldColors,
                modifier = Modifier.width(88.dp),
                singleLine = true,
            )
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Write a note") },
                colors = fieldColors,
                modifier = Modifier.weight(1f),
            )
        }
        Button(
            onClick = {
                val page = (pageText.toIntOrNull() ?: 1).coerceAtLeast(1) - 1
                if (text.isNotBlank()) {
                    QuranStore.addNote(context, page, text.trim())
                    notes = QuranStore.notes(context)
                    text = ""
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.accent,
                contentColor = palette.onAccent,
            ),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text("Save Note", fontWeight = FontWeight.Bold)
        }
    }

    if (notes.isEmpty()) {
        EmptyStateMessage("No notes saved yet.", palette)
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(notes, key = { it.id }) { n ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.cardBg)
                        .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                        .clickable { onOpen(n.page) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Page ${n.page + 1}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent,
                        )
                        Text(n.text, color = palette.ink, fontSize = 14.sp, fontFamily = NunitoFontFamily)
                    }
                    IconButton(onClick = {
                        QuranStore.deleteNote(context, n.id)
                        notes = QuranStore.notes(context)
                    }) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete note",
                            tint = palette.accent,
                        )
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------ Small UI pieces

@Composable
private fun QuranTopBar(
    title: String,
    palette: QuranPalette,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onBack,
            shape = RoundedCornerShape(10.dp),
            color = palette.topBarBg,
            modifier = Modifier
                .size(48.dp)
                .testTag("quran_top_back_button")
                .border(1.dp, palette.topBarBorder, RoundedCornerShape(10.dp)),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Back",
                    tint = palette.ink,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Text(
            text = title,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            color = palette.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(48.dp))
    }
}

@Composable
private fun PillTabs(
    selected: Int,
    labels: List<String>,
    palette: QuranPalette,
    onSelect: (Int) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(50))
            .background(palette.pillTrack),
    ) {
        labels.forEachIndexed { i, label ->
            val sel = i == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (sel) palette.accent else Color.Transparent)
                    .testTag("quran_tab_${label.lowercase()}")
                    .clickable { onSelect(i) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = if (sel) palette.onAccent else palette.inactiveTabText,
                )
            }
        }
    }
}

@Composable
private fun NumberBadge(
    n: Int,
    palette: QuranPalette,
    size: androidx.compose.ui.unit.Dp = 36.dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(palette.accent),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "$n",
            color = palette.onAccent,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (n >= 100) 12.sp else 14.sp,
        )
    }
}

@Composable
private fun EmptyStateMessage(msg: String, palette: QuranPalette) {
    Text(
        text = msg,
        fontFamily = NunitoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = palette.muted,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(28.dp),
    )
}
