package com.happypuppy.sunnyscoopcove.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.happypuppy.sunnyscoopcove.R
import com.happypuppy.sunnyscoopcove.domain.Catalog
import com.happypuppy.sunnyscoopcove.domain.CatalogItem
import com.happypuppy.sunnyscoopcove.domain.ItemCategory
import com.happypuppy.sunnyscoopcove.ui.components.SeasideSceneCanvas
import com.happypuppy.sunnyscoopcove.ui.components.drawableResForItem
import com.happypuppy.sunnyscoopcove.ui.state.GameUiState
import com.happypuppy.sunnyscoopcove.ui.state.ShopTab
import com.happypuppy.sunnyscoopcove.ui.theme.CovePalette

@Composable
fun ShopScreen(
    uiState: GameUiState,
    onBackHome: () -> Unit,
    onSelectTab: (ShopTab) -> Unit,
    onBuyItem: (String) -> Unit,
    onEquipAwning: (String) -> Unit,
    onToggleDecor: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val save = uiState.saveState
    val items = when (uiState.activeShopTab) {
        ShopTab.FLAVORS -> Catalog.flavors
        ShopTab.SYRUPS -> Catalog.syrups
        ShopTab.TOPPINGS -> Catalog.toppings
        ShopTab.CUPS -> Catalog.vessels
        ShopTab.SPRINKLES -> Catalog.sprinkles
        ShopTab.DECOR -> Catalog.awnings + Catalog.decorProps
    }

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
                .navigationBarsPadding()
        ) {
            // Live miniature stand preview so decor & awning changes show immediately
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 176.dp)
            ) {
                SeasideSceneCanvas(
                    equippedAwningId = save.equippedAwningId,
                    enabledDecorIds = save.enabledDecorIds,
                    showCounter = true,
                    modifier = Modifier.matchParentSize()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .displayCutoutPadding()
                        .padding(horizontal = 12.dp, vertical = 14.dp),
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
                            containerColor = CovePalette.CounterCream.copy(alpha = 0.94f),
                            contentColor = CovePalette.WarmInk
                        )
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    }

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = CovePalette.CounterCream.copy(alpha = 0.94f),
                            shadowElevation = 3.dp
                        ) {
                            Text(
                                text = stringResource(R.string.shop_title),
                                modifier = Modifier
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .semantics { heading() },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CovePalette.WarmInk,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    val shellsCd = stringResource(R.string.hub_shells_cd, save.seashells)
                    Surface(
                        modifier = Modifier.clearAndSetSemantics { contentDescription = shellsCd },
                        shape = CircleShape,
                        color = CovePalette.CounterCream.copy(alpha = 0.94f),
                        shadowElevation = 3.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = CovePalette.ShellGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = save.seashells.toString(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CovePalette.WarmInk
                            )
                        }
                    }
                }
            }

            // Category tab row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ShopTab.entries, key = { it }) { tab ->
                    val selected = tab == uiState.activeShopTab
                    val label = stringResource(
                        when (tab) {
                            ShopTab.FLAVORS -> R.string.shop_tab_flavors
                            ShopTab.SYRUPS -> R.string.shop_tab_syrups
                            ShopTab.TOPPINGS -> R.string.shop_tab_toppings
                            ShopTab.CUPS -> R.string.shop_tab_cups
                            ShopTab.SPRINKLES -> R.string.shop_tab_sprinkles
                            ShopTab.DECOR -> R.string.shop_tab_decor
                        }
                    )
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) CovePalette.CoralBerry else CovePalette.CounterTrim,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .selectable(
                                selected = selected,
                                role = Role.Tab,
                                onClick = { onSelectTab(tab) }
                            ),
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) CovePalette.SoftBerryContainer else Color.White
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = CovePalette.WarmInk
                            )
                        }
                    }
                }
            }

            // Optional brief feedback banner
            if (uiState.shopNotice != null) {
                Surface(
                    modifier = Modifier
                        .padding(horizontal = 14.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = CovePalette.SoftMintContainer
                ) {
                    Text(
                        text = uiState.shopNotice,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = CovePalette.WarmInk
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Items list
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(items, key = { it.id }) { item ->
                    val owned = item.id in save.unlockedItemIds
                    val canAfford = save.seashells >= item.shellCost
                    ShopItemRow(
                        item = item,
                        owned = owned,
                        canAfford = canAfford,
                        isEquippedAwning = item.id == save.equippedAwningId,
                        isEnabledDecor = item.id in save.enabledDecorIds,
                        onBuy = { onBuyItem(item.id) },
                        onEquipAwning = { onEquipAwning(item.id) },
                        onToggleDecor = { onToggleDecor(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopItemRow(
    item: CatalogItem,
    owned: Boolean,
    canAfford: Boolean,
    isEquippedAwning: Boolean,
    isEnabledDecor: Boolean,
    onBuy: () -> Unit,
    onEquipAwning: () -> Unit,
    onToggleDecor: () -> Unit
) {
    val swatchColor = Color(item.colorHex ?: 0xFFFFF6E5)
    val largeFont = LocalDensity.current.fontScale >= 1.5f

    val iconContent: @Composable () -> Unit = {
        val spriteRes = drawableResForItem(item.id)
        if (spriteRes != null) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(CovePalette.CounterCream, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = spriteRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(46.dp)
                )
                if (!owned) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(20.dp)
                            .background(CovePalette.Sand, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = CovePalette.WarmInk,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(swatchColor, CircleShape)
                    .border(2.dp, CovePalette.WarmInk.copy(alpha = 0.22f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (!owned) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = CovePalette.WarmInk.copy(alpha = 0.65f),
                        modifier = Modifier.size(20.dp)
                    )
                } else {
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
                }
            }
        }
    }

    val titleContent: @Composable (Modifier) -> Unit = { titleModifier ->
        Column(modifier = titleModifier) {
            Text(
                text = item.displayName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = CovePalette.WarmInk,
                maxLines = if (largeFont) Int.MAX_VALUE else 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (owned) {
                    stringResource(R.string.shop_owned)
                } else {
                    stringResource(R.string.shop_buy_price, item.shellCost)
                },
                style = MaterialTheme.typography.bodySmall,
                color = CovePalette.WarmInk.copy(alpha = 0.72f)
            )
        }
    }

    val actionContent: @Composable () -> Unit = {
        when {
            !owned -> {
                val buyCd = stringResource(R.string.shop_buy_cd, item.displayName, item.shellCost)
                Button(
                    onClick = onBuy,
                    enabled = canAfford,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CovePalette.BerryAccent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics(mergeDescendants = true) { contentDescription = buyCd }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = "${item.shellCost}",
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.clearAndSetSemantics {}
                    )
                }
            }
            item.category == ItemCategory.AWNING -> {
                FilledTonalButton(
                    onClick = onEquipAwning,
                    enabled = !isEquippedAwning,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = CovePalette.SoftMintContainer,
                        contentColor = CovePalette.WarmInk
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    if (isEquippedAwning) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                    }
                    Text(
                        text = stringResource(
                            if (isEquippedAwning) R.string.shop_equipped else R.string.shop_equip
                        ),
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
            item.category == ItemCategory.DECOR -> {
                FilledTonalButton(
                    onClick = onToggleDecor,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (isEnabledDecor) CovePalette.SoftMintContainer else CovePalette.Sand,
                        contentColor = CovePalette.WarmInk
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        painter = painterResource(
                            id = if (isEnabledDecor) {
                                R.drawable.ic_visibility_24
                            } else {
                                R.drawable.ic_visibility_off_24
                            }
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(
                            if (isEnabledDecor) R.string.shop_shown else R.string.shop_hidden
                        ),
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
            else -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CovePalette.SoftMintContainer
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = stringResource(R.string.shop_owned),
                        tint = CovePalette.MintSeafoam,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }

    val cardModifier = Modifier
        .fillMaxWidth()
        .border(1.5.dp, CovePalette.CounterTrim.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
        .padding(14.dp)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        if (largeFont) {
            Column(
                modifier = cardModifier,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    iconContent()
                    titleContent(Modifier.weight(1f))
                }
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    actionContent()
                }
            }
        } else {
            Row(
                modifier = cardModifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                iconContent()
                titleContent(Modifier.weight(1f))
                actionContent()
            }
        }
    }
}
