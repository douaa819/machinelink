package fr.paris8.machinelink.ui.detail.composants

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.paris8.machinelink.R
import fr.paris8.machinelink.data.Machine
import fr.paris8.machinelink.data.ModeMachine
import fr.paris8.machinelink.ui.theme.statusColors

@Composable
fun RefroidissementCard(
    machine: Machine,
    isActionInProgress: Boolean,
    onModeChanged: (ModeMachine) -> Unit,
    onRefroidirChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(id = R.string.refroidissement_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        id = R.string.mode_label,
                        if (machine.mode == ModeMachine.AUTO) {
                            stringResource(id = R.string.mode_auto)
                        } else {
                            stringResource(id = R.string.mode_manuel)
                        }
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Switch(
                    checked = machine.mode == ModeMachine.MANUEL,
                    onCheckedChange = { checked ->
                        val newMode = if (checked) ModeMachine.MANUEL else ModeMachine.AUTO
                        onModeChanged(newMode)
                    },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = MaterialTheme.statusColors.normal,
                        checkedThumbColor = MaterialTheme.statusColors.onNormal,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                        uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                        uncheckedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    enabled = machine.enLigne && !isActionInProgress
                )
            }

            if (machine.mode == ModeMachine.MANUEL) {
                Button(
                    onClick = {
                        onRefroidirChanged(!machine.vanneOuverte)
                    },
                    enabled = machine.enLigne && !isActionInProgress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(id = R.string.refroidir_icon_desc)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (machine.vanneOuverte) {
                            stringResource(id = R.string.arreter_action)
                        } else {
                            stringResource(id = R.string.refroidir_action)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
