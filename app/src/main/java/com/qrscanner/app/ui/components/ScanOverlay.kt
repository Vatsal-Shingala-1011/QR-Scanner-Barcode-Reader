package com.qrscanner.app.ui.components

import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp

@Composable
fun ScanOverlay(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_anim")

    // Scan line moving up and down
    val scanLinePosition by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line"
    )

    // Pulsing glow on corners
    val cornerGlow by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "corner_glow"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        val scanWindowSize = minOf(canvasWidth, canvasHeight) * 0.62f
        val left = (canvasWidth - scanWindowSize) / 2
        val top = (canvasHeight - scanWindowSize) / 2
        val cornerRadius = 20.dp.toPx()
        val cornerLength = 50.dp.toPx()
        val strokeWidth = 4.dp.toPx()

        // Clean white corner and scan line colors
        val cornerWhite = Color.White
        val scanLineWhite = Color.White

        // Semi-transparent overlay
        val scanRect = RoundRect(
            rect = Rect(left, top, left + scanWindowSize, top + scanWindowSize),
            cornerRadius = CornerRadius(cornerRadius)
        )
        val cutoutPath = Path().apply {
            addRoundRect(scanRect)
        }

        clipPath(cutoutPath, clipOp = ClipOp.Difference) {
            drawRect(color = Color.Black.copy(alpha = 0.7f), size = size)
        }

        // Subtle border around scan window
        drawRoundRect(
            color = Color.White.copy(alpha = 0.08f),
            topLeft = Offset(left, top),
            size = androidx.compose.ui.geometry.Size(scanWindowSize, scanWindowSize),
            cornerRadius = CornerRadius(cornerRadius),
            style = Stroke(width = 1.dp.toPx())
        )

        // --- Glowing corner brackets ---
        val glowAlpha = cornerGlow

        // Corner brackets — white
        val bracketColor = cornerWhite.copy(alpha = glowAlpha)

        // Top-left
        drawLine(bracketColor, Offset(left, top + cornerLength), Offset(left, top + cornerRadius), strokeWidth, StrokeCap.Round)
        drawLine(bracketColor, Offset(left + cornerRadius, top), Offset(left + cornerLength, top), strokeWidth, StrokeCap.Round)

        // Top-right
        drawLine(bracketColor, Offset(left + scanWindowSize - cornerLength, top), Offset(left + scanWindowSize - cornerRadius, top), strokeWidth, StrokeCap.Round)
        drawLine(bracketColor, Offset(left + scanWindowSize, top + cornerRadius), Offset(left + scanWindowSize, top + cornerLength), strokeWidth, StrokeCap.Round)

        // Bottom-left
        drawLine(bracketColor, Offset(left, top + scanWindowSize - cornerLength), Offset(left, top + scanWindowSize - cornerRadius), strokeWidth, StrokeCap.Round)
        drawLine(bracketColor, Offset(left + cornerRadius, top + scanWindowSize), Offset(left + cornerLength, top + scanWindowSize), strokeWidth, StrokeCap.Round)

        // Bottom-right
        drawLine(bracketColor, Offset(left + scanWindowSize - cornerLength, top + scanWindowSize), Offset(left + scanWindowSize - cornerRadius, top + scanWindowSize), strokeWidth, StrokeCap.Round)
        drawLine(bracketColor, Offset(left + scanWindowSize, top + scanWindowSize - cornerLength), Offset(left + scanWindowSize, top + scanWindowSize - cornerRadius), strokeWidth, StrokeCap.Round)

        // --- Animated gradient scan line ---
        val scanLineY = top + cornerRadius + (scanWindowSize - 2 * cornerRadius) * scanLinePosition
        val lineX1 = left + cornerRadius
        val lineX2 = left + scanWindowSize - cornerRadius

        // Glow behind scan line
        val glowHeight = 30.dp.toPx()
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    scanLineWhite.copy(alpha = 0.10f),
                    scanLineWhite.copy(alpha = 0.18f),
                    scanLineWhite.copy(alpha = 0.10f),
                    Color.Transparent
                ),
                startY = scanLineY - glowHeight,
                endY = scanLineY + glowHeight
            ),
            topLeft = Offset(lineX1, scanLineY - glowHeight),
            size = androidx.compose.ui.geometry.Size(lineX2 - lineX1, glowHeight * 2)
        )

        // Main scan line
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    scanLineWhite.copy(alpha = 0.9f),
                    scanLineWhite,
                    scanLineWhite.copy(alpha = 0.9f),
                    Color.Transparent
                ),
                startX = lineX1,
                endX = lineX2
            ),
            start = Offset(lineX1, scanLineY),
            end = Offset(lineX2, scanLineY),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
