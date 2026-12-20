package com.happypuppy.sunnyscoopcove.ui.components

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.happypuppy.sunnyscoopcove.R
import com.happypuppy.sunnyscoopcove.domain.Catalog
import com.happypuppy.sunnyscoopcove.ui.theme.CovePalette

@Composable
fun AnimalCustomerSprite(
    postcardId: String,
    isHappy: Boolean = false,
    modifier: Modifier = Modifier
) {
    val postcard = Catalog.postcardsById[postcardId] ?: Catalog.postcards.first()
    val transition = rememberInfiniteTransition(label = "customer")
    val bobY by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (isHappy) -14f else -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isHappy) 480 else 1700,
                easing = EaseInOutSine
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )

    val spriteRes = when (postcard.id) {
        "postcard_capy_sunhat" -> R.drawable.customer_capy_sunhat
        "postcard_capy_tube" -> R.drawable.customer_capy_tube
        "postcard_penguin_scarf" -> R.drawable.customer_penguin_scarf
        "postcard_penguin_shades" -> R.drawable.customer_penguin_shades
        "postcard_otter_shell" -> R.drawable.customer_otter_shell
        "postcard_otter_hibiscus" -> R.drawable.customer_otter_hibiscus
        "postcard_turtle_hat" -> R.drawable.customer_turtle_hat
        "postcard_turtle_snorkel" -> R.drawable.customer_turtle_snorkel
        else -> R.drawable.customer_capy_sunhat
    }

    Box(
        modifier = modifier
            .semantics { contentDescription = postcard.displayName }
            .graphicsLayer { translationY = bobY },
        contentAlignment = Alignment.BottomCenter
    ) {
        Image(
            painter = painterResource(id = spriteRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
        if (isHappy) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val unit = minOf(size.width, size.height)
                drawMiniHeart(
                    Offset(size.width * 0.14f, size.height * 0.24f),
                    unit * 0.085f,
                    CovePalette.CoralBerry
                )
                drawMiniHeart(
                    Offset(size.width * 0.87f, size.height * 0.28f),
                    unit * 0.07f,
                    CovePalette.ShellGold
                )
            }
        }
    }
}

private fun DrawScope.drawMiniHeart(center: Offset, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y + r * 0.9f)
        cubicTo(center.x - r * 1.3f, center.y, center.x - r * 0.9f, center.y - r * 1.0f, center.x, center.y - r * 0.25f)
        cubicTo(center.x + r * 0.9f, center.y - r * 1.0f, center.x + r * 1.3f, center.y, center.x, center.y + r * 0.9f)
        close()
    }
    drawPath(path, color = color)
}
