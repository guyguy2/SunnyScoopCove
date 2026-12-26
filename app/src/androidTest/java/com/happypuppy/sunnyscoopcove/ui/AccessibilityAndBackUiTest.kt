package com.happypuppy.sunnyscoopcove.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.happypuppy.sunnyscoopcove.MainActivity
import com.happypuppy.sunnyscoopcove.R
import com.happypuppy.sunnyscoopcove.domain.Catalog
import com.happypuppy.sunnyscoopcove.domain.OrderScoreBreakdown
import com.happypuppy.sunnyscoopcove.domain.OrderSpec
import com.happypuppy.sunnyscoopcove.domain.SaveState
import com.happypuppy.sunnyscoopcove.domain.ServedOrderOutcome
import com.happypuppy.sunnyscoopcove.domain.SundaeBuild
import com.happypuppy.sunnyscoopcove.ui.components.OrderResultOverlay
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
class AccessibilitySemanticsUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun hubScreen_passesAccessibilityChecksAndSemantics() {
        composeRule.enableAccessibilityChecks()
        composeRule.setContent {
            SunnyScoopCoveTheme {
                HubScreen(
                    uiState = GameUiState(
                        isSaveLoaded = true,
                        saveState = SaveState(seashells = 45)
                    ),
                    onPlayOrders = {},
                    onFreePlay = {},
                    onOpenShop = {},
                    onOpenPostcards = {},
                    onOpenSettings = {}
                )
            }
        }

