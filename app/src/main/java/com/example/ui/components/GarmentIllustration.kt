package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import com.example.model.GarmentItem
import com.example.model.GarmentPattern
import com.example.model.GarmentSilhouette

/**
 * Crisp bespoke vector-style garment illustration drawn directly on Canvas,
 * dynamically reflecting each item's exact silhouette, color, accent, and fabric pattern.
 */
@Composable
fun GarmentIllustration(
    item: GarmentItem,
    modifier: Modifier = Modifier,
    backdropColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
) {
    val primary = Color(item.primaryColorHex or 0xFF000000L)
    val secondary = Color(item.secondaryColorHex or 0xFF000000L)
    val outline = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backdropColor)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
        ) {
            when (item.silhouette) {
                GarmentSilhouette.CREW_TEE -> drawTee(primary, secondary, outline, item.pattern, isPolo = false)
                GarmentSilhouette.POLO -> drawTee(primary, secondary, outline, item.pattern, isPolo = true)
                GarmentSilhouette.CROP_BLOUSE -> drawCropBlouse(primary, secondary, outline)
                GarmentSilhouette.DRESS_SHIRT -> drawLongTop(primary, secondary, outline, isHoodie = false, isSweater = false)
                GarmentSilhouette.HOODIE -> drawLongTop(primary, secondary, outline, isHoodie = true, isSweater = false)
                GarmentSilhouette.KNIT_SWEATER -> drawLongTop(primary, secondary, outline, isHoodie = false, isSweater = true)
                GarmentSilhouette.BLAZER -> drawOuterwear(primary, secondary, outline, isBlazer = true, isBomber = false)
                GarmentSilhouette.DENIM_JACKET -> drawOuterwear(primary, secondary, outline, isBlazer = false, isBomber = false)
                GarmentSilhouette.BOMBER_JACKET -> drawOuterwear(primary, secondary, outline, isBlazer = false, isBomber = true)
                GarmentSilhouette.CARDIGAN -> drawOuterwear(primary, secondary, outline, isBlazer = true, isBomber = false, isCardigan = true)
                GarmentSilhouette.TROUSERS,
                GarmentSilhouette.STRAIGHT_JEANS,
                GarmentSilhouette.CHINOS -> drawPants(primary, secondary, outline, isJogger = false, isCuffed = item.silhouette == GarmentSilhouette.STRAIGHT_JEANS)
                GarmentSilhouette.JOGGERS -> drawPants(primary, secondary, outline, isJogger = true, isCuffed = true)
                GarmentSilhouette.TAILORED_SHORTS -> drawShorts(primary, secondary, outline)
                GarmentSilhouette.PLEATED_SKIRT -> drawSkirt(primary, secondary, outline, isMidi = false)
                GarmentSilhouette.MIDI_SKIRT -> drawSkirt(primary, secondary, outline, isMidi = true)
                GarmentSilhouette.SNEAKERS,
                GarmentSilhouette.CHUNKY_SNEAKERS -> drawSneaker(primary, secondary, outline, isChunky = item.silhouette == GarmentSilhouette.CHUNKY_SNEAKERS)
                GarmentSilhouette.LOAFERS -> drawLoafer(primary, secondary, outline)
                GarmentSilhouette.CHELSEA_BOOTS -> drawBoot(primary, secondary, outline)
                GarmentSilhouette.HEELS -> drawHeel(primary, secondary, outline)
                GarmentSilhouette.CROSSBODY_BAG -> drawCrossbodyBag(primary, secondary, outline)
                GarmentSilhouette.TOTE_BAG -> drawToteBag(primary, secondary, outline)
                GarmentSilhouette.BASEBALL_CAP -> drawCap(primary, secondary, outline)
                GarmentSilhouette.LEATHER_BELT -> drawBelt(primary, secondary, outline)
                GarmentSilhouette.SUNGLASSES -> drawSunglasses(primary, secondary, outline)
            }
        }
    }
}

