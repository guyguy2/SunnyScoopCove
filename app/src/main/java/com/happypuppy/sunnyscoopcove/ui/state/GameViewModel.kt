package com.happypuppy.sunnyscoopcove.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.happypuppy.sunnyscoopcove.data.InMemorySaveRepository
import com.happypuppy.sunnyscoopcove.data.SaveRepository
import com.happypuppy.sunnyscoopcove.domain.Catalog
import com.happypuppy.sunnyscoopcove.domain.ItemCategory
import com.happypuppy.sunnyscoopcove.domain.LevelTimerRules
import com.happypuppy.sunnyscoopcove.domain.OrderGenerator
import com.happypuppy.sunnyscoopcove.domain.ProgressionRules
import com.happypuppy.sunnyscoopcove.domain.PurchaseResult
import com.happypuppy.sunnyscoopcove.domain.SaveState
import com.happypuppy.sunnyscoopcove.domain.SundaeBuild
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val saveRepository: SaveRepository = InMemorySaveRepository(),
    private val random: Random = Random.Default
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = saveRepository.load()
            val level = LevelTimerRules.levelForOrdersServed(loaded.totalOrdersServed)
            val limit = LevelTimerRules.durationSecondsForLevel(level)
            _uiState.update { state ->
                state.copy(
                    saveState = loaded,
                    isSaveLoaded = true,
                    orderLevel = level,
                    orderTimeLimitSeconds = limit,
                    orderTimeRemainingSeconds = limit
                )
            }
        }
    }

    private fun startOrderState(state: GameUiState, nextScreen: ScreenRoute = state.screen): GameUiState {
        val order = OrderGenerator.generate(
            state = state.saveState,
            random = random,
            previousPostcardId = state.currentOrder?.customerPostcardId
        )
        val level = LevelTimerRules.levelForOrdersServed(state.saveState.totalOrdersServed)
        val limit = LevelTimerRules.durationSecondsForLevel(level)
        return state.copy(
            screen = nextScreen,
            mode = PlayMode.ORDERS,
            step = BuilderStep.VESSEL,
            currentOrder = order,
            orderLevel = level,
            orderTimeLimitSeconds = limit,
            orderTimeRemainingSeconds = limit,
            isOrderTimedOut = false,
            build = SundaeBuild(),
            drizzleProgress = 0f,
            servedOutcome = null,
            shopNotice = null
        )
    }

    fun startOrders() {
        _uiState.update { state -> startOrderState(state, nextScreen = ScreenRoute.PARLOR) }
    }

    fun startFreePlay() {
        _uiState.update { state ->
            state.copy(
                screen = ScreenRoute.PARLOR,
                mode = PlayMode.FREE_PLAY,
                step = BuilderStep.VESSEL,
                currentOrder = null,
                isOrderTimedOut = false,
                build = SundaeBuild(),
                drizzleProgress = 0f,
                servedOutcome = null,
                shopNotice = null
            )
        }
    }

    fun openShop() {
        _uiState.update {
            it.copy(
                screen = ScreenRoute.SHOP,
                shopNotice = null
            )
        }
    }

    fun openPostcards() {
        _uiState.update {
            it.copy(
                screen = ScreenRoute.POSTCARDS,
                selectedPostcardId = null
            )
        }
    }

    private fun persist(nextState: SaveState) {
        viewModelScope.launch {
            saveRepository.save(nextState)
        }
    }

    fun returnToHub() {
        _uiState.update { state ->
            state.copy(
                screen = ScreenRoute.HUB,
                servedOutcome = null,
                isOrderTimedOut = false,
                selectedPostcardId = null,
                shopNotice = null
            )
        }
    }

    fun selectShopTab(tab: ShopTab) {
        _uiState.update { it.copy(activeShopTab = tab, shopNotice = null) }
    }

    fun buyItem(itemId: String) {
        _uiState.update { state ->
            when (val result = ProgressionRules.purchaseItem(state.saveState, itemId)) {
                is PurchaseResult.Success -> {
                    persist(result.nextState)
                    state.copy(
                        saveState = result.nextState,
                        shopNotice = "Unlocked ${result.item.displayName}!"
                    )
                }
                is PurchaseResult.NotEnoughShells -> {
                    val more = result.needed - result.available
                    state.copy(shopNotice = "Need $more more shells")
                }
                PurchaseResult.AlreadyOwned -> state
                PurchaseResult.NotFound -> state
            }
        }
    }

    fun equipAwning(awningId: String) {
        _uiState.update { state ->
            val next = ProgressionRules.equipAwning(state.saveState, awningId)
            if (next != state.saveState) persist(next)
            state.copy(saveState = next)
        }
    }

    fun toggleDecor(decorId: String) {
        _uiState.update { state ->
            val next = ProgressionRules.toggleDecor(state.saveState, decorId)
            if (next != state.saveState) persist(next)
            state.copy(saveState = next)
        }
    }

    fun openPostcardDetail(postcardId: String) {
        _uiState.update { state ->
            if (postcardId in state.saveState.unlockedPostcardIds) {
                state.copy(selectedPostcardId = postcardId)
            } else {
                state
            }
        }
    }

    fun closePostcardDetail() {
        _uiState.update { it.copy(selectedPostcardId = null) }
    }

    fun openSettings() {
        _uiState.update { state ->
            val returnTarget = if (state.screen == ScreenRoute.SETTINGS || state.screen == ScreenRoute.ABOUT) {
                state.settingsReturnScreen
            } else {
                state.screen
            }
            state.copy(
                screen = ScreenRoute.SETTINGS,
                settingsReturnScreen = returnTarget
            )
        }
    }

    fun closeSettings() {
        _uiState.update { state ->
            val target = if (state.settingsReturnScreen == ScreenRoute.SETTINGS || state.settingsReturnScreen == ScreenRoute.ABOUT) {
                ScreenRoute.HUB
            } else {
                state.settingsReturnScreen
            }
            state.copy(screen = target)
        }
    }

    fun openAbout() {
        _uiState.update { it.copy(screen = ScreenRoute.ABOUT) }
    }

    fun closeAbout() {
        _uiState.update { it.copy(screen = ScreenRoute.SETTINGS) }
    }

    fun setAppPaused(paused: Boolean) {
        _uiState.update { it.copy(isAppPaused = paused) }
    }

    fun tickOrderTimer(elapsedSeconds: Int = 1) {
        if (elapsedSeconds <= 0) return
        _uiState.update { state ->
            if (!state.isTimerActive) return@update state
            val remaining = (state.orderTimeRemainingSeconds - elapsedSeconds).coerceAtLeast(0)
            if (remaining == 0) {
                val nextSave = ProgressionRules.recordTimedOutOrder(state.saveState)
                if (nextSave != state.saveState) persist(nextSave)
                state.copy(
                    saveState = nextSave,
                    orderTimeRemainingSeconds = 0,
                    isOrderTimedOut = true
                )
            } else {
                state.copy(orderTimeRemainingSeconds = remaining)
            }
        }
    }

    fun retryTimedOutOrder() {
        _uiState.update { state -> startOrderState(state, nextScreen = ScreenRoute.PARLOR) }
    }

    fun resetProgress() {
        _uiState.update { state ->
            val next = ProgressionRules.resetProgress(state.saveState, keepSettings = true)
            persist(next)
            val baseDuration = LevelTimerRules.BASE_DURATION_SECONDS
            state.copy(
                saveState = next,
                currentOrder = null,
                orderLevel = 1,
                orderTimeLimitSeconds = baseDuration,
                orderTimeRemainingSeconds = baseDuration,
                isOrderTimedOut = false,
                build = SundaeBuild(),
                drizzleProgress = 0f,
                servedOutcome = null,
                selectedPostcardId = null
            )
        }
    }

    fun selectStep(step: BuilderStep) {
        _uiState.update { state ->
            if (state.isOrderTimedOut) state else state.copy(step = step)
        }
    }

    fun selectVessel(vesselId: String) {
        _uiState.update { state ->
            if (state.isOrderTimedOut) return@update state
            val nextStep = if (state.step == BuilderStep.VESSEL) BuilderStep.SCOOPS else state.step
            state.copy(
                build = state.build.withVessel(vesselId),
                step = nextStep
            )
        }
    }

    fun addScoop(flavorId: String) {
        _uiState.update { state ->
            if (state.isOrderTimedOut) return@update state
            val ensuredVessel = state.build.vesselId
                ?: Catalog.unlockedItemsInCategory(state.saveState, ItemCategory.VESSEL).firstOrNull()?.id
                ?: Catalog.vessels.first().id
            state.copy(
                build = state.build.withVessel(ensuredVessel).addScoop(flavorId)
            )
        }
    }

    fun selectSyrup(syrupId: String?) {
        _uiState.update { state ->
            if (state.isOrderTimedOut) return@update state
            if (syrupId == null) {
                state.copy(
                    build = state.build.withSyrup(null),
                    drizzleProgress = 0f
                )
            } else {
                val changed = state.build.syrupId != syrupId
                state.copy(
                    build = state.build.withSyrup(syrupId),
                    drizzleProgress = if (changed) 0.25f else state.drizzleProgress.coerceAtLeast(0.25f)
                )
            }
        }
    }

    fun advanceDrizzle(deltaFraction: Float) {
        if (deltaFraction <= 0f) return
        _uiState.update { state ->
            if (state.isOrderTimedOut || state.build.syrupId == null) return@update state
            state.copy(drizzleProgress = (state.drizzleProgress + deltaFraction).coerceIn(0f, 1f))
        }
    }

    fun quickDrizzle() {
        _uiState.update { state ->
            if (state.isOrderTimedOut) return@update state
            val targetSyrup = state.build.syrupId
                ?: Catalog.unlockedItemsInCategory(state.saveState, ItemCategory.SYRUP).firstOrNull()?.id
                ?: return@update state
            state.copy(
                build = state.build.withSyrup(targetSyrup),
                drizzleProgress = 1f
            )
        }
    }

    fun toggleTopping(toppingId: String) {
        _uiState.update { state ->
            if (state.isOrderTimedOut) state else state.copy(build = state.build.toggleTopping(toppingId))
        }
    }

    fun selectSprinkle(sprinkleId: String?) {
        _uiState.update { state ->
            if (state.isOrderTimedOut) return@update state
            val next = if (state.build.sprinkleId == sprinkleId) null else sprinkleId
            state.copy(build = state.build.withSprinkle(next))
        }
    }

    fun undoLast() {
        _uiState.update { state ->
            if (state.isOrderTimedOut) return@update state
            val b = state.build
            when {
                b.toppingIds.isNotEmpty() -> state.copy(
                    build = b.copy(toppingIds = b.toppingIds.dropLast(1))
                )
                b.sprinkleId != null -> state.copy(
                    build = b.withSprinkle(null)
                )
                b.syrupId != null -> state.copy(
                    build = b.withSyrup(null),
                    drizzleProgress = 0f
                )
                b.scoopFlavorIds.isNotEmpty() -> state.copy(
                    build = b.popScoop()
                )
                b.vesselId != null -> state.copy(
                    build = SundaeBuild(),
                    step = BuilderStep.VESSEL
                )
                else -> state
            }
        }
    }

    fun resetBuild() {
        _uiState.update { state ->
            if (state.isOrderTimedOut) return@update state
            state.copy(
                build = SundaeBuild(),
                step = BuilderStep.VESSEL,
                drizzleProgress = 0f
            )
        }
    }

    fun serveOrCelebrate() {
        _uiState.update { state ->
            if (!state.build.canServe || state.isOrderTimedOut) return@update state
            if (state.mode == PlayMode.FREE_PLAY) {
                return@update state.copy(celebrationNonce = state.celebrationNonce + 1)
            }
            val order = state.currentOrder ?: return@update state
            val outcome = ProgressionRules.recordServedOrder(state.saveState, order, state.build)
            persist(outcome.nextState)
            state.copy(
                saveState = outcome.nextState,
                servedOutcome = outcome,
                celebrationNonce = state.celebrationNonce + 1
            )
        }
    }

    fun nextCustomer() {
        _uiState.update { state -> startOrderState(state) }
    }

    fun toggleMusic() {
        _uiState.update { state ->
            val next = state.saveState.copy(musicEnabled = !state.saveState.musicEnabled)
            persist(next)
            state.copy(saveState = next)
        }
    }

    fun toggleSfx() {
        _uiState.update { state ->
            val next = state.saveState.copy(sfxEnabled = !state.saveState.sfxEnabled)
            persist(next)
            state.copy(saveState = next)
        }
    }

    fun toggleHaptics() {
        _uiState.update { state ->
            val next = state.saveState.copy(hapticsEnabled = !state.saveState.hapticsEnabled)
            persist(next)
            state.copy(saveState = next)
        }
    }

    class Factory(
        private val saveRepository: SaveRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(saveRepository = saveRepository) as T
        }
    }
}
