package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LocalizedLabels
import com.example.data.NoorUiState
import com.example.data.WatchDial
import com.example.data.WatchDialCategory
import com.example.ui.components.CustomDialFontSelector
import com.example.ui.components.NoorBackButton
import com.example.ui.components.NoorCard
import com.example.ui.components.WatchDialFace
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import java.util.TimeZone

@Composable
fun WatchDialsScreen(
    state: NoorUiState,
    labels: LocalizedLabels,
    onSelectDial: (String) -> Unit,
    onUpdateCustomDialName: (String) -> Unit,
    onUpdateCustomDialTopLabel: (String) -> Unit,
    onUpdateCustomDialFont: (String) -> Unit,
    onPickCustomDialImage: (Uri) -> Unit,
    onResetCustomDialImage: () -> Unit,
    onToggleBezelCrown: () -> Unit,
    onToggleGlass: () -> Unit,
    onToggleMarkers: () -> Unit,
    onBack: () -> Unit,
) {
    val colors = NoorThemeValues.colors
    val tokens = NoorThemeValues.tokens
    val activeTimeZone = remember(state.timeZoneId) { TimeZone.getTimeZone(state.timeZoneId) }
    val selectedDial = remember(state.selectedWatchDialId) { WatchDial.fromId(state.selectedWatchDialId) }
    var selectedCategory by remember { mutableStateOf(WatchDialCategory.ALL) }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onPickCustomDialImage(uri)
        }
    }

    val filteredDials = remember(selectedCategory) {
        if (selectedCategory == WatchDialCategory.ALL) {
            WatchDial.ALL_DIALS
        } else {
            WatchDial.ALL_DIALS.filter { it.category == selectedCategory }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("watch_dials_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header row with Back button, folder title, and dial count badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NoorBackButton(label = labels.back, onClick = onBack)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.watch_dials_title),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp,
                    color = colors.inkColor,
                    maxLines = 1,
                )
                Text(
                    text = stringResource(R.string.watch_dials_subtitle),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = colors.mutColor,
                    maxLines = 1,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(colors.accColor.copy(alpha = if (colors.isDark) 0.25f else 0.14f))
                    .border(
                        width = 1.dp,
                        color = colors.accColor.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(50),
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "${WatchDial.ALL_DIALS.size} Dials",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = colors.accColor,
                )
            }
        }

        // Live Hero Preview Card
        NoorCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("watch_dial_hero_preview"),
            contentPadding = PaddingValues(18.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(204.dp)
                        .clip(CircleShape)
                        .background(
                            if (selectedDial.isDarkFace || (selectedDial.drawableRes == null && !selectedDial.isCustomEditable && colors.isDark)) {
                                Color(0xFF141819)
                            } else {
                                Color(0xFFFAF8F4)
                            },
                        )
                        .border(
                            width = 2.dp,
                            color = colors.accColor.copy(alpha = 0.55f),
                            shape = CircleShape,
                        )
                        .padding(6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    WatchDialFace(
                        dial = selectedDial,
                        nowMillis = state.nowMillis,
                        timeZone = activeTimeZone,
                        isDark = colors.isDark,
                        customName = state.customDialName,
                        customTopLabel = state.customDialTopLabel,
                        customFontId = state.customDialFontId,
                        customImagePath = state.customDialImagePath,
                        customImageVersion = state.customDialImageVersion,
                        showBezelAndCrown = state.watchShowBezelCrown,
                        showGlassSheen = state.watchShowGlass,
                        showOverlayMarkers = state.watchShowMarkers,
                        modifier = Modifier.size(192.dp),
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = selectedDial.titleEn,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = colors.inkColor,
                    )
                    Text(
                        text = selectedDial.titleUr,
                        fontFamily = NastaliqFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                        color = colors.mutColor,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colors.accColor.copy(alpha = if (colors.isDark) 0.25f else 0.14f))
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = colors.accColor,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = stringResource(R.string.watch_dials_active),
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = colors.accColor,
                        )
                    }

                    // Quick shortcut button to open Custom Name & Photo editor from anywhere
                    if (!selectedDial.isCustomEditable) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("watch_dial_open_custom_shortcut")
                                .clip(RoundedCornerShape(50))
                                .border(
                                    width = 1.dp,
                                    color = colors.accColor.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(50),
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = true),
                                    onClick = { onSelectDial(WatchDial.CUSTOM_PHOTO_NAME.id) },
                                )
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = colors.inkColor,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "Custom Dial",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = colors.inkColor,
                            )
                        }
                    }
                }

                // Live Watch Hardware toggles (Bezel & Crown, Glass / Crystal, Hour & Minute Markers)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WatchStyleToggleChip(
                        label = stringResource(R.string.watch_opt_bezel),
                        checked = state.watchShowBezelCrown,
                        testTag = "watch_toggle_bezel",
                        onClick = onToggleBezelCrown,
                    )
                    WatchStyleToggleChip(
                        label = stringResource(R.string.watch_opt_glass),
                        checked = state.watchShowGlass,
                        testTag = "watch_toggle_glass",
                        onClick = onToggleGlass,
                    )
                    WatchStyleToggleChip(
                        label = stringResource(R.string.watch_opt_markers),
                        checked = state.watchShowMarkers,
                        testTag = "watch_toggle_markers",
                        onClick = onToggleMarkers,
                    )
                }
            }
        }

        // Custom Name & Photo Editor Card (shown live when Custom Photo & Name dial is active)
        AnimatedVisibility(visible = selectedDial.isCustomEditable) {
            NoorCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_dial_editor_card"),
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(colors.accColor.copy(alpha = if (colors.isDark) 0.28f else 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    tint = colors.accColor,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Text(
                                text = stringResource(R.string.custom_dial_editor_title),
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = colors.inkColor,
                            )
                        }
                    }

                    // Photo picker & Reset Kaaba buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accColor,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("custom_dial_pick_photo_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.custom_dial_pick_photo),
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                            )
                        }

                        if (!state.customDialImagePath.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = onResetCustomDialImage,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                modifier = Modifier.testTag("custom_dial_reset_photo_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.custom_dial_reset_photo),
                                    tint = colors.inkColor,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.custom_dial_reset_photo),
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = colors.inkColor,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    // Bottom Name Text Field (supports Urdu, Arabic, Hindi, English)
                    val fieldColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accColor,
                        unfocusedBorderColor = colors.inkColor.copy(alpha = 0.22f),
                        focusedLabelColor = colors.accColor,
                        unfocusedLabelColor = colors.mutColor,
                        focusedTextColor = colors.inkColor,
                        unfocusedTextColor = colors.inkColor,
                        cursorColor = colors.accColor,
                    )

                    OutlinedTextField(
                        value = state.customDialName,
                        onValueChange = onUpdateCustomDialName,
                        label = {
                            Text(
                                text = stringResource(R.string.custom_dial_name_label),
                                fontFamily = NunitoFontFamily,
                                fontSize = 12.sp,
                            )
                        },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.custom_dial_name_hint),
                                fontFamily = NunitoFontFamily,
                                fontSize = 12.5.sp,
                                color = colors.mutColor.copy(alpha = 0.7f),
                            )
                        },
                        textStyle = TextStyle(
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = colors.inkColor,
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_dial_name_input"),
                    )

                    // 9 Embedded Urdu / Arabic Fonts (strictly for Custom Photo & Name dial only)
                    CustomDialFontSelector(
                        selectedFontId = state.customDialFontId,
                        previewName = state.customDialName,
                        onSelectFont = onUpdateCustomDialFont,
                    )

                    // Optional Top Label (just under ۱۲)
                    OutlinedTextField(
                        value = state.customDialTopLabel,
                        onValueChange = onUpdateCustomDialTopLabel,
                        label = {
                            Text(
                                text = stringResource(R.string.custom_dial_top_label),
                                fontFamily = NunitoFontFamily,
                                fontSize = 12.sp,
                            )
                        },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.custom_dial_top_hint),
                                fontFamily = NunitoFontFamily,
                                fontSize = 12.5.sp,
                                color = colors.mutColor.copy(alpha = 0.7f),
                            )
                        },
                        textStyle = TextStyle(
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = colors.inkColor,
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_dial_top_input"),
                    )

                    Text(
                        text = stringResource(R.string.custom_dial_hint),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = colors.mutColor,
                    )
                }
            }
        }

        // Category Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WatchDialCategory.entries.forEach { category ->
                val isSelected = selectedCategory == category
                val chipShape = RoundedCornerShape(50)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("watch_filter_${category.name.lowercase()}")
                        .clip(chipShape)
                        .background(
                            if (isSelected) {
                                colors.accColor
                            } else {
                                colors.cardColor
                            },
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) colors.accColor else colors.rimHighlightColor,
                            shape = chipShape,
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = { selectedCategory = category },
                        )
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = category.labelEn,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = if (isSelected) Color.White else colors.inkColor,
                        maxLines = 1,
                    )
                }
            }
        }

        // 2-Column Watch Dial Grid
        val rows = remember(filteredDials) { filteredDials.chunked(2) }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            rows.forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { dial ->
                        val isSelected = dial.id == selectedDial.id
                        WatchDialGridCard(
                            dial = dial,
                            isSelected = isSelected,
                            nowMillis = state.nowMillis,
                            timeZone = activeTimeZone,
                            isDark = colors.isDark,
                            customName = state.customDialName,
                            customTopLabel = state.customDialTopLabel,
                            customFontId = state.customDialFontId,
                            customImagePath = state.customDialImagePath,
                            customImageVersion = state.customDialImageVersion,
                            showBezelAndCrown = state.watchShowBezelCrown,
                            showGlassSheen = state.watchShowGlass,
                            showOverlayMarkers = state.watchShowMarkers,
                            accentColor = colors.accColor,
                            inkColor = colors.inkColor,
                            mutColor = colors.mutColor,
                            cornerRadiusDp = tokens.cornerRadius,
                            onClick = { onSelectDial(dial.id) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun WatchStyleToggleChip(
    label: String,
    checked: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    val colors = NoorThemeValues.colors
    val shape = RoundedCornerShape(50)
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clip(shape)
            .background(
                if (checked) {
                    colors.accColor.copy(alpha = if (colors.isDark) 0.28f else 0.16f)
                } else {
                    colors.cardColor
                },
            )
            .border(
                width = 1.dp,
                color = if (checked) colors.accColor.copy(alpha = 0.70f) else colors.rimHighlightColor,
                shape = shape,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = colors.accColor,
                modifier = Modifier.size(13.dp),
            )
        }
        Text(
            text = label,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            color = if (checked) colors.accColor else colors.mutColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun WatchDialGridCard(
    dial: WatchDial,
    isSelected: Boolean,
    nowMillis: Long,
    timeZone: TimeZone,
    isDark: Boolean,
    customName: String,
    customTopLabel: String,
    customFontId: String,
    customImagePath: String?,
    customImageVersion: Long,
    showBezelAndCrown: Boolean,
    showGlassSheen: Boolean,
    showOverlayMarkers: Boolean,
    accentColor: Color,
    inkColor: Color,
    mutColor: Color,
    cornerRadiusDp: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(cornerRadiusDp)
    Box(
        modifier = modifier
            .testTag("watch_dial_option_${dial.id}")
            .then(
                if (isSelected) {
                    Modifier.border(width = 2.dp, color = accentColor, shape = cardShape)
                } else {
                    Modifier
                },
            ),
    ) {
        NoorCard(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = onClick,
                ),
            contentPadding = PaddingValues(12.dp),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                if (dial.isCustomEditable && !isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(RoundedCornerShape(50))
                            .background(accentColor.copy(alpha = if (isDark) 0.28f else 0.14f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = "EDIT",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 8.5.sp,
                            color = accentColor,
                        )
                    }
                } else if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(accentColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = stringResource(R.string.watch_dials_active),
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .background(
                                if (dial.isDarkFace || (dial.drawableRes == null && !dial.isCustomEditable && isDark)) {
                                    Color(0xFF141819)
                                } else {
                                    Color(0xFFFAF8F4)
                                },
                            )
                            .padding(3.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        WatchDialFace(
                            dial = dial,
                            nowMillis = nowMillis,
                            timeZone = timeZone,
                            isDark = isDark,
                            customName = customName,
                            customTopLabel = customTopLabel,
                            customFontId = customFontId,
                            customImagePath = customImagePath,
                            customImageVersion = customImageVersion,
                            showBezelAndCrown = showBezelAndCrown,
                            showGlassSheen = showGlassSheen,
                            showOverlayMarkers = showOverlayMarkers,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Text(
                            text = dial.titleEn,
                            fontFamily = NunitoFontFamily,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = if (isSelected) accentColor else inkColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = dial.titleUr,
                            fontFamily = NastaliqFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            lineHeight = 19.sp,
                            color = mutColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
