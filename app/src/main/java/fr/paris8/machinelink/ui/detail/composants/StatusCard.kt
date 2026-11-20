package fr.paris8.machinelink.ui.detail.composants

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.paris8.machinelink.R
import fr.paris8.machinelink.data.Machine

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
