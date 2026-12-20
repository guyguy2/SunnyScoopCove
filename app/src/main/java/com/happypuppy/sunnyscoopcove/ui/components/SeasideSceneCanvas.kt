package com.happypuppy.sunnyscoopcove.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.happypuppy.sunnyscoopcove.R
import com.happypuppy.sunnyscoopcove.domain.Catalog
import com.happypuppy.sunnyscoopcove.ui.theme.CovePalette

@Composable
fun SeasideSceneCanvas(
    equippedAwningId: String,
    enabledDecorIds: Set<String>,
    modifier: Modifier = Modifier,
    showCounter: Boolean = true
) {
    val awning = Catalog.itemsById[equippedAwningId] ?: Catalog.awnings.first()
    val awningPrimary = Color(awning.colorHex ?: 0xFFFF7B89)
    val awningSecondary = Color(awning.secondaryColorHex ?: 0xFFFFF8EE)

    Box(modifier = modifier) {
        // Hand-painted watercolor & gouache seaside cove backdrop
        Image(
            painter = painterResource(id = R.drawable.bg_seaside_parlor),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Dynamic awning, optional stand decor, and foreground parlor counter
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Optional surfboard sign decor
            if ("decor_surfboard_sign" in enabledDecorIds) {
                drawOval(
                    color = Color(0xFF7EC8E3),
                    topLeft = Offset(w * 0.04f, h * 0.44f),
                    size = Size(w * 0.09f, h * 0.34f)
                )
                drawOval(
                    color = Color(0xFFFFD166),
                    topLeft = Offset(w * 0.065f, h * 0.48f),
                    size = Size(w * 0.04f, h * 0.24f)
                )
            }

            // Stand wooden poles
            val poleW = w * 0.028f
            val awningBottom = h * 0.145f
            if (showCounter) {
                drawRoundRect(
                    color = Color(0xFFE8C9A3),
                    topLeft = Offset(w * 0.03f, awningBottom * 0.7f),
                    size = Size(poleW, h * 0.72f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color(0xFFE8C9A3),
                    topLeft = Offset(w * 0.97f - poleW, awningBottom * 0.7f),
                    size = Size(poleW, h * 0.72f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }

            // Optional warm string lights under awning
            if ("decor_string_lights" in enabledDecorIds) {
                val cord = Path().apply {
                    moveTo(w * 0.04f, awningBottom + 8f)
                    quadraticTo(w * 0.5f, awningBottom + 36f, w * 0.96f, awningBottom + 8f)
                }
                drawPath(cord, color = CovePalette.WarmInk.copy(alpha = 0.35f), style = Stroke(width = 3f))
                for (i in 1..7) {
                    val t = i / 8f
                    val lx = w * (0.04f + 0.92f * t)
                    val arc = 4f * t * (1f - t)
                    val ly = awningBottom + 8f + 28f * arc
                    drawCircle(color = Color(0xFFFFF2A6).copy(alpha = 0.58f), radius = 16f, center = Offset(lx, ly + 4f))
                    drawCircle(color = Color(0xFFFFD166), radius = 7.5f, center = Offset(lx, ly + 4f))
                }
            }

            // Scalloped striped awning at top
            val stripeCount = 8
            val stripeW = w / stripeCount
            for (i in 0 until stripeCount) {
                val left = i * stripeW
                val stripeColor = if (i % 2 == 0) awningPrimary else awningSecondary
                drawRect(
                    color = stripeColor,
                    topLeft = Offset(left, 0f),
                    size = Size(stripeW + 1f, awningBottom * 0.75f)
                )
                drawCircle(
                    color = stripeColor,
                    radius = stripeW * 0.5f,
                    center = Offset(left + stripeW * 0.5f, awningBottom * 0.75f)
                )
            }
            drawLine(
                color = CovePalette.WarmInk.copy(alpha = 0.14f),
                start = Offset(0f, awningBottom * 0.75f),
                end = Offset(w, awningBottom * 0.75f),
                strokeWidth = 3f
            )

            // Foreground cozy wooden parlor counter
            if (showCounter) {
                val counterTop = h * 0.78f
                drawRect(
                    color = CovePalette.CounterTrim,
                    topLeft = Offset(0f, counterTop - 8f),
                    size = Size(w, 18f)
                )
                drawRect(
                    color = CovePalette.CounterCream,
                    topLeft = Offset(0f, counterTop + 8f),
                    size = Size(w, h - counterTop)
                )
                drawLine(
                    color = CovePalette.CounterTrim.copy(alpha = 0.75f),
                    start = Offset(0f, counterTop + 10f),
                    end = Offset(w, counterTop + 10f),
                    strokeWidth = 3f
                )
            }

            // Optional palm leaves peeking on sides
            if ("decor_palm_garland" in enabledDecorIds) {
                drawOval(
                    color = Color(0xFF78C272),
                    topLeft = Offset(-w * 0.04f, h * 0.60f),
                    size = Size(w * 0.15f, h * 0.09f)
                )
                drawOval(
                    color = Color(0xFF5FA85B),
                    topLeft = Offset(w * 0.89f, h * 0.60f),
                    size = Size(w * 0.15f, h * 0.09f)
                )
            }
        }
    }
}
