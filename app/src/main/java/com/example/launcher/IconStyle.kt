package com.example.launcher

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.NoorCard
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.neuRaised
import kotlin.math.roundToInt

enum class IconShapeOption(val id: String, val label: String) {
    CIRCLE("circle", "Circle"),
    SQUIRCLE("squircle", "Squircle"),
    ROUNDED_SQUARE("rounded_square", "Rounded");

    fun toShape(): Shape = when (this) {
        CIRCLE -> CircleShape
        SQUIRCLE -> RoundedCornerShape(percent = 34)
        ROUNDED_SQUARE -> RoundedCornerShape(percent = 20)
    }

    fun cornerDpFor(sizeDp: Dp): Dp = when (this) {
        CIRCLE -> sizeDp / 2f
        SQUIRCLE -> sizeDp * 0.34f
        ROUNDED_SQUARE -> sizeDp * 0.20f
    }

    companion object {
        fun fromId(id: String?): IconShapeOption =
            entries.firstOrNull { it.id == id } ?: SQUIRCLE
    }
}

/**
 * SharedPreferences storage for drawer & folder icon shape, size (40dp–64dp), and monochrome tint mode.
 */
class IconStyleSettings(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private var _shape by mutableStateOf(IconShapeOption.fromId(prefs.getString(KEY_SHAPE, null)))
    val shape: IconShapeOption get() = _shape

    private var _sizeDp by mutableFloatStateOf(
        prefs.getFloat(KEY_SIZE_DP, DEFAULT_SIZE_DP).coerceIn(MIN_SIZE_DP, MAX_SIZE_DP),
    )
    val sizeDp: Float get() = _sizeDp

    private var _monochrome by mutableStateOf(prefs.getBoolean(KEY_MONO, false))
    val monochrome: Boolean get() = _monochrome

    fun setShape(option: IconShapeOption) {
        _shape = option
        prefs.edit().putString(KEY_SHAPE, option.id).apply()
    }

    fun setSizeDp(value: Float) {
        val clamped = value.coerceIn(MIN_SIZE_DP, MAX_SIZE_DP)
        _sizeDp = clamped
        prefs.edit().putFloat(KEY_SIZE_DP, clamped).apply()
    }

    fun setMonochrome(enabled: Boolean) {
        _monochrome = enabled
        prefs.edit().putBoolean(KEY_MONO, enabled).apply()
    }

    companion object {
        const val MIN_SIZE_DP = 40f
        const val MAX_SIZE_DP = 64f
        const val DEFAULT_SIZE_DP = 54f
        private const val PREFS_NAME = "noor_launcher_prefs"
        private const val KEY_SHAPE = "icon_shape"
        private const val KEY_SIZE_DP = "icon_size_dp"
        private const val KEY_MONO = "icon_monochrome"
    }
}

/**
 * Returns a luminance-mapped accent ColorFilter when monochrome mode is ON, or null for original colors.
 */
fun iconMonochromeFilter(monochrome: Boolean, accentColor: Color): ColorFilter? {
    if (!monochrome) return null
    val r = accentColor.red
    val g = accentColor.green
    val b = accentColor.blue
    // Convert RGB to luminance and tint cleanly into the active theme accent color
    val matrix = ColorMatrix(
        floatArrayOf(
            0.299f * r, 0.587f * r, 0.114f * r, 0f, r * 28f,
            0.299f * g, 0.587f * g, 0.114f * g, 0f, g * 28f,
            0.299f * b, 0.587f * b, 0.114f * b, 0f, b * 28f,
            0f, 0f, 0f, 1f, 0f,
        ),
    )
    return ColorFilter.colorMatrix(matrix)
}

/**
 * Soft raised neumorphic tile rendered behind every app, shortcut, and folder icon.
 */
@Composable
fun NeumorphicIconTile(
    shapeOption: IconShapeOption,
    sizeDp: Dp,
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val shape = shapeOption.toShape()
    val cornerDp = shapeOption.cornerDpFor(sizeDp)

    Box(
        modifier = modifier
            .size(sizeDp)
            .neuRaised(
                base = colors.cardColor,
                isDark = colors.isDark,
                depth = tokens.shadowDepth,
                corner = cornerDp,
                offset = 3.5.dp,
                blur = 8.dp,
                shadowLight = colors.shadowLight,
                shadowDark = colors.shadowDark,
            )
            .clip(shape)
            .then(
                if (borderColor != null) {
                    Modifier.border(1.dp, borderColor, shape)
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/**
 * More screen "Icons" section: shape selector, size slider (40dp–64dp), and monochrome toggle.
 */
@Composable
fun IconStyleSection(
    modifier: Modifier = Modifier,
) {
    val colors = NoorThemeValues.tokens.colors
    val context = LocalContext.current
    val settings = remember(context) { IconStyleSettings(context) }

    NoorCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("icon_style_section_card"),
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
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Icons",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = colors.inkColor,
                    )
                    Text(
                        text = "Drawer aur folder icons ka shape, size aur colour mode",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        color = colors.mutColor,
                    )
                }
                NeumorphicIconTile(
                    shapeOption = settings.shape,
                    sizeDp = settings.sizeDp.dp.coerceIn(40.dp, 64.dp),
                    borderColor = colors.accColor.copy(alpha = 0.25f),
                ) {
                    NoorShortcutIcon(
                        shortcut = NoorShortcut.QURAN,
                        tint = if (settings.monochrome) colors.accColor else colors.inkColor,
                        accent = colors.accColor,
                        modifier = Modifier.size((settings.sizeDp * 0.54f).dp),
                    )
                }
            }

            // Shape selector buttons
            Text(
                text = "Icon shape",
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = colors.inkColor,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconShapeOption.entries.forEach { option ->
                    val selected = settings.shape == option
                    val btnShape = RoundedCornerShape(14.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("icon_shape_${option.id}")
                            .clip(btnShape)
                            .background(
                                if (selected) colors.accColor.copy(alpha = if (colors.isDark) 0.24f else 0.14f)
                                else colors.bgColor,
                            )
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) colors.accColor else colors.dividerColor,
                                shape = btnShape,
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                onClick = { settings.setShape(option) },
                            )
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = option.label,
                            fontFamily = NunitoFontFamily,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = if (selected) colors.accColor else colors.inkColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Size slider (40dp–64dp, default 54dp)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Icon size",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = colors.inkColor,
                    )
                    Text(
                        text = "${settings.sizeDp.roundToInt()} dp",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = colors.accColor,
                    )
                }
                Slider(
                    value = settings.sizeDp,
                    onValueChange = { settings.setSizeDp(it) },
                    valueRange = IconStyleSettings.MIN_SIZE_DP..IconStyleSettings.MAX_SIZE_DP,
                    modifier = Modifier.testTag("icon_size_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = colors.accColor,
                        activeTrackColor = colors.accColor,
                        inactiveTrackColor = colors.dividerColor,
                    ),
                )
            }

            // Monochrome mode switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Monochrome mode",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = colors.inkColor,
                    )
                    Text(
                        text = "App icons ko theme accent colour mein dikhayein",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = colors.mutColor,
                    )
                }
                Switch(
                    checked = settings.monochrome,
                    onCheckedChange = { settings.setMonochrome(it) },
                    modifier = Modifier.testTag("icon_monochrome_switch"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colors.cardColor,
                        checkedTrackColor = colors.accColor,
                        uncheckedThumbColor = colors.mutColor,
                        uncheckedTrackColor = colors.bgColor,
                        uncheckedBorderColor = colors.dividerColor,
                    ),
                )
            }
        }
    }
}
