package com.happypuppy.sunnyscoopcove.ui.state

import com.happypuppy.sunnyscoopcove.domain.OrderSpec
import com.happypuppy.sunnyscoopcove.domain.SaveState
import com.happypuppy.sunnyscoopcove.domain.ServedOrderOutcome
import com.happypuppy.sunnyscoopcove.domain.SundaeBuild

enum class ScreenRoute {
    HUB,
    PARLOR,
    SHOP,
    POSTCARDS
}

enum class PlayMode {
    ORDERS,
    FREE_PLAY
}

enum class BuilderStep {
    VESSEL,
    SCOOPS,
    DRIZZLE,
    TOPPINGS
}

enum class ShopTab {
    FLAVORS,
    SYRUPS,
    TOPPINGS,
    CUPS,
    SPRINKLES,
    DECOR
}

data class GameUiState(
    val screen: ScreenRoute = ScreenRoute.HUB,
    val mode: PlayMode = PlayMode.ORDERS,
    val step: BuilderStep = BuilderStep.VESSEL,
    val activeShopTab: ShopTab = ShopTab.FLAVORS,
    val selectedPostcardId: String? = null,
    val isSettingsOpen: Boolean = false,
    val isSaveLoaded: Boolean = false,
    val saveState: SaveState = SaveState(),
    val currentOrder: OrderSpec? = null,
    val build: SundaeBuild = SundaeBuild(),
    val drizzleProgress: Float = 0f,
    val servedOutcome: ServedOrderOutcome? = null,
    val celebrationNonce: Int = 0,
    val shopNotice: String? = null
) {
    val canServeOrCelebrate: Boolean
        get() = build.canServe

    val isResultShowing: Boolean
        get() = servedOutcome != null
}
