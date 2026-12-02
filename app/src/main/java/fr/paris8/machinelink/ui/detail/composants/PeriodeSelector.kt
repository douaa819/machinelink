package fr.paris8.machinelink.ui.detail.composants

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import fr.paris8.machinelink.R
import fr.paris8.machinelink.ui.detail.PeriodeMesure

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodeSelector(
    selectedPeriode: PeriodeMesure,
    onPeriodeSelected: (PeriodeMesure) -> Unit,
    modifier: Modifier = Modifier
) {
    SingleChoiceSegmentedButtonRow(
        modifier = modifier.fillMaxWidth()
    ) {
        SegmentedButton(
            selected = selectedPeriode == PeriodeMesure.UNE_HEURE,
            onClick = { onPeriodeSelected(PeriodeMesure.UNE_HEURE) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
        ) {
            Text(text = stringResource(id = R.string.periode_1h))
        }
        SegmentedButton(
            selected = selectedPeriode == PeriodeMesure.VINGT_QUATRE_HEURES,
            onClick = { onPeriodeSelected(PeriodeMesure.VINGT_QUATRE_HEURES) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
        ) {
            Text(text = stringResource(id = R.string.periode_24h))
        }
    }
}