private fun DrawScope.drawPatternOverlay(path: Path, pattern: GarmentPattern, secondary: Color) {
    if (pattern == GarmentPattern.SOLID) return
    clipPath(path) {
        when (pattern) {
            GarmentPattern.BRETON_STRIPE -> {
                val count = 8
                val step = size.height / count
                for (i in 1 until count step 2) {
                    drawRect(
                        color = secondary,
                        topLeft = Offset(0f, i * step),
                        size = Size(size.width, step * 0.42f)
                    )
                }
            }
            GarmentPattern.RIBBED_KNIT -> {
                val lines = 12
                val dx = size.width / lines
                for (i in 1 until lines) {
                    drawLine(
                        color = secondary.copy(alpha = 0.28f),
                        start = Offset(i * dx, 0f),
                        end = Offset(i * dx, size.height),
                        strokeWidth = 1.5f
                    )
                }
            }
            GarmentPattern.PLAID_CHECK -> {
                val step = size.width / 6f
                for (i in 1..5) {
                    drawLine(secondary.copy(alpha = 0.28f), Offset(i * step, 0f), Offset(i * step, size.height), 1.5f)
                    drawLine(secondary.copy(alpha = 0.28f), Offset(0f, i * step), Offset(size.width, i * step), 1.5f)
                }
            }
            GarmentPattern.DENIM_WASH -> {
                drawRect(
                    color = Color.White.copy(alpha = 0.14f),
                    topLeft = Offset(size.width * 0.28f, size.height * 0.15f),
                    size = Size(size.width * 0.44f, size.height * 0.6f)
                )
            }
            else -> {}
        }
    }
}

private fun DrawScope.drawTee(
    primary: Color,
    secondary: Color,
    outline: Color,
    pattern: GarmentPattern,
    isPolo: Boolean
) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.34f, h * 0.14f)
        quadraticTo(w * 0.50f, h * 0.23f, w * 0.66f, h * 0.14f)
        lineTo(w * 0.92f, h * 0.28f)
        lineTo(w * 0.82f, h * 0.46f)
        lineTo(w * 0.72f, h * 0.41f)
        lineTo(w * 0.72f, h * 0.88f)
        lineTo(w * 0.28f, h * 0.88f)
        lineTo(w * 0.28f, h * 0.41f)
        lineTo(w * 0.18f, h * 0.46f)
        lineTo(w * 0.08f, h * 0.28f)
        close()
    }
    drawPath(path, primary)
    drawPatternOverlay(path, pattern, secondary)
    drawPath(path, outline, style = Stroke(width = 2.2f, join = StrokeJoin.Round))

    if (isPolo) {
        // Collar wings + placket
        val collar = Path().apply {
            moveTo(w * 0.34f, h * 0.14f)
            lineTo(w * 0.44f, h * 0.27f)
            lineTo(w * 0.50f, h * 0.21f)
            lineTo(w * 0.56f, h * 0.27f)
            lineTo(w * 0.66f, h * 0.14f)
            close()
        }
        drawPath(collar, secondary)
        drawLine(secondary, Offset(w * 0.50f, h * 0.21f), Offset(w * 0.50f, h * 0.38f), strokeWidth = 3f)
    } else {
        // Crew neck rib
        drawArc(
            color = secondary,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.34f, h * 0.08f),
            size = Size(w * 0.32f, h * 0.14f),
            style = Stroke(width = 3.5f)
        )
    }
}

private fun DrawScope.drawCropBlouse(primary: Color, secondary: Color, outline: Color) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.33f, h * 0.22f)
        lineTo(w * 0.37f, h * 0.33f)
        lineTo(w * 0.63f, h * 0.33f)
        lineTo(w * 0.67f, h * 0.22f)
        lineTo(w * 0.88f, h * 0.30f)
        lineTo(w * 0.82f, h * 0.48f)
        lineTo(w * 0.72f, h * 0.44f)
        lineTo(w * 0.70f, h * 0.76f)
        lineTo(w * 0.30f, h * 0.76f)
        lineTo(w * 0.28f, h * 0.44f)
        lineTo(w * 0.18f, h * 0.48f)
        lineTo(w * 0.12f, h * 0.30f)
        close()
    }
    drawPath(path, primary)
    drawPatternOverlay(path, GarmentPattern.RIBBED_KNIT, secondary)
    drawPath(path, outline, style = Stroke(2.2f, join = StrokeJoin.Round))
}

