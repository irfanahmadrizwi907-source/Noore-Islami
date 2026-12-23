package com.example.data

import androidx.annotation.FontRes
import com.example.R

const val DEFAULT_CUSTOM_DIAL_FONT_ID = "sarem-zainab"

/**
 * Embedded Urdu / Arabic fonts scoped strictly to the customizable watch dial
 * (`WatchDial.CUSTOM_PHOTO_NAME`) inside the Dialer Watch folder.
 */
enum class CustomDialFont(
    val id: String,
    val displayName: String,
    @FontRes val fontRes: Int,
    val useSyntheticBold: Boolean = true,
) {
    BOMBAY_BLACK(
        id = "bombay-black",
        displayName = "Bombay Black Unicode",
        fontRes = R.font.bombay_black_unicode,
    ),
    SAREM_ZAINAB(
        id = "sarem-zainab",
        displayName = "Sarem Zainab",
        fontRes = R.font.sarem_zainab,
    ),
    SAREM_HASNAIN(
        id = "sarem-hasnain",
        displayName = "Sarem Hasnain Sindhi",
        fontRes = R.font.sarem_hasnain_sindhi,
    ),
    AHMED_OUTLINE(
        id = "ahmed-outline",
        displayName = "Ahmed Outline",
        fontRes = R.font.ahmed_outline,
        // Avoid synthetic bold smearing the hollow outline strokes.
        useSyntheticBold = false,
    ),
    AHMED(
        id = "ahmed",
        displayName = "Ahmed",
        fontRes = R.font.ahmed,
    ),
    SAREM_WARIS(
        id = "sarem-waris",
        displayName = "Sarem Waris Ghaffoor Bold",
        fontRes = R.font.sarem_waris_ghaffoor_bold,
        useSyntheticBold = false,
    ),
    ISLAMIC_FIVE(
        id = "islamic-five",
        displayName = "Islamic Five",
        fontRes = R.font.islamic_five,
    ),
    JAMEEL_NOORI(
        id = "jameel-noori",
        displayName = "Jameel Noori Nastaleeq Regular",
        fontRes = R.font.jameel_noori_nastaleeq_regular,
        // Nastaleeq ligatures render crisply without synthetic bold thickening.
        useSyntheticBold = false,
    ),
    JAMEEL_NOORI_KASHEEDA(
        id = "jameel-noori-kasheeda",
        displayName = "Jameel Noori Nastaleeq Kasheeda",
        fontRes = R.font.jameel_noori_nastaleeq_kasheeda,
        useSyntheticBold = false,
    ),
    ;

    companion object {
        val DEFAULT: CustomDialFont = SAREM_ZAINAB

        fun fromId(id: String?): CustomDialFont =
            entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}
