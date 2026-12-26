package com.happypuppy.sunnyscoopcove.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.happypuppy.sunnyscoopcove.R
import com.happypuppy.sunnyscoopcove.domain.Catalog
import com.happypuppy.sunnyscoopcove.domain.CustomerPostcard
import com.happypuppy.sunnyscoopcove.ui.components.AnimalCustomerSprite
import com.happypuppy.sunnyscoopcove.ui.state.GameUiState
import com.happypuppy.sunnyscoopcove.ui.theme.CovePalette

@Composable
fun PostcardsScreen(
    uiState: GameUiState,
    onBackHome: () -> Unit,
    onSelectPostcard: (String) -> Unit,
    onDismissDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    val save = uiState.saveState
    val unlockedCount = save.unlockedPostcardIds.size
    val totalCount = Catalog.postcards.size
    val largeFont = LocalDensity.current.fontScale >= 1.5f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CovePalette.Sand),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .displayCutoutPadding()
                .navigationBarsPadding()
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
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
                        containerColor = CovePalette.CounterCream,
                        contentColor = CovePalette.WarmInk
                    )
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                }

                Text(
                    text = stringResource(R.string.postcards_title),
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = CovePalette.WarmInk,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = CircleShape,
                    color = CovePalette.CounterCream
                ) {
                    Text(
                        text = stringResource(R.string.postcards_count, unlockedCount, totalCount),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.Bold,
                        color = CovePalette.WarmInk
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(if (largeFont) 1 else 2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(Catalog.postcards, key = { it.id }) { postcard ->
                    val unlocked = postcard.id in save.unlockedPostcardIds
                    val tilt = if (Catalog.postcards.indexOf(postcard) % 2 == 0) -1.5f else 1.5f
                    PolaroidPostcardTile(
                        postcard = postcard,
                        unlocked = unlocked,
                        totalOrdersServed = save.totalOrdersServed,
                        tiltDegrees = tilt,
                        largeFont = largeFont,
                        onClick = { if (unlocked) onSelectPostcard(postcard.id) }
                    )
                }
            }
        }

        // Zoomed detail modal for unlocked postcard
        val selected = uiState.selectedPostcardId?.let { Catalog.postcardsById[it] }
        if (selected != null) {
            Dialog(
                onDismissRequest = onDismissDetail,
                properties = DialogProperties(
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true,
                    usePlatformDefaultWidth = false,
                    decorFitsSystemWindows = false
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CovePalette.WarmInk.copy(alpha = 0.42f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onDismissDetail
                            )
                    )
                    Surface(
                        modifier = Modifier
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(24.dp)
                            .widthIn(max = 360.dp)
                            .fillMaxWidth()
                            .pointerInput(Unit) { detectTapGestures {} },
                        shape = RoundedCornerShape(28.dp),
                        color = Color.White,
                        shadowElevation = 12.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                val closeCd = stringResource(R.string.cd_close)
                                FilledTonalIconButton(
                                    onClick = onDismissDetail,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .semantics { contentDescription = closeCd },
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = CovePalette.Sand,
                                        contentColor = CovePalette.WarmInk
                                    )
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = null)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 210.dp)
                                    .background(CovePalette.SkyTop, RoundedCornerShape(20.dp)),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                AnimalCustomerSprite(
                                    postcardId = selected.id,
                                    isHappy = true,
                                    modifier = Modifier.size(180.dp)
                                )
                            }

                            Text(
                                text = selected.displayName,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = CovePalette.WarmInk,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = selected.shortBio,
                                style = MaterialTheme.typography.bodyLarge,
                                color = CovePalette.WarmInk.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PolaroidPostcardTile(
    postcard: CustomerPostcard,
    unlocked: Boolean,
    totalOrdersServed: Int,
    tiltDegrees: Float,
    largeFont: Boolean,
    onClick: () -> Unit
) {
    val lockedHint = if (totalOrdersServed < postcard.unlockAfterOrders) {
        stringResource(
            R.string.postcards_unlock_after,
            postcard.unlockAfterOrders,
            totalOrdersServed
        )
    } else {
        stringResource(R.string.postcards_locked_hint)
    }
    val lockedCd = stringResource(R.string.postcards_locked_cd, lockedHint)

    val tileModifier = Modifier
        .fillMaxWidth()
        .rotate(tiltDegrees)
        .clip(RoundedCornerShape(18.dp))
        .then(
            if (unlocked) {
                Modifier.clickable(enabled = true, role = Role.Button, onClick = onClick)
            } else {
                Modifier.semantics(mergeDescendants = true) {
                    contentDescription = lockedCd
                }
            }
        )

    Surface(
        modifier = tileModifier,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .border(1.5.dp, CovePalette.CounterTrim.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val artworkModifier = if (largeFont) {
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 148.dp)
            } else {
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            }
            Box(
                modifier = artworkModifier
                    .background(
                        color = if (unlocked) CovePalette.SkyTop else CovePalette.Sand.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (unlocked) {
                    AnimalCustomerSprite(
                        postcardId = postcard.id,
                        isHappy = true,
                        modifier = Modifier
                            .size(110.dp)
                            .padding(top = 6.dp)
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .alpha(0.75f)
                            .padding(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = CovePalette.WarmInk,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = lockedHint,
                            style = MaterialTheme.typography.labelMedium,
                            color = CovePalette.WarmInk,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (unlocked) postcard.displayName else "???",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = CovePalette.WarmInk,
                textAlign = TextAlign.Center,
                maxLines = if (largeFont) Int.MAX_VALUE else 2,
                modifier = if (unlocked) Modifier else Modifier.clearAndSetSemantics {}
            )
        }
    }
}
