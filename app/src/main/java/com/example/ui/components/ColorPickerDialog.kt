package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.normalizeHex
import com.example.ui.theme.parseHexColor
import com.example.ui.theme.toHexString
import kotlin.math.roundToInt

@Composable
fun ColorPickerDialog(
    title: String,
    initialHex: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val colors = NoorThemeValues.colors
    val initialColor = remember(initialHex) { parseHexColor(initialHex) }
    val initialArgb = initialColor.toArgb()

    var red by remember(initialHex) { mutableFloatStateOf(((initialArgb shr 16) and 0xFF).toFloat()) }
    var green by remember(initialHex) { mutableFloatStateOf(((initialArgb shr 8) and 0xFF).toFloat()) }
    var blue by remember(initialHex) { mutableFloatStateOf((initialArgb and 0xFF).toFloat()) }
    var hexInput by remember(initialHex) { mutableStateOf(initialColor.toHexString()) }

    val previewColor = Color(
        red = red.roundToInt().coerceIn(0, 255) / 255f,
        green = green.roundToInt().coerceIn(0, 255) / 255f,
        blue = blue.roundToInt().coerceIn(0, 255) / 255f,
    )

    Dialog(onDismissRequest = onDismiss) {
        NoorCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            elevationDp = 8.dp,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = colors.inkColor,
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(previewColor)
                            .border(2.dp, colors.mutColor, CircleShape),
                    )
                }

                RgbSliderRow("R", red, Color(0xFFD65A5A)) {
                    red = it
                    hexInput = Color(it.roundToInt(), green.roundToInt(), blue.roundToInt()).toHexString()
                }
                RgbSliderRow("G", green, Color(0xFF5A9E6F)) {
                    green = it
                    hexInput = Color(red.roundToInt(), it.roundToInt(), blue.roundToInt()).toHexString()
                }
                RgbSliderRow("B", blue, Color(0xFF5B87A8)) {
                    blue = it
                    hexInput = Color(red.roundToInt(), green.roundToInt(), it.roundToInt()).toHexString()
                }

                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { value ->
                        hexInput = value
                        normalizeHex(value)?.let { norm ->
                            val argb = parseHexColor(norm).toArgb()
                            red = ((argb shr 16) and 0xFF).toFloat()
                            green = ((argb shr 8) and 0xFF).toFloat()
                            blue = (argb and 0xFF).toFloat()
                        }
                    },
                    label = { Text("Hex (#RRGGBB)", fontFamily = NunitoFontFamily) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("color_hex_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accColor,
                        unfocusedBorderColor = colors.mutColor.copy(alpha = 0.6f),
                        focusedTextColor = colors.inkColor,
                        unfocusedTextColor = colors.inkColor,
                        focusedLabelColor = colors.accColor,
                        unfocusedLabelColor = colors.mutColor,
                    ),
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                ) {
                    NoorButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        testTag = "color_picker_cancel",
                    )
                    NoorButton(
                        text = "Apply",
                        active = true,
                        onClick = { onConfirm(previewColor.toHexString()) },
                        testTag = "color_picker_apply",
                    )
                }
            }
        }
    }
}

@Composable
private fun RgbSliderRow(
    label: String,
    value: Float,
    tint: Color,
    onValueChange: (Float) -> Unit,
) {
    val colors = NoorThemeValues.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            color = colors.mutColor,
            modifier = Modifier.padding(end = 2.dp),
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..255f,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = tint,
                activeTrackColor = tint,
                inactiveTrackColor = colors.ringColor,
            ),
        )
        Text(
            text = value.roundToInt().toString().padStart(3, ' '),
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = colors.inkColor,
        )
    }
}
