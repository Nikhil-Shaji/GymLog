package com.gymlog.app.ui.components

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

data class ChartPoint(
    val timestamp: Long,
    val value: Double
)

@Composable
fun ComposeLineChart(
    points: List<ChartPoint>,
    unitLabel: String,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    pointColor: Color = MaterialTheme.colorScheme.primary
) {
    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Log at least 1 entry to see chart.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val textPaintColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()

    val sortedPoints = points.sortedBy { it.timestamp }
    val isSinglePoint = sortedPoints.size == 1
    val minVal = sortedPoints.minOf { it.value }
    val maxVal = sortedPoints.maxOf { it.value }
    val rangeVal = if (isSinglePoint) 2.0 else max(1.0, maxVal - minVal)
    val baseVal = if (isSinglePoint) max(0.0, minVal - 1.0) else minVal

    val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .padding(horizontal = 8.dp, vertical = 12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val leftPadding = 80f
            val bottomPadding = 60f
            val chartWidth = size.width - leftPadding - 20f
            val chartHeight = size.height - bottomPadding - 20f

            val textPaint = Paint().apply {
                color = textPaintColor
                textSize = 28f
                isAntiAlias = true
            }

            // Draw Y-axis labels & Horizontal Grid Lines (3 lines: min, mid, max)
            val gridSteps = 3
            for (i in 0..gridSteps) {
                val stepVal = baseVal + (rangeVal / gridSteps) * (gridSteps - i)
                val yPos = 20f + (chartHeight / gridSteps) * i

                // Grid line
                drawLine(
                    color = gridColor,
                    start = Offset(leftPadding, yPos),
                    end = Offset(size.width - 20f, yPos),
                    strokeWidth = 1.dp.toPx()
                )

                // Label
                val label = String.format(Locale.US, "%.0f %s", stepVal, unitLabel)
                drawContext.canvas.nativeCanvas.drawText(
                    label,
                    10f,
                    yPos + 8f,
                    textPaint
                )
            }

            // Calculate coordinates
            val coords = sortedPoints.mapIndexed { index, point ->
                val x = if (isSinglePoint) {
                    leftPadding + chartWidth / 2f
                } else {
                    leftPadding + (index.toFloat() / (sortedPoints.size - 1)) * chartWidth
                }
                val normalizedY = if (isSinglePoint) {
                    0.5f
                } else {
                    ((point.value - minVal) / rangeVal).toFloat()
                }
                val y = (20f + chartHeight) - (normalizedY * chartHeight)
                Offset(x, y)
            }

            if (!isSinglePoint) {
                // Fill gradient path under line
                val fillPath = Path().apply {
                    moveTo(coords.first().x, 20f + chartHeight)
                    for (offset in coords) {
                        lineTo(offset.x, offset.y)
                    }
                    lineTo(coords.last().x, 20f + chartHeight)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.35f), Color.Transparent),
                        startY = 20f,
                        endY = 20f + chartHeight
                    )
                )

                // Draw connecting lines
                val strokePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        lineTo(coords[i].x, coords[i].y)
                    }
                }

                drawPath(
                    path = strokePath,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Draw circles at data points
            for (offset in coords) {
                drawCircle(
                    color = pointColor,
                    radius = 5.dp.toPx(),
                    center = offset
                )
                drawCircle(
                    color = Color.White,
                    radius = 2.dp.toPx(),
                    center = offset
                )
            }

            if (isSinglePoint) {
                // Draw single point value & date label
                val singlePt = sortedPoints.first()
                val valStr = String.format(Locale.US, "%.1f %s", singlePt.value, unitLabel)
                val dateStr = dateFormat.format(Date(singlePt.timestamp))

                drawContext.canvas.nativeCanvas.drawText(
                    valStr,
                    coords.first().x - 35f,
                    coords.first().y - 14f,
                    textPaint
                )
                drawContext.canvas.nativeCanvas.drawText(
                    dateStr,
                    coords.first().x - 30f,
                    size.height - 10f,
                    textPaint
                )
            } else {
                // Draw first and last date labels on X axis
                val firstDate = dateFormat.format(Date(sortedPoints.first().timestamp))
                val lastDate = dateFormat.format(Date(sortedPoints.last().timestamp))

                drawContext.canvas.nativeCanvas.drawText(
                    firstDate,
                    leftPadding,
                    size.height - 10f,
                    textPaint
                )

                drawContext.canvas.nativeCanvas.drawText(
                    lastDate,
                    size.width - 90f,
                    size.height - 10f,
                    textPaint
                )
            }
        }
    }
}
