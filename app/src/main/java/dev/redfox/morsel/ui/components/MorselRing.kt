package dev.redfox.morsel.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.redfox.bedrock.motion.BrMotion
import kotlin.math.cos
import kotlin.math.sin

/**
 * The Morsel ring: a quiet circular gauge for the one number that matters today. Fine tick marks
 * around the edge, a smooth arc inside them, and the figure in the middle. The arc glides; nothing
 * bounces. It is inspired by the single-instrument health meters on 60fps, not copied from one.
 */
@Composable
fun MorselRing(
    progress: Float,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 108.dp,
    strokeWidth: Dp = 7.dp,
    /** False when the caller already supplies a smooth value (a linear countdown). */
    glide: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val clamped = progress.coerceIn(0f, 1f)
    val glided = animateFloatAsState(clamped, BrMotion.glide(), label = "morselRing")
    val shown = if (glide) glided.value else clamped
    Box(
        modifier
            .size(size)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(clamped, 0f..1f) },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val p = shown
            val stroke = strokeWidth.toPx()
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val tickOuter = this.size.minDimension / 2f - 1.dp.toPx()
            val arcRadius = tickOuter - 7.dp.toPx()
            val arcRect = Size(arcRadius * 2f, arcRadius * 2f)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
                size = arcRect,
                style = Stroke(width = stroke),
            )
            if (p > 0f) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * p,
                    useCenter = false,
                    topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
                    size = arcRect,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
            val ticks = 32
            repeat(ticks) { index ->
                val fraction = index / ticks.toFloat()
                val angle = Math.toRadians((-90f + fraction * 360f).toDouble())
                val major = index % 8 == 0
                val inner = tickOuter - if (major) 6.dp.toPx() else 3.5.dp.toPx()
                val active = fraction <= p
                drawLine(
                    color = if (active) color.copy(alpha = if (major) 0.9f else 0.5f)
                    else trackColor.copy(alpha = if (major) 0.9f else 0.55f),
                    start = Offset(
                        center.x + cos(angle).toFloat() * tickOuter,
                        center.y + sin(angle).toFloat() * tickOuter,
                    ),
                    end = Offset(
                        center.x + cos(angle).toFloat() * inner,
                        center.y + sin(angle).toFloat() * inner,
                    ),
                    strokeWidth = if (major) 1.5.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
        content()
    }
}
