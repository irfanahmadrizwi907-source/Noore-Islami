package com.example.ui

/*
 * QuranPdfScreen.kt  (Noor-e-Islam)
 *
 * Offline Quran PDF viewer (complete 16-line Quran: 30 Paras & 114 Surahs, 578 pages):
 *   - Page by page scroll
 *   - Remembers last read page
 *   - Theme-matched controls following NoorThemeValues.colors
 */

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NunitoFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

private const val QURAN_PREFS = "quran_prefs"

private class PdfHolder(val renderer: PdfRenderer, val pfd: ParcelFileDescriptor) {
    val mutex = Mutex() // PdfRenderer opens one page at a time
    val pageCount: Int get() = renderer.pageCount
    fun close() {
        runCatching { renderer.close() }
        runCatching { pfd.close() }
    }
}

private suspend fun openPdf(context: Context, assetName: String): PdfHolder? =
    withContext(Dispatchers.IO) {
        runCatching {
            val file = File(context.cacheDir, assetName)
            val appUpdateTime = runCatching {
                context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
            }.getOrDefault(0L)
            if (!file.exists() || file.length() == 0L || (appUpdateTime > 0L && file.lastModified() < appUpdateTime)) {
                context.assets.open(assetName).use { input ->
                    file.outputStream().use { out -> input.copyTo(out) }
                }
                if (appUpdateTime > 0L) file.setLastModified(appUpdateTime)
            }
            val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            PdfHolder(PdfRenderer(pfd), pfd)
        }.getOrNull()
    }

@Composable
fun QuranPdfScreen(
    modifier: Modifier = Modifier,
    assetName: String = QuranIndex.FULL_QURAN_PDF,
    startPage: Int? = null,             // 0-based PDF page; null = last read page
    onBookmark: ((Int) -> Unit)? = null,
) {
    val context = LocalContext.current
    val palette = rememberQuranPalette()
    val scope = rememberCoroutineScope()
    var holder by remember { mutableStateOf<PdfHolder?>(null) }
    var failed by remember { mutableStateOf(false) }

    LaunchedEffect(assetName) {
        val h = openPdf(context, assetName)
        if (h == null) failed = true else holder = h
    }
    DisposableEffect(Unit) { onDispose { holder?.close() } }

    val h = holder
    when {
        failed -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "$assetName nahi mili. File ko app/src/main/assets/ me rakho.",
                color = palette.ink,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.SemiBold,
            )
        }
        h == null -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = palette.accent)
        }
        else -> {
            val prefs = remember { context.getSharedPreferences(QURAN_PREFS, Context.MODE_PRIVATE) }
            val initialPage = remember {
                (startPage ?: prefs.getInt("last_page_$assetName", 0)).coerceIn(0, h.pageCount - 1)
            }
            val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialPage)

            LaunchedEffect(listState) {
                snapshotFlow { listState.firstVisibleItemIndex }.collectLatest { page ->
                    prefs.edit().putInt("last_page_$assetName", page).apply()
                }
            }

            Column(modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Page ${listState.firstVisibleItemIndex + 1} / ${h.pageCount}",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = palette.ink,
                        modifier = Modifier.weight(1f),
                    )
                    if (onBookmark != null) {
                        Button(
                            onClick = { onBookmark(listState.firstVisibleItemIndex) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent,
                            ),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Bookmark", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = { scope.launch { listState.scrollToItem(0) } },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Shuru", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                    items((0 until h.pageCount).toList(), key = { it }) { index ->
                        PdfPageItem(h, index, palette.accent)
                    }
                }
            }
        }
    }
}

@Composable
private fun PdfPageItem(holder: PdfHolder, index: Int, indicatorColor: androidx.compose.ui.graphics.Color) {
    var bitmap by remember(index) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(index) {
        bitmap = withContext(Dispatchers.IO) {
            holder.mutex.withLock {
                runCatching {
                    val page = holder.renderer.openPage(index)
                    try {
                        val w = 1080
                        val hgt = (w.toFloat() * page.height / page.width).toInt().coerceAtLeast(1)
                        val bmp = Bitmap.createBitmap(w, hgt, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp
                    } finally {
                        page.close()
                    }
                }.getOrNull()
            }
        }
    }

    val bmp = bitmap
    if (bmp == null) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.7f),
            contentAlignment = Alignment.Center,
        ) { CircularProgressIndicator(color = indicatorColor) }
    } else {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = "Quran page ${index + 1}",
            modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.FillWidth,
        )
    }
}
