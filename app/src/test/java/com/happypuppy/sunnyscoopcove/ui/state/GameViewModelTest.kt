package com.happypuppy.sunnyscoopcove.ui.state

import com.happypuppy.sunnyscoopcove.data.InMemorySaveRepository
import com.happypuppy.sunnyscoopcove.domain.SaveState
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun ordersFlowBuildsScoresPersistsAndAdvancesToNextCustomer() {
        val repo = InMemorySaveRepository()
        val vm = GameViewModel(saveRepository = repo, random = Random(42))
        vm.startOrders()

        val initialOrder = vm.uiState.value.currentOrder
        assertNotNull(initialOrder)
        assertEquals(ScreenRoute.PARLOR, vm.uiState.value.screen)
        assertEquals(BuilderStep.VESSEL, vm.uiState.value.step)

        val order = initialOrder!!
        vm.selectVessel(order.vesselId)
        assertEquals(BuilderStep.SCOOPS, vm.uiState.value.step)

        order.scoopFlavorIds.forEach { vm.addScoop(it) }
        vm.selectSyrup(order.syrupId)
        if (order.syrupId != null) {
            vm.advanceDrizzle(0.5f)
            assertTrue(vm.uiState.value.drizzleProgress >= 0.75f)
            vm.quickDrizzle()
            assertEquals(1f, vm.uiState.value.drizzleProgress, 0.001f)
        }
        order.toppingIds.forEach { vm.toggleTopping(it) }
        vm.selectSprinkle(order.sprinkleId)

        assertTrue(vm.uiState.value.canServeOrCelebrate)
        vm.serveOrCelebrate()

        val outcome = vm.uiState.value.servedOutcome
        assertNotNull(outcome)
        assertEquals(100, outcome!!.score.totalScore)
        assertEquals(3, outcome.score.stars)
        assertEquals(1, vm.uiState.value.saveState.totalOrdersServed)
        assertEquals(20, vm.uiState.value.saveState.seashells)
        assertEquals(20, repo.current.seashells)

        vm.nextCustomer()
        assertNull(vm.uiState.value.servedOutcome)
        assertNotNull(vm.uiState.value.currentOrder)
        assertNotEquals(order.customerPostcardId, vm.uiState.value.currentOrder!!.customerPostcardId)
        assertEquals(BuilderStep.VESSEL, vm.uiState.value.step)
        assertTrue(vm.uiState.value.build.scoopFlavorIds.isEmpty())
    }

    @Test
    fun undoRemovesTopmostLayerInPredictableOrder() {
        val vm = GameViewModel(random = Random(7))
        vm.startFreePlay()
        vm.selectVessel("vessel_waffle_cone")
        vm.addScoop("flavor_vanilla_pearl")
        vm.selectSyrup("syrup_berry_swirl")
        vm.toggleTopping("topping_cherry")
        vm.selectSprinkle("sprinkle_rainbow_confetti")

        vm.undoLast()
        assertTrue(vm.uiState.value.build.toppingIds.isEmpty())
        vm.undoLast()
        assertNull(vm.uiState.value.build.sprinkleId)
        vm.undoLast()
        assertNull(vm.uiState.value.build.syrupId)
        assertEquals(0f, vm.uiState.value.drizzleProgress, 0.001f)
        vm.undoLast()
        assertTrue(vm.uiState.value.build.scoopFlavorIds.isEmpty())
        vm.undoLast()
        assertNull(vm.uiState.value.build.vesselId)
    }

    @Test
    fun freePlayCelebratesWithoutShowingResultModalOrEarningShells() {
        val vm = GameViewModel(random = Random(9))
        vm.startFreePlay()
        vm.addScoop("flavor_strawberry_wave")
        assertNotNull(vm.uiState.value.build.vesselId)

        vm.serveOrCelebrate()
        assertNull(vm.uiState.value.servedOutcome)
        assertEquals(1, vm.uiState.value.celebrationNonce)
        assertEquals(0, vm.uiState.value.saveState.seashells)
    }

    @Test
    fun shopPurchasesEquipsTogglesAndPersists() {
        val repo = InMemorySaveRepository(initial = SaveState(seashells = 200))
        val vm = GameViewModel(saveRepository = repo, random = Random(5))
        assertTrue(vm.uiState.value.isSaveLoaded)

        vm.openShop()
        assertEquals(ScreenRoute.SHOP, vm.uiState.value.screen)

        vm.buyItem("flavor_mango_sunshine")
        assertEquals(170, vm.uiState.value.saveState.seashells)
        assertTrue("flavor_mango_sunshine" in repo.current.unlockedItemIds)

        vm.buyItem("awning_mint_lagoon")
        assertEquals("awning_mint_lagoon", vm.uiState.value.saveState.equippedAwningId)
        assertEquals("awning_mint_lagoon", repo.current.equippedAwningId)

        vm.buyItem("decor_string_lights")
        assertTrue("decor_string_lights" in vm.uiState.value.saveState.enabledDecorIds)
        vm.toggleDecor("decor_string_lights")
        assertFalse("decor_string_lights" in repo.current.enabledDecorIds)

        vm.buyItem("decor_palm_garland") // costs 90, only 55 left
        assertEquals("Need 35 more shells", vm.uiState.value.shopNotice)
    }

    @Test
    fun postcardsOnlyOpenWhenUnlockedAndResetKeepsSettings() {
        val repo = InMemorySaveRepository(
            initial = SaveState(
                seashells = 100,
                totalOrdersServed = 4,
                unlockedPostcardIds = setOf("postcard_capy_sunhat"),
                musicEnabled = false
            )
        )
        val vm = GameViewModel(saveRepository = repo, random = Random(3))

        vm.openPostcards()
        vm.openPostcardDetail("postcard_penguin_scarf") // locked
        assertNull(vm.uiState.value.selectedPostcardId)

        vm.openPostcardDetail("postcard_capy_sunhat") // unlocked
        assertEquals("postcard_capy_sunhat", vm.uiState.value.selectedPostcardId)

        vm.closePostcardDetail()
        assertNull(vm.uiState.value.selectedPostcardId)

        vm.resetProgress()
        assertEquals(0, repo.current.seashells)
        assertTrue(repo.current.unlockedPostcardIds.isEmpty())
        assertFalse(repo.current.musicEnabled)
    }
}