private fun DrawScope.drawLongTop(
    primary: Color,
    secondary: Color,
    outline: Color,
    isHoodie: Boolean,
    isSweater: Boolean
) {
    val w = size.width
    val h = size.height
    val body = Path().apply {
        moveTo(w * 0.35f, h * 0.18f)
        quadraticTo(w * 0.50f, h * 0.25f, w * 0.65f, h * 0.18f)
        lineTo(w * 0.88f, h * 0.28f)
        lineTo(w * 0.94f, h * 0.78f)
        lineTo(w * 0.82f, h * 0.80f)
        lineTo(w * 0.73f, h * 0.42f)
        lineTo(w * 0.73f, h * 0.88f)
        lineTo(w * 0.27f, h * 0.88f)
        lineTo(w * 0.27f, h * 0.42f)
        lineTo(w * 0.18f, h * 0.80f)
        lineTo(w * 0.06f, h * 0.78f)
        lineTo(w * 0.12f, h * 0.28f)
        close()
    }
    if (isHoodie) {
        val hood = Path().apply {
            moveTo(w * 0.34f, h * 0.20f)
            quadraticTo(w * 0.50f, h * 0.02f, w * 0.66f, h * 0.20f)
            close()
        }
        drawPath(hood, secondary)
        drawPath(hood, outline, style = Stroke(2f))
    }
    drawPath(body, primary)
    if (isSweater) {
        drawPatternOverlay(body, GarmentPattern.RIBBED_KNIT, secondary)
    }
    drawPath(body, outline, style = Stroke(2.2f, join = StrokeJoin.Round))

    if (isHoodie) {
        // Kangaroo pocket
        drawRoundRect(
            color = secondary,
            topLeft = Offset(w * 0.35f, h * 0.60f),
            size = Size(w * 0.30f, h * 0.18f),
            cornerRadius = CornerRadius(6f, 6f)
        )
    } else if (!isSweater) {
        // Shirt collar & button line
        drawLine(secondary, Offset(w * 0.50f, h * 0.22f), Offset(w * 0.50f, h * 0.86f), 2.5f)
        val collar = Path().apply {
            moveTo(w * 0.35f, h * 0.18f)
            lineTo(w * 0.46f, h * 0.27f)
            lineTo(w * 0.50f, h * 0.21f)
            lineTo(w * 0.54f, h * 0.27f)
            lineTo(w * 0.65f, h * 0.18f)
        }
        drawPath(collar, outline, style = Stroke(2.4f, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawOuterwear(
    primary: Color,
    secondary: Color,
    outline: Color,
    isBlazer: Boolean,
    isBomber: Boolean,
    isCardigan: Boolean = false
) {
    val w = size.width
    val h = size.height
    val bottomY = if (isBlazer) h * 0.90f else h * 0.82f
    val jacket = Path().apply {
        moveTo(w * 0.34f, h * 0.14f)
        lineTo(w * 0.48f, h * 0.44f)
        lineTo(w * 0.52f, h * 0.44f)
        lineTo(w * 0.66f, h * 0.14f)
        lineTo(w * 0.89f, h * 0.24f)
        lineTo(w * 0.94f, h * 0.78f)
        lineTo(w * 0.82f, h * 0.80f)
        lineTo(w * 0.74f, h * 0.40f)
        lineTo(w * 0.74f, bottomY)
        lineTo(w * 0.26f, bottomY)
        lineTo(w * 0.26f, h * 0.40f)
        lineTo(w * 0.18f, h * 0.80f)
        lineTo(w * 0.06f, h * 0.78f)
        lineTo(w * 0.11f, h * 0.24f)
        close()
    }
    drawPath(jacket, primary)
    if (isCardigan) {
        drawPatternOverlay(jacket, GarmentPattern.RIBBED_KNIT, secondary)
    }
    drawPath(jacket, outline, style = Stroke(2.2f, join = StrokeJoin.Round))

    // Front opening seam & lapels
    drawLine(secondary, Offset(w * 0.50f, h * 0.44f), Offset(w * 0.50f, bottomY), 2.5f)
    if (isBlazer) {
        val leftLapel = Path().apply {
            moveTo(w * 0.34f, h * 0.14f)
            lineTo(w * 0.38f, h * 0.34f)
            lineTo(w * 0.49f, h * 0.45f)
            close()
        }
        val rightLapel = Path().apply {
            moveTo(w * 0.66f, h * 0.14f)
            lineTo(w * 0.62f, h * 0.34f)
            lineTo(w * 0.51f, h * 0.45f)
            close()
        }
        drawPath(leftLapel, secondary.copy(alpha = 0.7f))
        drawPath(rightLapel, secondary.copy(alpha = 0.7f))
    } else if (isBomber) {
        drawRect(secondary, Offset(w * 0.26f, bottomY - h * 0.06f), Size(w * 0.48f, h * 0.06f))
    }
}

private fun DrawScope.drawPants(
    primary: Color,
    secondary: Color,
    outline: Color,
    isJogger: Boolean,
    isCuffed: Boolean
) {
    val w = size.width
    val h = size.height
    val ankleWidth = if (isJogger) 0.12f else 0.18f
    val path = Path().apply {
        moveTo(w * 0.28f, h * 0.08f)
        lineTo(w * 0.72f, h * 0.08f)
        lineTo(w * (0.55f + ankleWidth), h * 0.90f)
        lineTo(w * 0.54f, h * 0.90f)
        lineTo(w * 0.50f, h * 0.40f)
        lineTo(w * 0.46f, h * 0.90f)
        lineTo(w * (0.45f - ankleWidth), h * 0.90f)
        close()
    }
    drawPath(path, primary)
    drawPath(path, outline, style = Stroke(2.2f, join = StrokeJoin.Round))
    drawLine(secondary, Offset(w * 0.28f, h * 0.15f), Offset(w * 0.72f, h * 0.15f), 2.5f)
    if (isCuffed) {
        drawRect(secondary, Offset(w * (0.45f - ankleWidth), h * 0.85f), Size(w * (ankleWidth + 0.01f), h * 0.05f))
        drawRect(secondary, Offset(w * 0.54f, h * 0.85f), Size(w * (ankleWidth + 0.01f), h * 0.05f))
    }
}

private fun DrawScope.drawShorts(primary: Color, secondary: Color, outline: Color) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.25f, h * 0.22f)
        lineTo(w * 0.75f, h * 0.22f)
        lineTo(w * 0.82f, h * 0.76f)
        lineTo(w * 0.54f, h * 0.76f)
        lineTo(w * 0.50f, h * 0.54f)
        lineTo(w * 0.46f, h * 0.76f)
        lineTo(w * 0.18f, h * 0.76f)
        close()
    }
    drawPath(path, primary)
    drawPath(path, outline, style = Stroke(2.2f, join = StrokeJoin.Round))
    drawLine(secondary, Offset(w * 0.25f, h * 0.29f), Offset(w * 0.75f, h * 0.29f), 2.5f)
}

private fun DrawScope.drawSkirt(primary: Color, secondary: Color, outline: Color, isMidi: Boolean) {
    val w = size.width
    val h = size.height
    val bottomY = if (isMidi) h * 0.90f else h * 0.74f
    val skirt = Path().apply {
        moveTo(w * 0.30f, h * 0.16f)
        lineTo(w * 0.70f, h * 0.16f)
        lineTo(w * 0.86f, bottomY)
        lineTo(w * 0.14f, bottomY)
        close()
    }
    drawPath(skirt, primary)
    for (i in 1..5) {
        val xTop = w * (0.30f + 0.40f * i / 6f)
        val xBot = w * (0.14f + 0.72f * i / 6f)
        drawLine(secondary.copy(alpha = 0.55f), Offset(xTop, h * 0.20f), Offset(xBot, bottomY), 1.8f)
    }
    drawPath(skirt, outline, style = Stroke(2.2f, join = StrokeJoin.Round))
}

private fun DrawScope.drawSneaker(primary: Color, secondary: Color, outline: Color, isChunky: Boolean) {
    val w = size.width
    val h = size.height
    val soleHeight = if (isChunky) h * 0.18f else h * 0.12f
    val upper = Path().apply {
        moveTo(w * 0.14f, h * 0.42f)
        lineTo(w * 0.32f, h * 0.42f)
        lineTo(w * 0.46f, h * 0.32f)
        lineTo(w * 0.86f, h * 0.56f)
        quadraticTo(w * 0.92f, h * 0.66f, w * 0.86f, h * 0.72f)
        lineTo(w * 0.14f, h * 0.72f)
        close()
    }
    drawPath(upper, primary)
    drawPath(upper, outline, style = Stroke(2f, join = StrokeJoin.Round))
    drawRoundRect(
        color = secondary,
        topLeft = Offset(w * 0.12f, h * 0.70f),
        size = Size(w * 0.78f, soleHeight),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = outline,
        topLeft = Offset(w * 0.12f, h * 0.70f),
        size = Size(w * 0.78f, soleHeight),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(1.8f)
    )
}

private fun DrawScope.drawLoafer(primary: Color, secondary: Color, outline: Color) {
    val w = size.width
    val h = size.height
    val shoe = Path().apply {
        moveTo(w * 0.14f, h * 0.48f)
        quadraticTo(w * 0.26f, h * 0.58f, w * 0.42f, h * 0.44f)
        lineTo(w * 0.56f, h * 0.44f)
        quadraticTo(w * 0.86f, h * 0.54f, w * 0.88f, h * 0.68f)
        lineTo(w * 0.14f, h * 0.70f)
        close()
    }
    drawPath(shoe, primary)
    drawPath(shoe, outline, style = Stroke(2f, join = StrokeJoin.Round))
    drawRect(secondary, Offset(w * 0.44f, h * 0.45f), Size(w * 0.10f, h * 0.10f))
    drawRect(secondary, Offset(w * 0.14f, h * 0.70f), Size(w * 0.74f, h * 0.08f))
}

private fun DrawScope.drawBoot(primary: Color, secondary: Color, outline: Color) {
    val w = size.width
    val h = size.height
    val boot = Path().apply {
        moveTo(w * 0.22f, h * 0.22f)
        lineTo(w * 0.50f, h * 0.22f)
        lineTo(w * 0.52f, h * 0.52f)
        quadraticTo(w * 0.84f, h * 0.58f, w * 0.86f, h * 0.72f)
        lineTo(w * 0.20f, h * 0.72f)
        close()
    }
    drawPath(boot, primary)
    drawPath(boot, outline, style = Stroke(2f, join = StrokeJoin.Round))
    drawRoundRect(secondary, Offset(w * 0.28f, h * 0.28f), Size(w * 0.14f, h * 0.24f), CornerRadius(6f, 6f))
    drawRect(secondary, Offset(w * 0.19f, h * 0.72f), Size(w * 0.68f, h * 0.10f))
}

private fun DrawScope.drawHeel(primary: Color, secondary: Color, outline: Color) {
    val w = size.width
    val h = size.height
    val heel = Path().apply {
        moveTo(w * 0.18f, h * 0.36f)
        quadraticTo(w * 0.36f, h * 0.64f, w * 0.58f, h * 0.52f)
        lineTo(w * 0.88f, h * 0.68f)
        lineTo(w * 0.52f, h * 0.70f)
        lineTo(w * 0.24f, h * 0.54f)
        lineTo(w * 0.24f, h * 0.82f)
        lineTo(w * 0.17f, h * 0.82f)
        close()
    }
    drawPath(heel, primary)
    drawRect(secondary, Offset(w * 0.17f, h * 0.60f), Size(w * 0.07f, h * 0.22f))
    drawPath(heel, outline, style = Stroke(2f, join = StrokeJoin.Round))
}

private fun DrawScope.drawCrossbodyBag(primary: Color, secondary: Color, outline: Color) {
    val w = size.width
    val h = size.height
    drawArc(
        color = primary,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.28f, h * 0.10f),
        size = Size(w * 0.44f, h * 0.44f),
        style = Stroke(width = 4.5f, cap = StrokeCap.Round)
    )
    drawRoundRect(primary, Offset(w * 0.20f, h * 0.36f), Size(w * 0.60f, h * 0.48f), CornerRadius(10f, 10f))
    drawRoundRect(outline, Offset(w * 0.20f, h * 0.36f), Size(w * 0.60f, h * 0.48f), CornerRadius(10f, 10f), style = Stroke(2f))
    drawLine(outline, Offset(w * 0.20f, h * 0.56f), Offset(w * 0.80f, h * 0.56f), 2f)
    drawRoundRect(secondary, Offset(w * 0.44f, h * 0.52f), Size(w * 0.12f, h * 0.09f), CornerRadius(3f, 3f))
}