        val title = composeRule.activity.getString(R.string.app_name)
        val shellsCd = composeRule.activity.getString(R.string.hub_shells_cd, 45)
        composeRule.onNodeWithText(title).assertIsDisplayed().assert(isHeading())
        composeRule.onNodeWithContentDescription(shellsCd).assertIsDisplayed()
    }

    @Test
    fun parlorScreen_drizzleStep_passesAccessibilityChecksAndSemantics() {
        composeRule.enableAccessibilityChecks()
        val order = OrderSpec(
            customerPostcardId = "postcard_capy_sunhat",
            vesselId = "vessel_waffle_cone",
            scoopFlavorIds = listOf("flavor_vanilla_pearl"),
            syrupId = "syrup_chocolate_drift",
            toppingIds = listOf("topping_cherry"),
            sprinkleId = null
        )
        composeRule.setContent {
            SunnyScoopCoveTheme {
                ParlorScreen(
                    uiState = GameUiState(
                        isSaveLoaded = true,
                        mode = PlayMode.ORDERS,
                        step = BuilderStep.DRIZZLE,
                        currentOrder = order,
                        build = SundaeBuild(
                            vesselId = "vessel_waffle_cone",
                            scoopFlavorIds = listOf("flavor_vanilla_pearl"),
                            syrupId = "syrup_chocolate_drift"
                        )
                    ),
                    onBackHome = {},
                    onOpenSettings = {},
                    onSelectStep = {},
                    onSelectVessel = {},
                    onAddScoop = {},
                    onSelectSyrup = {},
                    onDrizzleDragDelta = {},
                    onQuickDrizzle = {},
                    onToggleTopping = {},
                    onSelectSprinkle = {},
                    onUndo = {},
                    onReset = {},
                    onServeOrCelebrate = {},
                    onNextCustomer = {},
                    onRetryTimedOutOrder = {},
                    drizzleProgressProvider = { 0.5f }
                )
            }
        }

        val quickDrizzleLabel = composeRule.activity.getString(R.string.quick_drizzle)
        val syrupTab = composeRule.activity.getString(R.string.step_drizzle)

        composeRule.onNodeWithText(quickDrizzleLabel)
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
        composeRule.onNodeWithText(syrupTab)
            .assertIsDisplayed()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))

        val canvasNode = composeRule.onNodeWithTag("sundae_canvas").fetchSemanticsNode()
        val canvasCd = canvasNode.config[SemanticsProperties.ContentDescription].joinToString(" ")
        assertTrue("Expected SundaeCanvas semantics to describe vessel & scoop: $canvasCd", canvasCd.contains("Waffle Cone") && canvasCd.contains("Vanilla Pearl"))
    }

    @Test
    fun orderResultOverlay_rendersAsDialogWithStarsSemanticsAndPassesA11y() {
        composeRule.enableAccessibilityChecks()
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
            nextState = SaveState(seashells = 20),
            streakBonusShells = 0,
            postcardBonusShells = 0,
            unlockedPostcardId = null
        )

        composeRule.setContent {
            SunnyScoopCoveTheme {
                OrderResultOverlay(
                    customerPostcardId = "postcard_capy_sunhat",
                    outcome = outcome,
                    onNextCustomer = { nextClicks++ }
                )
            }
        }

        val headline = composeRule.activity.getString(R.string.result_three_stars)
        val starsCd = composeRule.activity.getString(R.string.result_stars_cd, 3)
        val nextLabel = composeRule.activity.getString(R.string.result_next_customer)

        composeRule.onNode(isDialog()).assertExists()
        composeRule.onNodeWithText(headline).assertIsDisplayed().assert(isHeading())
        composeRule.onNodeWithContentDescription(starsCd).assertIsDisplayed()
        composeRule.onNodeWithText(nextLabel).performClick()
        assertEquals(1, nextClicks)
    }

    @Test
    fun shopScreen_passesAccessibilityChecksAndTabSemantics() {
        composeRule.enableAccessibilityChecks()
        composeRule.setContent {
            SunnyScoopCoveTheme {
                ShopScreen(
                    uiState = GameUiState(
                        isSaveLoaded = true,
                        saveState = SaveState(seashells = 100),
                        activeShopTab = ShopTab.FLAVORS
                    ),
                    onBackHome = {},
                    onSelectTab = {},
                    onBuyItem = {},
                    onEquipAwning = {},
                    onToggleDecor = {}
                )
            }
        }

        val shopTitle = composeRule.activity.getString(R.string.shop_title)
        val flavorsTab = composeRule.activity.getString(R.string.shop_tab_flavors)
        val buyMangoCd = composeRule.activity.getString(R.string.shop_buy_cd, "Mango Sunshine", 30)

        composeRule.onNodeWithText(shopTitle).assertIsDisplayed().assert(isHeading())
        composeRule.onNodeWithText(flavorsTab)
            .assertIsDisplayed()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
        composeRule.onNodeWithContentDescription(buyMangoCd).assertIsDisplayed()
    }

    @Test
    fun postcardsScreen_detailUsesDialogAndLockedTileMergesSemantics() {
        composeRule.enableAccessibilityChecks()
        var selectedId by mutableStateOf<String?>(null)
        val capy = Catalog.postcards.first()

        composeRule.setContent {
            SunnyScoopCoveTheme {
                PostcardsScreen(
                    uiState = GameUiState(
                        isSaveLoaded = true,
                        saveState = SaveState(unlockedPostcardIds = setOf(capy.id)),
                        selectedPostcardId = selectedId
                    ),
                    onBackHome = {},
                    onSelectPostcard = { selectedId = it },
                    onDismissDetail = { selectedId = null }
                )
            }
        }

        val title = composeRule.activity.getString(R.string.postcards_title)
        composeRule.onNodeWithText(title).assertIsDisplayed().assert(isHeading())
        composeRule.onNodeWithText("???").assertDoesNotExist()

        composeRule.onNodeWithText(capy.displayName).performClick()
        composeRule.waitForIdle()
        composeRule.onNode(isDialog()).assertExists()
    }
}

@RunWith(AndroidJUnit4::class)
class MainActivityBackNavigationUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun systemBack_returnsToHubFromParlorShopAndPostcardsWithoutExiting() {
        val playOrders = composeRule.activity.getString(R.string.hub_play_button)
        val shop = composeRule.activity.getString(R.string.hub_shop_button)
        val postcards = composeRule.activity.getString(R.string.hub_postcards_button)
        val shopTitle = composeRule.activity.getString(R.string.shop_title)
        val postcardsTitle = composeRule.activity.getString(R.string.postcards_title)
        val serveLabel = composeRule.activity.getString(R.string.serve_label)

        composeRule.onNodeWithText(playOrders).assertIsDisplayed().performClick()
        composeRule.onNodeWithText(serveLabel).assertIsDisplayed()
        Espresso.pressBack()
        composeRule.onNodeWithText(playOrders).assertIsDisplayed()

        composeRule.onNodeWithText(shop).performClick()
        composeRule.onNodeWithText(shopTitle).assertIsDisplayed()
        Espresso.pressBack()
        composeRule.onNodeWithText(playOrders).assertIsDisplayed()

        composeRule.onNodeWithText(postcards).performClick()
        composeRule.onNodeWithText(postcardsTitle).assertIsDisplayed()
        Espresso.pressBack()
        composeRule.onNodeWithText(playOrders).assertIsDisplayed()
    }
}
