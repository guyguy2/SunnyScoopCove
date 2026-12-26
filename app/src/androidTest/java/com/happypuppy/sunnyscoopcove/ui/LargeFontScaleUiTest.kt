package com.happypuppy.sunnyscoopcove.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.happypuppy.sunnyscoopcove.R
import com.happypuppy.sunnyscoopcove.domain.Catalog
import com.happypuppy.sunnyscoopcove.domain.OrderScoreBreakdown
import com.happypuppy.sunnyscoopcove.domain.OrderSpec
import com.happypuppy.sunnyscoopcove.domain.SaveState
import com.happypuppy.sunnyscoopcove.domain.ServedOrderOutcome
import com.happypuppy.sunnyscoopcove.domain.SundaeBuild
import com.happypuppy.sunnyscoopcove.ui.components.OrderResultOverlay
import com.happypuppy.sunnyscoopcove.ui.components.TimeUpOverlay
import com.happypuppy.sunnyscoopcove.ui.screens.AboutScreen
import com.happypuppy.sunnyscoopcove.ui.screens.HubScreen
import com.happypuppy.sunnyscoopcove.ui.screens.ParlorScreen
import com.happypuppy.sunnyscoopcove.ui.screens.PostcardsScreen
import com.happypuppy.sunnyscoopcove.ui.screens.ShopScreen
import com.happypuppy.sunnyscoopcove.ui.state.BuilderStep
import com.happypuppy.sunnyscoopcove.ui.state.GameUiState
import com.happypuppy.sunnyscoopcove.ui.state.PlayMode
import com.happypuppy.sunnyscoopcove.ui.state.ShopTab
import com.happypuppy.sunnyscoopcove.ui.theme.SunnyScoopCoveTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LargeFontScaleUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun setTwoXContent(content: @Composable () -> Unit) {
        composeRule.setContent {
            val current = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = current.density, fontScale = 2.0f)
            ) {
                SunnyScoopCoveTheme(content = content)
            }
        }
    }

    @Test
    fun hubScreen_at2xFontScale_scrollsStacksAndTriggersActions() {
        var playClicks = 0
        var postcardsClicks = 0

        setTwoXContent {
            HubScreen(
                uiState = GameUiState(saveState = SaveState(seashells = 120)),
                onPlayOrders = { playClicks++ },
                onFreePlay = {},
                onOpenShop = {},
                onOpenPostcards = { postcardsClicks++ },
                onOpenSettings = {}
            )
        }

        val playLabel = composeRule.activity.getString(R.string.hub_play_button)
        val freePlayLabel = composeRule.activity.getString(R.string.hub_free_play_button)
        val shopLabel = composeRule.activity.getString(R.string.hub_shop_button)
        val postcardsLabel = composeRule.activity.getString(R.string.hub_postcards_button)

        composeRule.onNode(hasScrollAction()).assertExists()
        composeRule.onNodeWithText(playLabel).performScrollTo().assertIsDisplayed().performClick()
        assertEquals(1, playClicks)

        composeRule.onNodeWithText(freePlayLabel).performScrollTo().assertIsDisplayed()
        val shopBounds = composeRule.onNodeWithText(shopLabel)
            .performScrollTo()
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        val postcardsNode = composeRule.onNodeWithText(postcardsLabel)
            .performScrollTo()
            .assertIsDisplayed()
        val postcardsBounds = postcardsNode.getUnclippedBoundsInRoot()

        assertTrue(
            "Expected Postcards button (${postcardsBounds.top}) to stack below Shop button (${shopBounds.bottom}) at 2.0x",
            postcardsBounds.top >= shopBounds.bottom
        )

        postcardsNode.performClick()
        assertEquals(1, postcardsClicks)
    }

    @Test
    fun parlorScreen_at2xFontScale_timerStepRailTrayAndServeWork() {
        var step by mutableStateOf(BuilderStep.VESSEL)
        var drizzleClicks = 0
        var serveClicks = 0

        val order = OrderSpec(
            customerPostcardId = "postcard_capy_sunhat",
            vesselId = "vessel_waffle_cone",
            scoopFlavorIds = listOf("flavor_vanilla_pearl", "flavor_strawberry_wave"),
            syrupId = "syrup_chocolate_drift",
            toppingIds = listOf("topping_cherry"),
            sprinkleId = "sprinkle_rainbow_confetti"
        )
        val build = SundaeBuild(
            vesselId = "vessel_waffle_cone",
            scoopFlavorIds = listOf("flavor_vanilla_pearl")
        )

        setTwoXContent {
            ParlorScreen(
                uiState = GameUiState(
                    mode = PlayMode.ORDERS,
                    step = step,
                    currentOrder = order,
                    orderLevel = 3,
                    orderTimeLimitSeconds = 41,
                    orderTimeRemainingSeconds = 27,
                    build = build
                ),
                onBackHome = {},
                onOpenSettings = {},
                onSelectStep = { step = it },
                onSelectVessel = {},
                onAddScoop = {},
                onSelectSyrup = {},
                onDrizzleDragDelta = {},
                onQuickDrizzle = { drizzleClicks++ },
                onToggleTopping = {},
                onSelectSprinkle = {},
                onUndo = {},
                onReset = {},
                onServeOrCelebrate = { serveClicks++ },
                onNextCustomer = {},
                onRetryTimedOutOrder = {}
            )
        }

        val levelText = composeRule.activity.getString(R.string.timer_level_label, 3)
        val syrupStepLabel = composeRule.activity.getString(R.string.step_drizzle)
        val quickDrizzleLabel = composeRule.activity.getString(R.string.quick_drizzle)
        val serveLabel = composeRule.activity.getString(R.string.serve_label)

        composeRule.onNodeWithText(levelText, useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("0:27", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Cone").assertIsDisplayed()

        composeRule.onNodeWithText(syrupStepLabel).performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(BuilderStep.DRIZZLE, step)

        composeRule.onNodeWithText(quickDrizzleLabel).assertIsDisplayed().performClick()
        assertEquals(1, drizzleClicks)

        composeRule.onNodeWithText(serveLabel).assertIsDisplayed().performClick()
        assertEquals(1, serveClicks)
    }

    @Test
    fun shopScreen_at2xFontScale_tabsAndStackedItemRowsWork() {
        var selectedTab by mutableStateOf(ShopTab.DECOR)
        var boughtItemId: String? = null

        val save = SaveState(
            seashells = 200,
            unlockedItemIds = Catalog.starterItemIds + setOf("decor_string_lights"),
            enabledDecorIds = setOf("decor_string_lights")
        )

        setTwoXContent {
            ShopScreen(
                uiState = GameUiState(
                    saveState = save,
                    activeShopTab = selectedTab
                ),
                onBackHome = {},
                onSelectTab = { selectedTab = it },
                onBuyItem = { boughtItemId = it },
                onEquipAwning = {},
                onToggleDecor = {}
            )
        }

        val flavorsTab = composeRule.activity.getString(R.string.shop_tab_flavors)
        val inUseLabel = composeRule.activity.getString(R.string.shop_equipped)

        val titleNode = composeRule.onNodeWithText("Coral Sunset").assertIsDisplayed()
        val actionNode = composeRule.onNodeWithText(inUseLabel).assertIsDisplayed()
        val titleBounds = titleNode.getUnclippedBoundsInRoot()
        val actionBounds = actionNode.getUnclippedBoundsInRoot()
        assertTrue(
            "Expected shop action button (${actionBounds.top}) to stack below title (${titleBounds.bottom}) at 2.0x",
            actionBounds.top >= titleBounds.bottom
        )

        val buyAwningCd = composeRule.activity.getString(R.string.shop_buy_cd, "Mint Lagoon", 50)
        composeRule.onNodeWithContentDescription(buyAwningCd).performClick()
        assertEquals("awning_mint_lagoon", boughtItemId)

        composeRule.onNodeWithText(flavorsTab).assertIsDisplayed().performClick()
        assertEquals(ShopTab.FLAVORS, selectedTab)
    }

    @Test
    fun orderResultOverlay_at2xFontScale_scrollsToNextCustomerButton() {
        var nextClicks = 0
        val outcome = ServedOrderOutcome(
            score = OrderScoreBreakdown(
                vesselPoints = 25,
                scoopsPoints = 35,
                drizzlePoints = 20,
                toppingsPoints = 20,
                totalScore = 100,
                stars = 3,
                baseShells = 15,
                perfectBonus = 5,
                isPerfect = true
            ),
            nextState = SaveState(seashells = 35),
            streakBonusShells = 10,
            postcardBonusShells = 0,
            unlockedPostcardId = "postcard_capy_sunhat"
        )

        setTwoXContent {
            OrderResultOverlay(
                customerPostcardId = "postcard_capy_sunhat",
                outcome = outcome,
                onNextCustomer = { nextClicks++ }
            )
        }

        val nextLabel = composeRule.activity.getString(R.string.result_next_customer)
        composeRule.onNode(hasScrollAction()).assertExists()
        composeRule.onNodeWithText(nextLabel).performScrollTo().assertIsDisplayed().performClick()
        assertEquals(1, nextClicks)
    }

    @Test
    fun timeUpOverlay_at2xFontScale_scrollsToRetryAndBackHome() {
        var retryClicks = 0
        var homeClicks = 0

        setTwoXContent {
            TimeUpOverlay(
                customerPostcardId = "postcard_penguin_scarf",
                level = 4,
                onRetry = { retryClicks++ },
                onBackHome = { homeClicks++ }
            )
        }

        val retryLabel = composeRule.activity.getString(R.string.time_up_retry)
        val homeLabel = composeRule.activity.getString(R.string.time_up_home)

        composeRule.onNode(hasScrollAction()).assertExists()
        composeRule.onNodeWithText(retryLabel).performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithText(homeLabel).performScrollTo().assertIsDisplayed().performClick()
        assertEquals(1, retryClicks)
        assertEquals(1, homeClicks)
    }

    @Test
    fun postcardsScreen_at2xFontScale_lockedHintsAndDetailModalScroll() {
        var selectedId by mutableStateOf<String?>(null)
        val capy = Catalog.postcards.first()

        setTwoXContent {
            PostcardsScreen(
                uiState = GameUiState(
                    saveState = SaveState(
                        totalOrdersServed = 2,
                        unlockedPostcardIds = setOf(capy.id)
                    ),
                    selectedPostcardId = selectedId
                ),
                onBackHome = {},
                onSelectPostcard = { selectedId = it },
                onDismissDetail = { selectedId = null }
            )
        }

        val lockedHint = composeRule.activity.getString(R.string.postcards_locked_hint)
        val closeCd = composeRule.activity.getString(R.string.cd_close)

        composeRule.onAllNodesWithText(lockedHint).onFirst().assertIsDisplayed()
        composeRule.onNodeWithText(capy.displayName).assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(capy.id, selectedId)

        composeRule.onNodeWithText(capy.shortBio).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription(closeCd).performScrollTo().assertIsDisplayed().performClick()
        assertEquals(null, selectedId)
    }

    @Test
    fun aboutScreen_at2xFontScale_displaysFamiliesNoteAndColophon() {
        setTwoXContent {
            AboutScreen(
                onNavigateBack = {},
                onRateUs = {},
                onOpenPrivacyPolicy = {}
            )
        }

        val familiesNote = composeRule.activity.getString(R.string.about_families_note)
        val privacyPill = composeRule.activity.getString(R.string.about_privacy_pill)
        val publisher = composeRule.activity.getString(R.string.about_publisher)

        composeRule.onNodeWithText(privacyPill).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(familiesNote).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(publisher).performScrollTo().assertIsDisplayed()
    }
}
