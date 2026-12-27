package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class NoorAppFlowTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun primaryUserFlows_navigateAndInteractWithoutCrash() {
        // First-run onboarding appears cleanly and skipping takes the user to Home
        composeTestRule.onNodeWithTag("onboarding_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_lang_en").performClick()
        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()
        composeTestRule.onNodeWithTag("onboarding_skip_button").performClick()
        composeTestRule.waitForIdle()

        // Home search pill opens Apps drawer with search input, and returning keeps Home intact
        composeTestRule.onNodeWithTag("home_search_pill").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("app_drawer_search_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("noor_shortcut_quran").assertIsDisplayed()
        composeTestRule.onNodeWithTag("app_drawer_back_button").performClick()
        composeTestRule.waitForIdle()

        // Home shows the launcher greeting, quick access, zikr counter, and scrollable bento widgets
        composeTestRule.onNodeWithText("السلام عليكم").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Wi-Fi").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Durood Shareef").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_clock_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_clock_12h_display", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_combined_date", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_year_progress_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_battery_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_music_player_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_music_play_pause", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_analog_clock_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_next_prayer_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_live_location_badge", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_prayer_strip_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_hijri_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_dhikr_pill").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_quick_hijri").assertDoesNotExist()
        composeTestRule.onNodeWithTag("home_quick_ramadan").assertDoesNotExist()
        composeTestRule.onNodeWithTag("home_day_night_toggle").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Al-Fatihah").assertDoesNotExist()

        // Digital clock must stay strictly in 12H format (no 24H badge anywhere)
        composeTestRule.onNodeWithText("24H", useUnmergedTree = true).assertDoesNotExist()
        val hasAm = composeTestRule.onAllNodesWithText("AM", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        val hasPm = composeTestRule.onAllNodesWithText("PM", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        org.junit.Assert.assertTrue("Expected AM or PM indicator in 12H digital clock", hasAm || hasPm)

        // Single Day/Night Soft UI toggle switches between Day and Night cleanly
        composeTestRule.onNodeWithTag("home_day_night_toggle").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_day_night_toggle").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Tapping Home watch dial opens Dialer Watch picker (not Namaz), allows selecting a custom dial, and returns Home
        composeTestRule.onNodeWithTag("home_analog_clock_card").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("watch_dials_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("watch_dial_hero_preview").assertIsDisplayed()
        composeTestRule.onNodeWithTag("namaz_location_name").assertDoesNotExist()
        composeTestRule.onNodeWithTag("watch_dial_option_custom_name_image").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("custom_dial_editor_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("custom_dial_pick_photo_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("custom_dial_name_input").performScrollTo().performTextReplacement("Irfan Raza")
        composeTestRule.onNodeWithTag("custom_dial_top_input").performScrollTo().performTextReplacement("QADRI WATCH")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("watch_dial_option_ayat_ul_kursi").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("watch_toggle_bezel").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("watch_toggle_glass").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("watch_toggle_markers").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("watch_toggle_bezel").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("watch_toggle_glass").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("watch_toggle_markers").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("watch_dial_option_haram_navy_gold").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("watch_filter_sport").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("watch_dial_option_neon_dark").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("back_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_analog_clock_card").performScrollTo().assertIsDisplayed()

        // Settings, Language, Volume, extra tools, Daily Reminder, and Developer credit must NOT be on Home
        composeTestRule.onNodeWithTag("home_settings_row").assertDoesNotExist()
        composeTestRule.onNodeWithTag("home_lang_en").assertDoesNotExist()
        composeTestRule.onNodeWithTag("home_volume_slider").assertDoesNotExist()
        composeTestRule.onNodeWithTag("tile_tasbeeh").assertDoesNotExist()
        composeTestRule.onNodeWithTag("home_daily_reminder_card").assertDoesNotExist()
        composeTestRule.onNodeWithText("IRFANRAZAALQADRI").assertDoesNotExist()

        // Namaz tab: open Location set dialog & verify worldwide city search + timezone chips
        composeTestRule.onNodeWithTag("dock_namaz").performClick()
        composeTestRule.onNodeWithTag("namaz_location_name").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("use_location_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("world_location_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dialog_tz_asia_kolkata").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("toggle_city_picker").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("city_search_input").performScrollTo().performTextReplacement("Mumbai")
        composeTestRule.onNodeWithTag("city_option_mumbai").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithText("Fajr")[0].assertExists()

        // Mosque adjustment toggle works cleanly
        composeTestRule.onNodeWithTag("toggle_mosque_adjustments").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("offset_plus_0").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Qibla tab shows compass control
        composeTestRule.onNodeWithTag("dock_qibla").performClick()
        composeTestRule.onNodeWithTag("toggle_compass_button").performScrollTo().assertIsDisplayed()

        // Quran tab: Recite Quran home with Quran/Surah/Parah tabs
        composeTestRule.onNodeWithTag("dock_quran").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Recite Quran").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quran_home_grid").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quran_tab_surah").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quran_surah_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("surah_row_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quran_tab_parah").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quran_para_grid").assertIsDisplayed()
        composeTestRule.onNodeWithTag("para_card_1").assertIsDisplayed()

        // Home stays clean (Music player in Al-Fatihah's slot)
        composeTestRule.onNodeWithTag("dock_home").performClick()
        composeTestRule.onNodeWithTag("home_music_player_card").performScrollTo().assertIsDisplayed()

        // More contains Quick Tools, Daily Reminder, inline theme preset dots, Language, Volume, Colour Studio, and Developer name
        composeTestRule.onNodeWithTag("dock_more").performClick()
        composeTestRule.onNodeWithTag("tile_hijri").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("tile_ramadan").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("tile_tasbeeh").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("tile_dua").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("tile_control_center").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Control Center").assertIsDisplayed()
        composeTestRule.onNodeWithText("‹ Wapas").performClick()
        composeTestRule.onNodeWithTag("tile_alerts_azaan").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Alerts & Azaan").assertIsDisplayed()
        composeTestRule.onNodeWithText("‹ Wapas").performClick()
        composeTestRule.onNodeWithTag("home_daily_reminder_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("more_preset_aqua_pulse").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("more_preset_mint_amber").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("more_preset_night_emerald").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("more_lang_en").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("more_lang_hi").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("more_volume_slider").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("wallpaper_section_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("icon_style_section_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("icon_shape_circle").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("icon_monochrome_switch").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("replay_onboarding_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("open_colour_studio_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("IRFANRAZAALQADRI").assertDoesNotExist()
        composeTestRule.onNodeWithTag("open_noor_info_card").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("noor_info_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Irfan Raza Al-Qadri").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("noor_info_instagram_qr_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("back_button").performScrollTo().performClick()

        // More -> Colour Studio -> Multicolor palettes & Back
        composeTestRule.onNodeWithTag("open_colour_studio_card").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("studio_multicolor_palettes_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("swatch_7bd5f5").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("swatch_42cd8c").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("preset_ivory_sage").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("back_button").performScrollTo().performClick()

        // More -> Tasbeeh counter -> 18 Zikr toggle -> Durood Shareef folder -> 3D counter families -> increment -> reset -> Back
        composeTestRule.onNodeWithTag("tile_tasbeeh").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("tasbeeh_all_zikr_toggle").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("zikr_list_item_allahumma_innaka_afuwwun").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("tasbeeh_all_zikr_toggle").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("tasbeeh_durood_toggle").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("durood_cat_ibrahim").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("durood_card_durood_6").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("tasbeeh_durood_toggle").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("dhikr_alhamdulillah").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("tasbeeh_family_classic_glossy").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tasbeeh_counter_button").performScrollTo().performClick()
        composeTestRule.onNodeWithText("1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tasbeeh_target_custom").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("tasbeeh_custom_limit_dialog").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("tasbeeh_custom_limit_input").performScrollTo().performTextReplacement("313")
        composeTestRule.onNodeWithTag("tasbeeh_custom_limit_confirm").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Target: 313").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("tasbeeh_target_33").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tasbeeh_counter_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("tasbeeh_family_tasbih_wand").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tasbeeh_model_wand_marble").performScrollTo().performClick()
        composeTestRule.onNodeWithText("1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tasbeeh_reset_button").performScrollTo().performClick()
        composeTestRule.onNodeWithText("0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("back_button").performScrollTo().performClick()

        // More -> Library -> Hijri -> Back (returns to Library) -> Ramadan -> Back
        composeTestRule.onNodeWithTag("tile_dua").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("library_hijri_card").performScrollTo().assertIsDisplayed()

        // Verify Islamic Library Hadith sections & 40 Ahadees
        composeTestRule.onNodeWithTag("hadith_intro_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("hadith_tab_h1").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("hadith_tab_h2").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("hadith_tab_aqsam").performScrollTo().assertIsDisplayed()

        // Hissa 1 Forty Ahadees cards list & copy
        composeTestRule.onNodeWithTag("hadith_40_search_input").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("hadith_item_1").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("hadith_copy_button_1").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Toggle Hissa 1 scan view & check Safha 7
        composeTestRule.onNodeWithTag("hadith_hissa1_toggle_view").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hadith_page_chip_7").performScrollTo().assertIsDisplayed()

        // Switch to Hissa 2 and test native text cards & Dua copy
        composeTestRule.onNodeWithTag("hadith_tab_h2").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hadith_hissa2_search_input").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("hissa2_dua_1").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("hissa2_dua_copy_1").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Toggle Hissa 2 scan view & check Safha 10 & fullscreen dialog
        composeTestRule.onNodeWithTag("hadith_hissa2_toggle_view").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hadith_page_chip_10").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("hadith_fullscreen_button_10").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hadith_fullscreen_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText("Close ✕").performClick()
        composeTestRule.waitForIdle()
        // Switch to Aqsam-e-Hadees and test native terminology cards & copy
        composeTestRule.onNodeWithTag("hadith_tab_aqsam").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hadith_aqsam_search_input").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("aqsam_item_1").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("aqsam_copy_button_1").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Toggle Aqsam scan view & check Safha 24
        composeTestRule.onNodeWithTag("hadith_aqsam_toggle_view").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hadith_page_chip_24").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("library_hijri_card").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("back_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("library_ramadan_card").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Ramadan Mode").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("ramadan_sehri_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("ramadan_iftar_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("back_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("back_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("tile_ramadan").performScrollTo().assertIsDisplayed()
    }
}
