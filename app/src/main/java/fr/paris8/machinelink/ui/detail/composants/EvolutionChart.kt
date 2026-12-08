package fr.paris8.machinelink.ui.detail.composants

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import fr.paris8.machinelink.R
import fr.paris8.machinelink.data.Mesure

@Composable
fun EvolutionChart(
    title: String,
    unit: String,
    mesures: List<Mesure>,
    valueSelector: (Mesure) -> Double,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary
) {
    val contentDesc = stringResource(id = R.string.chart_content_description)
    val textMeasurer = rememberTextMeasurer()
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant
    val textStyle = MaterialTheme.typography.bodySmall

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = contentDesc },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (mesures.size < 2) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.chart_not_enough_data),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                val gridColor = MaterialTheme.colorScheme.outlineVariant
                val pointColor = lineColor

                val values = mesures.map(valueSelector)
                val rawMin = values.minOrNull() ?: 0.0
                val rawMax = values.maxOrNull() ?: 1.0
                val margin = if (rawMax - rawMin == 0.0) 1.0 else (rawMax - rawMin) * 0.1
                val minValue = rawMin - margin
                val maxValue = rawMax + margin
                val rangeValue = if (maxValue - minValue == 0.0) 1.0 else maxValue - minValue

                val minTime = mesures.minOf { it.horodatage }
                val maxTime = mesures.maxOf { it.horodatage }
                val timeRange = if (maxTime == minTime) 1L else maxTime - minTime

                val dateFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
                val startTimeStr = dateFormat.format(Date(minTime))
                val endTimeStr = dateFormat.format(Date(maxTime))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    ) {
                        val width = size.width
                        val height = size.height - 24.dp.toPx()

                        // Grid lines (max, mid, min)
                        val steps = 2
                        for (i in 0..steps) {
                            val y = i * (height / steps)
                            drawLine(
                                color = gridColor,
                                start = Offset(65.dp.toPx(), y),
                                end = Offset(width, y),
                                strokeWidth = 1.dp.toPx()
                            )
                            val labelValue = maxValue - (i * (rangeValue / steps))
                            val labelText = String.format(Locale.getDefault(), "%.1f %s", labelValue, unit)
                            drawText(
                                textMeasurer = textMeasurer,
                                text = labelText,
                                style = textStyle.copy(color = textColor),
                                topLeft = Offset(0f, y - 8.dp.toPx())
                            )
                        }

                        val chartLeft = 65.dp.toPx()
                        val chartWidth = width - chartLeft

                        val path = Path()
                        val points = mutableListOf<Offset>()

                        mesures.forEachIndexed { _, mesure ->
                            val time = mesure.horodatage
                            val normalizedX = ((time - minTime).toFloat() / timeRange.toFloat()).coerceIn(0f, 1f)
                            val x = chartLeft + (normalizedX * chartWidth)

                            val value = valueSelector(mesure)
                            val normalizedY = ((value - minValue) / rangeValue).toFloat().coerceIn(0f, 1f)
                            val y = height - (normalizedY * height)

                            val point = Offset(x, y)
                            points.add(point)

                            if (points.size == 1) {
                                path.moveTo(x, y)
                            } else {
                                path.lineTo(x, y)
                            }
                        }

                        // Gradient fill under the curve
                        if (points.isNotEmpty()) {
                            val fillPath = Path().apply {
                                addPath(path)
                                lineTo(points.last().x, height)
                                lineTo(points.first().x, height)
                                close()
                            }
                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        lineColor.copy(alpha = 0.35f),
                                        lineColor.copy(alpha = 0.0f)
                                    ),
                                    startY = 0f,
                                    endY = height
                                )
                            )
                        }

                        drawPath(
                            path = path,
                            color = lineColor,
                            style = Stroke(width = 3.dp.toPx())
                        )

                        points.forEach { point ->
                            drawCircle(
                                color = pointColor,
                                radius = 4.dp.toPx(),
                                center = point
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 65.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = startTimeStr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = endTimeStr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
