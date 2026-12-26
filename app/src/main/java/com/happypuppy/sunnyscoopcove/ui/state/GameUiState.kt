package com.happypuppy.sunnyscoopcove.ui.state

import com.happypuppy.sunnyscoopcove.domain.LevelTimerRules
import com.happypuppy.sunnyscoopcove.domain.OrderSpec
import com.happypuppy.sunnyscoopcove.domain.SaveState
import com.happypuppy.sunnyscoopcove.domain.ServedOrderOutcome
import com.happypuppy.sunnyscoopcove.domain.SundaeBuild

enum class ScreenRoute {
    HUB,
    PARLOR,
    SHOP,
    POSTCARDS,
    SETTINGS,
    ABOUT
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
    val settingsReturnScreen: ScreenRoute = ScreenRoute.HUB,
    val mode: PlayMode = PlayMode.ORDERS,
    val step: BuilderStep = BuilderStep.VESSEL,
    val activeShopTab: ShopTab = ShopTab.FLAVORS,
    val selectedPostcardId: String? = null,
    val isSaveLoaded: Boolean = false,
    val saveState: SaveState = SaveState(),
    val currentOrder: OrderSpec? = null,
    val orderLevel: Int = 1,
    val orderTimeLimitSeconds: Int = LevelTimerRules.BASE_DURATION_SECONDS,
    val orderTimeRemainingSeconds: Int = LevelTimerRules.BASE_DURATION_SECONDS,
    val isOrderTimedOut: Boolean = false,
    val isAppPaused: Boolean = false,
    val build: SundaeBuild = SundaeBuild(),
    val drizzleProgress: Float = 0f,
    val servedOutcome: ServedOrderOutcome? = null,
    val celebrationNonce: Int = 0,
    val shopNotice: String? = null
) {
    val canServeOrCelebrate: Boolean
        get() = build.canServe && !isOrderTimedOut && servedOutcome == null

    val isResultShowing: Boolean
        get() = servedOutcome != null

    val orderTimerFraction: Float
        get() = if (orderTimeLimitSeconds <= 0) 0f
        else (orderTimeRemainingSeconds.toFloat() / orderTimeLimitSeconds.toFloat()).coerceIn(0f, 1f)

    val isOrderTimerLow: Boolean
        get() = mode == PlayMode.ORDERS &&
            !isOrderTimedOut &&
            !isResultShowing &&
            LevelTimerRules.isLowTime(orderTimeRemainingSeconds)

    val isTimerActive: Boolean
        get() = screen == ScreenRoute.PARLOR &&
            mode == PlayMode.ORDERS &&
            currentOrder != null &&
            !isResultShowing &&
            !isOrderTimedOut &&
            !isAppPaused
}