private fun DrawScope.drawToteBag(primary: Color, secondary: Color, outline: Color) {
    val w = size.width
    val h = size.height
    drawArc(
        color = secondary,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.34f, h * 0.10f),
        size = Size(w * 0.32f, h * 0.38f),
        style = Stroke(width = 5f, cap = StrokeCap.Round)
    )
    drawRoundRect(primary, Offset(w * 0.22f, h * 0.30f), Size(w * 0.56f, h * 0.58f), CornerRadius(6f, 6f))
    drawRect(secondary, Offset(w * 0.22f, h * 0.30f), Size(w * 0.56f, h * 0.08f))
    drawRoundRect(outline, Offset(w * 0.22f, h * 0.30f), Size(w * 0.56f, h * 0.58f), CornerRadius(6f, 6f), style = Stroke(2f))
}

private fun DrawScope.drawCap(primary: Color, secondary: Color, outline: Color) {
    val w = size.width
    val h = size.height
    val dome = Path().apply {
        moveTo(w * 0.18f, h * 0.62f)
        cubicTo(w * 0.18f, h * 0.26f, w * 0.72f, h * 0.26f, w * 0.72f, h * 0.62f)
        close()
    }
    drawPath(dome, primary)
    drawPath(dome, outline, style = Stroke(2f))
    val brim = Path().apply {
        moveTo(w * 0.48f, h * 0.60f)
        quadraticTo(w * 0.86f, h * 0.54f, w * 0.92f, h * 0.68f)
        lineTo(w * 0.18f, h * 0.64f)
        close()
    }
    drawPath(brim, primary)
    drawPath(brim, outline, style = Stroke(2f))
    drawCircle(secondary, radius = 4.5f, center = Offset(w * 0.45f, h * 0.33f))
}

