package fr.paris8.machinelink.ui.ajout.composants

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fr.paris8.machinelink.R

@Composable
fun AjoutForm(
    id: String,
    nom: String,
    seuilTemperature: String,
    seuilNiveau: String,
    idError: Int?,
    nomError: Int?,
    seuilTemperatureError: Int?,
    seuilNiveauError: Int?,
    enabled: Boolean,
    onIdChanged: (String) -> Unit,
    onNomChanged: (String) -> Unit,
    onSeuilTemperatureChanged: (String) -> Unit,
    onSeuilNiveauChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = id,
            onValueChange = onIdChanged,
            label = { Text(text = stringResource(id = R.string.id_machine_label)) },
            isError = idError != null,
            supportingText = idError?.let {
                { Text(text = stringResource(id = it)) }
            },
            singleLine = true,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = nom,
            onValueChange = onNomChanged,
            label = { Text(text = stringResource(id = R.string.nom_machine_label)) },
            isError = nomError != null,
            supportingText = nomError?.let {
                { Text(text = stringResource(id = it)) }
            },
            singleLine = true,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = seuilTemperature,
            onValueChange = onSeuilTemperatureChanged,
            label = { Text(text = stringResource(id = R.string.seuil_temp_label)) },
            isError = seuilTemperatureError != null,
            supportingText = seuilTemperatureError?.let {
                { Text(text = stringResource(id = it)) }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = seuilNiveau,
            onValueChange = onSeuilNiveauChanged,
            label = { Text(text = stringResource(id = R.string.seuil_niveau_label)) },
            isError = seuilNiveauError != null,
            supportingText = seuilNiveauError?.let {
                { Text(text = stringResource(id = it)) }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
