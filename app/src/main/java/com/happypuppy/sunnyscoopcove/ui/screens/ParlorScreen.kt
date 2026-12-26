package com.happypuppy.sunnyscoopcove.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.happypuppy.sunnyscoopcove.R
import com.happypuppy.sunnyscoopcove.domain.Catalog
import com.happypuppy.sunnyscoopcove.domain.CatalogItem
import com.happypuppy.sunnyscoopcove.domain.ItemCategory
import com.happypuppy.sunnyscoopcove.domain.SundaeBuild
import com.happypuppy.sunnyscoopcove.ui.components.AnimalCustomerSprite
import com.happypuppy.sunnyscoopcove.ui.components.OrderBubble
import com.happypuppy.sunnyscoopcove.ui.components.OrderResultOverlay
import com.happypuppy.sunnyscoopcove.ui.components.OrderTimerBar
import com.happypuppy.sunnyscoopcove.ui.components.SeasideSceneCanvas
import com.happypuppy.sunnyscoopcove.ui.components.SundaeCanvas
import com.happypuppy.sunnyscoopcove.ui.components.TimeUpOverlay
import com.happypuppy.sunnyscoopcove.ui.components.drawableResForItem
import com.happypuppy.sunnyscoopcove.ui.state.BuilderStep
import com.happypuppy.sunnyscoopcove.ui.state.GameUiState
import com.happypuppy.sunnyscoopcove.ui.state.PlayMode
import com.happypuppy.sunnyscoopcove.ui.theme.CovePalette

