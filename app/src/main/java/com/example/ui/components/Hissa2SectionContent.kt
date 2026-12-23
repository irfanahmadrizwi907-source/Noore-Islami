package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyAdviceItem
import com.example.data.Hissa2Category
import com.example.data.Hissa2Collection
import com.example.data.IslahiTaleemItem
import com.example.data.MasnoonDuaItem
import com.example.data.SunnatAdaabItem
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import kotlinx.coroutines.delay

@Composable
fun Hissa2SectionContent(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategory: Hissa2Category,
    onSelectCategory: (Hissa2Category) -> Unit,
    duaBookmarks: Set<Int>,
    onToggleDuaBookmark: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors

    val filteredSunnat = remember(searchQuery) { Hissa2Collection.searchSunnat(searchQuery) }
    val filteredDuas = remember(searchQuery) { Hissa2Collection.searchDuas(searchQuery) }
    val filteredIslahi = remember(searchQuery) { Hissa2Collection.searchIslahi(searchQuery) }
    val filteredAdvice = remember(searchQuery) { Hissa2Collection.searchAdvice(searchQuery) }

    val totalMatches = when (selectedCategory) {
        Hissa2Category.ALL -> filteredSunnat.size + filteredDuas.size + filteredIslahi.size + (if (filteredAdvice.isNotEmpty()) 1 else 0)
        Hissa2Category.SUNNAT -> filteredSunnat.size
        Hissa2Category.DUAS -> filteredDuas.size
        Hissa2Category.ISLAHI -> filteredIslahi.size
        Hissa2Category.ADVICE -> filteredAdvice.size
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Search bar with match counter
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .testTag("hadith_hissa2_search_input"),
                placeholder = {
                    Text(
                        text = "موضوع، دعا یا عبارت تلاش کریں…",
                        fontFamily = NastaliqFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 20.sp,
                        color = colors.mutColor,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = colors.accColor,
                        modifier = Modifier.size(18.dp),
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = "Clear search",
                                tint = colors.mutColor,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accColor,
                    unfocusedBorderColor = colors.dividerColor,
                    focusedTextColor = colors.inkColor,
                    unfocusedTextColor = colors.inkColor,
                    focusedContainerColor = colors.cardColor,
                    unfocusedContainerColor = colors.cardColor,
                ),
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.accColor.copy(alpha = 0.14f))
                    .border(1.dp, colors.accColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = when (selectedCategory) {
                        Hissa2Category.DUAS -> "${filteredDuas.size} / 15"
                        Hissa2Category.SUNNAT -> "${filteredSunnat.size} / 11"
                        Hissa2Category.ISLAHI -> "${filteredIslahi.size} / 10"
                        Hissa2Category.ADVICE -> "${filteredAdvice.size} / 10"
                        Hissa2Category.ALL -> "$totalMatches مضامین"
                    },
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.5.sp,
                    color = colors.accColor,
                )
            }
        }

        // Horizontal Category Chips: All | Sunnat (11) | Duas (15) | Islahi (10) | Advice (10)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Hissa2Category.entries.forEach { cat ->
                val isSelected = cat == selectedCategory
                val chipShape = RoundedCornerShape(10.dp)
                val countLabel = when (cat) {
                    Hissa2Category.ALL -> ""
                    Hissa2Category.SUNNAT -> " (11)"
                    Hissa2Category.DUAS -> " (15)"
                    Hissa2Category.ISLAHI -> " (10)"
                    Hissa2Category.ADVICE -> " (10)"
                }

                Box(
                    modifier = Modifier
                        .testTag("hissa2_cat_${cat.name.lowercase()}")
                        .minimumInteractiveComponentSize()
                        .clip(chipShape)
                        .background(
                            if (isSelected) colors.accColor else colors.cardColor,
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) colors.accColor else colors.dividerColor,
                            shape = chipShape,
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = { onSelectCategory(cat) },
                        )
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${cat.titleUrdu}$countLabel",
                        fontFamily = NastaliqFontFamily,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = if (isSelected) Color.White else colors.inkColor,
                    )
                }
            }
        }

        // Empty state check
        if (totalMatches == 0) {
            NoorCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(24.dp),
            ) {
                Text(
                    text = "کوئی مضمون یا دعا نہیں ملی۔",
                    fontFamily = NastaliqFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = colors.mutColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            // =========================================================================
            // BAB 1: SUNNATAIN AUR ADAAB (11 Topics)
            // =========================================================================
            if ((selectedCategory == Hissa2Category.ALL || selectedCategory == Hissa2Category.SUNNAT) && filteredSunnat.isNotEmpty()) {
                Hissa2SectionHeader(
                    title = "باب اوّل: سنتیں اور آداب",
                    subtitle = "روزمرہ زندگی کے 11 اہم اسلامی آداب، سنتیں اور اخلاقی رہنما اصول",
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    filteredSunnat.forEach { item ->
                        Hissa2SunnatCard(item = item)
                    }
                }
            }

            // =========================================================================
            // BAB 2: MASNOON DUAS (15 Duas)
            // =========================================================================
            if ((selectedCategory == Hissa2Category.ALL || selectedCategory == Hissa2Category.DUAS) && filteredDuas.isNotEmpty()) {
                Hissa2SectionHeader(
                    title = "باب دوم: مسنون دعائیں",
                    subtitle = "مختلف مواقع اور معمولات کی 15 مبارک مسنون دعائیں مع ترجمہ",
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    filteredDuas.forEach { item ->
                        Hissa2DuaCard(
                            item = item,
                            isBookmarked = item.number in duaBookmarks,
                            onToggleBookmark = { onToggleDuaBookmark(item.number) },
                        )
                    }
                }
            }

            // =========================================================================
            // BAB 3: ISLAHI TALEEMAT (10 Topics)
            // =========================================================================
            if ((selectedCategory == Hissa2Category.ALL || selectedCategory == Hissa2Category.ISLAHI) && filteredIslahi.isNotEmpty()) {
                Hissa2SectionHeader(
                    title = "باب سوم: اصلاحی تعلیمات",
                    subtitle = "ایمان، نماز، توبہ، اخلاق اور آخرت کی تیاری سے متعلق 10 بنیادی اسباق",
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    filteredIslahi.forEach { item ->
                        Hissa2IslahiCard(item = item)
                    }
                }
            }

            // =========================================================================
            // SECTION 4: DAILY ADVICE (10 Points)
            // =========================================================================
            if ((selectedCategory == Hissa2Category.ALL || selectedCategory == Hissa2Category.ADVICE) && filteredAdvice.isNotEmpty()) {
                Hissa2SectionHeader(
                    title = "روزانہ عمل کے لیے مختصر نصیحتیں",
                    subtitle = "ہر مسلمان کے روزمرہ معمول کے لیے 10 اہم اور جامع ہدایات",
                )

                Hissa2AdviceListCard(items = filteredAdvice)
            }
        }
    }
}

