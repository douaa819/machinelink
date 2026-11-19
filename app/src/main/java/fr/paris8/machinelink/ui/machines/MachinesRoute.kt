package fr.paris8.machinelink.ui.machines

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun MachinesRoute(
    modifier: Modifier = Modifier,
    viewModel: MachinesViewModel = viewModel(factory = MachinesViewModel.Factory),
    onMachineClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MachinesScreen(
        uiState = uiState,
        modifier = modifier,
        onMachineClick = onMachineClick,
        onRetry = { viewModel.retry() }
    )
}
