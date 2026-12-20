package com.happypuppy.sunnyscoopcove.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.happypuppy.sunnyscoopcove.data.InMemorySaveRepository
import com.happypuppy.sunnyscoopcove.data.SaveRepository
import com.happypuppy.sunnyscoopcove.domain.Catalog
import com.happypuppy.sunnyscoopcove.domain.ItemCategory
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
            _uiState.update { state ->
                state.copy(
                    saveState = loaded,
                    isSaveLoaded = true
                )
            }
        }
    }

    private fun persist(nextState: SaveState) {
        viewModelScope.launch {
            saveRepository.save(nextState)
        }
    }

    fun startOrders() {
        _uiState.update { state ->
            val order = OrderGenerator.generate(
                state = state.saveState,
                random = random,
                previousPostcardId = state.currentOrder?.customerPostcardId
            )
            state.copy(
                screen = ScreenRoute.PARLOR,
                mode = PlayMode.ORDERS,
                step = BuilderStep.VESSEL,
                currentOrder = order,
                build = SundaeBuild(),
                drizzleProgress = 0f,
                servedOutcome = null,
                shopNotice = null
            )
        }
    }

    fun startFreePlay() {
        _uiState.update { state ->
            state.copy(
                screen = ScreenRoute.PARLOR,
                mode = PlayMode.FREE_PLAY,
                step = BuilderStep.VESSEL,
                currentOrder = null,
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

    fun returnToHub() {
        _uiState.update { state ->
            state.copy(
                screen = ScreenRoute.HUB,
                servedOutcome = null,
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
        _uiState.update { it.copy(isSettingsOpen = true) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(isSettingsOpen = false) }
    }

    fun resetProgress() {
        _uiState.update { state ->
            val next = ProgressionRules.resetProgress(state.saveState, keepSettings = true)
            persist(next)
            state.copy(
                saveState = next,
                currentOrder = null,
                build = SundaeBuild(),
                drizzleProgress = 0f,
                servedOutcome = null,
                selectedPostcardId = null,
                isSettingsOpen = false
            )
        }
    }

    fun selectStep(step: BuilderStep) {
        _uiState.update { it.copy(step = step) }
    }

    fun selectVessel(vesselId: String) {
        _uiState.update { state ->
            val nextStep = if (state.step == BuilderStep.VESSEL) BuilderStep.SCOOPS else state.step
            state.copy(
                build = state.build.withVessel(vesselId),
                step = nextStep
            )
        }
    }

    fun addScoop(flavorId: String) {
        _uiState.update { state ->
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
            if (state.build.syrupId == null) return@update state
            state.copy(drizzleProgress = (state.drizzleProgress + deltaFraction).coerceIn(0f, 1f))
        }
    }

    fun quickDrizzle() {
        _uiState.update { state ->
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
            state.copy(build = state.build.toggleTopping(toppingId))
        }
    }

    fun selectSprinkle(sprinkleId: String?) {
        _uiState.update { state ->
            val next = if (state.build.sprinkleId == sprinkleId) null else sprinkleId
            state.copy(build = state.build.withSprinkle(next))
        }
    }

    fun undoLast() {
        _uiState.update { state ->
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
            state.copy(
                build = SundaeBuild(),
                step = BuilderStep.VESSEL,
                drizzleProgress = 0f
            )
        }
    }

    fun serveOrCelebrate() {
        _uiState.update { state ->
            if (!state.build.canServe) return@update state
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
        _uiState.update { state ->
            val nextOrder = OrderGenerator.generate(
                state = state.saveState,
                random = random,
                previousPostcardId = state.currentOrder?.customerPostcardId
            )
            state.copy(
                currentOrder = nextOrder,
                build = SundaeBuild(),
                step = BuilderStep.VESSEL,
                drizzleProgress = 0f,
                servedOutcome = null
            )
        }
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
