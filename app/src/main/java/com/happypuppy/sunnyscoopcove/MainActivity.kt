package com.happypuppy.sunnyscoopcove

import android.content.ActivityNotFoundException
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.happypuppy.sunnyscoopcove.audio.CoveAudioManager
import com.happypuppy.sunnyscoopcove.audio.CoveOutcomeAudio
import com.happypuppy.sunnyscoopcove.audio.CoveSfx
import com.happypuppy.sunnyscoopcove.data.DataStoreSaveRepository
import com.happypuppy.sunnyscoopcove.domain.Catalog
import com.happypuppy.sunnyscoopcove.ui.components.ParentalGateDialog
import com.happypuppy.sunnyscoopcove.ui.screens.AboutScreen
import com.happypuppy.sunnyscoopcove.ui.screens.HubScreen
import com.happypuppy.sunnyscoopcove.ui.screens.ParlorScreen
import com.happypuppy.sunnyscoopcove.ui.screens.PostcardsScreen
import com.happypuppy.sunnyscoopcove.ui.screens.SettingsScreen
import com.happypuppy.sunnyscoopcove.ui.screens.ShopScreen
import com.happypuppy.sunnyscoopcove.ui.screens.launchExternalUri
import com.happypuppy.sunnyscoopcove.ui.screens.openPlayStore
import com.happypuppy.sunnyscoopcove.ui.state.GameViewModel
import com.happypuppy.sunnyscoopcove.ui.state.ScreenRoute
import com.happypuppy.sunnyscoopcove.ui.theme.SunnyScoopCoveTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels {
        GameViewModel.Factory(DataStoreSaveRepository(applicationContext))
    }
    private lateinit var audioManager: CoveAudioManager
    private var lastDrizzleSoundAtMs = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { !gameViewModel.uiState.value.isSaveLoaded }
        audioManager = CoveAudioManager(applicationContext)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )
        setContent {
            SunnyScoopCoveTheme {
                val uiState by gameViewModel.uiState.collectAsState()
                val drizzleProgressState = gameViewModel.drizzleProgress.collectAsState()
                val rateUnavailableText = stringResource(R.string.settings_rate_unavailable)
                var rateUnavailableMessage by remember { mutableStateOf<String?>(null) }
                var pendingGatedAction by remember { mutableStateOf<(() -> Unit)?>(null) }

                val handleRateUs: () -> Unit = {
                    audioManager.play(CoveSfx.TAP)
                    rateUnavailableMessage = null
                    pendingGatedAction = {
                        openPlayStore(
                            packageName = packageName,
                            launchUri = { uri -> launchExternalUri(this@MainActivity, uri) },
                            onUnavailable = { rateUnavailableMessage = rateUnavailableText }
                        )
                    }
                }

                val handleOpenPrivacyPolicy: () -> Unit = {
                    audioManager.play(CoveSfx.TAP)
                    rateUnavailableMessage = null
                    pendingGatedAction = {
                        try {
                            launchExternalUri(this@MainActivity, PRIVACY_POLICY_URL)
                        } catch (_: ActivityNotFoundException) {
                            rateUnavailableMessage = rateUnavailableText
                        }
                    }
                }

                if (pendingGatedAction != null) {
                    ParentalGateDialog(
                        onPassed = {
                            val action = pendingGatedAction
                            pendingGatedAction = null
                            action?.invoke()
                        },
                        onDismiss = {
                            audioManager.play(CoveSfx.TAP)
                            pendingGatedAction = null
                        }
                    )
                }

                BackHandler(enabled = uiState.selectedPostcardId != null) {
                    audioManager.play(CoveSfx.TAP)
                    gameViewModel.closePostcardDetail()
                }

                BackHandler(enabled = uiState.screen != ScreenRoute.HUB && uiState.selectedPostcardId == null) {
                    audioManager.play(CoveSfx.TAP)
                    when (uiState.screen) {
                        ScreenRoute.ABOUT -> {
                            rateUnavailableMessage = null
                            gameViewModel.closeAbout()
                        }
                        ScreenRoute.SETTINGS -> {
                            rateUnavailableMessage = null
                            gameViewModel.closeSettings()
                        }
                        ScreenRoute.PARLOR -> {
                            if (uiState.servedOutcome != null) {
                                audioManager.stopVoice()
                                gameViewModel.nextCustomer()
                            } else {
                                gameViewModel.returnToHub()
                            }
                        }
                        ScreenRoute.SHOP,
                        ScreenRoute.POSTCARDS -> gameViewModel.returnToHub()
                        ScreenRoute.HUB -> Unit
                    }
                }

                LaunchedEffect(uiState.isTimerActive) {
                    while (uiState.isTimerActive) {
                        delay(1000L)
                        gameViewModel.tickOrderTimer()
                    }
                }

                LaunchedEffect(uiState.isOrderTimedOut) {
                    if (uiState.isOrderTimedOut) {
                        audioManager.play(CoveSfx.UNDO, rate = 0.72f, haptic = true)
                    }
                }

                LaunchedEffect(
                    uiState.isSaveLoaded,
                    uiState.saveState.musicEnabled,
                    uiState.saveState.sfxEnabled,
                    uiState.saveState.hapticsEnabled
                ) {
                    if (uiState.isSaveLoaded) {
                        audioManager.applySettings(
                            music = uiState.saveState.musicEnabled,
                            sfx = uiState.saveState.sfxEnabled,
                            haptics = uiState.saveState.hapticsEnabled
                        )
                    }
                }

                LaunchedEffect(uiState.servedOutcome) {
                    val outcome = uiState.servedOutcome ?: return@LaunchedEffect
                    delay(CoveOutcomeAudio.STAR_POP_DELAY_MS)
                    audioManager.play(
                        CoveSfx.STAR_POP,
                        rate = CoveOutcomeAudio.starPopRateForStars(outcome.score.stars)
                    )
                    delay(CoveOutcomeAudio.VOICE_AFTER_STAR_POP_DELAY_MS)
                    val voiceSfx = CoveOutcomeAudio.voiceSfxForStars(outcome.score.stars)
                    audioManager.play(voiceSfx)
                    if (outcome.unlockedPostcardId != null) {
                        delay(CoveOutcomeAudio.unlockDelayAfterVoiceMs(voiceSfx))
                        audioManager.play(CoveSfx.UNLOCK)
                    }
                }

                Crossfade(targetState = uiState.screen, label = "screenRoute") { screen ->
                    when (screen) {
                        ScreenRoute.HUB -> HubScreen(
                            uiState = uiState,
                            onPlayOrders = {
                                audioManager.play(CoveSfx.TAP, haptic = true)
                                gameViewModel.startOrders()
                            },
                            onFreePlay = {
                                audioManager.play(CoveSfx.TAP, haptic = true)
                                gameViewModel.startFreePlay()
                            },
                            onOpenShop = {
                                audioManager.play(CoveSfx.TAP)
                                gameViewModel.openShop()
                            },
                            onOpenPostcards = {
                                audioManager.play(CoveSfx.TAP)
                                gameViewModel.openPostcards()
                            },
                            onOpenSettings = {
                                audioManager.play(CoveSfx.TAP)
                                rateUnavailableMessage = null
                                gameViewModel.openSettings()
                            }
                        )
                        ScreenRoute.PARLOR -> ParlorScreen(
                            uiState = uiState,
                            onBackHome = {
                                audioManager.play(CoveSfx.TAP)
                                gameViewModel.returnToHub()
                            },
                            onOpenSettings = {
                                audioManager.play(CoveSfx.TAP)
                                rateUnavailableMessage = null
                                gameViewModel.openSettings()
                            },
                            onSelectStep = { step ->
                                audioManager.play(CoveSfx.TAP)
                                gameViewModel.selectStep(step)
                            },
                            onSelectVessel = { vesselId ->
                                audioManager.play(CoveSfx.TAP, rate = 1.08f, haptic = true)
                                gameViewModel.selectVessel(vesselId)
                            },
                            onAddScoop = { flavorId ->
                                audioManager.play(CoveSfx.SCOOP, rate = 0.95f + uiState.build.scoopFlavorIds.size * 0.08f, haptic = true)
                                gameViewModel.addScoop(flavorId)
                            },
                            onSelectSyrup = { syrupId ->
                                audioManager.play(if (syrupId == null) CoveSfx.UNDO else CoveSfx.DRIZZLE, haptic = true)
                                gameViewModel.selectSyrup(syrupId)
                            },
                            onDrizzleDragDelta = { delta ->
                                val now = System.currentTimeMillis()
                                if (now - lastDrizzleSoundAtMs > 260L) {
                                    lastDrizzleSoundAtMs = now
                                    audioManager.play(CoveSfx.DRIZZLE, rate = 1.08f)
                                }
                                gameViewModel.advanceDrizzle(delta)
                            },
                            onQuickDrizzle = {
                                audioManager.play(CoveSfx.DRIZZLE, haptic = true)
                                gameViewModel.quickDrizzle()
                            },
                            onToggleTopping = { toppingId ->
                                audioManager.play(CoveSfx.TOPPING, haptic = true)
                                gameViewModel.toggleTopping(toppingId)
                            },
                            onSelectSprinkle = { sprinkleId ->
                                audioManager.play(if (sprinkleId == null) CoveSfx.UNDO else CoveSfx.SPRINKLE, haptic = true)
                                gameViewModel.selectSprinkle(sprinkleId)
                            },
                            onUndo = {
                                audioManager.play(CoveSfx.UNDO, haptic = true)
                                gameViewModel.undoLast()
                            },
                            onReset = {
                                audioManager.play(CoveSfx.UNDO, rate = 0.85f, haptic = true)
                                gameViewModel.resetBuild()
                            },
                            onServeOrCelebrate = {
                                audioManager.play(CoveSfx.SERVE_BELL, haptic = true)
                                gameViewModel.serveOrCelebrate()
                            },
                            onNextCustomer = {
                                audioManager.stopVoice()
                                audioManager.play(CoveSfx.TAP, haptic = true)
                                gameViewModel.nextCustomer()
                            },
                            onRetryTimedOutOrder = {
                                audioManager.play(CoveSfx.TAP, haptic = true)
                                gameViewModel.retryTimedOutOrder()
                            },
                            drizzleProgressProvider = { drizzleProgressState.value }
                        )
                        ScreenRoute.SHOP -> ShopScreen(
                            uiState = uiState,
                            onBackHome = {
                                audioManager.play(CoveSfx.TAP)
                                gameViewModel.returnToHub()
                            },
                            onSelectTab = { tab ->
                                audioManager.play(CoveSfx.TAP)
                                gameViewModel.selectShopTab(tab)
                            },
                            onBuyItem = { itemId ->
                                val itemCost = Catalog.itemsById[itemId]?.shellCost
                                val willUnlock = itemCost != null &&
                                    uiState.saveState.seashells >= itemCost &&
                                    itemId !in uiState.saveState.unlockedItemIds
                                gameViewModel.buyItem(itemId)
                                if (willUnlock) {
                                    audioManager.play(CoveSfx.UNLOCK, haptic = true)
                                } else {
                                    audioManager.play(CoveSfx.UNDO, rate = 0.82f)
                                }
                            },
                            onEquipAwning = { awningId ->
                                audioManager.play(CoveSfx.TOPPING, haptic = true)
                                gameViewModel.equipAwning(awningId)
                            },
                            onToggleDecor = { decorId ->
                                audioManager.play(CoveSfx.TAP, haptic = true)
                                gameViewModel.toggleDecor(decorId)
                            }
                        )
                        ScreenRoute.POSTCARDS -> PostcardsScreen(
                            uiState = uiState,
                            onBackHome = {
                                audioManager.play(CoveSfx.TAP)
                                gameViewModel.returnToHub()
                            },
                            onSelectPostcard = { postcardId ->
                                audioManager.play(CoveSfx.STAR_POP, rate = 1.1f)
                                gameViewModel.openPostcardDetail(postcardId)
                            },
                            onDismissDetail = {
                                audioManager.play(CoveSfx.TAP)
                                gameViewModel.closePostcardDetail()
                            }
                        )
                        ScreenRoute.SETTINGS -> SettingsScreen(
                            uiState = uiState,
                            onNavigateBack = {
                                audioManager.play(CoveSfx.TAP)
                                rateUnavailableMessage = null
                                gameViewModel.closeSettings()
                            },
                            onToggleMusic = {
                                audioManager.play(CoveSfx.TAP)
                                gameViewModel.toggleMusic()
                            },
                            onToggleSfx = {
                                audioManager.play(CoveSfx.TAP)
                                gameViewModel.toggleSfx()
                            },
                            onToggleHaptics = {
                                audioManager.play(CoveSfx.TAP, haptic = true)
                                gameViewModel.toggleHaptics()
                            },
                            onResetProgress = {
                                audioManager.play(CoveSfx.UNDO, haptic = true)
                                gameViewModel.resetProgress()
                            },
                            onOpenAbout = {
                                audioManager.play(CoveSfx.TAP)
                                rateUnavailableMessage = null
                                gameViewModel.openAbout()
                            },
                            onRateUs = handleRateUs,
                            rateUnavailableMessage = rateUnavailableMessage
                        )
                        ScreenRoute.ABOUT -> AboutScreen(
                            onNavigateBack = {
                                audioManager.play(CoveSfx.TAP)
                                rateUnavailableMessage = null
                                gameViewModel.closeAbout()
                            },
                            onRateUs = handleRateUs,
                            onOpenPrivacyPolicy = handleOpenPrivacyPolicy,
                            rateUnavailableMessage = rateUnavailableMessage
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        gameViewModel.setAppPaused(false)
        audioManager.onResume()
    }

    override fun onPause() {
        gameViewModel.setAppPaused(true)
        audioManager.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        audioManager.release()
        super.onDestroy()
    }

    companion object {
        private const val PRIVACY_POLICY_URL =
            "https://guyguy2.github.io/SunnyScoopCove/privacy.html"
    }
}
