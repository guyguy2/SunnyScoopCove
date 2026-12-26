package com.happypuppy.sunnyscoopcove.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.happypuppy.sunnyscoopcove.R
import com.happypuppy.sunnyscoopcove.domain.Catalog
import com.happypuppy.sunnyscoopcove.domain.SundaeBuild
import com.happypuppy.sunnyscoopcove.ui.theme.CovePalette
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

fun drawableResForItem(itemId: String): Int? = when (itemId) {
    "vessel_waffle_cone" -> R.drawable.vessel_waffle_cone
    "vessel_beach_cup" -> R.drawable.vessel_beach_cup
    "vessel_seashell_bowl" -> R.drawable.vessel_seashell_bowl
    "topping_cherry" -> R.drawable.topping_cherry
    "topping_umbrella" -> R.drawable.topping_umbrella
    "topping_wafer_roll" -> R.drawable.topping_wafer_roll
    "topping_gummy_starfish" -> R.drawable.topping_gummy_starfish
    "topping_whipped_cloud" -> R.drawable.topping_whipped_cloud
    "topping_chocolate_shell" -> R.drawable.topping_chocolate_shell
    else -> null
}

@Composable
fun SundaeCanvas(
    build: SundaeBuild,
    drizzleProgressProvider: () -> Float,
    drizzleEnabled: Boolean,
    celebrationNonce: Int,
    onDrizzleDragDelta: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val resources = LocalResources.current
    val waffleConeBitmap = ImageBitmap.imageResource(R.drawable.vessel_waffle_cone)
    val beachCupBitmap = ImageBitmap.imageResource(R.drawable.vessel_beach_cup)
    val seashellBowlBitmap = ImageBitmap.imageResource(R.drawable.vessel_seashell_bowl)
    val vesselBitmaps = remember(waffleConeBitmap, beachCupBitmap, seashellBowlBitmap) {
        mapOf(
            "vessel_waffle_cone" to waffleConeBitmap,
            "vessel_beach_cup" to beachCupBitmap,
            "vessel_seashell_bowl" to seashellBowlBitmap
        )
    }
    val cherryBitmap = ImageBitmap.imageResource(R.drawable.topping_cherry)
    val umbrellaBitmap = ImageBitmap.imageResource(R.drawable.topping_umbrella)
    val waferRollBitmap = ImageBitmap.imageResource(R.drawable.topping_wafer_roll)
    val starfishBitmap = ImageBitmap.imageResource(R.drawable.topping_gummy_starfish)
    val whippedCloudBitmap = ImageBitmap.imageResource(R.drawable.topping_whipped_cloud)
    val chocoShellBitmap = ImageBitmap.imageResource(R.drawable.topping_chocolate_shell)
    val toppingBitmaps = remember(
        cherryBitmap,
        umbrellaBitmap,
        waferRollBitmap,
        starfishBitmap,
        whippedCloudBitmap,
        chocoShellBitmap
    ) {
        mapOf(
            "topping_cherry" to cherryBitmap,
            "topping_umbrella" to umbrellaBitmap,
            "topping_wafer_roll" to waferRollBitmap,
            "topping_gummy_starfish" to starfishBitmap,
            "topping_whipped_cloud" to whippedCloudBitmap,
            "topping_chocolate_shell" to chocoShellBitmap
        )
    }

    val latestOnDrizzleDragDelta by rememberUpdatedState(onDrizzleDragDelta)

    val scoopBounce = remember { Animatable(1f) }
    LaunchedEffect(build.scoopFlavorIds.size) {
        if (build.scoopFlavorIds.isNotEmpty()) {
            scoopBounce.snapTo(0.72f)
            scoopBounce.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val confettiProgress = remember { Animatable(1f) }
    LaunchedEffect(celebrationNonce) {
        if (celebrationNonce > 0) {
            confettiProgress.snapTo(0f)
            confettiProgress.animateTo(1f, animationSpec = tween(durationMillis = 1200))
        }
    }

    val semanticsModifier = modifier.clearAndSetSemantics {
        val parts = mutableListOf<String>()
        build.vesselId?.let { id ->
            parts += Catalog.itemsById[id]?.displayName ?: id
        }
        if (build.scoopFlavorIds.isNotEmpty()) {
            parts += build.scoopFlavorIds.joinToString(", ") { id ->
                Catalog.itemsById[id]?.displayName ?: id
            }
        }
        build.syrupId?.let { id ->
            val syrupName = Catalog.itemsById[id]?.displayName ?: id
            val pct = (drizzleProgressProvider().coerceIn(0f, 1f) * 100f).roundToInt()
            parts += "$syrupName, ${resources.getString(R.string.sundae_canvas_drizzle_cd, pct)}"
        }
        if (build.toppingIds.isNotEmpty()) {
            parts += build.toppingIds.joinToString(", ") { id ->
                Catalog.itemsById[id]?.displayName ?: id
            }
        }
        build.sprinkleId?.let { id ->
            parts += Catalog.itemsById[id]?.displayName ?: id
        }
        contentDescription = if (parts.isEmpty()) {
            resources.getString(R.string.sundae_canvas_empty_cd)
        } else {
            resources.getString(R.string.sundae_canvas_summary_cd, parts.joinToString(", "))
        }
    }

    val gestureModifier = if (drizzleEnabled && build.syrupId != null) {
        semanticsModifier.pointerInput(build.syrupId) {
            detectHorizontalDragGestures { _, dragAmount ->
                if (size.width > 0) {
                    latestOnDrizzleDragDelta(abs(dragAmount) / (size.width * 0.65f))
                }
            }
        }
    } else {
        semanticsModifier
    }

    Canvas(modifier = gestureModifier) {
        val drizzleProgress = drizzleProgressProvider()
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val unit = minOf(w, h)
        val vesselBottomY = h * 0.93f
        val vesselHeight = when (build.vesselId) {
            "vessel_waffle_cone" -> unit * 0.38f
            "vessel_seashell_bowl" -> unit * 0.34f
            else -> unit * 0.33f
        }
        val vesselTopY = vesselBottomY - vesselHeight

        // Grounded soft shadow right beneath the vessel base/tip
        val shadowW = when (build.vesselId) {
            "vessel_waffle_cone" -> unit * 0.24f
            "vessel_seashell_bowl" -> unit * 0.38f
            else -> unit * 0.36f
        }
        drawOval(
            color = CovePalette.WarmInk.copy(alpha = 0.14f),
            topLeft = Offset(cx - shadowW * 0.5f, vesselBottomY - unit * 0.032f),
            size = Size(shadowW, unit * 0.062f)
        )

        // Stacked scoops render slightly seated inside the vessel rim
        val scoopRadius = unit * 0.17f
        val rimSeatY = when (build.vesselId) {
            "vessel_seashell_bowl" -> vesselTopY + unit * 0.11f
            "vessel_beach_cup" -> vesselTopY + unit * 0.04f
            else -> vesselTopY + unit * 0.035f
        }

        val vesselBitmap = build.vesselId?.let { vesselBitmaps[it] }
        if (vesselBitmap != null && build.vesselId == "vessel_waffle_cone") {
            // Draw waffle cone beneath scoops so scoops sit snugly on top of the rim
            drawSpriteCenteredBottom(vesselBitmap, cx, vesselBottomY, vesselHeight)
        } else if (vesselBitmap == null) {
            drawRoundRect(
                color = CovePalette.CounterTrim.copy(alpha = 0.6f),
                topLeft = Offset(cx - unit * 0.20f, vesselTopY + unit * 0.06f),
                size = Size(unit * 0.40f, unit * 0.22f),
                cornerRadius = CornerRadius(unit * 0.10f, unit * 0.10f),
                style = Stroke(width = 4f)
            )
        }

        // For cups & bowls, draw scoops first slightly tucked into the rim, then vessel in front?
        // Actually drawing bowl/cup first and lowering scoop seat slightly keeps scalloped rims visible!
        if (vesselBitmap != null && build.vesselId != "vessel_waffle_cone") {
            drawSpriteCenteredBottom(vesselBitmap, cx, vesselBottomY, vesselHeight)
        }

        var topScoopCenterY = rimSeatY
        build.scoopFlavorIds.forEachIndexed { index, flavorId ->
            val flavor = Catalog.itemsById[flavorId]
            val scoopColor = Color(flavor?.colorHex ?: 0xFFFFF6E5)
            val isTopNew = index == build.scoopFlavorIds.lastIndex
            val scale = if (isTopNew) scoopBounce.value else 1f
            val centerY = rimSeatY - index * (scoopRadius * 1.15f) - scoopRadius * 0.34f
            topScoopCenterY = centerY
            drawScoop(
                cx = cx,
                cy = centerY,
                radius = scoopRadius * scale,
                color = scoopColor,
                flavorId = flavorId
            )
        }

        // Syrup drizzle on top scoop
        val syrupId = build.syrupId
        if (syrupId != null && build.scoopFlavorIds.isNotEmpty() && drizzleProgress > 0.02f) {
            val syrupColor = Color(Catalog.itemsById[syrupId]?.colorHex ?: 0xFF6B4226)
            drawSyrupDrizzle(
                cx = cx,
                cy = topScoopCenterY,
                radius = scoopRadius,
                color = syrupColor,
                progress = drizzleProgress
            )
        }

        // Sprinkles on top scoop (deterministic positions so recompositions never jitter)
        val sprinkleId = build.sprinkleId
        if (sprinkleId != null && build.scoopFlavorIds.isNotEmpty()) {
            drawSprinkles(sprinkleId, cx, topScoopCenterY, scoopRadius)
        }

        // Illustrated toppings (up to 2)
        if (build.scoopFlavorIds.isNotEmpty()) {
            build.toppingIds.forEachIndexed { idx, toppingId ->
                val bmp = toppingBitmaps[toppingId] ?: return@forEachIndexed
                val offsetX = when {
                    build.toppingIds.size == 1 -> 0f
                    idx == 0 -> -scoopRadius * 0.48f
                    else -> scoopRadius * 0.48f
                }
                val topTargetH = when (toppingId) {
                    "topping_wafer_roll", "topping_umbrella" -> unit * 0.24f
                    "topping_whipped_cloud" -> unit * 0.16f
                    else -> unit * 0.18f
                }
                val anchorY = when (toppingId) {
                    "topping_whipped_cloud" -> topScoopCenterY - scoopRadius * 0.50f
                    "topping_wafer_roll", "topping_umbrella" -> topScoopCenterY - scoopRadius * 0.12f
                    else -> topScoopCenterY - scoopRadius * 0.58f
                }
                drawSpriteCenteredBottom(bmp, cx + offsetX, anchorY, topTargetH)
            }
        }

        // Celebration sparkle confetti burst
        if (confettiProgress.value < 0.99f) {
            drawConfettiBurst(cx, h * 0.42f, unit, confettiProgress.value)
        }
    }
}

private fun DrawScope.drawSpriteCenteredBottom(
    bitmap: ImageBitmap,
    cx: Float,
    bottomY: Float,
    targetHeight: Float
) {
    val drawH = targetHeight.roundToInt().coerceAtLeast(1)
    val aspect = bitmap.width.toFloat() / bitmap.height.toFloat().coerceAtLeast(1f)
    val drawW = (drawH * aspect).roundToInt().coerceAtLeast(1)
    drawImage(
        image = bitmap,
        dstOffset = IntOffset((cx - drawW / 2f).roundToInt(), (bottomY - drawH).roundToInt()),
        dstSize = IntSize(drawW, drawH)
    )
}

private fun DrawScope.drawScoop(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    flavorId: String
) {
    val shadowTone = Color(
        red = (color.red * 0.84f).coerceIn(0f, 1f),
        green = (color.green * 0.80f).coerceIn(0f, 1f),
        blue = (color.blue * 0.82f).coerceIn(0f, 1f)
    )
    val scoopBrush = Brush.radialGradient(
        colors = listOf(Color.White.copy(alpha = 0.35f), color, shadowTone),
        center = Offset(cx - radius * 0.32f, cy - radius * 0.38f),
        radius = radius * 1.45f
    )
    val outlineColor = CovePalette.WarmInk.copy(alpha = 0.32f)

    // Scalloped fluffy rim along bottom
    for (i in -2..2) {
        val sx = cx + i * radius * 0.36f
        val sy = cy + radius * 0.48f
        drawCircle(color = shadowTone, radius = radius * 0.34f, center = Offset(sx, sy))
        drawCircle(color = outlineColor, radius = radius * 0.34f, center = Offset(sx, sy), style = Stroke(width = 2.5f))
    }
    // Main round scoop body with soft gouache-like radial shading
    drawCircle(color = color, radius = radius, center = Offset(cx, cy))
    drawCircle(brush = scoopBrush, radius = radius, center = Offset(cx, cy))
    drawCircle(color = outlineColor, radius = radius, center = Offset(cx, cy), style = Stroke(width = 3f))
    // Soft highlight crescent
    drawOval(
        color = Color.White.copy(alpha = 0.48f),
        topLeft = Offset(cx - radius * 0.60f, cy - radius * 0.66f),
        size = Size(radius * 0.62f, radius * 0.30f)
    )
    // Flavor speckles
    val speckleColor = when (flavorId) {
        "flavor_mint_seafoam" -> Color(0xFF4A3746).copy(alpha = 0.55f)
        "flavor_strawberry_wave" -> Color(0xFFD94A76).copy(alpha = 0.45f)
        "flavor_matcha_kelp" -> Color(0xFF567D46).copy(alpha = 0.45f)
        "flavor_blueberry_splash" -> Color(0xFF4C63B6).copy(alpha = 0.45f)
        else -> null
    }
    if (speckleColor != null) {
        val offsets = listOf(
            Offset(-0.4f, -0.1f), Offset(0.35f, -0.25f), Offset(-0.15f, 0.25f),
            Offset(0.45f, 0.2f), Offset(0.05f, -0.45f)
        )
        offsets.forEach { o ->
            drawCircle(
                color = speckleColor,
                radius = radius * 0.065f,
                center = Offset(cx + o.x * radius, cy + o.y * radius)
            )
        }
    }
}

private fun DrawScope.drawSyrupDrizzle(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    progress: Float
) {
    val span = radius * 1.56f * progress.coerceIn(0f, 1f)
    val startX = cx - radius * 0.78f
    val baseY = cy - radius * 0.24f
    val path = Path().apply {
        moveTo(startX, baseY)
        val steps = 40
        for (i in 1..steps) {
            val t = i.toFloat() / steps
            val x = startX + span * t
            val y = baseY + sin(t * 3.5f * Math.PI).toFloat() * radius * 0.24f
            lineTo(x, y)
        }
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = radius * 0.24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawPath(
        path = path,
        color = Color.White.copy(alpha = 0.28f),
        style = Stroke(width = radius * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawSprinkles(
    sprinkleId: String,
    cx: Float,
    cy: Float,
    radius: Float
) {
    val rng = Random(sprinkleId.hashCode())
    val colors = when (sprinkleId) {
        "sprinkle_pastel_stars" -> listOf(Color(0xFFFFD166), Color(0xFFC8B6FF), Color(0xFFFF9EB5))
        "sprinkle_shimmer_pearls" -> listOf(Color(0xFFFFFFFF), Color(0xFFA8E0F0), Color(0xFFFFF4D6))
        else -> listOf(Color(0xFFFF7B89), Color(0xFF58C4B0), Color(0xFFFFD166), Color(0xFF8AA8FF))
    }
    repeat(14) { idx ->
        val angle = rng.nextDouble(0.0, 2.0 * Math.PI)
        val dist = rng.nextDouble(0.12, 0.72) * radius
        val px = cx + (cos(angle) * dist).toFloat()
        val py = cy - radius * 0.16f + (sin(angle) * dist * 0.65).toFloat()
        val c = colors[idx % colors.size]
        if (sprinkleId == "sprinkle_shimmer_pearls") {
            drawCircle(c, radius * 0.075f, Offset(px, py))
        } else {
            drawRoundRect(
                color = c,
                topLeft = Offset(px - radius * 0.08f, py - radius * 0.04f),
                size = Size(radius * 0.16f, radius * 0.08f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
    }
}

private fun DrawScope.drawConfettiBurst(cx: Float, cy: Float, unit: Float, t: Float) {
    val colors = listOf(CovePalette.CoralBerry, CovePalette.MintSeafoam, CovePalette.ShellGold, Color(0xFF8AA8FF))
    val rng = Random(99)
    val alpha = (1f - t).coerceIn(0f, 1f)
    repeat(18) { i ->
        val angle = rng.nextDouble(0.0, 2.0 * Math.PI)
        val dist = unit * (0.12f + t * rng.nextFloat() * 0.48f)
        val px = cx + (cos(angle) * dist).toFloat()
        val py = cy + (sin(angle) * dist).toFloat() + t * t * unit * 0.22f
        drawCircle(
            color = colors[i % colors.size].copy(alpha = alpha),
            radius = unit * 0.025f * (1f - t * 0.4f),
            center = Offset(px, py)
        )
    }
}