@Composable
private fun Hissa2SectionHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = title,
            fontFamily = NastaliqFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            lineHeight = 26.sp,
            color = colors.accColor,
            textAlign = TextAlign.Center,
        )
        Text(
            text = subtitle,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.5.sp,
            lineHeight = 16.sp,
            color = colors.mutColor,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Card for Sunnah & Etiquette topic (Bab 1)
 */
@Composable
private fun Hissa2SunnatCard(
    item: SunnatAdaabItem,
    modifier: Modifier = Modifier,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1500L)
            copied = false
        }
    }

    val cardShape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hissa2_sunnat_${item.number}")
            .clip(cardShape)
            .background(colors.cardColor)
            .border(1.dp, colors.dividerColor, cardShape),
    ) {
        // Emerald decorative accent line
        Box(
            modifier = Modifier
                .width(4.5.dp)
                .fillMaxHeight()
                .background(colors.accColor),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Header Row: Topic Badge, Title & Copy Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(colors.accColor)
                            .border(1.2.dp, colors.goldColor, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = item.number.toString(),
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = Color.White,
                        )
                    }

                    Text(
                        text = item.title,
                        fontFamily = NastaliqFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                        color = colors.inkColor,
                    )
                }

                // Copy button
                Row(
                    modifier = Modifier
                        .testTag("hissa2_sunnat_copy_${item.number}")
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (copied) colors.accColor else colors.bgColor.copy(alpha = 0.8f))
                        .border(
                            width = 1.dp,
                            color = if (copied) colors.accColor else colors.goldColor.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(8.dp),
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = {
                                val textToCopy = buildString {
                                    appendLine("${item.number}. ${item.title}")
                                    item.points.forEach { pt ->
                                        appendLine("• $pt")
                                    }
                                    item.paragraph?.let { p ->
                                        appendLine(p)
                                    }
                                }
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText(item.title, textToCopy.trim()))
                                copied = true
                            },
                        )
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = "Copy etiquette",
                        tint = if (copied) Color.White else colors.accColor,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = if (copied) "کاپی ہوگیا ✓" else "کاپی",
                        fontFamily = NastaliqFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (copied) Color.White else colors.accColor,
                    )
                }
            }

            HorizontalDivider(
                color = colors.dividerColor.copy(alpha = 0.5f),
                thickness = 0.8.dp,
            )

            // Bullet points
            if (item.points.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    item.points.forEach { point ->
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 7.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(colors.accColor),
                                )
                                Text(
                                    text = point,
                                    fontFamily = NastaliqFontFamily,
                                    fontSize = 13.5.sp,
                                    lineHeight = 22.sp,
                                    color = colors.inkColor,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            // Paragraph if present (e.g., Miswak)
            item.paragraph?.let { para ->
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = para,
                        fontFamily = NastaliqFontFamily,
                        fontSize = 13.5.sp,
                        lineHeight = 22.sp,
                        color = colors.inkColor,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

/**
 * Card for Masnoon Dua (Bab 2)
 */
@Composable
private fun Hissa2DuaCard(
    item: MasnoonDuaItem,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1500L)
            copied = false
        }
    }

    val cardShape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hissa2_dua_${item.number}")
            .clip(cardShape)
            .background(colors.cardColor)
            .border(1.dp, colors.dividerColor, cardShape),
    ) {
        // Emerald left decorative accent strip
        Box(
            modifier = Modifier
                .width(4.5.dp)
                .fillMaxHeight()
                .background(colors.accColor),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Header Row: Number Badge, Title, Bookmark & Copy Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colors.accColor)
                            .border(1.2.dp, colors.goldColor, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = item.number.toString(),
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = Color.White,
                        )
                    }

                    Text(
                        text = item.title,
                        fontFamily = NastaliqFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                        color = colors.inkColor,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    // Bookmark button
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("hissa2_dua_bookmark_${item.number}"),
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark Dua",
                            tint = if (isBookmarked) colors.goldColor else colors.mutColor,
                            modifier = Modifier.size(19.dp),
                        )
                    }

                    // Copy Button with live feedback
                    Row(
                        modifier = Modifier
                            .testTag("hissa2_dua_copy_${item.number}")
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (copied) colors.accColor else colors.bgColor.copy(alpha = 0.8f))
                            .border(
                                width = 1.dp,
                                color = if (copied) colors.accColor else colors.goldColor.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(8.dp),
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                onClick = {
                                    val clipText = "${item.title}:\n${item.arabic}\n${item.translationUrdu}"
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText("Dua ${item.number}", clipText))
                                    copied = true
                                },
                            )
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = "Copy Dua text",
                            tint = if (copied) Color.White else colors.accColor,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = if (copied) "کاپی ہوگیا ✓" else "متن کاپی کریں",
                            fontFamily = NastaliqFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = if (copied) Color.White else colors.accColor,
                        )
                    }
                }
            }

            HorizontalDivider(
                color = colors.dividerColor.copy(alpha = 0.5f),
                thickness = 0.8.dp,
            )

            // Arabic Dua text (RTL, Quran font with Harakat)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = item.arabic,
                    fontFamily = ArabicQuranFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 31.sp,
                    color = colors.inkColor,
                    textAlign = TextAlign.Right,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                )
            }

            // Urdu Translation in Nastaliq font
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = item.translationUrdu,
                    fontFamily = NastaliqFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.5.sp,
                    lineHeight = 22.sp,
                    color = colors.mutColor,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/**
 * Card for Moral Reformation topic (Bab 3)
 */
