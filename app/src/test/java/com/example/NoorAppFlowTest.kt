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
        // Home shows the clean zero-scroll bento widget layout with Music Player & Urdu Analog Dial
        composeTestRule.onNodeWithTag("home_clock_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_clock_format_toggle", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_combined_date", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_year_progress_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_battery_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_music_player_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_music_play_pause", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_analog_clock_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_next_prayer_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_live_location_badge", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_prayer_strip_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_hijri_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_dhikr_pill").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_quick_hijri").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_quick_ramadan").assertIsDisplayed()
        composeTestRule.onNodeWithText("Al-Fatihah").assertDoesNotExist()

        // Toggle 24H <-> 12H format right inside the digital clock widget
        composeTestRule.onNodeWithText("24H", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("home_clock_format_toggle", useUnmergedTree = true).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("12H", useUnmergedTree = true).assertExists()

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
        composeTestRule.onNodeWithTag("home_music_player_card").assertIsDisplayed()

        // More contains Quick Tools, Daily Reminder, inline theme preset dots, Language, Volume, Colour Studio, and Developer name
        composeTestRule.onNodeWithTag("dock_more").performClick()
        composeTestRule.onNodeWithTag("tile_hijri").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("tile_ramadan").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("tile_tasbeeh").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("tile_dua").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_daily_reminder_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("more_preset_night_emerald").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("more_lang_en").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("more_lang_hi").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("more_volume_slider").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("open_colour_studio_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("IRFANRAZAALQADRI").performScrollTo().assertIsDisplayed()

        // More -> Colour Studio -> Back
        composeTestRule.onNodeWithTag("open_colour_studio_card").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("preset_ivory_sage").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("back_button").performScrollTo().performClick()

        // More -> Tasbeeh counter -> Dhikr switch -> increment -> reset -> Back
        composeTestRule.onNodeWithTag("tile_tasbeeh").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("dhikr_alhamdulillah").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("tasbeeh_counter_button").performScrollTo().performClick()
        composeTestRule.onNodeWithText("1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tasbeeh_reset_button").performScrollTo().performClick()
        composeTestRule.onNodeWithText("0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("back_button").performScrollTo().performClick()

        // More -> Library -> Hijri -> Back (returns to Library) -> Ramadan -> Back -> Back (returns to More)
        composeTestRule.onNodeWithTag("tile_dua").performScrollTo().performClick()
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
