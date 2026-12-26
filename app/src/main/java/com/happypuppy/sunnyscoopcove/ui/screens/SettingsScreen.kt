package com.happypuppy.sunnyscoopcove.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.happypuppy.sunnyscoopcove.R
import com.happypuppy.sunnyscoopcove.domain.LevelTimerRules
import com.happypuppy.sunnyscoopcove.ui.state.GameUiState
import com.happypuppy.sunnyscoopcove.ui.theme.CovePalette

@Composable
fun SettingsScreen(
    uiState: GameUiState,
    onNavigateBack: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
    onToggleHaptics: () -> Unit,
    onResetProgress: () -> Unit,
    onOpenAbout: () -> Unit,
    onRateUs: () -> Unit,
    modifier: Modifier = Modifier,
    rateUnavailableMessage: String? = null
) {
    val context = LocalContext.current
    val versionInfo = remember(context) { AppVersionInfo.getFullVersionInfo(context) }
    var confirmReset by rememberSaveable { mutableStateOf(false) }

    val currentLevel = LevelTimerRules.levelForOrdersServed(uiState.saveState.totalOrdersServed)
    val levelDuration = LevelTimerRules.formatSeconds(
        LevelTimerRules.durationSecondsForLevel(currentLevel)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .displayCutoutPadding()
                .navigationBarsPadding()
        ) {
            // Flat Option A top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val backCd = stringResource(R.string.cd_back)
                FilledTonalIconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(48.dp)
                        .semantics { contentDescription = backCd },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = CovePalette.Sand.copy(alpha = 0.7f),
                        contentColor = CovePalette.WarmInk
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null
                    )
                }
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = CovePalette.WarmInk,
                    modifier = Modifier.semantics { heading() }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SettingsSection(title = stringResource(R.string.settings_section_audio)) {
                    SettingsSwitchRow(
                        iconRes = if (uiState.saveState.musicEnabled) {
                            R.drawable.ic_music_note_24
                        } else {
                            R.drawable.ic_music_off_24
                        },
                        title = stringResource(R.string.settings_music),
                        subtitle = stringResource(R.string.settings_music_subtitle),
                        checked = uiState.saveState.musicEnabled,
                        onCheckedChange = { onToggleMusic() }
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        iconRes = if (uiState.saveState.sfxEnabled) {
                            R.drawable.ic_volume_up_24
                        } else {
                            R.drawable.ic_volume_off_24
                        },
                        title = stringResource(R.string.settings_sfx),
                        subtitle = stringResource(R.string.settings_sfx_subtitle),
                        checked = uiState.saveState.sfxEnabled,
                        onCheckedChange = { onToggleSfx() }
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        iconRes = if (uiState.saveState.hapticsEnabled) {
                            R.drawable.ic_vibration_24
                        } else {
                            R.drawable.ic_vibration_off_24
                        },
                        title = stringResource(R.string.settings_haptics),
                        subtitle = stringResource(R.string.settings_haptics_subtitle),
                        checked = uiState.saveState.hapticsEnabled,
                        onCheckedChange = { onToggleHaptics() }
                    )
                }

                SettingsSection(title = stringResource(R.string.settings_section_progress)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.settings_orders_served,
                                uiState.saveState.totalOrdersServed
                            ),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = CovePalette.WarmInk
                        )
                        Text(
                            text = stringResource(
                                R.string.settings_level_timer,
                                currentLevel,
                                levelDuration
                            ),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = CovePalette.WarmInk.copy(alpha = 0.78f)
                        )
                    }
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.Delete,
                        iconTint = CovePalette.CoralBerryText,
                        title = stringResource(R.string.settings_reset_button),
                        titleColor = CovePalette.CoralBerryText,
                        subtitle = stringResource(R.string.settings_reset_subtitle),
                        onClick = { confirmReset = true }
                    )
                }

                SettingsSection(title = stringResource(R.string.settings_section_support)) {
                    SettingsActionRow(
                        icon = Icons.Rounded.Star,
                        title = stringResource(R.string.settings_rate_us),
                        subtitle = stringResource(R.string.settings_rate_us_subtitle),
                        onClick = onRateUs
                    )
                    if (rateUnavailableMessage != null) {
                        Text(
                            text = rateUnavailableMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = CovePalette.CoralBerryText,
                            modifier = Modifier.padding(start = 56.dp, end = 16.dp, bottom = 10.dp)
                        )
                    }
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.Info,
                        title = stringResource(R.string.settings_about_us),
                        subtitle = stringResource(R.string.settings_about_us_subtitle, versionInfo),
                        onClick = onOpenAbout
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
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
                TextButton(
                    onClick = { confirmReset = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = stringResource(R.string.settings_cancel),
                        color = CovePalette.WarmInk
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmReset = false
                        onResetProgress()
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CovePalette.TimerUrgent,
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
internal fun SettingsSection(
    title: String?,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = CovePalette.SeafoamText,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .semantics { heading() }
            )
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content
            )
        }
    }
}

@Composable
internal fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

@Composable
private fun SettingsSwitchRow(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = if (checked) CovePalette.SeafoamText else CovePalette.WarmInk.copy(alpha = 0.78f),
            modifier = Modifier.size(24.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = CovePalette.WarmInk
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = CovePalette.WarmInk.copy(alpha = 0.78f)
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            thumbContent = if (checked) {
                {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(SwitchDefaults.IconSize)
                    )
                }
            } else {
                null
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CovePalette.SeafoamText,
                checkedIconColor = CovePalette.SeafoamText
            )
        )
    }
}

@Composable
internal fun SettingsActionRow(
    title: String,
    icon: ImageVector? = null,
    @DrawableRes iconRes: Int? = null,
    subtitle: String? = null,
    iconTint: Color = CovePalette.SeafoamText,
    titleColor: Color = CovePalette.WarmInk,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = titleColor
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CovePalette.WarmInk.copy(alpha = 0.78f)
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = CovePalette.WarmInk.copy(alpha = 0.65f),
            modifier = Modifier.size(24.dp)
        )
    }
}
