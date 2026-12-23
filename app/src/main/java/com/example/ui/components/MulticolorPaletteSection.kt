package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.MulticolorPalette
import com.example.ui.theme.NoorMulticolorPalettes
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.parseHexColor

private data class QuickTargetSlot(
    val key: String,
    val label: String,
)

private val QuickTargetSlots = listOf(
    QuickTargetSlot("acc", "Accent"),
    QuickTargetSlot("bg", "Background"),
    QuickTargetSlot("card", "Card"),
    QuickTargetSlot("gold", "Gold"),
    QuickTargetSlot("ca", "Clock A"),
    QuickTargetSlot("cb", "Clock B"),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MulticolorPalettesCard(
    currentColorsHex: (String) -> String,
    onApplySwatch: (slotKey: String, hex: String) -> Unit,
    onApplyGradient: (startHex: String, endHex: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = NoorThemeValues.colors
    var selectedSlotKey by remember { mutableStateOf("acc") }

    NoorCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("studio_multicolor_palettes_card"),
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = stringResource(R.string.multicolor_palettes_title),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = colors.inkColor,
                )
                Text(
                    text = stringResource(R.string.multicolor_palettes_subtitle),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = colors.mutColor,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.multicolor_apply_to),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = colors.mutColor,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    QuickTargetSlots.forEach { target ->
                        NoorButton(
                            text = target.label,
                            active = selectedSlotKey == target.key,
                            onClick = { selectedSlotKey = target.key },
                            testTag = "swatch_target_${target.key}",
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            NoorMulticolorPalettes.forEachIndexed { index, palette ->
                if (index > 0) NoorDivider()
                PaletteBlock(
                    palette = palette,
                    activeSlotHex = currentColorsHex(selectedSlotKey),
                    onSwatchClick = { hex -> onApplySwatch(selectedSlotKey, hex) },
                    onGradientClick = onApplyGradient,
                )
            }
        }
    }
}

@Composable
private fun PaletteBlock(
    palette: MulticolorPalette,
    activeSlotHex: String,
    onSwatchClick: (String) -> Unit,
    onGradientClick: (startHex: String, endHex: String) -> Unit,
) {
    val colors = NoorThemeValues.colors

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = palette.name,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = colors.inkColor,
            )
            Text(
                text = palette.subtitle,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.5.sp,
                color = colors.mutColor,
            )
        }

        // Row of 5 capsule swatches matching the reference palette sheet
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            palette.swatches.forEach { swatch ->
                val isSelected = swatch.hex.equals(activeSlotHex, ignoreCase = true)
                val pillColor = parseHexColor(swatch.hex)
                val swatchTag = "swatch_${swatch.hex.removePrefix("#").lowercase()}"

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .testTag(swatchTag)
                        .minimumInteractiveComponentSize()
                        .semantics { contentDescription = "${swatch.label} ${swatch.hex}" }
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = { onSwatchClick(swatch.hex) },
                        )
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(62.dp)
                            .neumorphicOuter(
                                cornerRadius = 17.dp,
                                shadowDark = colors.shadowDark,
                                shadowLight = colors.shadowLight,
                                elevationDp = 3.5.dp,
                                shadowDepth = 0.9f,
                            )
                            .clip(RoundedCornerShape(17.dp))
                            .background(pillColor)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.2.dp,
                                color = if (isSelected) colors.inkColor else colors.rimHighlightColor,
                                shape = RoundedCornerShape(17.dp),
                            ),
                    )
                    Text(
                        text = swatch.hex,
                        fontFamily = NunitoFontFamily,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                        fontSize = 8.5.sp,
                        color = if (isSelected) colors.inkColor else colors.mutColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
        }

        // Row of 5 soft gradient orbs — tap to apply gradient start & end to the clock card
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            palette.swatches.forEachIndexed { idx, swatch ->
                val startColor = parseHexColor(swatch.hex)
                val endColor = parseHexColor(swatch.gradientEndHex)
                val orbTag = "gradient_orb_${palette.name.lowercase().replace(" ", "_")}_$idx"

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .testTag(orbTag)
                        .minimumInteractiveComponentSize()
                        .semantics {
                            contentDescription = "${palette.name} gradient ${swatch.hex} to ${swatch.gradientEndHex}"
                        }
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 24.dp),
                            onClick = { onGradientClick(swatch.hex, swatch.gradientEndHex) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .neumorphicOuter(
                                cornerRadius = 999.dp,
                                shadowDark = colors.shadowDark,
                                shadowLight = colors.shadowLight,
                                elevationDp = 3.5.dp,
                                shadowDepth = 0.9f,
                            )
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(startColor, endColor),
                                ),
                            )
                            .border(1.2.dp, colors.rimHighlightColor, CircleShape),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))
    }
}
