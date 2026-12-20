package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.math.roundToInt

/**
 * The 12 customizable color slots matching NOOR-E-ISLAM Colour Studio.
 */
data class NoorColors(
    val bg: String = "#ece8df",
    val card: String = "#f0ece3",
    val dock: String = "#f0ece3",
    val ram: String = "#f0ece3",
    val ink: String = "#2f4335",
    val mut: String = "#74766c",
    val acc: String = "#63846d",
    val gold: String = "#c8a96b",
    val ca: String = "#a8bcae",
    val cb: String = "#7f9b87",
    val ct: String = "#233529",
    val ring: String = "#d7d3c6",
) {
    fun valueOf(key: String): String = when (key) {
        "bg" -> bg
        "card" -> card
        "dock" -> dock
        "ram" -> ram
        "ink" -> ink
        "mut" -> mut
        "acc" -> acc
        "gold" -> gold
        "ca" -> ca
        "cb" -> cb
        "ct" -> ct
        "ring" -> ring
        else -> bg
    }

    fun withValue(key: String, hex: String): NoorColors {
        val normalized = normalizeHex(hex) ?: return this
        return when (key) {
            "bg" -> copy(bg = normalized)
            "card" -> copy(card = normalized)
            "dock" -> copy(dock = normalized)
            "ram" -> copy(ram = normalized)
            "ink" -> copy(ink = normalized)
            "mut" -> copy(mut = normalized)
            "acc" -> copy(acc = normalized)
            "gold" -> copy(gold = normalized)
            "ca" -> copy(ca = normalized)
            "cb" -> copy(cb = normalized)
            "ct" -> copy(ct = normalized)
            "ring" -> copy(ring = normalized)
            else -> this
        }
    }

    val bgColor: Color get() = parseHexColor(bg, DefaultBgColor)
    val cardColor: Color get() = parseHexColor(card, DefaultBgColor)
    val dockColor: Color get() = parseHexColor(dock, DefaultBgColor)
    val ramColor: Color get() = parseHexColor(ram, DefaultBgColor)
    val inkColor: Color get() = parseHexColor(ink, DefaultInkColor)
    val mutColor: Color get() = parseHexColor(mut, DefaultMutColor)
    val accColor: Color get() = parseHexColor(acc, DefaultAccColor)
    val goldColor: Color get() = parseHexColor(gold, DefaultGoldColor)
    val caColor: Color get() = parseHexColor(ca, DefaultCaColor)
    val cbColor: Color get() = parseHexColor(cb, DefaultCbColor)
    val ctColor: Color get() = parseHexColor(ct, DefaultCtColor)
    val ringColor: Color get() = parseHexColor(ring, DefaultRingColor)

    val isDark: Boolean get() = relativeLuminance(bg) < 0.25

    val shadowDark: Color
        get() = if (isDark) {
            mixColor(bg, "#000000", 0.70, alpha = 0.55f)
        } else {
            mixColor(bg, "#6e6244", 0.45, alpha = 0.55f)
        }

    val shadowLight: Color
        get() = if (isDark) {
            mixColor(bg, "#ffffff", 0.10, alpha = 0.90f)
        } else {
            mixColor(bg, "#ffffff", 0.85, alpha = 0.90f)
        }

    val dividerColor: Color
        get() = if (isDark) Color(0x2EA3A89C) else Color(0x2E787864)

    val rimHighlightColor: Color
        get() = if (isDark) Color(0x1EFFFFFF) else Color(0x99FFFFFF)
}

data class ColorSlotMeta(
    val key: String,
    val labelEn: String,
    val labelUr: String,
)

data class NoorPreset(
    val name: String,
    val colors: NoorColors,
)

val DefaultBgColor = Color(0xFFECE6DA)
val DefaultInkColor = Color(0xFF354B3C)
val DefaultMutColor = Color(0xFF77766D)
val DefaultAccColor = Color(0xFF738F7B)
val DefaultGoldColor = Color(0xFFC8A96B)
val DefaultCaColor = Color(0xFFB3C4B5)
val DefaultCbColor = Color(0xFF92A995)
val DefaultCtColor = Color(0xFF27392D)
val DefaultRingColor = Color(0xFFD3CFC0)
val DefaultPillBackground = Color(0xBFFFFFFF)
val DefaultPillText = Color(0xFF354B3C)
val DefaultCrescentFill = Color(0xFFF5F0E6)
val DefaultCrescentStar = Color(0xFFC8A96B)

