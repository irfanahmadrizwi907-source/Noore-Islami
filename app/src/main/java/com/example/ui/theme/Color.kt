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
    val shadowLightHex: String? = null,
    val shadowDarkHex: String? = null,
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
            "bg" -> copy(bg = normalized, shadowLightHex = null, shadowDarkHex = null)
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
        get() = shadowDarkHex?.let {
            parseHexColor(it).copy(alpha = if (isDark) 0.82f else 0.74f)
        } ?: if (isDark) {
            mixColor(bg, "#010208", 0.78, alpha = 0.74f)
        } else {
            mixColor(bg, ink, 0.34, alpha = 0.50f)
        }

    val shadowLight: Color
        get() = shadowLightHex?.let {
            parseHexColor(it).copy(alpha = if (isDark) 0.82f else 0.96f)
        } ?: if (isDark) {
            mixColor(bg, "#ffffff", 0.20, alpha = 0.78f)
        } else {
            mixColor(bg, "#ffffff", 0.96, alpha = 0.96f)
        }

    val dividerColor: Color
        get() = if (isDark) {
            parseHexColor(mut, Color(0xFFA3A89C)).copy(alpha = 0.24f)
        } else {
            parseHexColor(ink, Color(0xFF787864)).copy(alpha = 0.16f)
        }

    val rimHighlightColor: Color
        get() = if (isDark) Color(0x36FFFFFF) else Color(0xDCFFFFFF)

    val rimShadowColor: Color
        get() = if (isDark) Color(0x66000000) else parseHexColor(ink, Color(0xFF4A4A3F)).copy(alpha = 0.14f)

    val convexLightTint: Color
        get() = if (isDark) Color(0x16FFFFFF) else Color(0x52FFFFFF)

    val convexDarkTint: Color
        get() = if (isDark) Color(0x2B000000) else parseHexColor(ink, Color(0xFF4A4A3F)).copy(alpha = 0.06f)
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

data class SoftUiThemePair(
    val number: Int,
    val name: String,
    val light: NoorPreset,
    val dark: NoorPreset,
)

data class MulticolorSwatch(
    val hex: String,
    val label: String,
    val gradientEndHex: String,
)

