package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.LevelCatalog
import com.example.engine.Match3Engine
import com.example.model.PlayerSaveState
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.WorldSelectScreen
import com.example.ui.theme.FruitMatchManiaTheme
import com.example.viewmodel.GameplayUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xhdpi")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Fruit Match Mania", appName)
    }

    @Test
    fun `main menu displays play world map achievements and settings on 360x800`() {
        composeTestRule.setContent {
            FruitMatchManiaTheme {
                MainMenuScreen(
                    saveState = PlayerSaveState(unlockedLevel = 12, coins = 250),
                    statusMessage = null,
                    onClearStatusMessage = {},
                    onPlayCurrentLevel = {},
                    onOpenWorldMap = {},
                    onOpenAchievements = {},
                    onOpenSettings = {},
                    onClaimDailyGift = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("main_menu_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("play_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("world_map_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("achievements_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("daily_gift_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w390dp-h844dp-xxhdpi")
    fun `gameplay screen renders hud board and boosters cleanly on 390x844`() {
        val cfg = LevelCatalog.getLevel(1)
        val grid = Match3Engine.createBoard(cfg).map { it.toList() }
        val state = GameplayUiState(
            levelConfig = cfg,
            grid = grid,
            movesLeft = cfg.moves
        )
        composeTestRule.setContent {
            FruitMatchManiaTheme {
                GameplayScreen(
                    state = state,
                    saveState = PlayerSaveState(),
                    onCellTapped = {},
                    onCellSwiped = { _, _, _ -> },
                    onPause = {},
                    onRestart = {},
                    onNextLevel = {},
                    onQuitToMap = {},
                    onUseBooster = {},
                    onContinueMoves = {},
                    onToggleSound = {},
                    onToggleMusic = {},
                    onDismissNotice = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("gameplay_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("moves_counter").assertIsDisplayed()
        composeTestRule.onNodeWithTag("score_display").assertIsDisplayed()
        composeTestRule.onNodeWithTag("match3_board").assertIsDisplayed()
        composeTestRule.onNodeWithTag("booster_hammer").assertIsDisplayed()
        composeTestRule.onNodeWithTag("booster_shuffle").assertIsDisplayed()
        composeTestRule.onNodeWithTag("booster_extra_moves").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
    fun `world select screen renders worlds cleanly on 412x915`() {
        composeTestRule.setContent {
            FruitMatchManiaTheme {
                WorldSelectScreen(
                    saveState = PlayerSaveState(unlockedLevel = 160),
                    onBack = {},
                    onSelectWorld = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("world_select_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("world_card_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("world_card_2").assertIsDisplayed()
    }
}
