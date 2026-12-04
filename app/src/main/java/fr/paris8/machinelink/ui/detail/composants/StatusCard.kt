package fr.paris8.machinelink.ui.detail.composants

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.paris8.machinelink.R
import fr.paris8.machinelink.data.Machine
import fr.paris8.machinelink.ui.theme.statusColors

@Composable
fun StatusCard(
    machine: Machine,
    modifier: Modifier = Modifier
) {
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant
    val onlineColor = if (machine.enLigne) MaterialTheme.statusColors.normal else inactiveColor
    val vanneColor = if (machine.vanneOuverte) MaterialTheme.statusColors.normal else inactiveColor

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Bandeau d'état : vert si la machine est en ligne
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(color = onlineColor)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatutLigne(
                    label = stringResource(id = R.string.statut_label),
                    valeur = if (machine.enLigne) {
                        stringResource(id = R.string.machine_online)
                    } else {
                        stringResource(id = R.string.machine_offline)
                    },
                    couleur = onlineColor
                )
                StatutLigne(
                    label = stringResource(id = R.string.vanne_label),
                    valeur = if (machine.vanneOuverte) {
                        stringResource(id = R.string.vanne_ouverte)
                    } else {
                        stringResource(id = R.string.vanne_fermee)
                    },
                    couleur = vanneColor
                )
            }
        }
    }
}

@Composable
private fun StatutLigne(
    label: String,
    valeur: String,
    couleur: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(color = couleur, shape = CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = valeur,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = couleur
            )
        }
    }
}