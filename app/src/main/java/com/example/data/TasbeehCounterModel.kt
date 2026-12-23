package com.example.data

import androidx.compose.ui.graphics.Color

const val DEFAULT_TASBEEH_MODEL_ID = "walnut_brass"

enum class TasbeehModelFamily(val label: String) {
    WOOD_BRASS("Wood & Brass"),
    CLASSIC_GLOSSY("Glossy Ring"),
    CRYSTAL_JEWEL("Crystal Jewel"),
    TASBIH_WAND("Tasbih Wand"),
}

data class TasbeehCounterModel(
    val id: String,
    val label: String,
    val family: TasbeehModelFamily,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color = Color(0xFFD4AF37),
    val hasMarbleVeins: Boolean = false,
    val hasDiamondCrown: Boolean = false,
) {
    companion object {
        val ALL_MODELS: List<TasbeehCounterModel> = listOf(
            // Model 1: Walnut Wood & Brushed Brass Ring Counter (IMG_6522)
            TasbeehCounterModel(
                id = "walnut_brass",
                label = "Walnut Brass",
                family = TasbeehModelFamily.WOOD_BRASS,
                primaryColor = Color(0xFF7B4827),
                secondaryColor = Color(0xFF3E200F),
                accentColor = Color(0xFFC5AC73),
            ),
            // Model 2: Glossy Digital Finger Tally Counters — 10 colors (IMG_6523)
            TasbeehCounterModel(
                id = "glossy_red",
                label = "Ruby Red",
                family = TasbeehModelFamily.CLASSIC_GLOSSY,
                primaryColor = Color(0xFFE01B20),
                secondaryColor = Color(0xFF8C090C),
                accentColor = Color(0xFFE8EEF2),
            ),
            TasbeehCounterModel(
                id = "glossy_pink",
                label = "Rose Pink",
                family = TasbeehModelFamily.CLASSIC_GLOSSY,
                primaryColor = Color(0xFFF64998),
                secondaryColor = Color(0xFFAD165B),
                accentColor = Color(0xFFE8EEF2),
            ),
            TasbeehCounterModel(
                id = "glossy_yellow",
                label = "Sun Yellow",
                family = TasbeehModelFamily.CLASSIC_GLOSSY,
                primaryColor = Color(0xFFFCDE18),
                secondaryColor = Color(0xFFC49E04),
                accentColor = Color(0xFFE8EEF2),
            ),
            TasbeehCounterModel(
                id = "glossy_cyan",
                label = "Aqua Cyan",
                family = TasbeehModelFamily.CLASSIC_GLOSSY,
                primaryColor = Color(0xFF00ACC9),
                secondaryColor = Color(0xFF00647A),
                accentColor = Color(0xFFE8EEF2),
            ),
            TasbeehCounterModel(
                id = "glossy_teal",
                label = "Emerald Teal",
                family = TasbeehModelFamily.CLASSIC_GLOSSY,
                primaryColor = Color(0xFF05AD85),
                secondaryColor = Color(0xFF02634C),
                accentColor = Color(0xFFE8EEF2),
            ),
            TasbeehCounterModel(
                id = "glossy_sky",
                label = "Sky Blue",
                family = TasbeehModelFamily.CLASSIC_GLOSSY,
                primaryColor = Color(0xFF7BB7F2),
                secondaryColor = Color(0xFF3E77B8),
                accentColor = Color(0xFFE8EEF2),
            ),
            TasbeehCounterModel(
                id = "glossy_lime",
                label = "Neon Green",
                family = TasbeehModelFamily.CLASSIC_GLOSSY,
                primaryColor = Color(0xFF31EA17),
                secondaryColor = Color(0xFF149406),
                accentColor = Color(0xFFE8EEF2),
            ),
            TasbeehCounterModel(
                id = "glossy_purple",
                label = "Violet Purple",
                family = TasbeehModelFamily.CLASSIC_GLOSSY,
                primaryColor = Color(0xFF9120B7),
                secondaryColor = Color(0xFF4F096B),
                accentColor = Color(0xFFE8EEF2),
            ),
            TasbeehCounterModel(
                id = "glossy_orange",
                label = "Tangerine",
                family = TasbeehModelFamily.CLASSIC_GLOSSY,
                primaryColor = Color(0xFFFC8E14),
                secondaryColor = Color(0xFFB55104),
                accentColor = Color(0xFFE8EEF2),
            ),
            TasbeehCounterModel(
                id = "glossy_cobalt",
                label = "Royal Blue",
                family = TasbeehModelFamily.CLASSIC_GLOSSY,
                primaryColor = Color(0xFF1644B8),
                secondaryColor = Color(0xFF0A216B),
                accentColor = Color(0xFFE8EEF2),
            ),
            // Model 3: Crystal / Rhinestone Bejeweled Finger Counters — 10 finishes (IMG_6525)
            TasbeehCounterModel(
                id = "crystal_aqua",
                label = "Aqua Ice",
                family = TasbeehModelFamily.CRYSTAL_JEWEL,
                primaryColor = Color(0xFF2CB5DB),
                secondaryColor = Color(0xFF116485),
                accentColor = Color(0xFFB9F2FF),
            ),
            TasbeehCounterModel(
                id = "crystal_rose",
                label = "Blush Crystal",
                family = TasbeehModelFamily.CRYSTAL_JEWEL,
                primaryColor = Color(0xFFDC7CB0),
                secondaryColor = Color(0xFF8C3B67),
                accentColor = Color(0xFFFFD8EC),
            ),
            TasbeehCounterModel(
                id = "crystal_peridot",
                label = "Lime Peridot",
                family = TasbeehModelFamily.CRYSTAL_JEWEL,
                primaryColor = Color(0xFF7CCB38),
                secondaryColor = Color(0xFF3E7812),
                accentColor = Color(0xFFDFFFB8),
            ),
            TasbeehCounterModel(
                id = "crystal_champagne",
                label = "Rose Gold",
                family = TasbeehModelFamily.CRYSTAL_JEWEL,
                primaryColor = Color(0xFFC99983),
                secondaryColor = Color(0xFF7B4D3B),
                accentColor = Color(0xFFFFE5D9),
            ),
            TasbeehCounterModel(
                id = "crystal_ruby",
                label = "Crimson Gem",
                family = TasbeehModelFamily.CRYSTAL_JEWEL,
                primaryColor = Color(0xFFCC1C28),
                secondaryColor = Color(0xFF6B0910),
                accentColor = Color(0xFFFFA8B0),
            ),
            TasbeehCounterModel(
                id = "crystal_sapphire",
                label = "Cobalt Gem",
                family = TasbeehModelFamily.CRYSTAL_JEWEL,
                primaryColor = Color(0xFF234ECC),
                secondaryColor = Color(0xFF0E2370),
                accentColor = Color(0xFF9AC2FF),
            ),
            TasbeehCounterModel(
                id = "crystal_magenta",
                label = "Magenta Pearl",
                family = TasbeehModelFamily.CRYSTAL_JEWEL,
                primaryColor = Color(0xFFD84173),
                secondaryColor = Color(0xFF7C183B),
                accentColor = Color(0xFFFFCBE0),
            ),
            TasbeehCounterModel(
                id = "crystal_emerald",
                label = "Dark Emerald",
                family = TasbeehModelFamily.CRYSTAL_JEWEL,
                primaryColor = Color(0xFF194429),
                secondaryColor = Color(0xFF091E11),
                accentColor = Color(0xFF7CE8A4),
            ),
            TasbeehCounterModel(
                id = "crystal_amethyst",
                label = "Amethyst",
                family = TasbeehModelFamily.CRYSTAL_JEWEL,
                primaryColor = Color(0xFF7D25BC),
                secondaryColor = Color(0xFF420D69),
                accentColor = Color(0xFFE3B8FF),
            ),
            TasbeehCounterModel(
                id = "crystal_onyx_silver",
                label = "Onyx Diamond",
                family = TasbeehModelFamily.CRYSTAL_JEWEL,
                primaryColor = Color(0xFF1F2227),
                secondaryColor = Color(0xFF090A0C),
                accentColor = Color(0xFFF3F6FA),
                hasDiamondCrown = true,
            ),
            // Model 4: Handheld Wood & Marble Tasbih Wand with Rolling Beads & Tassel — 5 finishes (IMG_6524)
            TasbeehCounterModel(
                id = "wand_mahogany",
                label = "Mahogany",
                family = TasbeehModelFamily.TASBIH_WAND,
                primaryColor = Color(0xFF6B1D17),
                secondaryColor = Color(0xFF390B08),
                accentColor = Color(0xFFC52020),
            ),
            TasbeehCounterModel(
                id = "wand_teak",
                label = "Natural Teak",
                family = TasbeehModelFamily.TASBIH_WAND,
                primaryColor = Color(0xFFA78E70),
                secondaryColor = Color(0xFF65513A),
                accentColor = Color(0xFFD0B693),
            ),
            TasbeehCounterModel(
                id = "wand_honey",
                label = "Honey Oak",
                family = TasbeehModelFamily.TASBIH_WAND,
                primaryColor = Color(0xFFB76E26),
                secondaryColor = Color(0xFF6E3B0C),
                accentColor = Color(0xFFD99546),
            ),
            TasbeehCounterModel(
                id = "wand_walnut",
                label = "Dark Walnut",
                family = TasbeehModelFamily.TASBIH_WAND,
                primaryColor = Color(0xFF412618),
                secondaryColor = Color(0xFF1F1009),
                accentColor = Color(0xFF6F4833),
            ),
            TasbeehCounterModel(
                id = "wand_marble",
                label = "White Marble",
                family = TasbeehModelFamily.TASBIH_WAND,
                primaryColor = Color(0xFFECE9E6),
                secondaryColor = Color(0xFFC2BDB8),
                accentColor = Color(0xFFF8F6F4),
                hasMarbleVeins = true,
            ),
        )

        val DEFAULT: TasbeehCounterModel = ALL_MODELS.first()

        fun fromId(id: String?): TasbeehCounterModel =
            ALL_MODELS.firstOrNull { it.id == id } ?: DEFAULT

        fun byFamily(family: TasbeehModelFamily): List<TasbeehCounterModel> =
            ALL_MODELS.filter { it.family == family }
    }
}
