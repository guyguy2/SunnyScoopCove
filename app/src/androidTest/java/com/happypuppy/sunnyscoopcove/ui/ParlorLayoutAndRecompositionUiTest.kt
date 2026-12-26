package com.happypuppy.sunnyscoopcove.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.happypuppy.sunnyscoopcove.domain.OrderSpec
import com.happypuppy.sunnyscoopcove.domain.SundaeBuild
import com.happypuppy.sunnyscoopcove.ui.screens.ParlorScreen
import com.happypuppy.sunnyscoopcove.ui.state.BuilderStep
import com.happypuppy.sunnyscoopcove.ui.state.GameUiState
import com.happypuppy.sunnyscoopcove.ui.state.PlayMode
import com.happypuppy.sunnyscoopcove.ui.theme.SunnyScoopCoveTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ParlorLayoutAndRecompositionUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val maximalOrder = OrderSpec(
        customerPostcardId = "postcard_capy_sunhat",
        vesselId = "vessel_waffle_cone",
        scoopFlavorIds = listOf(
            "flavor_vanilla_pearl",
            "flavor_strawberry_wave",
            "flavor_mint_seafoam"
        ),
        syrupId = "syrup_chocolate_drift",
        toppingIds = listOf("topping_cherry", "topping_umbrella"),
        sprinkleId = "sprinkle_rainbow_confetti"
    )

    private fun assertNoOrderBubbleOverlapAtWidth(width: Dp, height: Dp) {
        composeRule.setContent {
            SunnyScoopCoveTheme {
                Box(modifier = Modifier.size(width = width, height = height)) {
                    ParlorScreen(
                        uiState = GameUiState(
                            mode = PlayMode.ORDERS,
                            step = BuilderStep.TOPPINGS,
                            currentOrder = maximalOrder,
                            build = SundaeBuild(
                                vesselId = "vessel_waffle_cone",
                                scoopFlavorIds = maximalOrder.scoopFlavorIds,
                                syrupId = maximalOrder.syrupId,
                                toppingIds = maximalOrder.toppingIds,
                                sprinkleId = maximalOrder.sprinkleId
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
                        onRetryTimedOutOrder = {}
                    )
                }
            }
        }

        val bubbleBounds = composeRule.onNodeWithTag("order_bubble")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        val canvasBounds = composeRule.onNodeWithTag("sundae_canvas")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()

        assertTrue(
            "At ${width}x${height}, OrderBubble right (${bubbleBounds.right}) must be <= SundaeCanvas left (${canvasBounds.left})",
            bubbleBounds.right <= canvasBounds.left
        )
    }

    @Test
    fun orderBubble_doesNotOverlapSundaeCanvas_at360dpPhoneWidth() {
        assertNoOrderBubbleOverlapAtWidth(width = 360.dp, height = 740.dp)
    }

    @Test
    fun orderBubble_doesNotOverlapSundaeCanvas_at412dpPhoneWidth() {
        assertNoOrderBubbleOverlapAtWidth(width = 412.dp, height = 915.dp)
    }

    @Test
    fun drizzleDragUpdates_doNotRecomposeParlorHostOrIngredientTray() {
        var drizzleProgress by mutableFloatStateOf(0.25f)
        var hostRecompositions = 0

        val state = GameUiState(
            mode = PlayMode.ORDERS,
            step = BuilderStep.DRIZZLE,
            currentOrder = maximalOrder,
            build = SundaeBuild(
                vesselId = "vessel_waffle_cone",
                scoopFlavorIds = listOf("flavor_vanilla_pearl"),
                syrupId = "syrup_chocolate_drift"
            )
        )

        composeRule.setContent {
            SunnyScoopCoveTheme {
                SideEffect { hostRecompositions++ }
                ParlorScreen(
                    uiState = state,
                    onBackHome = {},
                    onOpenSettings = {},
                    onSelectStep = {},
                    onSelectVessel = {},
                    onAddScoop = {},
                    onSelectSyrup = {},
                    onDrizzleDragDelta = { delta ->
                        drizzleProgress = (drizzleProgress + delta).coerceIn(0f, 1f)
                    },
                    onQuickDrizzle = {},
                    onToggleTopping = {},
                    onSelectSprinkle = {},
                    onUndo = {},
                    onReset = {},
                    onServeOrCelebrate = {},
                    onNextCustomer = {},
                    onRetryTimedOutOrder = {},
                    drizzleProgressProvider = { drizzleProgress }
                )
            }
        }

        composeRule.waitForIdle()
        val initialCount = hostRecompositions

        composeRule.runOnUiThread {
            drizzleProgress = 0.55f
        }
        composeRule.waitForIdle()
        composeRule.runOnUiThread {
            drizzleProgress = 0.85f
        }
        composeRule.waitForIdle()
        composeRule.runOnUiThread {
            drizzleProgress = 1.0f
        }
        composeRule.waitForIdle()

        assertEquals(
            "Drizzle progress updates must stay in draw/semantics phases without recomposing ParlorScreen",
            initialCount,
            hostRecompositions
        )

        val canvasNode = composeRule.onNodeWithTag("sundae_canvas").fetchSemanticsNode()
        val description = canvasNode.config[SemanticsProperties.ContentDescription].joinToString(" ")
        assertTrue(
            "SundaeCanvas semantics should reflect updated 100% drizzle: $description",
            description.contains("100 percent")
        )
    }
}
