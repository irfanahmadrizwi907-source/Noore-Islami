package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.FortyHadithCollection
import com.example.data.AqsamCategory
import com.example.data.HadithCollection
import com.example.data.HadithItem
import com.example.data.HadithPage
import com.example.data.HadithPageLoader
import com.example.data.HadithSection
import com.example.data.Hissa2Category
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import kotlinx.coroutines.delay

private const val HADITH_PREFS = "hadith_library_prefs"
private const val KEY_LAST_PAGE = "last_read_page"
private const val KEY_BOOKMARKS = "bookmarked_pages"
private const val KEY_BOOKMARKED_HADITH = "bookmarked_hadith_numbers"
private const val KEY_HISSA2_DUA_BOOKMARKS = "hissa2_dua_bookmarks"
private const val KEY_AQSAM_BOOKMARKS = "aqsam_bookmarks"



@Composable
fun HadithLibrarySection(
    modifier: Modifier = Modifier,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val prefs = remember { context.getSharedPreferences(HADITH_PREFS, Context.MODE_PRIVATE) }
    val initialSavedPage = remember { prefs.getInt(KEY_LAST_PAGE, 7).coerceIn(7, 26) }

    var selectedSection by remember {
        mutableStateOf(HadithSection.forPage(initialSavedPage))
    }
    var activePageNum by remember { mutableIntStateOf(initialSavedPage) }
    var showAllPagesInSection by remember { mutableStateOf(false) }
    var fullscreenPageNum by remember { mutableStateOf<Int?>(null) }
    var searchPageText by remember { mutableStateOf("") }

    // Hissa 1 Mode: true = Forty Ahadees cards list (default), false = original scanned pages (Safha 7, 8, 9)
    var hissa1ViewScanMode by remember { mutableStateOf(false) }
    var hadithSearchQuery by remember { mutableStateOf("") }

    // Hissa 2 Mode: false = Native Islamic Text cards (default), true = original scanned pages (Safha 10 to 23)
    var hissa2ViewScanMode by remember { mutableStateOf(false) }
    var hissa2SearchQuery by remember { mutableStateOf("") }
    var hissa2Category by remember { mutableStateOf(Hissa2Category.ALL) }

    // Aqsam-e-Hadees Mode: false = Native Terminology cards (default), true = original scanned pages (Safha 24 to 26)
    var aqsamViewScanMode by remember { mutableStateOf(false) }
    var aqsamSearchQuery by remember { mutableStateOf("") }
    var aqsamCategory by remember { mutableStateOf(AqsamCategory.ALL) }

    var bookmarks by remember {
        mutableStateOf(
            prefs.getStringSet(KEY_BOOKMARKS, emptySet())?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet(),
        )
    }

    var hadithBookmarks by remember {
        mutableStateOf(
            prefs.getStringSet(KEY_BOOKMARKED_HADITH, emptySet())?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet(),
        )
    }

    var hissa2DuaBookmarks by remember {
        mutableStateOf(
            prefs.getStringSet(KEY_HISSA2_DUA_BOOKMARKS, emptySet())?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet(),
        )
    }

    var aqsamBookmarks by remember {
        mutableStateOf(
            prefs.getStringSet(KEY_AQSAM_BOOKMARKS, emptySet())?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet(),
        )
    }

    fun togglePageBookmark(page: Int) {
        val next = if (page in bookmarks) bookmarks - page else bookmarks + page
        bookmarks = next
        prefs.edit().putStringSet(KEY_BOOKMARKS, next.map { it.toString() }.toSet()).apply()
    }

    fun toggleHadithBookmark(number: Int) {
        val next = if (number in hadithBookmarks) hadithBookmarks - number else hadithBookmarks + number
        hadithBookmarks = next
        prefs.edit().putStringSet(KEY_BOOKMARKED_HADITH, next.map { it.toString() }.toSet()).apply()
    }

    fun toggleHissa2DuaBookmark(number: Int) {
        val next = if (number in hissa2DuaBookmarks) hissa2DuaBookmarks - number else hissa2DuaBookmarks + number
        hissa2DuaBookmarks = next
        prefs.edit().putStringSet(KEY_HISSA2_DUA_BOOKMARKS, next.map { it.toString() }.toSet()).apply()
    }

    fun toggleAqsamBookmark(number: Int) {
        val next = if (number in aqsamBookmarks) aqsamBookmarks - number else aqsamBookmarks + number
        aqsamBookmarks = next
        prefs.edit().putStringSet(KEY_AQSAM_BOOKMARKS, next.map { it.toString() }.toSet()).apply()
    }

    fun selectPage(page: Int) {
        val clamped = page.coerceIn(7, 26)
        activePageNum = clamped
        selectedSection = HadithSection.forPage(clamped)
        prefs.edit().putInt(KEY_LAST_PAGE, clamped).apply()
    }

    val currentSectionPages = remember(selectedSection) {
        HadithCollection.pagesForSection(selectedSection)
    }

    val filteredFortyHadith = remember(hadithSearchQuery) {
        FortyHadithCollection.search(hadithSearchQuery)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Introduction & Bismillah Banner
        NoorCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("hadith_intro_card"),
            contentPadding = PaddingValues(16.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                        fontFamily = ArabicQuranFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 30.sp,
                        color = colors.accColor,
                        textAlign = TextAlign.Center,
                    )
                }
                Text(
                    text = stringResource(R.string.hadith_library_title),
                    fontFamily = NastaliqFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 28.sp,
                    color = colors.inkColor,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.hadith_intro_text),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = colors.mutColor,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Section Tabs: Hissa 1 | Hissa 2 | Aqsam-e-Hadees
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(tokens.cornerRadius))
                .background(colors.cardColor)
                .border(1.dp, colors.dividerColor, RoundedCornerShape(tokens.cornerRadius))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            HadithSection.entries.forEach { section ->
                val isSelected = section == selectedSection
                val tabShape = RoundedCornerShape(tokens.cornerRadius - 4.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hadith_tab_${section.id}")
                        .minimumInteractiveComponentSize()
                        .clip(tabShape)
                        .background(
                            if (isSelected) colors.accColor else Color.Transparent,
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = {
                                selectedSection = section
                                val firstPage = section.pageRange.first
                                if (activePageNum !in section.pageRange) {
                                    selectPage(firstPage)
                                }
                            },
                        )
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Text(
                            text = section.titleUrdu,
                            fontFamily = NastaliqFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            color = if (isSelected) Color.White else colors.inkColor,
                        )
                        Text(
                            text = when (section) {
                                HadithSection.HISSA_1 -> "40 Ahadees"
                                HadithSection.HISSA_2 -> "Sunnat & Duas"
                                HadithSection.AQSAM -> "25 Terms"
                            },
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = if (isSelected) Color.White.copy(alpha = 0.9f) else colors.mutColor,
                        )
                    }
                }
            }
        }

        // =========================================================================
        // SECTION 1: HISSA 1 (40 AHADEES NATIVE CARDS / SCAN TOGGLE)
        // =========================================================================
        if (selectedSection == HadithSection.HISSA_1) {
            // Mode toggle: 40 Ahadees Cards (default) vs Book Scans (Safha 7, 8, 9)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "حصہ اول — چالیس احادیث مبارکہ",
                    fontFamily = NastaliqFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    color = colors.inkColor,
                )

                NoorButton(
                    text = if (hissa1ViewScanMode) "40 Ahadees List" else "Book Scan (7–9)",
                    active = hissa1ViewScanMode,
                    onClick = { hissa1ViewScanMode = !hissa1ViewScanMode },
                    testTag = "hadith_hissa1_toggle_view",
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                )
            }

            if (!hissa1ViewScanMode) {
                // Interactive 40 Ahadees Search & Counter Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = hadithSearchQuery,
                        onValueChange = { hadithSearchQuery = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hadith_40_search_input"),
                        placeholder = {
                            Text(
                                text = "حدیث، ترجمہ یا حوالہ تلاش کریں…",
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
                            if (hadithSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { hadithSearchQuery = "" }) {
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
                            text = "${filteredFortyHadith.size} / 40",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = colors.accColor,
                        )
                    }
                }

                // Empty search result notice
                if (filteredFortyHadith.isEmpty()) {
                    NoorCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(24.dp),
                    ) {
                        Text(
                            text = "کوئی حدیث نہیں ملی۔",
                            fontFamily = NastaliqFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = colors.mutColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    // List of 40 Ahadees Cards
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        filteredFortyHadith.forEach { item ->
                            FortyHadithCard(
                                item = item,
                                isBookmarked = item.number in hadithBookmarks,
                                onToggleBookmark = { toggleHadithBookmark(item.number) },
                            )
                        }
                    }
                }
            } else {
                // Book Scans view for Hissa 1 (Safha 7, 8, 9)
                BookScanSectionContent(
                    pages = currentSectionPages,
                    activePageNum = activePageNum,
                    showAll = showAllPagesInSection,
                    bookmarks = bookmarks,
                    onToggleBookmark = ::togglePageBookmark,
                    onSelectPage = ::selectPage,
                    onToggleShowAll = { showAllPagesInSection = !showAllPagesInSection },
                    onOpenFullscreen = { fullscreenPageNum = it },
                )
            }
        } else if (selectedSection == HadithSection.HISSA_2) {
            // =========================================================================
            // SECTION 2: HISSA 2 (SUNNAT, MASNOON DUAS, ISLAHI TALEEMAT, DAILY ADVICE)
            // =========================================================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "حصہ دوم — سنتیں، دعائیں اور اصلاحی تعلیمات",
                    fontFamily = NastaliqFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    color = colors.inkColor,
                )

                NoorButton(
                    text = if (hissa2ViewScanMode) "Text View" else "Book Scan (10–23)",
                    active = hissa2ViewScanMode,
                    onClick = { hissa2ViewScanMode = !hissa2ViewScanMode },
                    testTag = "hadith_hissa2_toggle_view",
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                )
            }

            if (!hissa2ViewScanMode) {
                // Native Hissa 2 Islamic text cards (Sunnat, 15 Duas with copy, Islahi teachings, Daily advice)
                Hissa2SectionContent(
                    searchQuery = hissa2SearchQuery,
                    onSearchQueryChange = { hissa2SearchQuery = it },
                    selectedCategory = hissa2Category,
                    onSelectCategory = { hissa2Category = it },
                    duaBookmarks = hissa2DuaBookmarks,
                    onToggleDuaBookmark = ::toggleHissa2DuaBookmark,
                )
            } else {
                // Book Scans view for Hissa 2 (Safha 10 to 23)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = selectedSection.hint,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = colors.mutColor,
                        modifier = Modifier.weight(1f),
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        OutlinedTextField(
                            value = searchPageText,
                            onValueChange = { input ->
                                val digits = input.filter { it.isDigit() }.take(2)
                                searchPageText = digits
                            },
                            placeholder = {
                                Text(
                                    text = "10–23",
                                    fontSize = 10.sp,
                                    fontFamily = NunitoFontFamily,
                                    color = colors.mutColor,
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Go,
                            ),
                            keyboardActions = KeyboardActions(
                                onGo = {
                                    val target = searchPageText.toIntOrNull()
                                    if (target != null && target in 7..26) {
                                        selectPage(target)
                                        searchPageText = ""
                                        keyboardController?.hide()
                                    }
                                },
                            ),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.accColor,
                                unfocusedBorderColor = colors.dividerColor,
                                focusedTextColor = colors.inkColor,
                                unfocusedTextColor = colors.inkColor,
                                focusedContainerColor = colors.cardColor,
                                unfocusedContainerColor = colors.cardColor,
                            ),
                            modifier = Modifier
                                .width(62.dp)
                                .height(44.dp)
                                .testTag("hadith_jump_input"),
                        )

                        NoorButton(
                            text = stringResource(R.string.hadith_jump_button),
                            active = true,
                            onClick = {
                                val target = searchPageText.toIntOrNull()
                                if (target != null && target in 7..26) {
                                    selectPage(target)
                                    searchPageText = ""
                                    keyboardController?.hide()
                                }
                            },
                            testTag = "hadith_jump_button",
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }

                BookScanSectionContent(
                    pages = currentSectionPages,
                    activePageNum = activePageNum,
                    showAll = showAllPagesInSection,
                    bookmarks = bookmarks,
                    onToggleBookmark = ::togglePageBookmark,
                    onSelectPage = ::selectPage,
                    onToggleShowAll = { showAllPagesInSection = !showAllPagesInSection },
                    onOpenFullscreen = { fullscreenPageNum = it },
                )
            }
        } else {
            // =========================================================================
            // SECTION 3: AQSAM-E-HADEES (NATIVE TERMINOLOGY CARDS / SCAN TOGGLE)
            // =========================================================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "اقسامِ حدیث — علمِ حدیث کی اصطلاحات",
                    fontFamily = NastaliqFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    color = colors.inkColor,
                )

                NoorButton(
                    text = if (aqsamViewScanMode) "Text View" else "Book Scan (24–26)",
                    active = aqsamViewScanMode,
                    onClick = { aqsamViewScanMode = !aqsamViewScanMode },
                    testTag = "hadith_aqsam_toggle_view",
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                )
            }

            if (!aqsamViewScanMode) {
                // Native Aqsam-e-Hadees cards list with search, categories, copy & bookmarks
                AqsamHadeesSectionContent(
                    searchQuery = aqsamSearchQuery,
                    onSearchQueryChange = { aqsamSearchQuery = it },
                    selectedCategory = aqsamCategory,
                    onSelectCategory = { aqsamCategory = it },
                    bookmarks = aqsamBookmarks,
                    onToggleBookmark = ::toggleAqsamBookmark,
                )
            } else {
                // Book Scans view for Aqsam-e-Hadees (Safha 24, 25, 26)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = selectedSection.hint,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = colors.mutColor,
                        modifier = Modifier.weight(1f),
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        OutlinedTextField(
                            value = searchPageText,
                            onValueChange = { input ->
                                val digits = input.filter { it.isDigit() }.take(2)
                                searchPageText = digits
                            },
                            placeholder = {
                                Text(
                                    text = "24–26",
                                    fontSize = 10.sp,
                                    fontFamily = NunitoFontFamily,
                                    color = colors.mutColor,
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Go,
                            ),
                            keyboardActions = KeyboardActions(
                                onGo = {
                                    val target = searchPageText.toIntOrNull()
                                    if (target != null && target in 7..26) {
                                        selectPage(target)
                                        searchPageText = ""
                                        keyboardController?.hide()
                                    }
                                },
                            ),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.accColor,
                                unfocusedBorderColor = colors.dividerColor,
                                focusedTextColor = colors.inkColor,
                                unfocusedTextColor = colors.inkColor,
                                focusedContainerColor = colors.cardColor,
                                unfocusedContainerColor = colors.cardColor,
                            ),
                            modifier = Modifier
                                .width(62.dp)
                                .height(44.dp)
                                .testTag("hadith_jump_input"),
                        )

                        NoorButton(
                            text = stringResource(R.string.hadith_jump_button),
                            active = true,
                            onClick = {
                                val target = searchPageText.toIntOrNull()
                                if (target != null && target in 7..26) {
                                    selectPage(target)
                                    searchPageText = ""
                                    keyboardController?.hide()
                                }
                            },
                            testTag = "hadith_jump_button",
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }

                BookScanSectionContent(
                    pages = currentSectionPages,
                    activePageNum = activePageNum,
                    showAll = showAllPagesInSection,
                    bookmarks = bookmarks,
                    onToggleBookmark = ::togglePageBookmark,
                    onSelectPage = ::selectPage,
                    onToggleShowAll = { showAllPagesInSection = !showAllPagesInSection },
                    onOpenFullscreen = { fullscreenPageNum = it },
                )
            }
        }
    }

    // Fullscreen Zoomable Viewer Dialog
    fullscreenPageNum?.let { pageNumber ->
        HadithFullscreenViewerDialog(
            initialPageNumber = pageNumber,
            bookmarks = bookmarks,
            onToggleBookmark = ::togglePageBookmark,
            onDismiss = { fullscreenPageNum = null },
        )
    }
}

