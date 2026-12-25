package com.happypuppy.sunnyscoopcove.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.happypuppy.sunnyscoopcove.R
import com.happypuppy.sunnyscoopcove.domain.LevelTimerRules
import com.happypuppy.sunnyscoopcove.ui.theme.CovePalette

@Composable
fun OrderTimerBar(
    level: Int,
    remainingSeconds: Int,
    fraction: Float,
    isLowTime: Boolean,
    modifier: Modifier = Modifier
) {
    val largeFont = LocalDensity.current.fontScale >= 1.5f
    val containerColor by animateColorAsState(
        targetValue = if (isLowTime) CovePalette.TimerUrgent else CovePalette.CounterCream.copy(alpha = 0.94f),
        label = "timerContainer"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isLowTime) Color.White else CovePalette.WarmInk,
        label = "timerContent"
    )
    val barColor by animateColorAsState(
        targetValue = when {
            isLowTime -> Color.White
            fraction <= 0.45f -> CovePalette.ShellGold
            else -> CovePalette.MintSeafoam
        },
        label = "timerBarColor"
    )
    val trackColor = if (isLowTime) {
        Color.White.copy(alpha = 0.28f)
    } else {
        CovePalette.Sand
    }
    val smoothFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 220f),
        label = "timerProgress"
    )
    val cd = pluralStringResource(
        if (isLowTime) R.plurals.timer_low_cd else R.plurals.timer_cd,
        remainingSeconds,
        level,
        remainingSeconds
    )

    val timerIcon: @Composable () -> Unit = {
        if (isLowTime) {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
        } else {
            TimerClockGlyph(
                color = CovePalette.SeafoamText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
    val progressBar: @Composable (Modifier) -> Unit = { barModifier ->
        Box(
            modifier = barModifier
                .height(10.dp)
                .clip(CircleShape)
                .background(trackColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(smoothFraction)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = cd },
        shape = if (largeFont) RoundedCornerShape(20.dp) else CircleShape,
        color = containerColor,
        shadowElevation = 3.dp
    ) {
        if (largeFont) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        timerIcon()
                        Text(
                            text = stringResource(R.string.timer_level_label, level),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.Bold,
                            color = contentColor
                        )
                    }
                    Text(
                        text = LevelTimerRules.formatSeconds(remainingSeconds),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                }
                progressBar(Modifier.fillMaxWidth())
            }
        } else {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                timerIcon()

                Text(
                    text = stringResource(R.string.timer_level_label, level),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    maxLines = 1
                )

                progressBar(Modifier.weight(1f))

                Text(
                    text = LevelTimerRules.formatSeconds(remainingSeconds),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TimerClockGlyph(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.14f
        val center = Offset(size.width / 2f, size.height * 0.56f)
        val radius = size.minDimension * 0.36f
        // Top knob
        drawLine(
            color = color,
            start = Offset(size.width * 0.38f, size.height * 0.12f),
            end = Offset(size.width * 0.62f, size.height * 0.12f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        // Dial ring
        drawCircle(
            color = color,
            radius = radius,
            center = center,
            style = Stroke(width = stroke)
        )
        // Hands
        drawLine(
            color = color,
            start = center,
            end = Offset(center.x, center.y - radius * 0.56f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = center,
            end = Offset(center.x + radius * 0.42f, center.y + radius * 0.16f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}
