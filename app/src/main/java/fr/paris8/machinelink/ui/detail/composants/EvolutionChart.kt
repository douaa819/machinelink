package fr.paris8.machinelink.ui.detail.composants

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.paris8.machinelink.R
import fr.paris8.machinelink.data.Mesure

@Composable
fun EvolutionChart(
    mesures: List<Mesure>,
    modifier: Modifier = Modifier
) {
    val contentDesc = stringResource(id = R.string.chart_content_description)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = contentDesc }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(id = R.string.chart_title),
                style = MaterialTheme.typography.titleMedium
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
                val lineColor = MaterialTheme.colorScheme.primary
                val gridColor = MaterialTheme.colorScheme.outlineVariant
                val pointColor = MaterialTheme.colorScheme.primary

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    val width = size.width
                    val height = size.height

                    val minTemp = mesures.minOf { it.temperature }.let { if (it > 0) it * 0.9 else it - 2.0 }
                    val maxTemp = mesures.maxOf { it.temperature }.let { if (it > 0) it * 1.1 else it + 2.0 }
                    val rangeTemp = if (maxTemp - minTemp == 0.0) 1.0 else maxTemp - minTemp

                    // Grid lines
                    val steps = 4
                    for (i in 0..steps) {
                        val y = height - (i * (height / steps))
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Temperature curve
                    val path = Path()
                    val points = mutableListOf<Offset>()

                    mesures.forEachIndexed { index, mesure ->
                        val x = index * (width / (mesures.size - 1))
                        val normalizedY = ((mesure.temperature - minTemp) / rangeTemp).toFloat()
                        val y = height - (normalizedY * height)
                        val point = Offset(x, y)
                        points.add(point)

                        if (index == 0) {
                            path.moveTo(x, y)
                        } else {
                            path.lineTo(x, y)
                        }
                    }

                    drawPath(
                        path = path,
                        color = lineColor,
                        style = Stroke(width = 3.dp.toPx())
                    )

                    points.forEach { point ->
                        drawCircle(
                            color = pointColor,
                            radius = 5.dp.toPx(),
                            center = point
                        )
                    }
                }
            }
        }
    }
}