/**
 * Native card for one of the 40 Ahadees with Arabic, Urdu translation, Hadith reference, and Copy feedback.
 */
@Composable
private fun FortyHadithCard(
    item: HadithItem,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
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
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hadith_item_${item.number}")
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
            // Header Row: Number Badge, Bookmark & Copy Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Circular Hadith Number Badge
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

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    // Bookmark button
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark Hadith",
                            tint = if (isBookmarked) colors.goldColor else colors.mutColor,
                            modifier = Modifier.size(19.dp),
                        )
                    }

                    // Copy Button with live feedback
                    Row(
                        modifier = Modifier
                            .testTag("hadith_copy_button_${item.number}")
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (copied) colors.accColor else colors.bgColor.copy(alpha = 0.8f),
                            )
                            .border(
                                width = 1.dp,
                                color = if (copied) colors.accColor else colors.goldColor.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(8.dp),
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                onClick = {
                                    val clipText = "${item.number}: ${item.arabic}\n${item.translationUrdu}\n${item.reference}"
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText("Hadith ${item.number}", clipText))
                                    copied = true
                                },
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = "Copy Hadith text",
                            tint = if (copied) Color.White else colors.inkColor,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = if (copied) "کاپی ہوگیا" else "متن کاپی کریں",
                            fontFamily = NastaliqFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = if (copied) Color.White else colors.inkColor,
                        )
                    }
                }
            }

            // Arabic text (Centered with full Tashkeel)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = item.arabic,
                    fontFamily = ArabicQuranFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    lineHeight = 36.sp,
                    color = colors.inkColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                )
            }

            // Urdu Translation in Nastaliq
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = item.translationUrdu,
                    fontFamily = NastaliqFontFamily,
                    fontSize = 16.sp,
                    lineHeight = 28.sp,
                    color = colors.inkColor,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Reference / Citation
            HorizontalDivider(
                thickness = 0.8.dp,
                color = colors.dividerColor,
                modifier = Modifier.padding(top = 2.dp),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Text(
                    text = item.reference,
                    fontFamily = NastaliqFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = colors.accColor,
                    textAlign = TextAlign.End,
                )
            }
        }
    }
}

