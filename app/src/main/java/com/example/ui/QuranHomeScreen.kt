package com.example.ui

/*
 * QuranHomeScreen.kt  (Noor-e-Islam)
 *
 * Reference app jaisa "Recite Quran" screen:
 *   Tab 1 "Quran"  : Translation, 16 lines Quran, Sirat-ul-Jinan, Last Reading,
 *                    Favorite, Bookmark, Notes, Downloads
 *   Tab 2 "Surah"  : 114 surah list (Makki/Madani, ruku, verses, favorite star)
 *   Tab 3 "Parah"  : 30 parah grid
 *
 * Zaroori files (QuranData.kt, QuranPdfScreen.kt) saath me rakho.
 * assets folder (app/src/main/assets/) me PDFs:
 *   quran.pdf           <- aapki mukammal Quran PDF (Surah/Parah/Last Reading/Bookmark isi se chalte hain)
 *   translation.pdf     (optional) Translation card ke liye
 *   sirat_ul_jinan.pdf  (optional) Tafseer card ke liye
 * Jo file nahi hogi uska card dabane par "file nahi mili" message aayega.
 *
 * Use:
 *   QuranHomeScreen(onExit = { /* Home par wapas */ })
 */

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---- Yahan apni file ke naam / labels badal sakte ho ----
private const val MAIN_PDF = "quran.pdf"
private const val TRANSLATION_PDF = "translation.pdf"
private const val TAFSEER_PDF = "sirat_ul_jinan.pdf"

data class QuranNote(val id: Long, val page: Int, val text: String)

/** Favorite, Bookmark, Notes, Last Reading ka local storage. Page numbers 0-based PDF index hain. */
object QuranStore {
    private fun sp(c: Context) = c.getSharedPreferences("quran_store", Context.MODE_PRIVATE)

    fun favorites(c: Context): Set<Int> =
        sp(c).getStringSet("fav", emptySet())!!.mapNotNull { it.toIntOrNull() }.toSet()

    fun toggleFavorite(c: Context, surah: Int) {
        val cur = sp(c).getStringSet("fav", emptySet())!!.toMutableSet()
        if (!cur.add(surah.toString())) cur.remove(surah.toString())
        sp(c).edit().putStringSet("fav", cur).apply()
    }

    fun bookmarks(c: Context): List<Int> =
        sp(c).getStringSet("bm", emptySet())!!.mapNotNull { it.toIntOrNull() }.sorted()

    fun addBookmark(c: Context, page: Int) {
        val cur = sp(c).getStringSet("bm", emptySet())!!.toMutableSet()
        cur.add(page.toString())
        sp(c).edit().putStringSet("bm", cur).apply()
    }

    fun removeBookmark(c: Context, page: Int) {
        val cur = sp(c).getStringSet("bm", emptySet())!!.toMutableSet()
        cur.remove(page.toString())
        sp(c).edit().putStringSet("bm", cur).apply()
    }

    fun notes(c: Context): List<QuranNote> =
        sp(c).getStringSet("notes", emptySet())!!.mapNotNull { s ->
            val p = s.split("|", limit = 3)
            if (p.size != 3) return@mapNotNull null
            val id = p[0].toLongOrNull() ?: return@mapNotNull null
            val page = p[1].toIntOrNull() ?: return@mapNotNull null
            QuranNote(id, page, p[2])
        }.sortedByDescending { it.id }

    fun addNote(c: Context, page: Int, text: String) {
        val cur = sp(c).getStringSet("notes", emptySet())!!.toMutableSet()
        cur.add("${System.currentTimeMillis()}|$page|${text.replace("\n", " ")}")
        sp(c).edit().putStringSet("notes", cur).apply()
    }

    fun deleteNote(c: Context, id: Long) {
        val cur = sp(c).getStringSet("notes", emptySet())!!.toMutableSet()
        cur.removeAll { it.startsWith("$id|") }
        sp(c).edit().putStringSet("notes", cur).apply()
    }

    fun lastPage(c: Context, asset: String): Int? {
        val v = c.getSharedPreferences("quran_prefs", Context.MODE_PRIVATE).getInt("last_page_$asset", -1)
        return if (v >= 0) v else null
    }
}

private sealed interface QScreen {
    data object Home : QScreen
    data class Reader(val asset: String, val startPage: Int?) : QScreen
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
    var screen by remember { mutableStateOf<QScreen>(QScreen.Home) }

    BackHandler(enabled = screen != QScreen.Home) { screen = QScreen.Home }