private fun DrawScope.drawBelt(primary: Color, secondary: Color, outline: Color) {
    val w = size.width
    val h = size.height
    drawRoundRect(primary, Offset(w * 0.10f, h * 0.40f), Size(w * 0.80f, h * 0.20f), CornerRadius(6f, 6f))
    drawRoundRect(outline, Offset(w * 0.10f, h * 0.40f), Size(w * 0.80f, h * 0.20f), CornerRadius(6f, 6f), style = Stroke(2f))
    drawRoundRect(secondary, Offset(w * 0.38f, h * 0.34f), Size(w * 0.20f, h * 0.32f), CornerRadius(5f, 5f), style = Stroke(4.5f))
}

private fun DrawScope.drawSunglasses(primary: Color, secondary: Color, outline: Color) {
    val w = size.width
    val h = size.height
    drawRoundRect(primary, Offset(w * 0.12f, h * 0.36f), Size(w * 0.33f, h * 0.26f), CornerRadius(8f, 8f))
    drawRoundRect(primary, Offset(w * 0.55f, h * 0.36f), Size(w * 0.33f, h * 0.26f), CornerRadius(8f, 8f))
    drawRoundRect(secondary, Offset(w * 0.15f, h * 0.40f), Size(w * 0.27f, h * 0.19f), CornerRadius(6f, 6f))
    drawRoundRect(secondary, Offset(w * 0.58f, h * 0.40f), Size(w * 0.27f, h * 0.19f), CornerRadius(6f, 6f))
    drawLine(primary, Offset(w * 0.44f, h * 0.44f), Offset(w * 0.56f, h * 0.44f), strokeWidth = 5f)
    drawRoundRect(outline, Offset(w * 0.12f, h * 0.36f), Size(w * 0.33f, h * 0.26f), CornerRadius(8f, 8f), style = Stroke(1.5f))
    drawRoundRect(outline, Offset(w * 0.55f, h * 0.36f), Size(w * 0.33f, h * 0.26f), CornerRadius(8f, 8f), style = Stroke(1.5f))
}