@Composable
private fun BookScanSectionContent(
    pages: List<HadithPage>,
    activePageNum: Int,
    showAll: Boolean,
    bookmarks: Set<Int>,
    onToggleBookmark: (Int) -> Unit,
    onSelectPage: (Int) -> Unit,
    onToggleShowAll: () -> Unit,
    onOpenFullscreen: (Int) -> Unit,
) {
    // Horizontal Page Carousel Chips
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NoorButton(
            text = if (showAll) "Single Page" else "All (${pages.size})",
            active = showAll,
            onClick = onToggleShowAll,
            testTag = "hadith_toggle_view_mode",
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
        )

        pages.forEach { page ->
            val isSelected = !showAll && page.pageNumber == activePageNum
            val isBookmarked = page.pageNumber in bookmarks
            val chipLabel = "Safha ${page.pageNumber}${if (isBookmarked) " ★" else ""}"
            NoorButton(
                text = chipLabel,
                active = isSelected,
                onClick = { onSelectPage(page.pageNumber) },
                testTag = "hadith_page_chip_${page.pageNumber}",
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 5.dp),
            )
        }
    }

    // Page Display
    if (showAll) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            pages.forEach { page ->
                HadithPageCard(
                    page = page,
                    isBookmarked = page.pageNumber in bookmarks,
                    onToggleBookmark = { onToggleBookmark(page.pageNumber) },
                    onOpenFullscreen = { onOpenFullscreen(page.pageNumber) },
                )
            }
        }
    } else {
        HadithCollection.getPage(activePageNum)?.let { currentPage ->
            HadithPageCard(
                page = currentPage,
                isBookmarked = currentPage.pageNumber in bookmarks,
                onToggleBookmark = { onToggleBookmark(currentPage.pageNumber) },
                onOpenFullscreen = { onOpenFullscreen(currentPage.pageNumber) },
            )
        }
    }
}

