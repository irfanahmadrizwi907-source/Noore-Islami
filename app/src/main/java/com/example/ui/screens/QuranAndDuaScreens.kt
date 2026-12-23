package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LocalizedLabels
import com.example.data.NoorScreen
import com.example.data.NoorUiState
import com.example.ui.components.NoorBackButton
import com.example.ui.components.NoorCard
import com.example.ui.components.NoorDivider
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily

private data class QuranAyah(
    val number: Int,
    val arabicDigit: String,
    val arabic: String,
    val translationEn: String,
)

private val SURAH_FATIHAH_AYAT = listOf(
    QuranAyah(1, "١", "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "In the name of Allah, the Most Compassionate, the Most Merciful."),
    QuranAyah(2, "٢", "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "All praise is due to Allah, Lord of all worlds."),
    QuranAyah(3, "٣", "الرَّحْمَٰنِ الرَّحِيمِ", "The Most Compassionate, the Most Merciful."),
    QuranAyah(4, "٤", "مَالِكِ يَوْمِ الدِّينِ", "Master of the Day of Judgment."),
    QuranAyah(5, "٥", "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "You alone we worship, and You alone we ask for help."),
    QuranAyah(6, "٦", "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Guide us along the straight path."),
    QuranAyah(7, "٧", "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "The path of those You have blessed—not those who incur anger, nor those who go astray."),
)

@Composable
fun QuranScreen(
    state: NoorUiState,
    labels: LocalizedLabels,
    onSelectLastReadAyah: (Int) -> Unit,
) {
    val colors = NoorThemeValues.colors
    var query by remember { mutableStateOf("") }

    val selectedAyah = remember(state.lastReadAyah) {
        SURAH_FATIHAH_AYAT.firstOrNull { it.number == state.lastReadAyah } ?: SURAH_FATIHAH_AYAT.first()
    }

    val filteredAyat = remember(query) {
        val q = query.trim()
        if (q.isEmpty()) {
            SURAH_FATIHAH_AYAT
        } else {
            SURAH_FATIHAH_AYAT.filter {
                it.arabic.contains(q, ignoreCase = true) ||
                    it.translationEn.contains(q, ignoreCase = true) ||
                    it.number.toString() == q
            }
        }
    }

    val frameGreen = if (colors.isDark) Color(0xFF4F9A6E) else Color(0xFF2E8B57)
    val frameGold = colors.goldColor
    val mushafBg = if (colors.isDark) colors.cardColor else Color(0xFFFDF8EA)
    val bannerTint = if (colors.isDark) frameGreen.copy(alpha = 0.25f) else Color(0xFFC9EFD2)
    val activeHighlight = if (colors.isDark) frameGreen.copy(alpha = 0.28f) else Color(0xFFC5E3CA)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header row matching Mushaf reader style
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = stringResource(R.string.surah_fatihah_title),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = colors.inkColor,
                )
                Text(
                    text = "Juz 1  |  Page 1  ·  Tap any ayah to bookmark",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = colors.mutColor,
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(frameGreen.copy(alpha = 0.14f))
                    .border(1.dp, frameGreen.copy(alpha = 0.35f), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = null,
                    tint = frameGreen,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "Verse ${selectedAyah.number}",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = frameGreen,
                )
            }
        }

        // Live working Ayah search within bundled Surah Al-Fatihah
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = colors.mutColor,
                )
            },
            placeholder = {
                Text(
                    text = labels.searchAyah,
                    fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
                    fontSize = 12.sp,
                    color = colors.mutColor,
                )
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quran_search_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = frameGreen,
                unfocusedBorderColor = colors.mutColor.copy(alpha = 0.45f),
                focusedTextColor = colors.inkColor,
                unfocusedTextColor = colors.inkColor,
                focusedContainerColor = colors.cardColor,
                unfocusedContainerColor = colors.cardColor,
            ),
        )

        // Ornate emerald-bordered Mushaf page card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(mushafBg)
                .drawBehind {
                    val outerPad = 3.dp.toPx()
                    val innerPad = 11.dp.toPx()
                    // Outer emerald border
                    drawRoundRect(
                        color = frameGreen,
                        topLeft = Offset(outerPad, outerPad),
                        size = Size(size.width - outerPad * 2, size.height - outerPad * 2),
                        cornerRadius = CornerRadius(10.dp.toPx()),
                        style = Stroke(width = 2.dp.toPx()),
                    )
                    // Patterned diamond band between outer and inner lines
                    val midStep = 10.dp.toPx()
                    val topY = (outerPad + innerPad) / 2f
                    val botY = size.height - topY
                    var x = innerPad + 2.dp.toPx()
                    while (x < size.width - innerPad - 2.dp.toPx()) {
                        val r = 2.2.dp.toPx()
                        val dotColor = if (((x / midStep).toInt() % 2) == 0) frameGreen else frameGold
                        drawCircle(dotColor.copy(alpha = 0.72f), radius = r, center = Offset(x, topY))
                        drawCircle(dotColor.copy(alpha = 0.72f), radius = r, center = Offset(x, botY))
                        x += midStep
                    }
                    var y = innerPad + 4.dp.toPx()
                    while (y < size.height - innerPad - 4.dp.toPx()) {
                        val r = 2.2.dp.toPx()
                        val dotColor = if (((y / midStep).toInt() % 2) == 0) frameGreen else frameGold
                        drawCircle(dotColor.copy(alpha = 0.72f), radius = r, center = Offset(topY, y))
                        drawCircle(dotColor.copy(alpha = 0.72f), radius = r, center = Offset(size.width - topY, y))
                        y += midStep
                    }
                    // Inner fine emerald border
                    drawRoundRect(
                        color = frameGreen.copy(alpha = 0.75f),
                        topLeft = Offset(innerPad, innerPad),
                        size = Size(size.width - innerPad * 2, size.height - innerPad * 2),
                        cornerRadius = CornerRadius(6.dp.toPx()),
                        style = Stroke(width = 1.2.dp.toPx()),
                    )
                }
                .padding(horizontal = 22.dp, vertical = 22.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Ornate Surah Header Banner (الفاتحة)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(bannerTint)
                        .border(1.4.dp, frameGreen, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        // Left & right ornamental emerald panels
                        val sideW = size.width * 0.24f
                        drawRect(
                            color = frameGreen,
                            topLeft = Offset.Zero,
                            size = Size(sideW, size.height),
                        )
                        drawRect(
                            color = frameGreen,
                            topLeft = Offset(size.width - sideW, 0f),
                            size = Size(sideW, size.height),
                        )
                        // Cartouche diamond points
                        val cy = size.height / 2f
                        val leftTri = Path().apply {
                            moveTo(sideW, 0f)
                            lineTo(sideW + 14.dp.toPx(), cy)
                            lineTo(sideW, size.height)
                            close()
                        }
                        val rightTri = Path().apply {
                            moveTo(size.width - sideW, 0f)
                            lineTo(size.width - sideW - 14.dp.toPx(), cy)
                            lineTo(size.width - sideW, size.height)
                            close()
                        }
                        drawPath(leftTri, color = frameGreen)
                        drawPath(rightTri, color = frameGreen)
                        // Delicate floral medallions on both sides
                        drawCircle(frameGold.copy(alpha = 0.9f), radius = 4.dp.toPx(), center = Offset(sideW * 0.45f, cy))
                        drawCircle(Color.White.copy(alpha = 0.85f), radius = 7.dp.toPx(), center = Offset(sideW * 0.45f, cy), style = Stroke(1.3.dp.toPx()))
                        drawCircle(frameGold.copy(alpha = 0.9f), radius = 4.dp.toPx(), center = Offset(size.width - sideW * 0.45f, cy))
                        drawCircle(Color.White.copy(alpha = 0.85f), radius = 7.dp.toPx(), center = Offset(size.width - sideW * 0.45f, cy), style = Stroke(1.3.dp.toPx()))
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "الفاتحة",
                            fontFamily = NastaliqFontFamily,
                            fontSize = 21.sp,
                            lineHeight = 34.sp,
                            color = if (colors.isDark) colors.inkColor else Color(0xFF1F3B29),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (filteredAyat.isEmpty()) {
                    Text(
                        text = "No matching ayah found in Surah Al-Fatihah.",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = colors.mutColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 18.dp),
                    )
                } else {
                    val isSearching = query.trim().isNotEmpty()
                    filteredAyat.forEachIndexed { idx, ayah ->
                        val isSelected = ayah.number == state.lastReadAyah
                        val rowShape = RoundedCornerShape(10.dp)
                        if (isSearching && idx > 0) {
                            NoorDivider(modifier = Modifier.padding(vertical = 4.dp))
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ayah_${ayah.number}")
                                .clip(rowShape)
                                .background(
                                    if (isSelected) activeHighlight else Color.Transparent,
                                    rowShape,
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = true),
                                    onClick = { onSelectLastReadAyah(ayah.number) },
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = ayah.arabic,
                                        fontFamily = NastaliqFontFamily,
                                        fontSize = 20.sp,
                                        lineHeight = 44.sp,
                                        color = colors.inkColor,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.weight(1f),
                                    )
                                    // Circular Ayah number medallion
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) frameGreen else Color.Transparent)
                                            .border(1.4.dp, if (isSelected) frameGreen else frameGold, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = ayah.arabicDigit,
                                            fontFamily = NastaliqFontFamily,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            color = if (isSelected) Color.White else colors.inkColor,
                                        )
                                    }
                                }
                            }
                            if (isSearching) {
                                Text(
                                    text = "${ayah.number}. ${ayah.translationEn}",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = colors.mutColor,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Selected Ayah Translation Bar (synced to Home's Last Read widget)
        NoorCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quran_selected_ayah_card"),
            surfaceColor = if (colors.isDark) colors.cardColor else Color(0xFFF6E8C7),
            contentPadding = PaddingValues(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Al-Fatihah, Ayah ${selectedAyah.number}",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = colors.inkColor,
                    )
                    Text(
                        text = "LAST READ",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.sp,
                        letterSpacing = 1.4.sp,
                        color = frameGreen,
                    )
                }
                Text(
                    text = selectedAyah.translationEn,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = colors.mutColor,
                )
            }
        }

        NoorCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
        ) {
            Text(
                text = stringResource(R.string.quran_disclaimer),
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                lineHeight = 17.sp,
                color = colors.mutColor,
            )
        }
    }
}

