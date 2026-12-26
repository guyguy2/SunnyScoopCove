package com.happypuppy.sunnyscoopcove.ui.state

import com.happypuppy.sunnyscoopcove.data.InMemorySaveRepository
import com.happypuppy.sunnyscoopcove.data.SaveRepository
import com.happypuppy.sunnyscoopcove.domain.LevelTimerRules
import com.happypuppy.sunnyscoopcove.domain.SaveState
import kotlin.random.Random
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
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
            assertTrue(vm.drizzleProgress.value >= 0.75f)
            vm.quickDrizzle()
            assertEquals(1f, vm.drizzleProgress.value, 0.001f)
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
        assertEquals(0f, vm.drizzleProgress.value, 0.001f)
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
        assertEquals(1, vm.uiState.value.orderLevel)
        assertEquals(LevelTimerRules.BASE_DURATION_SECONDS, vm.uiState.value.orderTimeLimitSeconds)
    }

    @Test
    fun levelTimerShrinksAcrossServedOrdersAndStopsInFreePlay() {
        val vm = GameViewModel(random = Random(42))
        vm.startOrders()

        assertEquals(1, vm.uiState.value.orderLevel)
        assertEquals(45, vm.uiState.value.orderTimeLimitSeconds)
        assertEquals(45, vm.uiState.value.orderTimeRemainingSeconds)
        assertTrue(vm.uiState.value.isTimerActive)

        vm.tickOrderTimer(5)
        assertEquals(40, vm.uiState.value.orderTimeRemainingSeconds)

        val order = vm.uiState.value.currentOrder!!
        vm.selectVessel(order.vesselId)
        order.scoopFlavorIds.forEach { vm.addScoop(it) }
        vm.serveOrCelebrate()

        // Timer pauses on result overlay
        assertFalse(vm.uiState.value.isTimerActive)
        vm.tickOrderTimer(10)
        assertEquals(40, vm.uiState.value.orderTimeRemainingSeconds)

        // Next customer advances to Level 2 with a shorter timer
        vm.nextCustomer()
        assertEquals(2, vm.uiState.value.orderLevel)
        assertEquals(43, vm.uiState.value.orderTimeLimitSeconds)
        assertEquals(43, vm.uiState.value.orderTimeRemainingSeconds)
        assertTrue(vm.uiState.value.isTimerActive)

        // Free play has no active timer
        vm.startFreePlay()
        assertFalse(vm.uiState.value.isTimerActive)
        vm.tickOrderTimer(10)
        assertEquals(43, vm.uiState.value.orderTimeRemainingSeconds)
    }

    @Test
    fun timerTimeoutLocksOrderResetsStreakAndRetryRestartsSameLevel() {
        val repo = InMemorySaveRepository(
            initial = SaveState(
                seashells = 30,
                totalOrdersServed = 3,
                currentThreeStarStreak = 2
            )
        )
        val vm = GameViewModel(saveRepository = repo, random = Random(11))
        vm.startOrders()

        assertEquals(4, vm.uiState.value.orderLevel)
        assertEquals(39, vm.uiState.value.orderTimeLimitSeconds)

        vm.selectVessel("vessel_waffle_cone")
        vm.addScoop("flavor_vanilla_pearl")
        vm.tickOrderTimer(30)
        assertTrue(vm.uiState.value.isOrderTimerLow)
        assertEquals(9, vm.uiState.value.orderTimeRemainingSeconds)

        // App pause freezes timer
        vm.setAppPaused(true)
        assertFalse(vm.uiState.value.isTimerActive)
        vm.tickOrderTimer(9)
        assertFalse(vm.uiState.value.isOrderTimedOut)
        assertEquals(9, vm.uiState.value.orderTimeRemainingSeconds)

        // Resume and expire timer
        vm.setAppPaused(false)
        vm.tickOrderTimer(9)
        assertTrue(vm.uiState.value.isOrderTimedOut)
        assertEquals(0, vm.uiState.value.orderTimeRemainingSeconds)
        assertFalse(vm.uiState.value.canServeOrCelebrate)
        assertEquals(0, repo.current.currentThreeStarStreak)
        assertEquals(30, repo.current.seashells)

        // Build mutations and serving are blocked after timeout
        vm.addScoop("flavor_strawberry_wave")
        assertEquals(1, vm.uiState.value.build.scoopFlavorIds.size)
        vm.serveOrCelebrate()
        assertNull(vm.uiState.value.servedOutcome)

        // Retry restarts the same level with full duration
        vm.retryTimedOutOrder()
        assertFalse(vm.uiState.value.isOrderTimedOut)
        assertEquals(4, vm.uiState.value.orderLevel)
        assertEquals(39, vm.uiState.value.orderTimeRemainingSeconds)
        assertTrue(vm.uiState.value.build.scoopFlavorIds.isEmpty())
    }

    @Test
    fun settingsAndAboutNavigationPreserveOriginAndPauseTimer() {
        val vm = GameViewModel(random = Random(17))
        vm.openSettings()
        assertEquals(ScreenRoute.SETTINGS, vm.uiState.value.screen)
        assertEquals(ScreenRoute.HUB, vm.uiState.value.settingsReturnScreen)

        vm.openAbout()
        assertEquals(ScreenRoute.ABOUT, vm.uiState.value.screen)
        vm.closeAbout()
        assertEquals(ScreenRoute.SETTINGS, vm.uiState.value.screen)
        vm.closeSettings()
        assertEquals(ScreenRoute.HUB, vm.uiState.value.screen)

        // Opening Settings from Parlor pauses the timer and returns cleanly to Parlor
        vm.startOrders()
        val beforePause = vm.uiState.value.orderTimeRemainingSeconds
        vm.openSettings()
        assertEquals(ScreenRoute.SETTINGS, vm.uiState.value.screen)
        assertEquals(ScreenRoute.PARLOR, vm.uiState.value.settingsReturnScreen)
        assertFalse(vm.uiState.value.isTimerActive)
        vm.tickOrderTimer(10)
        assertEquals(beforePause, vm.uiState.value.orderTimeRemainingSeconds)

        vm.openAbout()
        vm.closeAbout()
        vm.closeSettings()
        assertEquals(ScreenRoute.PARLOR, vm.uiState.value.screen)
        assertTrue(vm.uiState.value.isTimerActive)
    }

    @Test
    fun serveOrCelebrate_ignoresDuplicateCallsWhileResultOverlayIsShowing() {
        val repo = InMemorySaveRepository()
        val vm = GameViewModel(saveRepository = repo, random = Random(42))
        vm.startOrders()

        val order = vm.uiState.value.currentOrder!!
        vm.selectVessel(order.vesselId)
        order.scoopFlavorIds.forEach { vm.addScoop(it) }
        vm.selectSyrup(order.syrupId)
        order.toppingIds.forEach { vm.toggleTopping(it) }
        vm.selectSprinkle(order.sprinkleId)

        vm.serveOrCelebrate()
        val shellsAfterFirst = vm.uiState.value.saveState.seashells
        val ordersAfterFirst = vm.uiState.value.saveState.totalOrdersServed
        val streakAfterFirst = vm.uiState.value.saveState.currentThreeStarStreak

        assertFalse(vm.uiState.value.canServeOrCelebrate)
        vm.serveOrCelebrate()

        assertEquals(shellsAfterFirst, vm.uiState.value.saveState.seashells)
        assertEquals(ordersAfterFirst, vm.uiState.value.saveState.totalOrdersServed)
        assertEquals(streakAfterFirst, vm.uiState.value.saveState.currentThreeStarStreak)
        assertEquals(shellsAfterFirst, repo.current.seashells)
    }

    @Test
    fun preLoadActions_doNotOverwritePersistedProgress() = runTest {
        val schedulerDispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(schedulerDispatcher)

        val loadGate = CompletableDeferred<SaveState>()
        val savedSnapshots = mutableListOf<SaveState>()
        val repo = object : SaveRepository {
            override suspend fun load(): SaveState = loadGate.await()
            override suspend fun save(state: SaveState) {
                savedSnapshots += state
            }
        }

        val vm = GameViewModel(saveRepository = repo, random = Random(19))
        assertFalse(vm.uiState.value.isSaveLoaded)

        // Fire user actions before DataStore finishes loading
        vm.toggleMusic()
        vm.startOrders()
        testScheduler.runCurrent()

        loadGate.complete(SaveState(seashells = 120, musicEnabled = true))
        advanceUntilIdle()

        assertTrue(vm.uiState.value.isSaveLoaded)
        assertEquals(120, vm.uiState.value.saveState.seashells)
        assertTrue(vm.uiState.value.saveState.musicEnabled)
        assertTrue(
            "Pre-load actions must not persist default SaveState over loaded data: $savedSnapshots",
            savedSnapshots.isEmpty()
        )
    }

    @Test
    fun rapidMutations_persistSequentiallyWithLatestStateLast() = runTest {
        val schedulerDispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(schedulerDispatcher)

        val firstWriteStarted = CompletableDeferred<Unit>()
        val releaseFirstWrite = CompletableDeferred<Unit>()
        val savedSnapshots = mutableListOf<SaveState>()
        var writeCount = 0

        val repo = object : SaveRepository {
            override suspend fun load(): SaveState = SaveState(seashells = 200)
            override suspend fun save(state: SaveState) {
                val index = ++writeCount
                if (index == 1) {
                    firstWriteStarted.complete(Unit)
                    releaseFirstWrite.await()
                }
                savedSnapshots += state
            }
        }

        val vm = GameViewModel(saveRepository = repo, random = Random(23))
        advanceUntilIdle()
        assertTrue(vm.uiState.value.isSaveLoaded)

        vm.buyItem("decor_string_lights")
        testScheduler.runCurrent()
        firstWriteStarted.await()

        // Mutate again while first write is suspended
        vm.toggleDecor("decor_string_lights")
        testScheduler.runCurrent()

        releaseFirstWrite.complete(Unit)
        advanceUntilIdle()

        assertTrue(savedSnapshots.isNotEmpty())
        val finalPersisted = savedSnapshots.last()
        assertTrue("decor_string_lights" in finalPersisted.unlockedItemIds)
        assertFalse("decor_string_lights" in finalPersisted.enabledDecorIds)
        assertEquals(vm.uiState.value.saveState, finalPersisted)
    }

    @Test
    fun advanceDrizzle_updatesDrizzleFlowWithoutEmittingUiState() = runTest {
        val vm = GameViewModel(random = Random(31))
        vm.startFreePlay()
        vm.selectVessel("vessel_waffle_cone")
        vm.addScoop("flavor_vanilla_pearl")
        vm.selectSyrup("syrup_berry_swirl")

        val stateBeforeDrag = vm.uiState.value
        assertEquals(0.25f, vm.drizzleProgress.value, 0.001f)

        vm.advanceDrizzle(0.2f)
        vm.advanceDrizzle(0.3f)

        assertEquals(0.75f, vm.drizzleProgress.value, 0.001f)
        assertEquals(stateBeforeDrag, vm.uiState.value)
    }
}
