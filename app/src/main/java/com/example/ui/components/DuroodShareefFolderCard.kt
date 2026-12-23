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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DuroodCategory
import com.example.data.DuroodItem
import com.example.data.DuroodShareefCollection
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import kotlinx.coroutines.delay

@Composable
fun DuroodShareefFolderCard(
    selectedDuroodId: String?,
    onSelectDurood: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = NoorThemeValues.colors
    val context = LocalContext.current
    var folderExpanded by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategoryName by rememberSaveable { mutableStateOf("ALL") }
    var expandedCardId by rememberSaveable { mutableStateOf<String?>(null) }
    var copiedItemId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(copiedItemId) {
        if (copiedItemId != null) {
            delay(1500L)
            copiedItemId = null
        }
    }

    val activeCategory: DuroodCategory? = remember(selectedCategoryName) {
        DuroodCategory.entries.firstOrNull { it.name == selectedCategoryName }
    }

    val filteredItems = remember(searchQuery, activeCategory) {
        val q = searchQuery.trim().lowercase()
        DuroodShareefCollection.ALL.filter { item ->
            val matchesCategory = activeCategory == null || item.category == activeCategory
            val matchesQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.arabic.lowercase().contains(q) ||
                item.transliteration.lowercase().contains(q) ||
                item.meaning.lowercase().contains(q)
            matchesCategory && matchesQuery
        }
    }

    NoorCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("tasbeeh_durood_folder_card"),
        contentPadding = PaddingValues(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Folder Header + Expand Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.accColor.copy(alpha = if (colors.isDark) 0.24f else 0.14f))
                        .border(1.2.dp, colors.goldColor.copy(alpha = 0.72f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "☾✦",
                        fontSize = 13.sp,
                        color = colors.goldColor,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.durood_folder_title),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = colors.inkColor,
                    )
                    Text(
                        text = stringResource(R.string.durood_folder_subtitle),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = colors.mutColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    modifier = Modifier
                        .testTag("tasbeeh_durood_toggle")
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.bgColor.copy(alpha = 0.65f))
                        .border(
                            width = 1.dp,
                            color = colors.goldColor.copy(alpha = if (folderExpanded) 0.75f else 0.35f),
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = { folderExpanded = !folderExpanded },
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (folderExpanded) R.string.durood_folder_close else R.string.durood_folder_open,
                        ),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = colors.accColor,
                    )
                    Icon(
                        imageVector = if (folderExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = stringResource(
                            if (folderExpanded) R.string.durood_folder_close else R.string.durood_folder_open,
                        ),
                        tint = colors.accColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Quick Horizontal Durood Shareef Picker Strip (always ready)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DuroodShareefCollection.ALL.forEach { item ->
                    NoorButton(
                        text = item.title,
                        active = item.id == selectedDuroodId,
                        onClick = { onSelectDurood(item.id) },
                        testTag = "durood_quick_${item.id}",
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            // Expandable Full Durood Shareef Library inside the Folder
            AnimatedVisibility(visible = folderExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.durood_search_hint),
                                fontFamily = NunitoFontFamily,
                                fontSize = 12.sp,
                                color = colors.mutColor,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.durood_search_hint),
                                tint = colors.accColor,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accColor,
                            unfocusedBorderColor = colors.dividerColor,
                            focusedTextColor = colors.inkColor,
                            unfocusedTextColor = colors.inkColor,
                            cursorColor = colors.accColor,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("durood_search_input"),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NoorButton(
                            text = stringResource(R.string.durood_all_category),
                            active = selectedCategoryName == "ALL",
                            onClick = { selectedCategoryName = "ALL" },
                            testTag = "durood_cat_all",
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        )
                        DuroodCategory.entries.forEach { cat ->
                            NoorButton(
                                text = cat.label,
                                active = selectedCategoryName == cat.name,
                                onClick = { selectedCategoryName = cat.name },
                                testTag = "durood_cat_${cat.name.lowercase()}",
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }

                    if (filteredItems.isEmpty()) {
                        Text(
                            text = stringResource(R.string.durood_empty_search),
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = colors.mutColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                        )
                    } else {
                        DuroodCategory.entries.forEach { category ->
                            val groupItems = filteredItems.filter { it.category == category }
                            if (groupItems.isNotEmpty()) {
                                Text(
                                    text = category.groupTitle,
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    color = colors.accColor,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
                                )
                                groupItems.forEach { item ->
                                    val isCountActive = item.id == selectedDuroodId
                                    val isCardOpen = expandedCardId == item.id || isCountActive
                                    DuroodListEntryCard(
                                        item = item,
                                        isActive = isCountActive,
                                        isExpanded = isCardOpen,
                                        isCopied = copiedItemId == item.id,
                                        onToggleExpand = {
                                            expandedCardId = if (isCardOpen && !isCountActive) null else item.id
                                            onSelectDurood(item.id)
                                        },
                                        onUseInCounter = { onSelectDurood(item.id) },
                                        onCopyArabic = {
                                            copyArabicToClipboard(context, item.arabic)
                                            copiedItemId = item.id
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DuroodListEntryCard(
    item: DuroodItem,
    isActive: Boolean,
    isExpanded: Boolean,
    isCopied: Boolean,
    onToggleExpand: () -> Unit,
    onUseInCounter: () -> Unit,
    onCopyArabic: () -> Unit,
) {
    val colors = NoorThemeValues.colors
    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("durood_card_${item.id}")
            .clip(cardShape)
            .background(
                if (isActive) {
                    colors.accColor.copy(alpha = if (colors.isDark) 0.16f else 0.09f)
                } else {
                    colors.bgColor.copy(alpha = 0.55f)
                },
            )
            .border(
                width = if (isActive) 1.3.dp else 0.8.dp,
                color = if (isActive) colors.goldColor.copy(alpha = 0.82f) else colors.dividerColor,
                shape = cardShape,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = onToggleExpand,
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (isActive) colors.accColor else colors.mutColor.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${item.number}.",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    color = if (isActive) Color.White else colors.inkColor,
                )
            }

            Text(
                text = item.title,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = colors.inkColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isActive) colors.accColor else colors.accColor.copy(alpha = 0.14f),
                    )
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            ) {
                Text(
                    text = if (isActive) stringResource(R.string.watch_dials_active) else "View",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = if (isActive) Color.White else colors.accColor,
                )
            }
        }

        AnimatedVisibility(visible = isExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colors.dividerColor),
                )

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = item.arabic,
                        fontFamily = ArabicQuranFontFamily,
                        fontSize = 21.sp,
                        lineHeight = 38.sp,
                        color = colors.inkColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Text(
                    text = item.transliteration,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = colors.accColor,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = item.meaning,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    color = colors.mutColor,
                    textAlign = TextAlign.Center,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                ) {
                    Row(
                        modifier = Modifier
                            .testTag("durood_select_${item.id}")
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(colors.accColor)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                onClick = onUseInCounter,
                            )
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        if (isActive) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Text(
                            text = stringResource(
                                if (isActive) R.string.durood_counting_active else R.string.durood_use_counter,
                            ),
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = Color.White,
                        )
                    }

                    Row(
                        modifier = Modifier
                            .testTag("durood_copy_${item.id}")
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(colors.cardColor)
                            .border(1.dp, colors.goldColor.copy(alpha = 0.65f), RoundedCornerShape(50))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                onClick = onCopyArabic,
                            )
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.durood_copy_arabic),
                            tint = colors.inkColor,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = stringResource(
                                if (isCopied) R.string.durood_copied else R.string.durood_copy_arabic,
                            ),
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = colors.inkColor,
                        )
                    }
                }
            }
        }
    }
}

internal fun copyArabicToClipboard(context: Context, arabicText: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText("Durood Shareef", arabicText))
}
