package com.happypuppy.sunnyscoopcove.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.happypuppy.sunnyscoopcove.R
import com.happypuppy.sunnyscoopcove.ui.components.AnimalCustomerSprite
import com.happypuppy.sunnyscoopcove.ui.components.SeasideSceneCanvas
import com.happypuppy.sunnyscoopcove.ui.state.GameUiState
import com.happypuppy.sunnyscoopcove.ui.theme.CovePalette

@Composable
fun HubScreen(
    uiState: GameUiState,
    onPlayOrders: () -> Unit,
    onFreePlay: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenPostcards: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
    onToggleHaptics: () -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shellsCd = stringResource(R.string.hub_shells_cd, uiState.saveState.seashells)
    var confirmReset by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        SeasideSceneCanvas(
            equippedAwningId = uiState.saveState.equippedAwningId,
            enabledDecorIds = uiState.saveState.enabledDecorIds,
            showCounter = false,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Settings icon (left) + seashell counter badge (right)
            Row(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .padding(top = 68.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val settingsCd = stringResource(R.string.hub_settings_cd)
                FilledTonalIconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .semantics { contentDescription = settingsCd },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = CovePalette.CounterCream.copy(alpha = 0.94f),
                        contentColor = CovePalette.WarmInk
                    )
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = null)
                }

                Surface(
                    modifier = Modifier.semantics { contentDescription = shellsCd },
                    shape = CircleShape,
                    color = CovePalette.CounterCream.copy(alpha = 0.94f),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = CovePalette.ShellGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = uiState.saveState.seashells.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CovePalette.WarmInk
                        )
                    }
                }
            }

            // Friendly welcome mascot + title card
            Column(
                modifier = Modifier.widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy((-12).dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    AnimalCustomerSprite(
                        postcardId = "postcard_penguin_scarf",
                        isHappy = false,
                        modifier = Modifier.size(96.dp)
                    )
                    AnimalCustomerSprite(
                        postcardId = "postcard_capy_sunhat",
                        isHappy = true,
                        modifier = Modifier.size(124.dp)
                    )
                    AnimalCustomerSprite(
                        postcardId = "postcard_otter_shell",
                        isHappy = false,
                        modifier = Modifier.size(96.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = CovePalette.CounterCream.copy(alpha = 0.96f),
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = CovePalette.WarmInk,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = stringResource(R.string.hub_subtitle),
                            style = MaterialTheme.typography.titleSmall,
                            color = CovePalette.WarmInk.copy(alpha = 0.78f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = onPlayOrders,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CovePalette.CoralBerry,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = stringResource(R.string.hub_play_button),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        FilledTonalButton(
                            onClick = onFreePlay,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = CovePalette.SoftMintContainer,
                                contentColor = CovePalette.WarmInk
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                                tint = CovePalette.MintSeafoam
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = stringResource(R.string.hub_free_play_button),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Shop & Postcards quick row (stack at large font scales so labels never clip)
                        val stackQuickActions = LocalDensity.current.fontScale >= 1.35f
                        if (stackQuickActions) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = onOpenShop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = CovePalette.Sand,
                                        contentColor = CovePalette.WarmInk
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ShoppingCart,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = stringResource(R.string.hub_shop_button),
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                                FilledTonalButton(
                                    onClick = onOpenPostcards,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = CovePalette.Sand,
                                        contentColor = CovePalette.WarmInk
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Face,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = stringResource(R.string.hub_postcards_button),
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = onOpenShop,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = CovePalette.Sand,
                                        contentColor = CovePalette.WarmInk
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ShoppingCart,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = stringResource(R.string.hub_shop_button),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                FilledTonalButton(
                                    onClick = onOpenPostcards,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = CovePalette.Sand,
                                        contentColor = CovePalette.WarmInk
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Face,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = stringResource(R.string.hub_postcards_button),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (uiState.isSettingsOpen) {
        AlertDialog(
            onDismissRequest = onCloseSettings,
            containerColor = CovePalette.CounterCream,
            title = {
                Text(
                    text = stringResource(R.string.settings_title),
                    color = CovePalette.WarmInk,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingToggleRow(
                        label = stringResource(R.string.settings_music),
                        checked = uiState.saveState.musicEnabled,
                        onCheckedChange = { onToggleMusic() }
                    )
                    SettingToggleRow(
                        label = stringResource(R.string.settings_sfx),
                        checked = uiState.saveState.sfxEnabled,
                        onCheckedChange = { onToggleSfx() }
                    )
                    SettingToggleRow(
                        label = stringResource(R.string.settings_haptics),
                        checked = uiState.saveState.hapticsEnabled,
                        onCheckedChange = { onToggleHaptics() }
                    )
                    Text(
                        text = stringResource(R.string.settings_orders_served, uiState.saveState.totalOrdersServed),
                        style = MaterialTheme.typography.bodySmall,
                        color = CovePalette.WarmInk.copy(alpha = 0.72f)
                    )
                    TextButton(
                        onClick = { confirmReset = true }
                    ) {
                        Text(
                            text = stringResource(R.string.settings_reset_button),
                            color = CovePalette.CoralBerry,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onCloseSettings) {
                    Text(stringResource(R.string.settings_done), color = CovePalette.WarmInk)
                }
            }
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = CovePalette.CounterCream,
            title = {
                Text(
                    text = stringResource(R.string.settings_reset_confirm_title),
                    color = CovePalette.WarmInk,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.settings_reset_confirm_body),
                    color = CovePalette.WarmInk
                )
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text(stringResource(R.string.settings_cancel), color = CovePalette.WarmInk)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmReset = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CovePalette.CoralBerry,
                        contentColor = Color.White
                    )
                ) {
                    Text(stringResource(R.string.settings_reset_confirm_yes))
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = CovePalette.WarmInk
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
