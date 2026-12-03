package fr.paris8.machinelink.ui.ajout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.UUID

@Composable
fun AjoutRoute(
    onBackClick: () -> Unit,
    onSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AjoutViewModel = viewModel(
        key = rememberSaveable { UUID.randomUUID().toString() },
        factory = AjoutViewModel.Factory
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.statut) {
        if (uiState.statut is StatutEnregistrement.Succes || uiState.statut is StatutEnregistrement.SuccesAvecAvertissement) {
            viewModel.reinitialiser()
            onSuccess()
        }
    }

    AjoutScreen(
        uiState = uiState,
        onIdChanged = { viewModel.onIdChanged(it) },
        onNomChanged = { viewModel.onNomChanged(it) },
        onSeuilTemperatureChanged = { viewModel.onSeuilTemperatureChanged(it) },
        onSeuilNiveauChanged = { viewModel.onSeuilNiveauChanged(it) },
        onEnregistrerClick = { viewModel.enregistrerMachine() },
        onBackClick = {
            viewModel.reinitialiser()
            onBackClick()
        },
        modifier = modifier
    )
}
