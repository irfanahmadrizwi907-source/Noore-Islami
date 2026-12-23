package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.NoorColors
import com.example.ui.theme.NoorPreset
import com.example.ui.theme.NoorSoftUiThemes
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.SoftUiThemePair
import com.example.ui.theme.neuInset
import com.example.ui.theme.neuRaised

@Composable
fun SoftUiThemesCard(
    activeColors: NoorColors,
    onApplyPreset: (NoorPreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = NoorThemeValues.colors

    NoorCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("studio_soft_ui_themes_card"),
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = stringResource(R.string.soft_ui_themes_title),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = colors.inkColor,
                )
                Text(
                    text = stringResource(R.string.soft_ui_themes_subtitle),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = colors.mutColor,
                )
            }

            NoorSoftUiThemes.forEachIndexed { index, pair ->
                if (index > 0) NoorDivider()
                SoftUiThemePairRow(
                    pair = pair,
                    activeColors = activeColors,
                    onApplyPreset = onApplyPreset,
                )
            }
        }
    }
}

@Composable
private fun SoftUiThemePairRow(
    pair: SoftUiThemePair,
    activeColors: NoorColors,
    onApplyPreset: (NoorPreset) -> Unit,
) {
    val colors = NoorThemeValues.colors
    val lightSelected = isPresetMatching(pair.light, activeColors)
    val darkSelected = isPresetMatching(pair.dark, activeColors)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(pair.light.colors.goldColor),
                )
                Text(
                    text = "${pair.number}. ${pair.name}",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = colors.inkColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (lightSelected || darkSelected) {
                Text(
                    text = if (lightSelected) stringResource(R.string.soft_ui_mode_light) else stringResource(R.string.soft_ui_mode_dark),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    color = colors.accColor,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SoftUiModeButton(
                label = stringResource(R.string.soft_ui_mode_light),
                isDarkButton = false,
                preset = pair.light,
                isSelected = lightSelected,
                testTag = "soft_ui_theme_${pair.number}_light",
                onClick = { onApplyPreset(pair.light) },
                modifier = Modifier.weight(1f),
            )
            SoftUiModeButton(
                label = stringResource(R.string.soft_ui_mode_dark),
                isDarkButton = true,
                preset = pair.dark,
                isSelected = darkSelected,
                testTag = "soft_ui_theme_${pair.number}_dark",
                onClick = { onApplyPreset(pair.dark) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SoftUiModeButton(
    label: String,
    isDarkButton: Boolean,
    preset: NoorPreset,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeColors = NoorThemeValues.colors
    val tokens = NoorThemeValues.tokens
    val shape = RoundedCornerShape(14.dp)
    val pColors = preset.colors

    val surfaceModifier = if (isSelected) {
        Modifier.neuInset(
            base = pColors.bgColor,
            isDark = pColors.isDark,
            depth = tokens.shadowDepth * 0.7f,
            corner = 14.dp,
            offset = 3.dp,
            blur = 6.dp,
            shadowLight = pColors.shadowLight,
            shadowDark = pColors.shadowDark,
        )
    } else {
        Modifier.neuRaised(
            base = pColors.cardColor,
            isDark = pColors.isDark,
            depth = tokens.shadowDepth * 0.55f,
            corner = 14.dp,
            offset = 3.dp,
            blur = 7.dp,
            shadowLight = pColors.shadowLight,
            shadowDark = pColors.shadowDark,
        )
    }

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .then(surfaceModifier)
            .clip(shape)
            .border(
                width = if (isSelected) 1.8.dp else 0.8.dp,
                color = if (isSelected) activeColors.accColor else pColors.goldColor.copy(alpha = 0.45f),
                shape = shape,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick,
            )
            .padding(horizontal = 9.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = if (isDarkButton) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                contentDescription = null,
                tint = pColors.goldColor,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = label,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                color = pColors.inkColor,
                maxLines = 1,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val swatches = listOf(
                pColors.bgColor,
                pColors.cardColor,
                pColors.cbColor,
                pColors.accColor,
                pColors.goldColor,
            )
            swatches.forEach { swatchColor ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(swatchColor)
                        .border(
                            width = 0.5.dp,
                            color = Color.White.copy(alpha = if (isDarkButton) 0.16f else 0.65f),
                            shape = RoundedCornerShape(4.dp),
                        ),
                )
            }
        }
    }
}

private fun isPresetMatching(preset: NoorPreset, active: NoorColors): Boolean =
    preset.colors.bg.equals(active.bg, ignoreCase = true) &&
        preset.colors.acc.equals(active.acc, ignoreCase = true)
