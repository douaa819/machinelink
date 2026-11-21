package fr.paris8.machinelink.ui.ajout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.paris8.machinelink.R
import fr.paris8.machinelink.ui.ajout.composants.AjoutForm
import fr.paris8.machinelink.ui.ajout.composants.AjoutSaveButton
import fr.paris8.machinelink.ui.ajout.composants.AjoutTopBar
import fr.paris8.machinelink.ui.theme.MachineLinkTheme

@Composable
fun AjoutScreen(
    uiState: AjoutUiState,
    onNomChanged: (String) -> Unit,
    onSeuilTemperatureChanged: (String) -> Unit,
    onSeuilNiveauChanged: (String) -> Unit,
    onEnregistrerClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSaving = uiState.statut is StatutEnregistrement.Enregistrement

    Scaffold(
        modifier = modifier,
        topBar = {
            AjoutTopBar(onBackClick = onBackClick)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.systemBars)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                if (uiState.statut is StatutEnregistrement.Error) {
                    Text(
                        text = uiState.statut.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    )
                }

                AjoutForm(
                    nom = uiState.nom,
                    seuilTemperature = uiState.seuilTemperature,
                    seuilNiveau = uiState.seuilNiveau,
                    nomError = uiState.nomError,
                    seuilTemperatureError = uiState.seuilTemperatureError,
                    seuilNiveauError = uiState.seuilNiveauError,
                    enabled = !isSaving,
                    onNomChanged = onNomChanged,
                    onSeuilTemperatureChanged = onSeuilTemperatureChanged,
                    onSeuilNiveauChanged = onSeuilNiveauChanged
                )

                Spacer(modifier = Modifier.height(24.dp))

                AjoutSaveButton(
                    onClick = onEnregistrerClick,
                    isLoading = isSaving
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AjoutScreenEmptyPreview() {
    MachineLinkTheme {
        AjoutScreen(
            uiState = AjoutUiState(),
            onNomChanged = {}, //Pour cette prévisualisation visuelle, si quelqu'un clique ou saisit un texte, ne fais rien
            onSeuilTemperatureChanged = {},
            onSeuilNiveauChanged = {},
            onEnregistrerClick = {},
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AjoutScreenErrorsPreview() {
    MachineLinkTheme {
        AjoutScreen(
            uiState = AjoutUiState(
                nom = "",
                seuilTemperature = "abc",
                seuilNiveau = "150",
                nomError = R.string.error_nom_requis,
                seuilTemperatureError = R.string.error_seuil_temp_invalide,
                seuilNiveauError = R.string.error_seuil_niveau_invalide
            ),
            onNomChanged = {},
            onSeuilTemperatureChanged = {},
            onSeuilNiveauChanged = {},
            onEnregistrerClick = {},
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AjoutScreenSavingPreview() {
    MachineLinkTheme {
        AjoutScreen(
            uiState = AjoutUiState(
                nom = "Cuve de fermentation C",
                seuilTemperature = "22.5",
                seuilNiveau = "80",
                statut = StatutEnregistrement.Enregistrement
            ),
            onNomChanged = {},
            onSeuilTemperatureChanged = {},
            onSeuilNiveauChanged = {},
            onEnregistrerClick = {},
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AjoutScreenErrorStatePreview() {
    MachineLinkTheme {
        AjoutScreen(
            uiState = AjoutUiState(
                nom = "Cuve de fermentation C",
                seuilTemperature = "22.5",
                seuilNiveau = "80",
                statut = StatutEnregistrement.Error("Erreur lors de l'enregistrement de la machine")
            ),
            onNomChanged = {},
            onSeuilTemperatureChanged = {},
            onSeuilNiveauChanged = {},
            onEnregistrerClick = {},
            onBackClick = {}
        )
    }
}