    fun openPdf(asset: String, page: Int? = null) {
        val exists = context.assets.list("")?.contains(asset) == true
        if (exists) screen = QScreen.Reader(asset, page)
        else Toast.makeText(context, "$asset assets folder me nahi mili", Toast.LENGTH_LONG).show()
    }

    Column(modifier.fillMaxSize()) {
        when (val s = screen) {
            QScreen.Home -> QuranTabs(
                onExit = onExit,
                onOpenPdf = ::openPdf,
                onOpenScreen = { screen = it },
            )

            is QScreen.Reader -> {
                TopBar(title = "Quran") { screen = QScreen.Home }
                QuranPdfScreen(
                    assetName = s.asset,
                    startPage = s.startPage,
                    onBookmark = { page ->
                        QuranStore.addBookmark(context, page)
                        Toast.makeText(context, "Page ${page + 1} bookmark ho gaya", Toast.LENGTH_SHORT).show()
                    },
                )
            }

            QScreen.Bookmarks -> BookmarksScreen(
                onBack = { screen = QScreen.Home },
                onOpen = { openPdf(MAIN_PDF, it) },
            )

            QScreen.Favorites -> FavoritesScreen(
                onBack = { screen = QScreen.Home },
                onOpen = { openPdf(MAIN_PDF, QuranIndex.pdfIndex(it.startPage)) },
            )

            QScreen.Notes -> NotesScreen(
                onBack = { screen = QScreen.Home },
                onOpen = { openPdf(MAIN_PDF, it) },
            )
        }
    }
}

// ----------------------------------------------------------------------- Tabs

private data class QuranCard(val emoji: String, val label: String, val onClick: () -> Unit)

