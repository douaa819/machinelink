package fr.paris8.machinelink.ui.detail

import android.content.res.Configuration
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.paris8.machinelink.R
import fr.paris8.machinelink.data.Alerte
import fr.paris8.machinelink.data.Machine
import fr.paris8.machinelink.data.Mesure
import fr.paris8.machinelink.data.ModeMachine
import fr.paris8.machinelink.data.TypeAlerte
import fr.paris8.machinelink.ui.detail.composants.AlertesCard
import fr.paris8.machinelink.ui.detail.composants.EvolutionChart
import fr.paris8.machinelink.ui.detail.composants.HistoriqueMesures
import fr.paris8.machinelink.ui.detail.composants.KpiCard
import fr.paris8.machinelink.ui.detail.composants.PeriodeSelector
import fr.paris8.machinelink.ui.detail.composants.RefroidissementCard
import fr.paris8.machinelink.ui.detail.composants.StatusCard
import fr.paris8.machinelink.ui.theme.MachineLinkTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    uiState: DetailUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onPeriodeSelected: (PeriodeMesure) -> Unit,
    onVoirPlusAlertes: () -> Unit,
    onVoirMoinsAlertes: () -> Unit,
    onVoirPlusMesures: () -> Unit,
    onVoirMoinsMesures: () -> Unit,
    onModeChanged: (ModeMachine) -> Unit,
    onRefroidirChanged: (Boolean) -> Unit,
    onErrorDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title = when (uiState) {
        is DetailUiState.Success -> uiState.machine.nom
        else -> stringResource(id = R.string.detail_title)
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(id = R.string.back_button_desc)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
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
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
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
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = onRetry) {
                            Text(text = stringResource(id = R.string.retry))
                        }
                    }
                }

                is DetailUiState.Success -> {
                    val machine = uiState.machine
                    val valeurAbsente = stringResource(id = R.string.valeur_absente)

                    val tempSeuil = machine.seuilTemperature
                    val tempValue = if (machine.enLigne && machine.temperature != null) {
                        stringResource(id = R.string.temperature_format, machine.temperature)
                    } else {
                        valeurAbsente
                    }
                    val isTempWarning = machine.enLigne && machine.temperature != null && machine.temperature > tempSeuil

                    val nivSeuil = machine.seuilNiveau
                    val nivValue = if (machine.enLigne && machine.niveau != null) {
                        stringResource(id = R.string.niveau_format, machine.niveau)
                    } else {
                        valeurAbsente
                    }
                    val isNivWarning = machine.enLigne && machine.niveau != null && machine.niveau < nivSeuil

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
                            RefroidissementCard(
                                machine = uiState.machine,
                                isActionInProgress = uiState.isActionInProgress,
                                onModeChanged = onModeChanged,
                                onRefroidirChanged = onRefroidirChanged
                            )
                        }
                        if (uiState.errorResId != null) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(id = uiState.errorResId),
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = onErrorDismiss) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = stringResource(id = R.string.back_button_desc)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            PeriodeSelector(
                                selectedPeriode = uiState.periode,
                                onPeriodeSelected = onPeriodeSelected
                            )
                        }
                        item {
                            EvolutionChart(
                                title = stringResource(id = R.string.chart_title),
                                unit = "°C",
                                mesures = uiState.mesures,
                                valueSelector = { it.temperature },
                                lineColor = MaterialTheme.colorScheme.primary
                            )
                        }
                        item {
                            EvolutionChart(
                                title = stringResource(id = R.string.chart_niveau_title),
                                unit = "%",
                                mesures = uiState.mesures,
                                valueSelector = { it.niveau },
                                lineColor = MaterialTheme.colorScheme.secondary
                            )
                        }
                        item {
                            AlertesCard(
                                alertes = uiState.alertes,
                                visibleCount = uiState.alertesVisibleCount,
                                onVoirPlus = onVoirPlusAlertes,
                                onVoirMoins = onVoirMoinsAlertes
                            )
                        }
                        item {
                            HistoriqueMesures(
                                mesures = uiState.historiqueMesures,
                                visibleCount = uiState.mesuresVisibleCount,
                                onVoirPlus = onVoirPlusMesures,
                                onVoirMoins = onVoirMoinsMesures
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DetailScreenLoadingPreview() {
    MachineLinkTheme {
        DetailScreen(
            uiState = DetailUiState.Loading,
            onBackClick = {},
            onRetry = {},
            onPeriodeSelected = {},
            onVoirPlusAlertes = {},
            onVoirMoinsAlertes = {},
            onVoirPlusMesures = {},
            onVoirMoinsMesures = {},
            onModeChanged = {},
            onRefroidirChanged = {},
            onErrorDismiss = {}
        )
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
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
                    vanneOuverte = true,
                    temperature = 27.1,
                    niveau = 42.0,
                    mode = ModeMachine.MANUEL
                ),
                mesures = listOf(
                    Mesure("1", 22.5, 85.0, System.currentTimeMillis() - 3600000),
                    Mesure("1", 27.1, 42.0, System.currentTimeMillis())
                ),
                historiqueMesures = listOf(
                    Mesure("1", 27.1, 42.0, System.currentTimeMillis()),
                    Mesure("1", 22.5, 85.0, System.currentTimeMillis() - 3600000)
                ),
                alertes = listOf(
                    Alerte("a1", "1", TypeAlerte.TEMPERATURE_HAUTE, "Température supérieure au seuil (27.1°C)", System.currentTimeMillis())
                )
            ),
            onBackClick = {},
            onRetry = {},
            onPeriodeSelected = {},
            onVoirPlusAlertes = {},
            onVoirMoinsAlertes = {},
            onVoirPlusMesures = {},
            onVoirMoinsMesures = {},
            onModeChanged = {},
            onRefroidirChanged = {},
            onErrorDismiss = {}
        )
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DetailScreenNotFoundPreview() {
    MachineLinkTheme {
        DetailScreen(
            uiState = DetailUiState.NotFound,
            onBackClick = {},
            onRetry = {},
            onPeriodeSelected = {},
            onVoirPlusAlertes = {},
            onVoirMoinsAlertes = {},
            onVoirPlusMesures = {},
            onVoirMoinsMesures = {},
            onModeChanged = {},
            onRefroidirChanged = {},
            onErrorDismiss = {}
        )
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DetailScreenErrorPreview() {
    MachineLinkTheme {
        DetailScreen(
            uiState = DetailUiState.Error("Erreur de connexion au serveur"),
            onBackClick = {},
            onRetry = {},
            onPeriodeSelected = {},
            onVoirPlusAlertes = {},
            onVoirMoinsAlertes = {},
            onVoirPlusMesures = {},
            onVoirMoinsMesures = {},
            onModeChanged = {},
            onRefroidirChanged = {},
            onErrorDismiss = {}
        )
    }
}
