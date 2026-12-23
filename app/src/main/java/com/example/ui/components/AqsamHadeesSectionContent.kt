package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.material.icons.rounded.Info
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
import com.example.data.AqsamCategory
import com.example.data.AqsamHadeesCollection
import com.example.data.AqsamHadeesItem
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import kotlinx.coroutines.delay

@Composable
fun AqsamHadeesSectionContent(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategory: AqsamCategory,
    onSelectCategory: (AqsamCategory) -> Unit,
    bookmarks: Set<Int>,
    onToggleBookmark: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors

    val filteredItems = remember(searchQuery, selectedCategory) {
        AqsamHadeesCollection.search(searchQuery, selectedCategory)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Important clarification note banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.cardColor)
                .border(1.dp, colors.goldColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
        ) {
            Box(
                modifier = Modifier
                    .width(4.5.dp)
                    .fillMaxHeight()
                    .background(colors.goldColor),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = colors.goldColor,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "اہم وضاحت:",
                        fontFamily = NastaliqFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = colors.goldColor,
                    )
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = AqsamHadeesCollection.EXPLANATION_NOTE,
                        fontFamily = NastaliqFontFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 20.sp,
                        color = colors.inkColor,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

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
                    .testTag("hadith_aqsam_search_input"),
                placeholder = {
                    Text(
                        text = "اصطلاح یا وضاحت تلاش کریں…",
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
                    text = "${filteredItems.size} / 25",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = colors.accColor,
                )
            }
        }

        // Horizontal Category Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AqsamCategory.entries.forEach { cat ->
                val isSelected = cat == selectedCategory
                val chipShape = RoundedCornerShape(10.dp)
                val countLabel = when (cat) {
                    AqsamCategory.ALL -> " (25)"
                    AqsamCategory.AUTHENTICITY -> " (4)"
                    AqsamCategory.NARRATORS -> " (5)"
                    AqsamCategory.ATTRIBUTION -> " (3)"
                    AqsamCategory.CHAIN -> " (7)"
                    AqsamCategory.OTHER -> " (6)"
                }

                Box(
                    modifier = Modifier
                        .testTag("aqsam_cat_${cat.id}")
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
                        text = "${cat.shortTitle}$countLabel",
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
        if (filteredItems.isEmpty()) {
            NoorCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(24.dp),
            ) {
                Text(
                    text = "کوئی اصطلاح نہیں ملی۔",
                    fontFamily = NastaliqFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = colors.mutColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            // Grouped items by category if ALL is selected, otherwise render directly
            val categoriesToRender = if (selectedCategory == AqsamCategory.ALL) {
                AqsamCategory.entries.filter { it != AqsamCategory.ALL }
            } else {
                listOf(selectedCategory)
            }

            categoriesToRender.forEach { cat ->
                val catItems = filteredItems.filter { it.category == cat }
                if (catItems.isNotEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Section Group Header
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.accColor.copy(alpha = 0.08f))
                                .border(1.dp, colors.accColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = cat.titleUrdu,
                                fontFamily = NastaliqFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                lineHeight = 22.sp,
                                color = colors.accColor,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Right,
                            )
                        }

                        // Category cards list
                        catItems.forEach { item ->
                            AqsamHadeesCard(
                                item = item,
                                isBookmarked = item.number in bookmarks,
                                onToggleBookmark = { onToggleBookmark(item.number) },
                            )
                        }
                    }
                }
            }
        }

        // Bottom Scholarly Caution Note (علمی احتیاط)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.cardColor.copy(alpha = 0.7f))
                .border(1.dp, colors.dividerColor, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "علمی احتیاط:",
                    fontFamily = NastaliqFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = colors.mutColor,
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = AqsamHadeesCollection.CAUTION_NOTE,
                        fontFamily = NastaliqFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                        color = colors.mutColor,
                        textAlign = TextAlign.Right,
                    )
                }
            }
        }
    }
}

/**
 * Native card for an individual Hadith Classification term
 */
@Composable
private fun AqsamHadeesCard(
    item: AqsamHadeesItem,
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
            .testTag("aqsam_item_${item.number}")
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
            // Header Row: Number Badge, Term Title, Bookmark & Copy Button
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

                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = item.title,
                            fontFamily = NastaliqFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            lineHeight = 25.sp,
                            color = colors.inkColor,
                        )
                        Text(
                            text = item.category.shortTitle,
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp,
                            color = colors.accColor,
                        )
                    }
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
                            .testTag("aqsam_bookmark_button_${item.number}"),
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark term",
                            tint = if (isBookmarked) colors.goldColor else colors.mutColor,
                            modifier = Modifier.size(19.dp),
                        )
                    }

                    // Copy Button with live feedback
                    Row(
                        modifier = Modifier
                            .testTag("aqsam_copy_button_${item.number}")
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
                                    val clipText = "${item.title}:\n${item.definition}"
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText(item.title, clipText))
                                    copied = true
                                },
                            )
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = "Copy term definition",
                            tint = if (copied) Color.White else colors.accColor,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = if (copied) "کاپی ہوگیا ✓" else "کاپی",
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

            // Definition Text
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = item.definition,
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