data class MulticolorPalette(
    val name: String,
    val subtitle: String,
    val swatches: List<MulticolorSwatch>,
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

val NoorMulticolorPalettes: List<MulticolorPalette> = listOf(
    MulticolorPalette(
        name = "Aqua Sky",
        subtitle = "Cool Soft UI blues & cyan",
        swatches = listOf(
            MulticolorSwatch("#7BD5F5", "Sky Aqua", "#787FF6"),
            MulticolorSwatch("#787FF6", "Periwinkle", "#4ADEDE"),
            MulticolorSwatch("#4ADEDE", "Turquoise", "#1CA7EC"),
            MulticolorSwatch("#1CA7EC", "Azure", "#1F2F98"),
            MulticolorSwatch("#1F2F98", "Royal Navy", "#4ADEDE"),
        ),
    ),
    MulticolorPalette(
        name = "Pastel Aurora",
        subtitle = "Mint, lime, butter, coral & lavender",
        swatches = listOf(
            MulticolorSwatch("#86E3CE", "Mint", "#D0E6A5"),
            MulticolorSwatch("#D0E6A5", "Soft Lime", "#FFDD94"),
            MulticolorSwatch("#FFDD94", "Butter", "#FA897B"),
            MulticolorSwatch("#FA897B", "Coral", "#CCABD8"),
            MulticolorSwatch("#CCABD8", "Lavender", "#86E3CE"),
        ),
    ),
    MulticolorPalette(
        name = "Midnight Sunset",
        subtitle = "Cosmic indigo, blush & apricot",
        swatches = listOf(
            MulticolorSwatch("#0B0742", "Midnight", "#120C6E"),
            MulticolorSwatch("#120C6E", "Indigo", "#5E72EB"),
            MulticolorSwatch("#5E72EB", "Iris", "#FF9190"),
            MulticolorSwatch("#FF9190", "Blush", "#FDC094"),
            MulticolorSwatch("#FDC094", "Apricot", "#5E72EB"),
        ),
    ),
    MulticolorPalette(
        name = "Linen Earth",
        subtitle = "Soft beige, linen, sage & warm grey",
        swatches = listOf(
            MulticolorSwatch("#E1D9CC", "Soft Beige", "#9FA392"),
            MulticolorSwatch("#E6E2D9", "Linen", "#E1D9CC"),
            MulticolorSwatch("#9FA392", "Sage Green", "#77726E"),
            MulticolorSwatch("#77726E", "Warm Grey", "#9FA392"),
        ),
    ),
    MulticolorPalette(
        name = "Cloud Soft UI",
        subtitle = "Cloud grey, periwinkle, blue & pink",
        swatches = listOf(
            MulticolorSwatch("#ECF0F3", "Cloud Grey", "#6B92E5"),
            MulticolorSwatch("#7B81BE", "Periwinkle", "#6B92E5"),
            MulticolorSwatch("#6B92E5", "Soft Blue", "#F88AB0"),
            MulticolorSwatch("#F88AB0", "Blush Pink", "#7B81BE"),
        ),
    ),
    MulticolorPalette(
        name = "Mint & Amber",
        subtitle = "Crisp mint emerald & warm amber gold",
        swatches = listOf(
            MulticolorSwatch("#F2F3F7", "Light Grey", "#C1CCE0"),
            MulticolorSwatch("#C1CCE0", "Light Blue", "#42CD8C"),
            MulticolorSwatch("#42CD8C", "Mint Main", "#C1CCE0"),
            MulticolorSwatch("#FFBB0D", "Amber Gold", "#42CD8C"),
        ),
    ),
    MulticolorPalette(
        name = "Slate Typography",
        subtitle = "Neutral grey-blue, slate & charcoal",
        swatches = listOf(
            MulticolorSwatch("#A1AEBF", "Grey Blue", "#8C94A0"),
            MulticolorSwatch("#8C94A0", "Slate Grey", "#343434"),
            MulticolorSwatch("#343434", "Charcoal", "#A1AEBF"),
        ),
    ),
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
    card: String = bg,
    dock: String = bg,
    ram: String = card,
    shadowLightHex: String? = null,
    shadowDarkHex: String? = null,
) = NoorPreset(
    name = name,
    colors = NoorColors(
        bg = bg,
        card = card,
        dock = dock,
        ram = ram,
        ink = ink,
        mut = mut,
        acc = acc,
        gold = gold,
        ca = ca,
        cb = cb,
        ct = ct,
        ring = ring,
        shadowLightHex = shadowLightHex,
        shadowDarkHex = shadowDarkHex,
    ),
)

private fun softUiPreset(
    name: String,
    bg: String,
    surface: String,
    surface2: String,
    text: String,
    muted: String,
    accent: String,
    accentSoft: String,
    gold: String,
    shadowLight: String,
    shadowDark: String,
) = NoorPreset(
    name = name,
    colors = NoorColors(
        bg = bg.lowercase(),
        card = surface.lowercase(),
        dock = surface.lowercase(),
        ram = surface.lowercase(),
        ink = text.lowercase(),
        mut = muted.lowercase(),
        acc = accent.lowercase(),
        gold = gold.lowercase(),
        ca = accentSoft.lowercase(),
        cb = surface2.lowercase(),
        ct = text.lowercase(),
        ring = surface2.lowercase(),
        shadowLightHex = shadowLight.lowercase(),
        shadowDarkHex = shadowDark.lowercase(),
    ),
)

val NoorSoftUiThemes: List<SoftUiThemePair> = listOf(
    SoftUiThemePair(
        number = 1,
        name = "Royal Sage Green",
        light = softUiPreset("Royal Sage Green", "#E8EFE8", "#E3EBE3", "#DCE7DD", "#244536", "#718477", "#315C4A", "#D4E2D5", "#C8A96B", "#FFFFFF", "#B9C9BA"),
        dark = softUiPreset("Royal Sage Green Dark", "#14251F", "#1B3028", "#20382F", "#E8F0EB", "#A0B5A8", "#55B58C", "#24483A", "#D7B66A", "#294237", "#091610"),
    ),
    SoftUiThemePair(
        number = 2,
        name = "Emerald Royal",
        light = softUiPreset("Emerald Royal", "#E5F1EA", "#DCECE2", "#CFE3D6", "#164B35", "#6C8978", "#16845C", "#BFDCCB", "#D4AF61", "#FFFFFF", "#B6CCBD"),
        dark = softUiPreset("Emerald Royal Dark", "#10271D", "#183629", "#204333", "#E8F4EC", "#9CB7A5", "#43B982", "#244B36", "#D9B968", "#294637", "#07170F"),
    ),
    SoftUiThemePair(
        number = 3,
        name = "Ottoman Turquoise",
        light = softUiPreset("Ottoman Turquoise", "#E8F3F1", "#DFEEEA", "#D0E7E1", "#20534D", "#52716C", "#176B63", "#C4E0DA", "#D6B66D", "#FFFFFF", "#B7D0C9"),
        dark = softUiPreset("Ottoman Turquoise Dark", "#102A28", "#193A37", "#214744", "#E6F3F0", "#9DBBB5", "#50B5A6", "#28514B", "#D8BD78", "#2C4D48", "#081B19"),
    ),
    SoftUiThemePair(
        number = 4,
        name = "Mughal Ivory Gold",
        light = softUiPreset("Mughal Ivory Gold", "#FAF5E9", "#F5EEDC", "#EEE4CD", "#59452B", "#8C7A5D", "#9B773D", "#EDE1C8", "#B58A45", "#FFFFFF", "#D8C9AB"),
        dark = softUiPreset("Mughal Ivory Gold Dark", "#292319", "#383020", "#463B29", "#F6EBD6", "#BFB08F", "#D0A653", "#55472E", "#E0BF78", "#554A37", "#17120B"),
    ),
    SoftUiThemePair(
        number = 5,
        name = "Midnight Emerald",
        light = softUiPreset("Midnight Emerald", "#DDE9E2", "#D4E2D9", "#C5D8CC", "#244536", "#516C5D", "#315C4A", "#9AB9A8", "#D7B66A", "#FFFFFF", "#B4C8BA"),
        dark = softUiPreset("Midnight Emerald Dark", "#101E19", "#192D25", "#21392F", "#E5EFE9", "#9DB4A6", "#58A982", "#294638", "#D7B66A", "#2B4438", "#07110C"),
    ),
    SoftUiThemePair(
        number = 6,
        name = "Royal Navy Gold",
        light = softUiPreset("Royal Navy Gold", "#E8EDF5", "#DFE6F1", "#D0DBEA", "#263B5B", "#73829A", "#526C91", "#C7D2E5", "#D6B66D", "#FFFFFF", "#B9C6D9"),
        dark = softUiPreset("Royal Navy Gold Dark", "#151F31", "#202E46", "#293B57", "#EAF0FA", "#A6B4CA", "#7899CB", "#354B6C", "#D8BB77", "#35445B", "#0A101B"),
    ),
    SoftUiThemePair(
        number = 7,
        name = "Islamic Teal",
        light = softUiPreset("Islamic Teal", "#E5F2F0", "#DCECE9", "#CDE3DF", "#20524D", "#52706B", "#1F7A70", "#B8DCD5", "#C9A66B", "#FFFFFF", "#B7D0CA"),
        dark = softUiPreset("Islamic Teal Dark", "#102725", "#193633", "#214541", "#E6F3F0", "#9CB9B3", "#53B8AA", "#28514B", "#D4B475", "#2C4C47", "#081918"),
    ),
    SoftUiThemePair(
        number = 8,
        name = "Rose Champagne",
        light = softUiPreset("Rose Champagne", "#F8EEEC", "#F3E5E2", "#EBD8D4", "#684744", "#7D625F", "#9E5E59", "#EBD4D0", "#C9A66B", "#FFFFFF", "#D8BFBB"),
        dark = softUiPreset("Rose Champagne Dark", "#2B1D1D", "#3A2828", "#493333", "#F5E9E7", "#BDA5A1", "#D69C95", "#563B3B", "#D9B875", "#573F3E", "#180F0F"),
    ),
    SoftUiThemePair(
        number = 9,
        name = "Desert Sand",
        light = softUiPreset("Desert Sand", "#F5F0E6", "#EEE6D8", "#E6DAC7", "#59462F", "#6F604C", "#806443", "#E5D8C1", "#B99559", "#FFFFFF", "#D4C5AD"),
        dark = softUiPreset("Desert Sand Dark", "#292319", "#393025", "#473B2D", "#F4EBDD", "#B8A88D", "#C8A36C", "#554633", "#D6B675", "#564A39", "#17120C"),
    ),
    SoftUiThemePair(
        number = 10,
        name = "Black Emerald Luxury",
        light = softUiPreset("Black Emerald Luxury", "#E4EAE6", "#DCE5DF", "#CFDAD2", "#203A2D", "#52685B", "#35594A", "#A6B7AD", "#D8B45E", "#FFFFFF", "#B6C4BA"),
        dark = softUiPreset("Black Emerald Luxury Dark", "#101B17", "#192923", "#21372E", "#EAF1EC", "#A1B3A8", "#61A982", "#294638", "#D8B45E", "#2B4036", "#070E0B"),
    ),
)

fun pairedDayNightVariant(colors: NoorColors): NoorColors? {
    NoorSoftUiThemes.forEach { pair ->
        if (pair.light.colors.bg.equals(colors.bg, ignoreCase = true) &&
            pair.light.colors.acc.equals(colors.acc, ignoreCase = true)
        ) {
            return pair.dark.colors
        }
        if (pair.dark.colors.bg.equals(colors.bg, ignoreCase = true) &&
            pair.dark.colors.acc.equals(colors.acc, ignoreCase = true)
        ) {
            return pair.light.colors
        }
    }
    return null
}

val NoorPresets: List<NoorPreset> = listOf(
    preset("Ivory Sage", "#ece8df", "#2f4335", "#74766c", "#63846d", "#c8a96b", "#a8bcae", "#7f9b87", "#233529", "#d7d3c6"),
    preset("Night Emerald", "#142628", "#eef1eb", "#8fa4a2", "#6fbf9a", "#d8b76a", "#214042", "#173032", "#f1f4ee", "#2a4446"),
    // Palette 1 — Aqua Sky (Light Soft UI)
    preset(
        name = "Aqua Pulse",
        bg = "#e4f2fa",
        ink = "#1f2f98",
        mut = "#4e6299",
        acc = "#1ca7ec",
        gold = "#4adede",
        ca = "#7bd5f5",
        cb = "#787ff6",
        ct = "#121c68",
        ring = "#c5e3f4",
        card = "#ebf6fc",
        dock = "#e7f4fb",
    ),
    preset(
        name = "Periwinkle Tide",
        bg = "#e7e9fc",
        ink = "#1f2f98",
        mut = "#5b629c",
        acc = "#787ff6",
        gold = "#1ca7ec",
        ca = "#4adede",
        cb = "#787ff6",
        ct = "#141e6b",
        ring = "#cbd0f6",
        card = "#eef0fe",
        dock = "#eaecfd",
    ),
    // Palette 2 — Pastel Aurora (Light Soft UI)
    preset(
        name = "Aurora Pastel",
        bg = "#ebf6f2",
        ink = "#294840",
        mut = "#617871",
        acc = "#fa897b",
        gold = "#ffdd94",
        ca = "#86e3ce",
        cb = "#d0e6a5",
        ct = "#234038",
        ring = "#d1e9e0",
        card = "#f2faf7",
        dock = "#eef7f4",
    ),
    preset(
        name = "Peach Lavender",
        bg = "#f5ecf1",
        ink = "#493152",
        mut = "#7f6a87",
        acc = "#fa897b",
        gold = "#ffdd94",
        ca = "#fa897b",
        cb = "#ccabd8",
        ct = "#3b2345",
        ring = "#e6d3de",
        card = "#faf3f6",
        dock = "#f7eff3",
    ),
    // Palette 3 — Midnight Sunset (Dark Soft UI)
    preset(
        name = "Midnight Dusk",
        bg = "#0b0742",
        ink = "#f4f2ff",
        mut = "#a9a8d6",
        acc = "#5e72eb",
        gold = "#fdc094",
        ca = "#120c6e",
        cb = "#5e72eb",
        ct = "#ffffff",
        ring = "#242072",
        card = "#120c6e",
        dock = "#120c6e",
    ),
    preset(
        name = "Sunset Cosmic",
        bg = "#120c6e",
        ink = "#fff3f2",
        mut = "#c3b8e8",
        acc = "#ff9190",
        gold = "#fdc094",
        ca = "#4154cc",
        cb = "#c85b5e",
        ct = "#ffffff",
        ring = "#2f298e",
        card = "#19127e",
        dock = "#150f76",
    ),
    // New Reference Palettes — Linen Earth, Cloud Soft UI, Mint & Amber
    preset(
        name = "Linen Sage",
        bg = "#e6e2d9",
        ink = "#4a4642",
        mut = "#77726e",
        acc = "#78806c",
        gold = "#b59d78",
        ca = "#e1d9cc",
        cb = "#9fa392",
        ct = "#3a3632",
        ring = "#d6d0c4",
        card = "#ece8e0",
        dock = "#e8e4dc",
    ),
    preset(
        name = "Cloud Periwinkle",
        bg = "#ecf0f3",
        ink = "#343963",
        mut = "#717896",
        acc = "#6b92e5",
        gold = "#f88ab0",
        ca = "#5f65a3",
        cb = "#4670c9",
        ct = "#ffffff",
        ring = "#d6dee9",
        card = "#f2f5f8",
        dock = "#eef2f5",
    ),
    preset(
        name = "Cloud Blush",
        bg = "#ecf0f3",
        ink = "#4a3249",
        mut = "#6b5d70",
        acc = "#d15482",
        gold = "#7b81be",
        ca = "#c9507f",
        cb = "#5f65a3",
        ct = "#ffffff",
        ring = "#e1dae6",
        card = "#f5f3f6",
        dock = "#eff1f4",
    ),
    preset(
        name = "Mint Amber",
        bg = "#f2f3f7",
        ink = "#343434",
        mut = "#5f6773",
        acc = "#1c9e64",
        gold = "#d99b00",
        ca = "#42cd8c",
        cb = "#c1cce0",
        ct = "#1d2420",
        ring = "#d8dfe8",
        card = "#f7f8fb",
        dock = "#f4f5f9",
    ),
    preset(
        name = "Amber Sky",
        bg = "#f2f3f7",
        ink = "#343434",
        mut = "#5f6773",
        acc = "#b57d00",
        gold = "#ffbb0d",
        ca = "#ffbb0d",
        cb = "#c1cce0",
        ct = "#343434",
        ring = "#dde2ec",
        card = "#f8f9fc",
        dock = "#f3f5f8",
    ),
    // Classic themes preserved
    preset("Rose Pearl", "#f1e6e4", "#5a3a3f", "#8c7478", "#c97b84", "#c8a96b", "#e8b4b8", "#d48f98", "#4a2a30", "#e0cfcd"),
    preset("Ocean Blue", "#e3e9ef", "#2d4157", "#6f7f90", "#5b87a8", "#d2ae63", "#9db8d2", "#7c9fc0", "#1e2f42", "#cbd5df"),
    preset("Royal Purple", "#e9e4ee", "#40305a", "#807891", "#8467b0", "#c8a96b", "#b7a5d6", "#9a84c2", "#2b1f42", "#d5cde0"),
    preset("Desert Gold", "#f1e8d6", "#5b4524", "#8a7a5e", "#b8893a", "#9c6f1e", "#e6cb8e", "#d3ae5e", "#3e2d10", "#ddd0b3"),
) + NoorSoftUiThemes.flatMap { listOf(it.light, it.dark) }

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
