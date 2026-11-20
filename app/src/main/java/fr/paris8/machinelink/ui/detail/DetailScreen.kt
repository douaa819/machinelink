package fr.paris8.machinelink.ui.detail

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.paris8.machinelink.R
import fr.paris8.machinelink.data.Alerte
import fr.paris8.machinelink.data.Machine
import fr.paris8.machinelink.data.Mesure
import fr.paris8.machinelink.data.TypeAlerte
import fr.paris8.machinelink.ui.theme.MachineLinkTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    uiState: DetailUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title = when (uiState) {
        is DetailUiState.Success -> uiState.machine.nom
        else -> stringResource(id = R.string.detail_title)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = title) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.back_button_desc)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (uiState) {
                is DetailUiState.Loading -> {
                    CircularProgressIndicator()
                }

                is DetailUiState.NotFound -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.detail_not_found),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                is DetailUiState.Error -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = uiState.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = onRetry) {
                            Text(text = stringResource(id = R.string.retry))
                        }
                    }
                }

                is DetailUiState.Success -> {
                    val latestMesure = uiState.mesures.lastOrNull()
                    val valeurAbsente = stringResource(id = R.string.valeur_absente)

                    val tempSeuil = uiState.machine.seuilTemperature
                    val tempValue = latestMesure?.let {
                        stringResource(id = R.string.temperature_format, it.temperature)
                    } ?: valeurAbsente
                    val isTempWarning = latestMesure?.let { it.temperature > tempSeuil } ?: false

                    val nivSeuil = uiState.machine.seuilNiveau
                    val nivValue = latestMesure?.let {
                        stringResource(id = R.string.niveau_format, it.niveau)
                    } ?: valeurAbsente
                    val isNivWarning = latestMesure?.let { it.niveau < nivSeuil } ?: false

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            StatusCard(machine = uiState.machine)
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                KpiCard(
                                    title = stringResource(id = R.string.temperature_label),
                                    value = tempValue,
                                    seuil = tempSeuil,
                                    isWarning = isTempWarning,
                                    modifier = Modifier.weight(1f)
                                )
                                KpiCard(
                                    title = stringResource(id = R.string.niveau_label),
                                    value = nivValue,
                                    seuil = nivSeuil,
                                    isWarning = isNivWarning,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        item {
                            EvolutionChart(mesures = uiState.mesures)
                        }
                        item {
                            AlertesCard(alertes = uiState.alertes)
                        }
                        item {
                            HistoriqueMesures(mesures = uiState.mesures)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusCard(
    machine: Machine,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = machine.nom,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (machine.enLigne) {
                        stringResource(id = R.string.machine_online)
                    } else {
                        stringResource(id = R.string.machine_offline)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (machine.enLigne) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.vanne_label),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = if (machine.vanneOuverte) {
                        stringResource(id = R.string.vanne_ouverte)
                    } else {
                        stringResource(id = R.string.vanne_fermee)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (machine.vanneOuverte) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    seuil: Double,
    isWarning: Boolean,
    modifier: Modifier = Modifier
) {
    val containerColor = if (isWarning) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (isWarning) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = contentColor
            )
            Text(
                text = stringResource(id = R.string.seuil_label, seuil),
                style = MaterialTheme.typography.bodySmall,
                color = contentColor
            )
        }
    }
}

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

@Composable
fun AlertesCard(
    alertes: List<Alerte>,
    modifier: Modifier = Modifier
) {
    val dateFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(id = R.string.alertes_title),
                style = MaterialTheme.typography.titleMedium
            )

            if (alertes.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.no_alertes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                alertes.forEach { alerte ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = alerte.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Text(
                            text = dateFormat.format(Date(alerte.horodatage)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HistoriqueMesures(
    mesures: List<Mesure>,
    modifier: Modifier = Modifier
) {
    val dateFormat = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }

    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(id = R.string.historique_title),
                style = MaterialTheme.typography.titleMedium
            )

            if (mesures.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.no_mesures),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                mesures.asReversed().forEach { mesure ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dateFormat.format(Date(mesure.horodatage)),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(
                                text = stringResource(id = R.string.temperature_format, mesure.temperature),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = stringResource(id = R.string.niveau_format, mesure.niveau),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DetailScreenLoadingPreview() {
    MachineLinkTheme {
        DetailScreen(
            uiState = DetailUiState.Loading,
            onBackClick = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DetailScreenSuccessPreview() {
    MachineLinkTheme {
        DetailScreen(
            uiState = DetailUiState.Success(
                machine = Machine(
                    id = "1",
                    nom = "Cuve de fermentation A",
                    seuilTemperature = 25.0,
                    seuilNiveau = 10.0,
                    enLigne = true,
                    vanneOuverte = true
                ),
                mesures = listOf(
                    Mesure("1", 22.5, 85.0, System.currentTimeMillis() - 3600000),
                    Mesure("1", 27.1, 42.0, System.currentTimeMillis())
                ),
                alertes = listOf(
                    Alerte("a1", "1", TypeAlerte.TEMPERATURE_HAUTE, "Température supérieure au seuil (27.1°C)", System.currentTimeMillis())
                )
            ),
            onBackClick = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DetailScreenNotFoundPreview() {
    MachineLinkTheme {
        DetailScreen(
            uiState = DetailUiState.NotFound,
            onBackClick = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DetailScreenErrorPreview() {
    MachineLinkTheme {
        DetailScreen(
            uiState = DetailUiState.Error("Erreur de connexion au serveur"),
            onBackClick = {},
            onRetry = {}
        )
    }
}