val ColorSlots: List<ColorSlotMeta> = listOf(
    ColorSlotMeta("bg", "Background", "پس منظر"),
    ColorSlotMeta("card", "Widget surface", "ویجیٹ"),
    ColorSlotMeta("dock", "Bottom bar", "نیچے کی پٹی"),
    ColorSlotMeta("ram", "Ramadan card", "رمضان کارڈ"),
    ColorSlotMeta("ink", "Main text", "بنیادی تحریر"),
    ColorSlotMeta("mut", "Soft text", "ہلکی تحریر"),
    ColorSlotMeta("acc", "Accent and icons", "نمایاں رنگ"),
    ColorSlotMeta("gold", "Gold details", "سنہری رنگ"),
    ColorSlotMeta("ca", "Clock card start", "گھڑی شروع"),
    ColorSlotMeta("cb", "Clock card end", "گھڑی اختتام"),
    ColorSlotMeta("ct", "Clock text", "گھڑی کی تحریر"),
    ColorSlotMeta("ring", "Prayer ring track", "رنگ ٹریک"),
)

private fun preset(
    name: String,
    bg: String,
    ink: String,
    mut: String,
    acc: String,
    gold: String,
    ca: String,
    cb: String,
    ct: String,
    ring: String,
) = NoorPreset(
    name = name,
    colors = NoorColors(
        bg = bg,
        card = bg,
        dock = bg,
        ram = bg,
        ink = ink,
        mut = mut,
        acc = acc,
        gold = gold,
        ca = ca,
        cb = cb,
        ct = ct,
        ring = ring,
    ),
)

val NoorPresets: List<NoorPreset> = listOf(
    preset("Ivory Sage", "#ece8df", "#2f4335", "#74766c", "#63846d", "#c8a96b", "#a8bcae", "#7f9b87", "#233529", "#d7d3c6"),
    preset("Night Emerald", "#142628", "#eef1eb", "#8fa4a2", "#6fbf9a", "#d8b76a", "#214042", "#173032", "#f1f4ee", "#2a4446"),
    preset("Rose Pearl", "#f1e6e4", "#5a3a3f", "#8c7478", "#c97b84", "#c8a96b", "#e8b4b8", "#d48f98", "#4a2a30", "#e0cfcd"),
    preset("Ocean Blue", "#e3e9ef", "#2d4157", "#6f7f90", "#5b87a8", "#d2ae63", "#9db8d2", "#7c9fc0", "#1e2f42", "#cbd5df"),
    preset("Royal Purple", "#e9e4ee", "#40305a", "#807891", "#8467b0", "#c8a96b", "#b7a5d6", "#9a84c2", "#2b1f42", "#d5cde0"),
    preset("Desert Gold", "#f1e8d6", "#5b4524", "#8a7a5e", "#b8893a", "#9c6f1e", "#e6cb8e", "#d3ae5e", "#3e2d10", "#ddd0b3"),
)

fun normalizeHex(input: String): String? {
    val clean = input.trim().removePrefix("#").lowercase()
    return when {
        clean.length == 6 && clean.all { it in '0'..'9' || it in 'a'..'f' } -> "#$clean"
        clean.length == 3 && clean.all { it in '0'..'9' || it in 'a'..'f' } -> {
            "#${clean[0]}${clean[0]}${clean[1]}${clean[1]}${clean[2]}${clean[2]}"
        }
        else -> null
    }
}

fun parseHexColor(hex: String, fallback: Color = DefaultBgColor): Color {
    val norm = normalizeHex(hex) ?: return fallback
    return try {
        val value = norm.removePrefix("#").toLong(16)
        Color((0xFF000000L or value).toInt())
    } catch (_: NumberFormatException) {
        fallback
    }
}

fun Color.toHexString(): String {
    val rgb = toArgb() and 0xFFFFFF
    return "#%06x".format(rgb)
}

private fun hexRgb(hex: String): IntArray {
    val norm = normalizeHex(hex) ?: "#ece6da"
    val r = norm.substring(1, 3).toInt(16)
    val g = norm.substring(3, 5).toInt(16)
    val b = norm.substring(5, 7).toInt(16)
    return intArrayOf(r, g, b)
}

fun relativeLuminance(hex: String): Double {
    val (r, g, b) = hexRgb(hex)
    return 0.2126 * (r / 255.0) + 0.7152 * (g / 255.0) + 0.0722 * (b / 255.0)
}

fun mixColor(hexA: String, hexB: String, t: Double, alpha: Float = 1f): Color {
    val a = hexRgb(hexA)
    val b = hexRgb(hexB)
    val r = (a[0] + (b[0] - a[0]) * t).roundToInt().coerceIn(0, 255)
    val g = (a[1] + (b[1] - a[1]) * t).roundToInt().coerceIn(0, 255)
    val bl = (a[2] + (b[2] - a[2]) * t).roundToInt().coerceIn(0, 255)
    return Color(r / 255f, g / 255f, bl / 255f, alpha)
}