@Composable
private fun QuranTabs(
    onExit: () -> Unit,
    onOpenPdf: (String, Int?) -> Unit,
    onOpenScreen: (QScreen) -> Unit,
) {
    val context = LocalContext.current
    var tab by remember { mutableStateOf(0) }

    TopBar(title = "Recite Quran", onBack = onExit)
    PillTabs(selected = tab, labels = listOf("Quran", "Surah", "Parah"), onSelect = { tab = it })

    when (tab) {
        0 -> {
            val cards = listOf(
                QuranCard("🌐", "Translation") { onOpenPdf(TRANSLATION_PDF, null) },
                QuranCard("📖", "16 lines Quran") { onOpenPdf(MAIN_PDF, 0) },
                QuranCard("📚", "صراط الجنان") { onOpenPdf(TAFSEER_PDF, null) },
                QuranCard("🕒", "Last Reading") { onOpenPdf(MAIN_PDF, QuranStore.lastPage(context, MAIN_PDF)) },
                QuranCard("⭐", "Favorite") { onOpenScreen(QScreen.Favorites) },
                QuranCard("🔖", "Bookmark") { onOpenScreen(QScreen.Bookmarks) },
                QuranCard("📝", "Notes") { onOpenScreen(QScreen.Notes) },
                QuranCard("⬇️", "Downloads") {
                    Toast.makeText(context, "Downloads jald aa raha hai", Toast.LENGTH_SHORT).show()
                },
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize().testTag("quran_home_grid"),
            ) {
                items(cards) { c ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.95f)
                            .testTag("quran_card_${c.label.lowercase().replace(" ", "_")}")
                            .clickable { c.onClick() },
                    ) {
                        Column(
                            Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(c.emoji, fontSize = 44.sp)
                            Spacer(Modifier.size(10.dp))
                            Text(c.label, fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
        1 -> SurahList(onOpen = { onOpenPdf(MAIN_PDF, QuranIndex.pdfIndex(it.startPage)) })
        else -> ParaGrid(onOpen = { onOpenPdf(MAIN_PDF, QuranIndex.pdfIndex(it.startPage)) })
    }
}

@Composable
private fun SurahList(onOpen: (SurahInfo) -> Unit) {
    val context = LocalContext.current
    var favs by remember { mutableStateOf(QuranStore.favorites(context)) }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize().testTag("quran_surah_list"),
    ) {
        items(QuranIndex.surahs, key = { it.number }) { s ->
            SurahRow(
                s = s,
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
private fun SurahRow(s: SurahInfo, isFav: Boolean, onToggleFav: () -> Unit, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("surah_row_${s.number}")
            .clickable { onClick() },
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (s.madani) "🕌" else "🕋", fontSize = 22.sp)
                Text(
                    if (isFav) "★" else "☆",
                    fontSize = 28.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onToggleFav() },
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(if (s.madani) "Madani" else "Makki", style = MaterialTheme.typography.labelMedium)
                Text("Verses: ${s.verses}", style = MaterialTheme.typography.bodyMedium)
                if (s.ruku > 0) Text("Ruku: ${s.ruku}", style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                s.arabic,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
            NumberBadge(s.number)
        }
    }
}

@Composable
private fun ParaGrid(onOpen: (ParaInfo) -> Unit) {
    // Reference ki tarah 2 pehle right side par: grid RTL, card content LTR
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().testTag("quran_para_grid"),
        ) {
            items(QuranIndex.paras, key = { it.number }) { p ->
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.05f)
                            .testTag("para_card_${p.number}")
                            .clickable { onOpen(p) },
                    ) {
                        Box(Modifier.fillMaxSize().padding(12.dp)) {
                            Box(Modifier.align(Alignment.TopStart)) { NumberBadge(p.number) }
                            Text(
                                p.arabic,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.align(Alignment.Center),
                            )
                            if (p.ruku > 0) {
                                Text(
                                    "Ruku: ${p.ruku}",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.align(Alignment.BottomEnd),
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
private fun BookmarksScreen(onBack: () -> Unit, onOpen: (Int) -> Unit) {
    val context = LocalContext.current
    var pages by remember { mutableStateOf(QuranStore.bookmarks(context)) }
    TopBar("Bookmark", onBack)
    if (pages.isEmpty()) EmptyText("Koi bookmark nahi. Quran padhte waqt upar 'Bookmark' dabao.")
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp)) {
        items(pages, key = { it }) { page ->
            Card(Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable { onOpen(page) }) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("🔖 Page ${page + 1}", Modifier.weight(1f), fontSize = 18.sp)
                    TextButton(onClick = {
                        QuranStore.removeBookmark(context, page)
                        pages = QuranStore.bookmarks(context)
                    }) { Text("Delete") }
                }
            }
        }
    }
}

@Composable
private fun FavoritesScreen(onBack: () -> Unit, onOpen: (SurahInfo) -> Unit) {
    val context = LocalContext.current
    var favs by remember { mutableStateOf(QuranStore.favorites(context)) }
    val list = QuranIndex.surahs.filter { it.number in favs }
    TopBar("Favorite", onBack)
    if (list.isEmpty()) EmptyText("Koi favorite surah nahi. Surah tab me ☆ dabao.")
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(list, key = { it.number }) { s ->
            SurahRow(
                s = s,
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

@Composable
private fun NotesScreen(onBack: () -> Unit, onOpen: (Int) -> Unit) {
    val context = LocalContext.current
    var notes by remember { mutableStateOf(QuranStore.notes(context)) }
    var text by remember { mutableStateOf("") }
    var pageText by remember { mutableStateOf("") }

    TopBar("Notes", onBack)
    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = pageText,
            onValueChange = { pageText = it.filter(Char::isDigit).take(4) },
            label = { Text("Page") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.width(90.dp),
            singleLine = true,
        )
        Spacer(Modifier.width(8.dp))
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Note") },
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
        modifier = Modifier.padding(horizontal = 12.dp),
    ) { Text("Save Note") }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp)) {
        items(notes, key = { it.id }) { n ->
            Card(Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable { onOpen(n.page) }) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Page ${n.page + 1}", style = MaterialTheme.typography.labelMedium)
                        Text(n.text)
                    }
                    TextButton(onClick = {
                        QuranStore.deleteNote(context, n.id)
                        notes = QuranStore.notes(context)
                    }) { Text("Delete") }
                }
            }
        }
    }
}

// ------------------------------------------------------------ Small UI pieces

@Composable
private fun TopBar(title: String, onBack: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onBack, modifier = Modifier.testTag("quran_top_back_button")) {
            Text("←", fontSize = 22.sp)
        }
        Text(
            title,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.width(48.dp))
    }
}

@Composable
private fun PillTabs(selected: Int, labels: List<String>, onSelect: (Int) -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        labels.forEachIndexed { i, label ->
            val sel = i == selected
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (sel) primary else Color.Transparent)
                    .testTag("quran_tab_${label.lowercase()}")
                    .clickable { onSelect(i) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    fontWeight = FontWeight.Bold,
                    color = if (sel) MaterialTheme.colorScheme.onPrimary else primary,
                )
            }
        }
    }
}

@Composable
private fun NumberBadge(n: Int) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Text("$n", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EmptyText(msg: String) {
    Text(msg, modifier = Modifier.padding(24.dp), textAlign = TextAlign.Center)
}
