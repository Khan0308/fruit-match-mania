package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.FruitType
import com.example.model.ObstacleType
import com.example.model.SpecialType
import com.example.ui.theme.CrateWoodDark
import com.example.ui.theme.CrateWoodLight
import com.example.ui.theme.IceCrystalDeep
import com.example.ui.theme.IceCrystalLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FruitMiniIcon(
    fruit: FruitType,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    highContrast: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        drawFruitShape(
            fruit = fruit,
            special = SpecialType.NONE,
            pulse = 0f,
            highContrast = highContrast
        )
    }
}

@Composable
fun ObstacleMiniIcon(
    obstacle: ObstacleType,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        drawObstacleOverlay(obstacle, isMini = true)
    }
}

fun DrawScope.drawTileVisual(
    fruit: FruitType?,
    special: SpecialType,
    obstacle: ObstacleType,
    pulse: Float,
    highContrast: Boolean
) {
    if (obstacle == ObstacleType.CRATE) {
        drawObstacleOverlay(ObstacleType.CRATE, isMini = false)
        return
    }
    if (fruit != null) {
        drawFruitShape(
            fruit = fruit,
            special = special,
            pulse = pulse,
            highContrast = highContrast
        )
    }
    if (obstacle == ObstacleType.ICE_1 || obstacle == ObstacleType.ICE_2) {
        drawObstacleOverlay(obstacle, isMini = false)
    }
}

