package com.happypuppy.sunnyscoopcove.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.happypuppy.sunnyscoopcove.R
import com.happypuppy.sunnyscoopcove.domain.SaveState
import com.happypuppy.sunnyscoopcove.ui.screens.SettingsScreen
import com.happypuppy.sunnyscoopcove.ui.state.GameUiState
import com.happypuppy.sunnyscoopcove.ui.theme.SunnyScoopCoveTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun settingsScreen_audioToggles_updateStateAndMeetMinTouchTargets() {
        var save by mutableStateOf(
            SaveState(
                musicEnabled = true,
                sfxEnabled = true,
                hapticsEnabled = true
            )
        )
        var musicToggles = 0
        var sfxToggles = 0
        var hapticsToggles = 0

        composeRule.setContent {
            SunnyScoopCoveTheme {
                SettingsScreen(
                    uiState = GameUiState(saveState = save),
                    onNavigateBack = {},
                    onToggleMusic = {
                        musicToggles++
                        save = save.copy(musicEnabled = !save.musicEnabled)
                    },
                    onToggleSfx = {
                        sfxToggles++
                        save = save.copy(sfxEnabled = !save.sfxEnabled)
                    },
                    onToggleHaptics = {
                        hapticsToggles++
                        save = save.copy(hapticsEnabled = !save.hapticsEnabled)
                    },
                    onResetProgress = {},
                    onOpenAbout = {},
                    onRateUs = {}
                )
            }
        }

        val backCd = composeRule.activity.getString(R.string.cd_back)
        val musicLabel = composeRule.activity.getString(R.string.settings_music)
        val sfxLabel = composeRule.activity.getString(R.string.settings_sfx)
        val hapticsLabel = composeRule.activity.getString(R.string.settings_haptics)

        composeRule.onNodeWithContentDescription(backCd)
            .assertIsDisplayed()
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)

        val musicRow = composeRule.onNodeWithText(musicLabel)
        val sfxRow = composeRule.onNodeWithText(sfxLabel)
        val hapticsRow = composeRule.onNodeWithText(hapticsLabel)

        musicRow.assertIsDisplayed().assertIsOn().assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
        sfxRow.assertIsDisplayed().assertIsOn().assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
        hapticsRow.assertIsDisplayed().assertIsOn().assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)

        musicRow.performClick()
        sfxRow.performClick()
        hapticsRow.performClick()

        assertEquals(1, musicToggles)
        assertEquals(1, sfxToggles)
        assertEquals(1, hapticsToggles)

        musicRow.assertIsOff()
        sfxRow.assertIsOff()
        hapticsRow.assertIsOff()
    }
}