@Composable
private fun Hissa2IslahiCard(
    item: IslahiTaleemItem,
    modifier: Modifier = Modifier,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1500L)
            copied = false
        }
    }

    val cardShape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hissa2_islahi_${item.number}")
            .clip(cardShape)
            .background(colors.cardColor)
            .border(1.dp, colors.dividerColor, cardShape),
    ) {
        // Emerald left decorative accent strip
        Box(
            modifier = Modifier
                .width(4.5.dp)
                .fillMaxHeight()
                .background(colors.accColor),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Header Row: Number Badge, Title & Copy Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(colors.accColor)
                            .border(1.2.dp, colors.goldColor, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = item.number.toString(),
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = Color.White,
                        )
                    }

                    Text(
                        text = item.title,
                        fontFamily = NastaliqFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                        color = colors.inkColor,
                    )
                }

                // Copy button
                Row(
                    modifier = Modifier
                        .testTag("hissa2_islahi_copy_${item.number}")
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (copied) colors.accColor else colors.bgColor.copy(alpha = 0.8f))
                        .border(
                            width = 1.dp,
                            color = if (copied) colors.accColor else colors.goldColor.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(8.dp),
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = {
                                val textToCopy = "${item.title}:\n${item.content}"
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText(item.title, textToCopy))
                                copied = true
                            },
                        )
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = "Copy teaching",
                        tint = if (copied) Color.White else colors.accColor,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = if (copied) "کاپی ہوگیا ✓" else "کاپی",
                        fontFamily = NastaliqFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (copied) Color.White else colors.accColor,
                    )
                }
            }

            HorizontalDivider(
                color = colors.dividerColor.copy(alpha = 0.5f),
                thickness = 0.8.dp,
            )

            // Content text
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = item.content,
                    fontFamily = NastaliqFontFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 23.sp,
                    color = colors.inkColor,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/**
 * Card for 10 Daily Action Points (Section 4)
 */