fun DrawScope.drawFruitShape(
    fruit: FruitType,
    special: SpecialType,
    pulse: Float,
    highContrast: Boolean
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.52f
    val r = minOf(w, h) * 0.37f

    // Soft drop shadow beneath fruit
    drawOval(
        color = Color.Black.copy(alpha = 0.24f),
        topLeft = Offset(cx - r * 0.82f, cy + r * 0.65f),
        size = Size(r * 1.64f, r * 0.42f)
    )

    if (special == SpecialType.RAINBOW) {
        drawRainbowFruit(cx, cy, r, pulse)
        return
    }

    when (fruit) {
        FruitType.STRAWBERRY -> {
            val path = Path().apply {
                moveTo(cx, cy + r * 1.05f)
                cubicTo(cx - r * 1.1f, cy + r * 0.35f, cx - r * 0.98f, cy - r * 0.78f, cx, cy - r * 0.62f)
                cubicTo(cx + r * 0.98f, cy - r * 0.78f, cx + r * 1.1f, cy + r * 0.35f, cx, cy + r * 1.05f)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFF728A), Color(0xFFFF244C), Color(0xFFC00D32)),
                    center = Offset(cx - r * 0.25f, cy - r * 0.25f),
                    radius = r * 1.5f
                )
            )
            drawPath(
                path = path,
                color = Color(0xFF8C0621),
                style = Stroke(width = w * 0.03f, join = StrokeJoin.Round)
            )
            // Golden seeds
            val seeds = listOf(
                Offset(-0.34f, -0.18f), Offset(0.32f, -0.18f),
                Offset(0f, 0.0f), Offset(-0.28f, 0.28f),
                Offset(0.28f, 0.26f), Offset(0f, 0.55f)
            )
            seeds.forEach { s ->
                drawOval(
                    color = Color(0xFFFFE57F),
                    topLeft = Offset(cx + s.x * r - r * 0.06f, cy + s.y * r - r * 0.09f),
                    size = Size(r * 0.12f, r * 0.18f)
                )
            }
            // Leaf crown
            val leaf = Path().apply {
                moveTo(cx, cy - r * 0.55f)
                lineTo(cx - r * 0.58f, cy - r * 0.85f)
                lineTo(cx - r * 0.22f, cy - r * 0.76f)
                lineTo(cx, cy - r * 1.05f)
                lineTo(cx + r * 0.22f, cy - r * 0.76f)
                lineTo(cx + r * 0.58f, cy - r * 0.85f)
                close()
            }
            drawPath(leaf, color = Color(0xFF4AD942))
            drawPath(leaf, color = Color(0xFF1D7A1A), style = Stroke(width = w * 0.025f, join = StrokeJoin.Round))
        }

        FruitType.ORANGE -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFCC66), Color(0xFFFF8800), Color(0xFFD65400)),
                    center = Offset(cx - r * 0.28f, cy - r * 0.28f),
                    radius = r * 1.35f
                ),
                radius = r * 0.96f,
                center = Offset(cx, cy + r * 0.05f)
            )
            drawCircle(
                color = Color(0xFFA63E00),
                radius = r * 0.96f,
                center = Offset(cx, cy + r * 0.05f),
                style = Stroke(width = w * 0.03f)
            )
            // Citrus pores
            listOf(Offset(0.35f, 0.22f), Offset(0.48f, 0.04f), Offset(0.28f, 0.44f)).forEach {
                drawCircle(Color(0xFFE06000), radius = r * 0.05f, center = Offset(cx + it.x * r, cy + it.y * r))
            }
            // Leaf & stem
            drawLine(
                color = Color(0xFF5D3A1A),
                start = Offset(cx, cy - r * 0.82f),
                end = Offset(cx + r * 0.08f, cy - r * 1.05f),
                strokeWidth = w * 0.045f,
                cap = StrokeCap.Round
            )
            val leaf = Path().apply {
                moveTo(cx + r * 0.04f, cy - r * 0.88f)
                quadraticTo(cx + r * 0.58f, cy - r * 1.15f, cx + r * 0.62f, cy - r * 0.72f)
                quadraticTo(cx + r * 0.28f, cy - r * 0.65f, cx + r * 0.04f, cy - r * 0.88f)
                close()
            }
            drawPath(leaf, color = Color(0xFF4CD944))
            drawPath(leaf, color = Color(0xFF1F7D1A), style = Stroke(width = w * 0.022f))
        }

        FruitType.LEMON -> {
            rotate(degrees = -22f, pivot = Offset(cx, cy)) {
                val lemonPath = Path().apply {
                    moveTo(cx - r * 1.08f, cy)
                    cubicTo(cx - r * 0.65f, cy - r * 0.86f, cx + r * 0.65f, cy - r * 0.86f, cx + r * 1.08f, cy)
                    cubicTo(cx + r * 0.65f, cy + r * 0.86f, cx - r * 0.65f, cy + r * 0.86f, cx - r * 1.08f, cy)
                    close()
                }
                drawPath(
                    path = lemonPath,
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFFF9E), Color(0xFFFFD819), Color(0xFFE5A400)),
                        center = Offset(cx - r * 0.22f, cy - r * 0.25f),
                        radius = r * 1.35f
                    )
                )
                drawPath(
                    path = lemonPath,
                    color = Color(0xFFB37A00),
                    style = Stroke(width = w * 0.03f, join = StrokeJoin.Round)
                )
            }
        }

        FruitType.GREEN_APPLE -> {
            val applePath = Path().apply {
                moveTo(cx, cy - r * 0.68f)
                cubicTo(cx - r * 0.62f, cy - r * 1.0f, cx - r * 1.1f, cy - r * 0.25f, cx - r * 0.86f, cy + r * 0.52f)
                cubicTo(cx - r * 0.6f, cy + r * 1.04f, cx - r * 0.14f, cy + r * 0.94f, cx, cy + r * 0.82f)
                cubicTo(cx + r * 0.14f, cy + r * 0.94f, cx + r * 0.6f, cy + r * 1.04f, cx + r * 0.86f, cy + r * 0.52f)
                cubicTo(cx + r * 1.1f, cy - r * 0.25f, cx + r * 0.62f, cy - r * 1.0f, cx, cy - r * 0.68f)
                close()
            }
            drawPath(
                path = applePath,
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFB8FF9E), Color(0xFF47D93F), Color(0xFF1E961A)),
                    center = Offset(cx - r * 0.28f, cy - r * 0.25f),
                    radius = r * 1.4f
                )
            )
            drawPath(applePath, color = Color(0xFF136910), style = Stroke(width = w * 0.03f, join = StrokeJoin.Round))
            drawLine(
                color = Color(0xFF6B3E1D),
                start = Offset(cx, cy - r * 0.66f),
                end = Offset(cx + r * 0.12f, cy - r * 1.02f),
                strokeWidth = w * 0.045f,
                cap = StrokeCap.Round
            )
            val leaf = Path().apply {
                moveTo(cx + r * 0.05f, cy - r * 0.85f)
                quadraticTo(cx + r * 0.54f, cy - r * 1.12f, cx + r * 0.55f, cy - r * 0.72f)
                close()
            }
            drawPath(leaf, color = Color(0xFF7CF25A))
        }

        FruitType.BLUEBERRY -> {
            // Plump grape/blueberry cluster of 3 overlapping berries for rich silhouette!
            val berries = listOf(
                Triple(cx - r * 0.36f, cy - r * 0.08f, r * 0.56f),
                Triple(cx + r * 0.36f, cy - r * 0.08f, r * 0.56f),
                Triple(cx, cy + r * 0.32f, r * 0.60f),
                Triple(cx, cy - r * 0.36f, r * 0.54f)
            )
            berries.forEach { (bx, by, br) ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFB4A3FF), Color(0xFF6842FF), Color(0xFF3A1DA8)),
                        center = Offset(bx - br * 0.3f, by - br * 0.3f),
                        radius = br * 1.3f
                    ),
                    radius = br,
                    center = Offset(bx, by)
                )
                drawCircle(
                    color = Color(0xFF281078),
                    radius = br,
                    center = Offset(bx, by),
                    style = Stroke(width = w * 0.024f)
                )
            }
            // Small green leaf at top
            val leaf = Path().apply {
                moveTo(cx, cy - r * 0.85f)
                quadraticTo(cx + r * 0.45f, cy - r * 1.15f, cx + r * 0.5f, cy - r * 0.78f)
                close()
            }
            drawPath(leaf, color = Color(0xFF5CE655))
        }

        FruitType.WATERMELON -> {
            // Juicy crescent watermelon slice!
            val rindPath = Path().apply {
                moveTo(cx - r * 1.02f, cy - r * 0.32f)
                cubicTo(cx - r * 0.88f, cy + r * 1.04f, cx + r * 0.88f, cy + r * 1.04f, cx + r * 1.02f, cy - r * 0.32f)
                close()
            }
            drawPath(rindPath, color = Color(0xFF28B446))
            drawPath(rindPath, color = Color(0xFF136E26), style = Stroke(width = w * 0.03f, join = StrokeJoin.Round))

            val innerPath = Path().apply {
                moveTo(cx - r * 0.88f, cy - r * 0.32f)
                cubicTo(cx - r * 0.72f, cy + r * 0.82f, cx + r * 0.72f, cy + r * 0.82f, cx + r * 0.88f, cy - r * 0.32f)
                close()
            }
            drawPath(
                path = innerPath,
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFF8BC2), Color(0xFFFF388E), Color(0xFFD11164)),
                    center = Offset(cx, cy),
                    radius = r
                )
            )
            // Dark watermelon seeds
            listOf(
                Offset(-0.32f, 0.0f),
                Offset(0f, 0.22f),
                Offset(0.32f, 0.0f)
            ).forEach { s ->
                drawOval(
                    color = Color(0xFF331822),
                    topLeft = Offset(cx + s.x * r - r * 0.055f, cy + s.y * r - r * 0.09f),
                    size = Size(r * 0.11f, r * 0.18f)
                )
            }
        }
    }

    // Glossy specular shine arc
    drawOval(
        color = Color.White.copy(alpha = 0.55f),
        topLeft = Offset(cx - r * 0.52f, cy - r * 0.45f),
        size = Size(r * 0.46f, r * 0.24f)
    )

    // Special Rocket / Bomb visual overlays
    when (special) {
        SpecialType.ROCKET_H -> {
            drawRocketStripe(cx, cy, r, horizontal = true, pulse = pulse)
        }
        SpecialType.ROCKET_V -> {
            drawRocketStripe(cx, cy, r, horizontal = false, pulse = pulse)
        }
        SpecialType.BOMB -> {
            drawBombAura(cx, cy, r, pulse)
        }
        else -> Unit
    }

    // Optional high-contrast mini symbol badge for accessibility
    if (highContrast) {
        drawHighContrastBadge(fruit, cx, cy, r)
    }
}

