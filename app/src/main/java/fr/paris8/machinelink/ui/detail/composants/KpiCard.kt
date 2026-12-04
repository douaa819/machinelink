package fr.paris8.machinelink.ui.detail.composants

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.paris8.machinelink.R
import fr.paris8.machinelink.ui.theme.statusColors

@Composable
fun KpiCard(
    title: String,
    value: String,
    seuil: Double,
    isWarning: Boolean,
    modifier: Modifier = Modifier
) {
    val statusColor = if (isWarning) {
        MaterialTheme.statusColors.warning
    } else {
        MaterialTheme.statusColors.normal
    }

    val containerColor = if (isWarning) {
        MaterialTheme.statusColors.warningContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    val contentColor = if (isWarning) {
        MaterialTheme.statusColors.onWarningContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    val titleColor = if (isWarning) {
        MaterialTheme.statusColors.onWarningContainer
    } else {
        MaterialTheme.colorScheme.primary
    }

    val valueColor = if (isWarning) {
        MaterialTheme.statusColors.warning
    } else {
        MaterialTheme.statusColors.normal
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(color = statusColor)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = valueColor
                )
                Text(
                    text = stringResource(id = R.string.seuil_label, seuil),
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor
                )
            }
        }
    }
}
