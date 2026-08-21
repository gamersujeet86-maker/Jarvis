package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ArcReactorView(
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    isSpeaking: Boolean = false,
    energyLevel: Float = 1.0f
) {
    val infiniteTransition = rememberInfiniteTransition(label = "arc_reactor")

    // Outer ring rotation
    val outerRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isSpeaking) 6000 else 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_rotation"
    )

    // Inner counter-rotation
    val innerRotation by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isSpeaking) 4000 else 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner_rotation"
    )

    // Core pulsing scale & glow
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = if (isSpeaking) 1.15f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isSpeaking) 450 else 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    // Glow alpha
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = if (isSpeaking) 0.95f else 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isSpeaking) 300 else 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val radius = (this.size.minDimension / 2f) - 8.dp.toPx()

            // 1. Ambient Background Halo Glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CyanNeon.copy(alpha = 0.25f * glowAlpha),
                        BlueElectric.copy(alpha = 0.1f * glowAlpha),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius * 1.25f
                ),
                center = center,
                radius = radius * 1.25f
            )

            // 2. Outer Ring with Tech Markings
            rotate(outerRotation, pivot = center) {
                drawCircle(
                    color = CyanBorder.copy(alpha = 0.5f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )

                // Outer Segment notches (12 segments)
                val segments = 12
                for (i in 0 until segments) {
                    val angleDeg = (i * (360f / segments))
                    val angleRad = Math.toRadians(angleDeg.toDouble())
                    val p1 = Offset(
                        center.x + (radius - 6.dp.toPx()) * cos(angleRad).toFloat(),
                        center.y + (radius - 6.dp.toPx()) * sin(angleRad).toFloat()
                    )
                    val p2 = Offset(
                        center.x + (radius + 2.dp.toPx()) * cos(angleRad).toFloat(),
                        center.y + (radius + 2.dp.toPx()) * sin(angleRad).toFloat()
                    )
                    drawLine(
                        color = if (i % 3 == 0) CyanNeon else CyanDim,
                        start = p1,
                        end = p2,
                        strokeWidth = if (i % 3 == 0) 2.5.dp.toPx() else 1.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // 3. Middle Segment Ring
            rotate(innerRotation, pivot = center) {
                val midRadius = radius * 0.78f
                drawCircle(
                    color = BlueElectric.copy(alpha = 0.6f),
                    radius = midRadius,
                    center = center,
                    style = Stroke(width = 1.8.dp.toPx())
                )

                // 8 Arc segments
                val coils = 8
                for (i in 0 until coils) {
                    val angleDeg = (i * (360f / coils))
                    val angleRad = Math.toRadians(angleDeg.toDouble())
                    val p1 = Offset(
                        center.x + (midRadius - 10.dp.toPx()) * cos(angleRad).toFloat(),
                        center.y + (midRadius - 10.dp.toPx()) * sin(angleRad).toFloat()
                    )
                    val p2 = Offset(
                        center.x + (midRadius + 4.dp.toPx()) * cos(angleRad).toFloat(),
                        center.y + (midRadius + 4.dp.toPx()) * sin(angleRad).toFloat()
                    )
                    drawLine(
                        color = if (isSpeaking) GoldStark else CyanBright,
                        start = p1,
                        end = p2,
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Square
                    )
                }
            }

            // 4. Inner Inverted Reactor Triangle (Vibranium Core)
            val triRadius = radius * 0.52f * pulseScale
            val triPath = Path().apply {
                val top = Offset(center.x, center.y - triRadius)
                val right = Offset(
                    center.x + triRadius * cos(Math.toRadians(30.0)).toFloat(),
                    center.y + triRadius * sin(Math.toRadians(30.0)).toFloat()
                )
                val left = Offset(
                    center.x - triRadius * cos(Math.toRadians(30.0)).toFloat(),
                    center.y + triRadius * sin(Math.toRadians(30.0)).toFloat()
                )
                moveTo(top.x, top.y)
                lineTo(right.x, right.y)
                lineTo(left.x, left.y)
                close()
            }

            drawPath(
                path = triPath,
                color = CyanNeon.copy(alpha = 0.18f * glowAlpha)
            )
            drawPath(
                path = triPath,
                color = if (isSpeaking) CyanBright else BlueElectric,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // 5. Central Glowing Core Sphere & 'J' Symbol
            val coreRadius = radius * 0.32f * pulseScale
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CyanNeon.copy(alpha = 0.4f),
                        BlueElectric.copy(alpha = 0.25f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = coreRadius * 1.5f
                ),
                center = center,
                radius = coreRadius * 1.5f
            )

            // Stylized 'J' Logo in Center Core
            val jScale = radius * 0.38f * pulseScale
            val jPath = Path().apply {
                val left = center.x - jScale * 0.32f
                val right = center.x + jScale * 0.32f
                val top = center.y - jScale * 0.48f
                val bottom = center.y + jScale * 0.48f
                val stemX = center.x + jScale * 0.08f
                val stemWidth = jScale * 0.22f
                val hookLeft = center.x - jScale * 0.38f

                moveTo(left, top)
                lineTo(right, top)
                lineTo(right, top + stemWidth * 0.75f)
                lineTo(stemX + stemWidth, top + stemWidth * 0.75f)
                lineTo(stemX + stemWidth, bottom - stemWidth * 0.6f)
                quadraticTo(stemX + stemWidth, bottom, center.x, bottom)
                quadraticTo(hookLeft, bottom, hookLeft, bottom - stemWidth * 0.9f)
                lineTo(hookLeft + stemWidth * 0.75f, bottom - stemWidth * 0.9f)
                quadraticTo(hookLeft + stemWidth * 0.75f, bottom - stemWidth * 0.35f, center.x, bottom - stemWidth * 0.35f)
                quadraticTo(stemX, bottom - stemWidth * 0.35f, stemX, bottom - stemWidth * 0.8f)
                lineTo(stemX, top + stemWidth * 0.75f)
                lineTo(left, top + stemWidth * 0.75f)
                close()
            }

            drawPath(
                path = jPath,
                color = if (isSpeaking) GoldStark else CyanNeon
            )
            drawPath(
                path = jPath,
                color = Color.White.copy(alpha = 0.8f),
                style = Stroke(width = 1.2.dp.toPx())
            )

            // 6. Speaking Visualizer Frequency Rays (Active when speaking)
            if (isSpeaking) {
                val waves = 16
                for (w in 0 until waves) {
                    val angle = Math.toRadians((w * (360f / waves)).toDouble())
                    val waveLen = (8.dp.toPx() + (w % 4) * 6.dp.toPx()) * pulseScale
                    val start = Offset(
                        center.x + (radius + 4.dp.toPx()) * cos(angle).toFloat(),
                        center.y + (radius + 4.dp.toPx()) * sin(angle).toFloat()
                    )
                    val end = Offset(
                        center.x + (radius + 4.dp.toPx() + waveLen) * cos(angle).toFloat(),
                        center.y + (radius + 4.dp.toPx() + waveLen) * sin(angle).toFloat()
                    )
                    drawLine(
                        color = if (w % 2 == 0) CyanNeon else GoldStark,
                        start = start,
                        end = end,
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