@Composable
private fun Hissa2AdviceListCard(
    items: List<DailyAdviceItem>,
    modifier: Modifier = Modifier,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1500L)
            copied = false
        }
    }

    val cardShape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hissa2_advice_list")
            .clip(cardShape)
            .background(colors.cardColor)
            .border(1.dp, colors.dividerColor, cardShape),
    ) {
        // Emerald left decorative accent strip
        Box(
            modifier = Modifier
                .width(4.5.dp)
                .fillMaxHeight()
                .background(colors.accColor),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "روزمرہ کے معمولات و ہدایات",
                    fontFamily = NastaliqFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    color = colors.inkColor,
                )

                // Copy all button
                Row(
                    modifier = Modifier
                        .testTag("hissa2_advice_copy_all")
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (copied) colors.accColor else colors.bgColor.copy(alpha = 0.8f))
                        .border(
                            width = 1.dp,
                            color = if (copied) colors.accColor else colors.goldColor.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(8.dp),
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = {
                                val textToCopy = buildString {
                                    appendLine("روزانہ عمل کے لیے مختصر نصیحتیں:")
                                    items.forEach { adv ->
                                        appendLine("${adv.number}. ${adv.text}")
                                    }
                                }
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("Daily Advice", textToCopy.trim()))
                                copied = true
                            },
                        )
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = "Copy all advice",
                        tint = if (copied) Color.White else colors.accColor,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = if (copied) "کاپی ہوگیا ✓" else "تمام کاپی کریں",
                        fontFamily = NastaliqFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (copied) Color.White else colors.accColor,
                    )
                }
            }

            HorizontalDivider(
                color = colors.dividerColor.copy(alpha = 0.5f),
                thickness = 0.8.dp,
            )

            // Advice numbered rows
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items.forEach { adv ->
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(colors.accColor.copy(alpha = 0.15f))
                                    .border(1.dp, colors.accColor.copy(alpha = 0.4f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = adv.number.toString(),
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = colors.accColor,
                                )
                            }

                            Text(
                                text = adv.text,
                                fontFamily = NastaliqFontFamily,
                                fontSize = 13.5.sp,
                                lineHeight = 22.sp,
                                color = colors.inkColor,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}
