package com.happypuppy.sunnyscoopcove.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.happypuppy.sunnyscoopcove.domain.Catalog
import com.happypuppy.sunnyscoopcove.domain.OrderSpec
import com.happypuppy.sunnyscoopcove.ui.theme.CovePalette

@Composable
fun OrderBubble(
    order: OrderSpec,
    modifier: Modifier = Modifier
) {
    val vessel = Catalog.itemsById[order.vesselId]
    val scoops = order.scoopFlavorIds.mapNotNull { Catalog.itemsById[it] }
    val syrup = order.syrupId?.let { Catalog.itemsById[it] }
    val toppings = order.toppingIds.mapNotNull { Catalog.itemsById[it] }
    val sprinkle = order.sprinkleId?.let { Catalog.itemsById[it] }

    val summary = buildString {
        append("Order: ")
        append(vessel?.displayName ?: "cup")
        append(", ")
        append(scoops.joinToString(" and ") { it.displayName })
        if (syrup != null) append(", ${syrup.displayName} syrup")
        if (toppings.isNotEmpty()) append(", ${toppings.joinToString(" and ") { it.displayName }}")
        if (sprinkle != null) append(", ${sprinkle.displayName}")
    }

    Surface(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = summary },
        shape = RoundedCornerShape(22.dp),
        color = Color.White.copy(alpha = 0.96f),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .border(2.dp, CovePalette.CounterTrim, RoundedCornerShape(22.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Picture-first scoop stack + illustrated vessel thumbnail
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy((-4).dp)
            ) {
                scoops.asReversed().forEach { flavor ->
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(Color(flavor.colorHex ?: 0xFFFFF6E5), CircleShape)
                            .border(1.5.dp, CovePalette.WarmInk.copy(alpha = 0.35f), CircleShape)
                    )
                }
                val vesselRes = drawableResForItem(order.vesselId)
                if (vesselRes != null) {
                    Image(
                        painter = painterResource(id = vesselRes),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(width = 30.dp, height = 26.dp)
                    )
                }
            }

            // Pure picture clues: syrup droplet, real topping sprite thumbnails, sprinkle sparkle dots
            if (syrup != null || toppings.isNotEmpty() || sprinkle != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (syrup != null) {
                        SyrupDropBadge(color = Color(syrup.colorHex ?: 0xFF6B4226))
                    }
                    toppings.forEach { topping ->
                        val res = drawableResForItem(topping.id)
                        if (res != null) {
                            Image(
                                painter = painterResource(id = res),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    if (sprinkle != null) {
                        SprinkleDotsBadge(
                            primary = Color(sprinkle.colorHex ?: 0xFFFFD166),
                            secondary = Color(sprinkle.secondaryColorHex ?: 0xFF58C4B0)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SyrupDropBadge(color: Color) {
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val drop = Path().apply {
            moveTo(w * 0.5f, h * 0.12f)
            cubicTo(w * 0.85f, h * 0.52f, w * 0.88f, h * 0.88f, w * 0.5f, h * 0.88f)
            cubicTo(w * 0.12f, h * 0.88f, w * 0.15f, h * 0.52f, w * 0.5f, h * 0.12f)
            close()
        }
        drawPath(drop, color = color)
        drawCircle(
            color = Color.White.copy(alpha = 0.55f),
            radius = w * 0.09f,
            center = androidx.compose.ui.geometry.Offset(w * 0.39f, h * 0.60f)
        )
    }
}

@Composable
private fun SprinkleDotsBadge(primary: Color, secondary: Color) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .background(CovePalette.CounterCream, CircleShape)
            .border(1.5.dp, CovePalette.CounterTrim, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val w = size.width
            val h = size.height
            drawCircle(primary, w * 0.18f, androidx.compose.ui.geometry.Offset(w * 0.28f, h * 0.32f))
            drawCircle(secondary, w * 0.18f, androidx.compose.ui.geometry.Offset(w * 0.72f, h * 0.36f))
            drawCircle(CovePalette.ShellGold, w * 0.18f, androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.74f))
        }
    }
}
