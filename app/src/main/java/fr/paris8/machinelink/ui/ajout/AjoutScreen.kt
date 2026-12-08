package fr.paris8.machinelink.ui.ajout

import android.content.res.Configuration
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
    onIdChanged: (String) -> Unit,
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
        containerColor = MaterialTheme.colorScheme.background,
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
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    )
                }

                if (uiState.statut is StatutEnregistrement.SuccesAvecAvertissement) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(id = uiState.statut.messageResId),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onBackClick,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = stringResource(id = R.string.continuer_button))
                            }
                        }
                    }
                }

                AjoutForm(
                    id = uiState.id,
                    nom = uiState.nom,
                    seuilTemperature = uiState.seuilTemperature,
                    seuilNiveau = uiState.seuilNiveau,
                    idError = uiState.idError,
                    nomError = uiState.nomError,
                    seuilTemperatureError = uiState.seuilTemperatureError,
                    seuilNiveauError = uiState.seuilNiveauError,
                    enabled = !isSaving,
                    onIdChanged = onIdChanged,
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

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun AjoutScreenEmptyPreview() {
    MachineLinkTheme {
        AjoutScreen(
            uiState = AjoutUiState(),
            onIdChanged = {},
            onNomChanged = {},
            onSeuilTemperatureChanged = {},
            onSeuilNiveauChanged = {},
            onEnregistrerClick = {},
            onBackClick = {}
        )
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun AjoutScreenErrorsPreview() {
    MachineLinkTheme {
        AjoutScreen(
            uiState = AjoutUiState(
                id = "cuve 1",
                nom = "",
                seuilTemperature = "abc",
                seuilNiveau = "150",
                idError = R.string.error_id_invalide,
                nomError = R.string.error_nom_requis,
                seuilTemperatureError = R.string.error_seuil_temp_invalide,
                seuilNiveauError = R.string.error_seuil_niveau_invalide
            ),
            onIdChanged = {},
            onNomChanged = {},
            onSeuilTemperatureChanged = {},
            onSeuilNiveauChanged = {},
            onEnregistrerClick = {},
            onBackClick = {}
        )
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun AjoutScreenSavingPreview() {
    MachineLinkTheme {
        AjoutScreen(
            uiState = AjoutUiState(
                id = "cuve1",
                nom = "Cuve de fermentation C",
                seuilTemperature = "22.5",
                seuilNiveau = "80",
                statut = StatutEnregistrement.Enregistrement
            ),
            onIdChanged = {},
            onNomChanged = {},
            onSeuilTemperatureChanged = {},
            onSeuilNiveauChanged = {},
            onEnregistrerClick = {},
            onBackClick = {}
        )
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun AjoutScreenWarningPreview() {
    MachineLinkTheme {
        AjoutScreen(
            uiState = AjoutUiState(
                id = "cuve1",
                nom = "Cuve de fermentation C",
                seuilTemperature = "22.5",
                seuilNiveau = "80",
                statut = StatutEnregistrement.SuccesAvecAvertissement(R.string.avertissement_firebase)
            ),
            onIdChanged = {},
            onNomChanged = {},
            onSeuilTemperatureChanged = {},
            onSeuilNiveauChanged = {},
            onEnregistrerClick = {},
            onBackClick = {}
        )
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun AjoutScreenErrorStatePreview() {
    MachineLinkTheme {
        AjoutScreen(
            uiState = AjoutUiState(
                id = "cuve1",
                nom = "Cuve de fermentation C",
                seuilTemperature = "22.5",
                seuilNiveau = "80",
                statut = StatutEnregistrement.Error("Erreur lors de l'enregistrement de la machine")
            ),
            onIdChanged = {},
            onNomChanged = {},
            onSeuilTemperatureChanged = {},
            onSeuilNiveauChanged = {},
            onEnregistrerClick = {},
            onBackClick = {}
        )
    }
}
