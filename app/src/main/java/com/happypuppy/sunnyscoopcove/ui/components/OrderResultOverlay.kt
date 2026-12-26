package com.happypuppy.sunnyscoopcove.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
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
import com.happypuppy.sunnyscoopcove.domain.ServedOrderOutcome
import com.happypuppy.sunnyscoopcove.ui.theme.CovePalette

@Composable
fun OrderResultOverlay(
    customerPostcardId: String,
    outcome: ServedOrderOutcome,
    onNextCustomer: () -> Unit,
    modifier: Modifier = Modifier
) {
    var popped by remember(outcome) { mutableStateOf(false) }
    LaunchedEffect(outcome) { popped = true }

    val cardScale by animateFloatAsState(
        targetValue = if (popped) 1f else 0.85f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "resultCardScale"
    )

    val headline = when (outcome.score.stars) {
        3 -> stringResource(R.string.result_three_stars)
        2 -> stringResource(R.string.result_two_stars)
        else -> stringResource(R.string.result_one_star)
    }

    val starsCd = stringResource(R.string.result_stars_cd, outcome.score.stars)

    Dialog(
        onDismissRequest = onNextCustomer,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(CovePalette.WarmInk.copy(alpha = 0.32f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .scale(cardScale),
                shape = RoundedCornerShape(30.dp),
                color = CovePalette.CounterCream,
                shadowElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnimalCustomerSprite(
                        postcardId = customerPostcardId,
                        isHappy = true,
                        modifier = Modifier.size(116.dp)
                    )

                    Text(
                        text = headline,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = CovePalette.WarmInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { heading() }
                    )

                    // Stars row
                    Row(
                        modifier = Modifier.clearAndSetSemantics { contentDescription = starsCd },
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 1..3) {
                            val lit = i <= outcome.score.stars
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (lit) CovePalette.ShellGold else CovePalette.CounterTrim.copy(alpha = 0.55f),
                                modifier = Modifier.size(if (lit) 44.dp else 38.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.result_score, outcome.score.totalScore),
                        style = MaterialTheme.typography.titleMedium,
                        color = CovePalette.WarmInk.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )

                    // Payout chip
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CovePalette.SoftMintContainer
                    ) {
                        Text(
                            text = stringResource(R.string.result_shells_earned, outcome.totalShellsEarned),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CovePalette.WarmInk,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Bonus badges
                    if (outcome.score.perfectBonus > 0) {
                        BonusBadge(stringResource(R.string.result_perfect_bonus, outcome.score.perfectBonus))
                    }
                    if (outcome.streakBonusShells > 0) {
                        BonusBadge(stringResource(R.string.result_streak_bonus, outcome.streakBonusShells))
                    }
                    if (outcome.unlockedPostcardId != null) {
                        val cardName = Catalog.postcardsById[outcome.unlockedPostcardId]?.displayName
                            ?: outcome.unlockedPostcardId
                        BonusBadge(
                            text = stringResource(R.string.result_new_postcard, cardName),
                            color = CovePalette.SoftBerryContainer
                        )
                    } else if (outcome.postcardBonusShells > 0) {
                        BonusBadge(stringResource(R.string.result_duplicate_bonus, outcome.postcardBonusShells))
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = onNextCustomer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp),
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CovePalette.BerryAccent,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.result_next_customer),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BonusBadge(
    text: String,
    color: Color = Color(0xFFFFF1C2)
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = CovePalette.WarmInk,
            textAlign = TextAlign.Center
        )
    }
}