@Composable
private fun HadithPageCard(
    page: HadithPage,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onOpenFullscreen: () -> Unit,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val context = LocalContext.current
    var bitmap by remember(page.pageNumber) { mutableStateOf<ImageBitmap?>(null) }
    var isLoading by remember(page.pageNumber) { mutableStateOf(true) }

    LaunchedEffect(page.pageNumber) {
        isLoading = true
        bitmap = HadithPageLoader.loadImageBitmap(context, page.pageNumber, maxDimension = 1400)
        isLoading = false
    }

    NoorCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hadith_page_card_${page.pageNumber}"),
        contentPadding = PaddingValues(12.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Card Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.accColor.copy(alpha = 0.16f))
                            .border(1.dp, colors.accColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = "صفحہ ${page.pageNumber}",
                            fontFamily = NastaliqFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = colors.accColor,
                        )
                    }

                    Text(
                        text = page.titleEn,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = colors.inkColor,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("hadith_bookmark_page_${page.pageNumber}"),
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) colors.goldColor else colors.mutColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    Row(
                        modifier = Modifier
                            .testTag("hadith_fullscreen_button_${page.pageNumber}")
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.accColor)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                onClick = onOpenFullscreen,
                            )
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fullscreen,
                            contentDescription = stringResource(R.string.hadith_view_full),
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = stringResource(R.string.hadith_view_full),
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color.White,
                        )
                    }
                }
            }

            // Image Frame
            val bmp = bitmap
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.bgColor)
                    .border(1.dp, colors.dividerColor, RoundedCornerShape(12.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true),
                        onClick = onOpenFullscreen,
                    )
                    .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = colors.accColor,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                } else if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = "Safha ${page.pageNumber} — Hadith Sharif Scan",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.FillWidth,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Safha ${page.pageNumber} load nahi ho saka.",
                            fontFamily = NunitoFontFamily,
                            color = colors.mutColor,
                            fontSize = 12.sp,
                        )
                    }
                }
            }

            Text(
                text = "Asal Arabi aur Urdu matn · Tap card to open fullscreen zoom view",
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.5.sp,
                color = colors.mutColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * Fullscreen Interactive Zoomable Dialog for Hadith pages.
 * Supports pinch-to-zoom, pan, double-tap zoom, and flipping between pages 7 to 26.
 */
@Composable
private fun HadithFullscreenViewerDialog(
    initialPageNumber: Int,
    bookmarks: Set<Int>,
    onToggleBookmark: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var currentPageNumber by remember { mutableIntStateOf(initialPageNumber) }
    val colors = NoorThemeValues.tokens.colors
    val onAcc = MaterialTheme.colorScheme.onPrimary
    val context = LocalContext.current
    var bitmap by remember(currentPageNumber) { mutableStateOf<ImageBitmap?>(null) }
    var isLoading by remember(currentPageNumber) { mutableStateOf(true) }

    var scale by remember(currentPageNumber) { mutableFloatStateOf(1f) }
    var offsetX by remember(currentPageNumber) { mutableFloatStateOf(0f) }
    var offsetY by remember(currentPageNumber) { mutableFloatStateOf(0f) }

    LaunchedEffect(currentPageNumber) {
        isLoading = true
        bitmap = HadithPageLoader.loadImageBitmap(context, currentPageNumber, maxDimension = 2200)
        isLoading = false
    }

    val pageInfo = remember(currentPageNumber) {
        HadithCollection.getPage(currentPageNumber)
    }
    val isBookmarked = currentPageNumber in bookmarks

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bgColor)
                .testTag("hadith_fullscreen_dialog"),
        ) {
            // Fullscreen content area with pinch-to-zoom and pan
            val bmp = bitmap
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(currentPageNumber) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 4f)
                            if (scale > 1f) {
                                val maxPan = 800f * (scale - 1f)
                                offsetX = (offsetX + pan.x).coerceIn(-maxPan, maxPan)
                                offsetY = (offsetY + pan.y).coerceIn(-maxPan, maxPan)
                            } else {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        }
                    }
                    .pointerInput(currentPageNumber) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.2f) {
                                    scale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                } else {
                                    scale = 2.2f
                                }
                            },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = colors.accColor)
                } else if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = "Safha $currentPageNumber Fullscreen",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 64.dp)
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offsetX,
                                translationY = offsetY,
                            ),
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    Text(
                        text = "Image load nahi ho saki.",
                        color = colors.inkColor,
                        fontFamily = NunitoFontFamily,
                    )
                }
            }

            // Top Control Bar
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(colors.bgColor.copy(alpha = 0.92f), colors.bgColor.copy(alpha = 0.60f), Color.Transparent),
                        ),
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.accColor)
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.hadith_close_viewer),
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = onAcc,
                        )
                    }

                    IconButton(
                        onClick = { onToggleBookmark(currentPageNumber) },
                        modifier = Modifier.size(38.dp),
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) colors.accColor else colors.inkColor,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = pageInfo?.titleUrdu ?: "کتاب کا صفحہ $currentPageNumber",
                        fontFamily = NastaliqFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = colors.accColor,
                    )
                    Text(
                        text = "Safha $currentPageNumber / 26 · ${pageInfo?.section?.titleEn ?: ""}",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = colors.mutColor,
                    )
                }
            }

            // Bottom Navigation and Zoom Toolbar
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, colors.bgColor.copy(alpha = 0.80f), colors.bgColor.copy(alpha = 0.95f)),
                        ),
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Prev button
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (currentPageNumber > 7) colors.cardColor else colors.cardColor.copy(alpha = 0.4f))
                        .clickable(
                            enabled = currentPageNumber > 7,
                            onClick = {
                                if (currentPageNumber > 7) {
                                    currentPageNumber -= 1
                                    scale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            },
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Previous Page",
                        tint = if (currentPageNumber > 7) colors.inkColor else colors.mutColor.copy(alpha = 0.45f),
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Safha ${currentPageNumber - 1}",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (currentPageNumber > 7) colors.inkColor else colors.mutColor.copy(alpha = 0.45f),
                    )
                }

                // Zoom controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    IconButton(
                        onClick = {
                            scale = (scale - 0.4f).coerceAtLeast(1f)
                            if (scale == 1f) {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ZoomOut,
                            contentDescription = "Zoom out",
                            tint = colors.accColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    Text(
                        text = "${(scale * 100).toInt()}%",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = colors.mutColor,
                    )

                    IconButton(
                        onClick = {
                            scale = (scale + 0.4f).coerceAtMost(4f)
                        },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ZoomIn,
                            contentDescription = "Zoom in",
                            tint = colors.accColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                // Next button
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (currentPageNumber < 26) colors.cardColor else colors.cardColor.copy(alpha = 0.4f))
                        .clickable(
                            enabled = currentPageNumber < 26,
                            onClick = {
                                if (currentPageNumber < 26) {
                                    currentPageNumber += 1
                                    scale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            },
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Safha ${currentPageNumber + 1}",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (currentPageNumber < 26) colors.inkColor else colors.mutColor.copy(alpha = 0.45f),
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Next Page",
                        tint = if (currentPageNumber < 26) colors.inkColor else colors.mutColor.copy(alpha = 0.45f),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