@Composable
fun DuaScreen(
    state: NoorUiState,
    labels: LocalizedLabels,
    onBack: () -> Unit,
    onNavigate: (NoorScreen) -> Unit,
) {
    val colors = NoorThemeValues.colors

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        NoorBackButton(label = labels.back, onClick = onBack)

        Text(
            text = labels.islamicLibrary,
            fontFamily = if (state.language.isRtl) NastaliqFontFamily else NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = colors.inkColor,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LibraryCard(
                icon = Icons.Rounded.CalendarMonth,
                title = labels.hijri,
                subtitle = "Islamic dates",
                onClick = { onNavigate(NoorScreen.HIJRI) },
                testTag = "library_hijri_card",
                modifier = Modifier.weight(1f),
            )
            LibraryCard(
                icon = Icons.Rounded.TouchApp,
                title = labels.tasbeeh,
                subtitle = "Daily dhikr",
                onClick = { onNavigate(NoorScreen.TASBEEH) },
                testTag = "library_tasbeeh_card",
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LibraryCard(
                icon = Icons.Rounded.DarkMode,
                title = labels.ramadan,
                subtitle = "Sehri & Iftar",
                onClick = { onNavigate(NoorScreen.RAMADAN) },
                testTag = "library_ramadan_card",
                modifier = Modifier.weight(1f),
            )
            LibraryCard(
                icon = Icons.Rounded.Palette,
                title = "Themes",
                subtitle = "Colour Studio",
                onClick = { onNavigate(NoorScreen.STUDIO) },
                testTag = "library_themes_card",
                modifier = Modifier.weight(1f),
            )
        }

        // Authentic Hadith Library (Hissa 1, Hissa 2, and Aqsam-e-Hadees with full viewer)
        com.example.ui.components.HadithLibrarySection(
            modifier = Modifier.fillMaxWidth(),
        )

        NoorCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = colors.goldColor,
                    )
                    Text(
                        text = "Duas · Azkar · Hadith",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = colors.inkColor,
                    )
                }
                Text(
                    text = stringResource(R.string.hadith_dua_disclaimer),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 19.sp,
                    color = colors.mutColor,
                )
            }
        }
    }
}

@Composable
private fun LibraryCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val colors = NoorThemeValues.colors
    NoorCard(
        modifier = modifier
            .testTag(testTag)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick,
            ),
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = colors.accColor,
            )
            Text(
                text = title,
                fontFamily = if (title.any { it.code in 0x0600..0x06FF }) NastaliqFontFamily else NunitoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = colors.inkColor,
                maxLines = 1,
            )
            Text(
                text = subtitle,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = colors.mutColor,
                maxLines = 1,
            )
        }
    }
}