private fun DrawScope.drawRocketStripe(
    cx: Float,
    cy: Float,
    r: Float,
    horizontal: Boolean,
    pulse: Float
) {
    val glowAlpha = 0.55f + 0.35f * sin(pulse * 2f * PI).toFloat()
    val strokeW = r * 0.26f
    if (horizontal) {
        drawLine(
            color = Color.White.copy(alpha = glowAlpha),
            start = Offset(cx - r * 1.15f, cy),
            end = Offset(cx + r * 1.15f, cy),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        // Left & Right arrowheads
        val leftArrow = Path().apply {
            moveTo(cx - r * 1.25f, cy)
            lineTo(cx - r * 0.85f, cy - r * 0.28f)
            lineTo(cx - r * 0.85f, cy + r * 0.28f)
            close()
        }
        val rightArrow = Path().apply {
            moveTo(cx + r * 1.25f, cy)
            lineTo(cx + r * 0.85f, cy - r * 0.28f)
            lineTo(cx + r * 0.85f, cy + r * 0.28f)
            close()
        }
        drawPath(leftArrow, Color(0xFFFFEE58))
        drawPath(rightArrow, Color(0xFFFFEE58))
    } else {
        drawLine(
            color = Color.White.copy(alpha = glowAlpha),
            start = Offset(cx, cy - r * 1.15f),
            end = Offset(cx, cy + r * 1.15f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        val upArrow = Path().apply {
            moveTo(cx, cy - r * 1.25f)
            lineTo(cx - r * 0.28f, cy - r * 0.85f)
            lineTo(cx + r * 0.28f, cy - r * 0.85f)
            close()
        }
        val downArrow = Path().apply {
            moveTo(cx, cy + r * 1.25f)
            lineTo(cx - r * 0.28f, cy + r * 0.85f)
            lineTo(cx + r * 0.28f, cy + r * 0.85f)
            close()
        }
        drawPath(upArrow, Color(0xFFFFEE58))
        drawPath(downArrow, Color(0xFFFFEE58))
    }
}

private fun DrawScope.drawBombAura(cx: Float, cy: Float, r: Float, pulse: Float) {
    val ringScale = 1.02f + 0.14f * sin(pulse * 2f * PI).toFloat()
    drawCircle(
        color = Color(0xFFFFD54F).copy(alpha = 0.85f),
        radius = r * ringScale,
        center = Offset(cx, cy),
        style = Stroke(width = r * 0.18f)
    )
    // Fuse spark on top right
    drawCircle(
        color = Color(0xFFFF6D00),
        radius = r * 0.24f,
        center = Offset(cx + r * 0.72f, cy - r * 0.72f)
    )
    drawCircle(
        color = Color.White,
        radius = r * 0.12f,
        center = Offset(cx + r * 0.72f, cy - r * 0.72f)
    )
}

private fun DrawScope.drawRainbowFruit(cx: Float, cy: Float, r: Float, pulse: Float) {
    val colors = listOf(
        Color(0xFFFF3355),
        Color(0xFFFF9800),
        Color(0xFFFFEA00),
        Color(0xFF4CD944),
        Color(0xFF29B6F6),
        Color(0xFF8E24AA),
        Color(0xFFFF3355)
    )
    rotate(degrees = pulse * 360f, pivot = Offset(cx, cy)) {
        drawCircle(
            brush = Brush.sweepGradient(colors = colors, center = Offset(cx, cy)),
            radius = r * 1.02f,
            center = Offset(cx, cy)
        )
    }
    drawCircle(
        color = Color.White,
        radius = r * 1.02f,
        center = Offset(cx, cy),
        style = Stroke(width = r * 0.14f)
    )
    // Inner glowing star
    val star = Path().apply {
        val outer = r * 0.55f
        val inner = r * 0.24f
        for (i in 0 until 10) {
            val angle = (i * 36.0 - 90.0) * PI / 180.0
            val rad = if (i % 2 == 0) outer else inner
            val px = cx + (cos(angle) * rad).toFloat()
            val py = cy + (sin(angle) * rad).toFloat()
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(star, Color.White.copy(alpha = 0.92f))
}

private fun DrawScope.drawHighContrastBadge(fruit: FruitType, cx: Float, cy: Float, r: Float) {
    val bx = cx + r * 0.62f
    val by = cy + r * 0.62f
    val br = r * 0.30f
    drawCircle(Color.Black.copy(alpha = 0.75f), radius = br, center = Offset(bx, by))
    when (fruit) {
        FruitType.STRAWBERRY -> drawCircle(Color.White, radius = br * 0.45f, center = Offset(bx, by))
        FruitType.ORANGE -> drawRect(Color.White, topLeft = Offset(bx - br * 0.4f, by - br * 0.4f), size = Size(br * 0.8f, br * 0.8f))
        FruitType.LEMON -> {
            val tri = Path().apply {
                moveTo(bx, by - br * 0.5f)
                lineTo(bx - br * 0.45f, by + br * 0.4f)
                lineTo(bx + br * 0.45f, by + br * 0.4f)
                close()
            }
            drawPath(tri, Color.White)
        }
        FruitType.GREEN_APPLE -> {
            drawLine(Color.White, Offset(bx - br * 0.45f, by), Offset(bx + br * 0.45f, by), strokeWidth = 3f)
            drawLine(Color.White, Offset(bx, by - br * 0.45f), Offset(bx, by + br * 0.45f), strokeWidth = 3f)
        }
        FruitType.BLUEBERRY -> {
            val dia = Path().apply {
                moveTo(bx, by - br * 0.52f)
                lineTo(bx + br * 0.52f, by)
                lineTo(bx, by + br * 0.52f)
                lineTo(bx - br * 0.52f, by)
                close()
            }
            drawPath(dia, Color.White)
        }
        FruitType.WATERMELON -> {
            drawCircle(Color.White, radius = br * 0.5f, center = Offset(bx, by), style = Stroke(width = 2.5f))
        }
    }
}

private fun DrawScope.drawObstacleOverlay(obstacle: ObstacleType, isMini: Boolean) {
    val w = size.width
    val h = size.height
    val pad = if (isMini) w * 0.08f else w * 0.06f

    when (obstacle) {
        ObstacleType.ICE_1, ObstacleType.ICE_2 -> {
            val alpha = if (obstacle == ObstacleType.ICE_2) 0.62f else 0.36f
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        IceCrystalLight.copy(alpha = alpha + 0.15f),
                        IceCrystalDeep.copy(alpha = alpha)
                    )
                ),
                topLeft = Offset(pad, pad),
                size = Size(w - pad * 2, h - pad * 2),
                cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = if (obstacle == ObstacleType.ICE_2) 0.9f else 0.65f),
                topLeft = Offset(pad, pad),
                size = Size(w - pad * 2, h - pad * 2),
                cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
                style = Stroke(width = if (obstacle == ObstacleType.ICE_2) w * 0.08f else w * 0.045f)
            )
            if (obstacle == ObstacleType.ICE_2) {
                // Criss-cross crystal frost lines
                drawLine(
                    color = Color.White.copy(alpha = 0.75f),
                    start = Offset(w * 0.22f, h * 0.22f),
                    end = Offset(w * 0.78f, h * 0.78f),
                    strokeWidth = w * 0.045f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.75f),
                    start = Offset(w * 0.78f, h * 0.22f),
                    end = Offset(w * 0.22f, h * 0.78f),
                    strokeWidth = w * 0.045f,
                    cap = StrokeCap.Round
                )
            }
        }
        ObstacleType.CRATE -> {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(CrateWoodLight, CrateWoodDark)),
                topLeft = Offset(pad, pad),
                size = Size(w - pad * 2, h - pad * 2),
                cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
            )
            drawRoundRect(
                color = Color(0xFF542B0E),
                topLeft = Offset(pad, pad),
                size = Size(w - pad * 2, h - pad * 2),
                cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                style = Stroke(width = w * 0.06f)
            )
            // Wooden cross brace
            drawLine(
                color = Color(0xFF542B0E),
                start = Offset(pad * 2, pad * 2),
                end = Offset(w - pad * 2, h - pad * 2),
                strokeWidth = w * 0.07f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF542B0E),
                start = Offset(w - pad * 2, pad * 2),
                end = Offset(pad * 2, h - pad * 2),
                strokeWidth = w * 0.07f,
                cap = StrokeCap.Round
            )
        }
        ObstacleType.NONE -> Unit
    }
}