@Composable
fun ParlorScreen(
    uiState: GameUiState,
    onBackHome: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectStep: (BuilderStep) -> Unit,
    onSelectVessel: (String) -> Unit,
    onAddScoop: (String) -> Unit,
    onSelectSyrup: (String?) -> Unit,
    onDrizzleDragDelta: (Float) -> Unit,
    onQuickDrizzle: () -> Unit,
    onToggleTopping: (String) -> Unit,
    onSelectSprinkle: (String?) -> Unit,
    onUndo: () -> Unit,
    onReset: () -> Unit,
    onServeOrCelebrate: () -> Unit,
    onNextCustomer: () -> Unit,
    onRetryTimedOutOrder: () -> Unit,
    modifier: Modifier = Modifier,
    drizzleProgressProvider: () -> Float = { uiState.drizzleProgress }
) {
    val isOrders = uiState.mode == PlayMode.ORDERS
    val order = uiState.currentOrder

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CovePalette.CounterCream),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
        ) {
            // Upper animated seaside scene + customer + order bubble + sundae canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.56f)
            ) {
                SeasideSceneCanvas(
                    equippedAwningId = uiState.saveState.equippedAwningId,
                    enabledDecorIds = uiState.saveState.enabledDecorIds,
                    showCounter = true,
                    modifier = Modifier.fillMaxSize()
                )

                Column(modifier = Modifier.fillMaxSize()) {
                    // Top floating bar + scaling level timer bar (Orders mode)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .displayCutoutPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val backCd = stringResource(R.string.cd_back_home)
                            FilledTonalIconButton(
                                onClick = onBackHome,
                                modifier = Modifier
                                    .size(48.dp)
                                    .semantics { contentDescription = backCd },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = CovePalette.CounterCream.copy(alpha = 0.92f),
                                    contentColor = CovePalette.WarmInk
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = null
                                )
                            }

                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isOrders) {
                                    val shellsCd = stringResource(R.string.hub_shells_cd, uiState.saveState.seashells)
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f, fill = false)
                                            .clearAndSetSemantics { contentDescription = shellsCd },
                                        shape = RoundedCornerShape(20.dp),
                                        color = CovePalette.CounterCream.copy(alpha = 0.94f),
                                        shadowElevation = 3.dp
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = CovePalette.ShellGold,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = uiState.saveState.seashells.toString(),
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                fontWeight = FontWeight.Bold,
                                                color = CovePalette.WarmInk
                                            )
                                        }
                                    }
                                } else {
                                    Surface(
                                        modifier = Modifier.weight(1f, fill = false),
                                        shape = RoundedCornerShape(20.dp),
                                        color = CovePalette.SoftMintContainer.copy(alpha = 0.96f),
                                        shadowElevation = 3.dp
                                    ) {
                                        Text(
                                            text = stringResource(R.string.free_play_badge),
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = CovePalette.WarmInk,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }

                                val settingsCd = stringResource(R.string.hub_settings_cd)
                                FilledTonalIconButton(
                                    onClick = onOpenSettings,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .semantics { contentDescription = settingsCd },
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = CovePalette.CounterCream.copy(alpha = 0.92f),
                                        contentColor = CovePalette.WarmInk
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = null
                                    )
                                }
                            }
                        }

                        if (isOrders) {
                            OrderTimerBar(
                                level = uiState.orderLevel,
                                remainingSeconds = uiState.orderTimeRemainingSeconds,
                                fraction = uiState.orderTimerFraction,
                                isLowTime = uiState.isOrderTimerLow
                            )
                        }
                    }

                    // Stage: non-overlapping customer + OrderBubble (left) and SundaeCanvas (right)
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        val stageHeight = maxHeight
                        if (isOrders && order != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 8.dp, end = 8.dp, bottom = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(0.52f)
                                        .fillMaxHeight()
                                ) {
                                    val customerSize = (stageHeight * 0.42f).coerceIn(72.dp, 118.dp)
                                    AnimalCustomerSprite(
                                        postcardId = order.customerPostcardId,
                                        isHappy = uiState.isResultShowing,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(bottom = (stageHeight * 0.12f).coerceAtLeast(8.dp))
                                            .size(customerSize)
                                    )
                                    OrderBubble(
                                        order = order,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 2.dp)
                                            .testTag("order_bubble")
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(0.48f)
                                        .fillMaxHeight(),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    SundaeCanvas(
                                        build = uiState.build,
                                        drizzleProgressProvider = drizzleProgressProvider,
                                        drizzleEnabled = uiState.step == BuilderStep.DRIZZLE,
                                        celebrationNonce = uiState.celebrationNonce,
                                        onDrizzleDragDelta = onDrizzleDragDelta,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(minOf(250.dp, stageHeight * 0.94f))
                                            .testTag("sundae_canvas")
                                    )
                                }
                            }
                        } else {
                            SundaeCanvas(
                                build = uiState.build,
                                drizzleProgressProvider = drizzleProgressProvider,
                                drizzleEnabled = uiState.step == BuilderStep.DRIZZLE,
                                celebrationNonce = uiState.celebrationNonce,
                                onDrizzleDragDelta = onDrizzleDragDelta,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 8.dp)
                                    .fillMaxWidth(0.72f)
                                    .height(minOf(250.dp, stageHeight * 0.94f))
                                    .testTag("sundae_canvas")
                            )
                        }
                    }
                }
            }

            // Middle step rail + action buttons
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = CovePalette.CounterCream,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StepRail(
                        activeStep = uiState.step,
                        build = uiState.build,
                        onSelectStep = onSelectStep
                    )

                    IngredientTray(
                        step = uiState.step,
                        unlockedItemIds = uiState.saveState.unlockedItemIds,
                        build = uiState.build,
                        onSelectVessel = onSelectVessel,
                        onAddScoop = onAddScoop,
                        onSelectSyrup = onSelectSyrup,
                        onQuickDrizzle = onQuickDrizzle,
                        onToggleTopping = onToggleTopping,
                        onSelectSprinkle = onSelectSprinkle
                    )

                    // Bottom action bar: Undo, Clear, Serve / Celebrate
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val undoCd = stringResource(R.string.cd_undo)
                        FilledTonalIconButton(
                            onClick = onUndo,
                            enabled = !uiState.isOrderTimedOut &&
                                (uiState.build.vesselId != null || uiState.build.scoopFlavorIds.isNotEmpty()),
                            modifier = Modifier
                                .size(52.dp)
                                .semantics { contentDescription = undoCd },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = CovePalette.Sand,
                                contentColor = CovePalette.WarmInk
                            )
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_undo_24),
                                contentDescription = null
                            )
                        }

                        val resetCd = stringResource(R.string.cd_reset)
                        FilledTonalIconButton(
                            onClick = onReset,
                            enabled = !uiState.isOrderTimedOut &&
                                (uiState.build.vesselId != null || uiState.build.scoopFlavorIds.isNotEmpty()),
                            modifier = Modifier
                                .size(52.dp)
                                .semantics { contentDescription = resetCd },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = CovePalette.SoftBerryContainer,
                                contentColor = CovePalette.WarmInk
                            )
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = null)
                        }

                        val serveCd = stringResource(
                            if (isOrders) R.string.cd_serve_bell else R.string.cd_celebrate
                        )
                        Button(
                            onClick = onServeOrCelebrate,
                            enabled = uiState.canServeOrCelebrate,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 54.dp)
                                .semantics { contentDescription = serveCd },
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isOrders) CovePalette.BerryAccent else CovePalette.MintSeafoam,
                                contentColor = if (isOrders) Color.White else CovePalette.WarmInk
                            )
                        ) {
                            Icon(
                                imageVector = if (isOrders) Icons.Rounded.Notifications else Icons.Rounded.Star,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = stringResource(
                                    if (isOrders) R.string.serve_label else R.string.celebrate_label
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Order result or time-up modal overlay
        val outcome = uiState.servedOutcome
        if (outcome != null && order != null) {
            OrderResultOverlay(
                customerPostcardId = order.customerPostcardId,
                outcome = outcome,
                onNextCustomer = onNextCustomer
            )
        } else if (uiState.isOrderTimedOut && order != null) {
            TimeUpOverlay(
                customerPostcardId = order.customerPostcardId,
                level = uiState.orderLevel,
                onRetry = onRetryTimedOutOrder,
                onBackHome = onBackHome
            )
        }
    }
}

@Composable
private fun StepRail(
    activeStep: BuilderStep,
    build: SundaeBuild,
    onSelectStep: (BuilderStep) -> Unit
) {
    val largeFont = LocalDensity.current.fontScale >= 1.35f
    val rowModifier = if (largeFont) {
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
    } else {
        Modifier.fillMaxWidth()
    }
    Row(
        modifier = rowModifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val chipModifier = if (largeFont) Modifier.widthIn(min = 96.dp) else Modifier.weight(1f)
        StepChip(
            label = stringResource(R.string.step_vessel),
            selected = activeStep == BuilderStep.VESSEL,
            done = build.vesselId != null,
            onClick = { onSelectStep(BuilderStep.VESSEL) },
            modifier = chipModifier
        )
        StepChip(
            label = stringResource(R.string.step_scoops),
            selected = activeStep == BuilderStep.SCOOPS,
            done = build.scoopFlavorIds.isNotEmpty(),
            onClick = { onSelectStep(BuilderStep.SCOOPS) },
            modifier = chipModifier
        )
        StepChip(
            label = stringResource(R.string.step_drizzle),
            selected = activeStep == BuilderStep.DRIZZLE,
            done = build.syrupId != null,
            onClick = { onSelectStep(BuilderStep.DRIZZLE) },
            modifier = chipModifier
        )
        StepChip(
            label = stringResource(R.string.step_toppings),
            selected = activeStep == BuilderStep.TOPPINGS,
            done = build.toppingIds.isNotEmpty() || build.sprinkleId != null,
            onClick = { onSelectStep(BuilderStep.TOPPINGS) },
            modifier = chipModifier
        )
    }
}

@Composable
private fun StepChip(
    label: String,
    selected: Boolean,
    done: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val largeFont = LocalDensity.current.fontScale >= 1.5f
    val bg = if (selected) CovePalette.SoftBerryContainer else CovePalette.Sand.copy(alpha = 0.6f)
    val border = if (selected) CovePalette.CoralBerry else Color.Transparent
    val doneState = stringResource(R.string.step_done_state)

    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, border, RoundedCornerShape(16.dp))
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = onClick
            )
            .semantics {
                if (done) {
                    stateDescription = doneState
                }
            },
        shape = RoundedCornerShape(16.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (done && !selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = CovePalette.MintSeafoam,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.size(2.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = CovePalette.WarmInk,
                maxLines = if (largeFont) 2 else 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun IngredientTray(
    step: BuilderStep,
    unlockedItemIds: Set<String>,
    build: SundaeBuild,
    onSelectVessel: (String) -> Unit,
    onAddScoop: (String) -> Unit,
    onSelectSyrup: (String?) -> Unit,
    onQuickDrizzle: () -> Unit,
    onToggleTopping: (String) -> Unit,
    onSelectSprinkle: (String?) -> Unit
) {
    val largeFont = LocalDensity.current.fontScale >= 1.5f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 142.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        when (step) {
            BuilderStep.VESSEL -> {
                val items = remember(unlockedItemIds) {
                    Catalog.vessels.filter { it.id in unlockedItemIds }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items, key = { it.id }) { item ->
                        IngredientCard(
                            item = item,
                            selected = build.vesselId == item.id,
                            onClick = { onSelectVessel(item.id) }
                        )
                    }
                }
            }
            BuilderStep.SCOOPS -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            R.string.scoop_counter,
                            build.scoopFlavorIds.size,
                            SundaeBuild.MAX_SCOOPS
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = CovePalette.WarmInk.copy(alpha = 0.78f)
                    )
                }
                val items = remember(unlockedItemIds) {
                    Catalog.flavors.filter { it.id in unlockedItemIds }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items, key = { it.id }) { item ->
                        IngredientCard(
                            item = item,
                            selected = item.id in build.scoopFlavorIds,
                            enabled = build.scoopFlavorIds.size < SundaeBuild.MAX_SCOOPS,
                            onClick = { onAddScoop(item.id) }
                        )
                    }
                }
            }
            BuilderStep.DRIZZLE -> {
                val quickDrizzleButton: @Composable () -> Unit = {
                    val qdCd = stringResource(R.string.cd_quick_drizzle)
                    Surface(
                        modifier = Modifier
                            .widthIn(min = 48.dp)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button, onClick = onQuickDrizzle)
                            .semantics { contentDescription = qdCd },
                        shape = RoundedCornerShape(12.dp),
                        color = CovePalette.SoftMintContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_water_drop_24),
                                contentDescription = null,
                                tint = CovePalette.WarmInk,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.quick_drizzle),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = CovePalette.WarmInk,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                if (largeFont) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.drizzle_hint),
                            style = MaterialTheme.typography.labelMedium,
                            color = CovePalette.WarmInk.copy(alpha = 0.78f),
                            maxLines = Int.MAX_VALUE
                        )
                        quickDrizzleButton()
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.drizzle_hint),
                            style = MaterialTheme.typography.labelMedium,
                            color = CovePalette.WarmInk.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        quickDrizzleButton()
                    }
                }
                val items = remember(unlockedItemIds) {
                    Catalog.syrups.filter { it.id in unlockedItemIds }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "none_syrup") {
                        NoneIngredientCard(
                            selected = build.syrupId == null,
                            onClick = { onSelectSyrup(null) }
                        )
                    }
                    items(items, key = { it.id }) { item ->
                        IngredientCard(
                            item = item,
                            selected = build.syrupId == item.id,
                            onClick = { onSelectSyrup(item.id) }
                        )
                    }
                }
            }
            BuilderStep.TOPPINGS -> {
                val toppings = remember(unlockedItemIds) {
                    Catalog.toppings.filter { it.id in unlockedItemIds }
                }
                val sprinkles = remember(unlockedItemIds) {
                    Catalog.sprinkles.filter { it.id in unlockedItemIds }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(toppings, key = { it.id }) { item ->
                        val isSelected = item.id in build.toppingIds
                        IngredientCard(
                            item = item,
                            selected = isSelected,
                            enabled = isSelected || build.toppingIds.size < SundaeBuild.MAX_TOPPINGS,
                            onClick = { onToggleTopping(item.id) }
                        )
                    }
                    items(sprinkles, key = { it.id }) { item ->
                        IngredientCard(
                            item = item,
                            selected = build.sprinkleId == item.id,
                            onClick = { onSelectSprinkle(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IngredientCard(
    item: CatalogItem,
    selected: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val largeFont = LocalDensity.current.fontScale >= 1.5f
    val swatchColor = Color(item.colorHex ?: 0xFFFFF6E5)
    val shortName = friendlyShortName(item)
    val selectedStateText = stringResource(
        if (selected) R.string.item_selected_state else R.string.item_not_selected_state
    )

    Surface(
        modifier = Modifier
            .widthIn(
                min = if (largeFont) 112.dp else 88.dp,
                max = if (largeFont) 156.dp else 112.dp
            )
            .heightIn(min = 104.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(
                width = if (selected) 3.dp else 1.5.dp,
                color = if (selected) CovePalette.CoralBerry else CovePalette.CounterTrim,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics {
                stateDescription = selectedStateText
            },
        shape = RoundedCornerShape(20.dp),
        color = if (enabled) Color.White else CovePalette.Sand.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
        ) {
            val spriteRes = drawableResForItem(item.id)
            if (spriteRes != null) {
                Box(
                    modifier = Modifier.size(52.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = spriteRes),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(50.dp)
                    )
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(20.dp)
                                .background(CovePalette.CoralBerry, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(swatchColor, CircleShape)
                        .border(2.dp, CovePalette.WarmInk.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = if (swatchColor == Color(0xFFFFF6E5) || swatchColor == Color(0xFFFFFCF7)) {
                                CovePalette.WarmInk
                            } else {
                                Color.White
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    } else if (item.category == ItemCategory.FLAVOR && enabled) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = CovePalette.WarmInk.copy(alpha = 0.35f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Text(
                text = shortName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = CovePalette.WarmInk,
                maxLines = if (largeFont) 2 else 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun NoneIngredientCard(
    selected: Boolean,
    onClick: () -> Unit
) {
    val largeFont = LocalDensity.current.fontScale >= 1.5f
    val selectedStateText = stringResource(
        if (selected) R.string.item_selected_state else R.string.item_not_selected_state
    )
    Surface(
        modifier = Modifier
            .widthIn(
                min = if (largeFont) 112.dp else 88.dp,
                max = if (largeFont) 156.dp else 112.dp
            )
            .heightIn(min = 104.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(
                width = if (selected) 3.dp else 1.5.dp,
                color = if (selected) CovePalette.CoralBerry else CovePalette.CounterTrim,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                stateDescription = selectedStateText
            },
        shape = RoundedCornerShape(20.dp),
        color = Color.White
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(CovePalette.Sand.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = CovePalette.WarmInk.copy(alpha = 0.7f)
                )
            }
            Text(
                text = stringResource(R.string.none_option),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = CovePalette.WarmInk,
                maxLines = if (largeFont) 2 else 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun friendlyShortName(item: CatalogItem): String = when (item.id) {
    "vessel_waffle_cone" -> "Cone"
    "vessel_beach_cup" -> "Cup"
    "vessel_seashell_bowl" -> "Shell"
    "flavor_vanilla_pearl" -> "Vanilla"
    "flavor_strawberry_wave" -> "Berry"
    "flavor_mint_seafoam" -> "Mint"
    "flavor_mango_sunshine" -> "Mango"
    "flavor_blueberry_splash" -> "Blueberry"
    "flavor_matcha_kelp" -> "Matcha"
    "syrup_chocolate_drift" -> "Choco"
    "syrup_berry_swirl" -> "Berry"
    "syrup_caramel_sand" -> "Caramel"
    "syrup_tropical_pineapple" -> "Pineapple"
    "topping_cherry" -> "Cherry"
    "topping_umbrella" -> "Umbrella"
    "topping_wafer_roll" -> "Wafer"
    "topping_gummy_starfish" -> "Starfish"
    "topping_whipped_cloud" -> "Whip"
    "topping_chocolate_shell" -> "Choco"
    "sprinkle_rainbow_confetti" -> "Rainbow"
    "sprinkle_pastel_stars" -> "Stars"
    "sprinkle_shimmer_pearls" -> "Pearls"
    else -> item.displayName.split(" ").firstOrNull() ?: item.displayName
}
