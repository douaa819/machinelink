package fr.paris8.machinelink.ui.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun DetailRoute(
    machineId: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(
        key = machineId,
        factory = DetailViewModel.provideFactory(machineId)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onRetry = { viewModel.retry() },
        onPeriodeSelected = { viewModel.setPeriode(it) },
        onVoirPlusAlertes = { viewModel.voirPlusAlertes() },
        onVoirMoinsAlertes = { viewModel.voirMoinsAlertes() },
        onVoirPlusMesures = { viewModel.voirPlusMesures() },
        onVoirMoinsMesures = { viewModel.voirMoinsMesures() },
        onModeChanged = { viewModel.setMode(it) },
        onRefroidirChanged = { viewModel.setRefroidir(it) },
        onErrorDismiss = { viewModel.clearError() },
        modifier = modifier
    )
}
