package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CustomDialFont
import com.example.data.DEFAULT_CUSTOM_DIAL_NAME
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.neuInset
import com.example.ui.theme.neuRaised

private val customDialFontFamilyCache: Map<CustomDialFont, FontFamily> =
    CustomDialFont.entries.associateWith { font ->
        FontFamily(Font(font.fontRes, FontWeight.Normal))
    }

/** Resolves the embedded [FontFamily] strictly for the custom photo & name watch dial. */
fun resolveCustomDialFontFamily(font: CustomDialFont): FontFamily =
    customDialFontFamilyCache.getValue(font)

fun resolveCustomDialFontFamily(fontId: String): FontFamily =
    resolveCustomDialFontFamily(CustomDialFont.fromId(fontId))

@Composable
fun CustomDialFontSelector(
    selectedFontId: String,
    previewName: String,
    onSelectFont: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = NoorThemeValues.colors
    val tokens = NoorThemeValues.tokens
    val selectedFont = remember(selectedFontId) { CustomDialFont.fromId(selectedFontId) }
    val sampleText = remember(previewName) {
        val trimmed = previewName.trim()
        val hasRtl = trimmed.any { ch ->
            val dir = Character.getDirectionality(ch)
            dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT ||
                dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC
        }
        if (hasRtl && trimmed.isNotEmpty()) trimmed else DEFAULT_CUSTOM_DIAL_NAME
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("custom_dial_font_selector"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.TextFields,
                    contentDescription = null,
                    tint = colors.accColor,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(R.string.custom_dial_font_label),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp,
                    color = colors.inkColor,
                )
            }
            Text(
                text = selectedFont.displayName,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                color = colors.accColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 8.dp),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 8.dp, horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CustomDialFont.entries.forEach { font ->
                val isSelected = font.id == selectedFont.id
                val family = remember(font) { resolveCustomDialFontFamily(font) }
                val weight = if (font.useSyntheticBold) FontWeight.Bold else FontWeight.Normal
                val shape = RoundedCornerShape(16.dp)

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .widthIn(min = 112.dp, max = 172.dp)
                        .testTag("custom_dial_font_${font.id}")
                        .then(
                            if (isSelected) {
                                Modifier.neuInset(
                                    base = colors.bgColor,
                                    isDark = colors.isDark,
                                    depth = tokens.shadowDepth * 0.7f,
                                    corner = 16.dp,
                                    offset = 3.dp,
                                    blur = 7.dp,
                                    shadowLight = colors.shadowLight,
                                    shadowDark = colors.shadowDark,
                                )
                            } else {
                                Modifier.neuRaised(
                                    base = colors.bgColor,
                                    isDark = colors.isDark,
                                    depth = tokens.shadowDepth * 0.55f,
                                    corner = 16.dp,
                                    offset = 3.dp,
                                    blur = 7.dp,
                                    shadowLight = colors.shadowLight,
                                    shadowDark = colors.shadowDark,
                                )
                            },
                        )
                        .clip(shape)
                        .background(
                            if (isSelected) {
                                colors.accColor.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
                            } else {
                                Color.Transparent
                            },
                        )
                        .border(
                            width = if (isSelected) 1.5.dp else 0.8.dp,
                            color = if (isSelected) colors.accColor else colors.rimHighlightColor.copy(alpha = 0.55f),
                            shape = shape,
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = { onSelectFont(font.id) },
                        )
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Text(
                                text = "۱۲",
                                fontFamily = family,
                                fontWeight = weight,
                                fontSize = 15.sp,
                                lineHeight = 24.sp,
                                color = if (isSelected) colors.accColor else colors.inkColor,
                                maxLines = 1,
                            )
                            Text(
                                text = sampleText,
                                fontFamily = family,
                                fontWeight = weight,
                                fontSize = 15.sp,
                                lineHeight = 24.sp,
                                color = if (isSelected) colors.accColor else colors.inkColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(13.dp)
                                        .clip(CircleShape)
                                        .background(colors.accColor),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(9.dp),
                                    )
                                }
                            }
                            Text(
                                text = font.displayName,
                                fontFamily = NunitoFontFamily,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontSize = 10.sp,
                                color = if (isSelected) colors.accColor else colors.mutColor,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
