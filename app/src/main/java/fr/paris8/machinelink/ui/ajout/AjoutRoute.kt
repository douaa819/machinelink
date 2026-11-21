package fr.paris8.machinelink.ui.ajout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AjoutRoute(
    onBackClick: () -> Unit,
    onSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AjoutViewModel = viewModel(factory = AjoutViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.statut) {
        if (uiState.statut is StatutEnregistrement.Succes) {
            onSuccess()
        }
    } //En Jetpack Compose, LaunchedEffect ne s'exécute qu'une seule fois au moment précis où uiState.
    // statut bascule vers Succes. Même si Compose recompose l'écran plusieurs fois pour des raisons d'affichage,
     // onSuccess() ne sera pas ré-exécuté.
    //Le dépilation de l'écran par Navigation 3 : Le callback onSuccess() exécute backStack.remove(key).
    // Dès cet appel, Navigation 3 retire immédiatement la clé Ajout de la pile d'écrans. Le composable AjoutRoute est détruit,
    // ce qui empêche définitivement tout second retour.

    AjoutScreen(
        uiState = uiState,
        onNomChanged = { viewModel.onNomChanged(it) },
        onSeuilTemperatureChanged = { viewModel.onSeuilTemperatureChanged(it) },
        onSeuilNiveauChanged = { viewModel.onSeuilNiveauChanged(it) },
        onEnregistrerClick = { viewModel.enregistrerMachine() },
        onBackClick = onBackClick,
        modifier = modifier
    )
}
