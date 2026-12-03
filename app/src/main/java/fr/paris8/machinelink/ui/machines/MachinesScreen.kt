package fr.paris8.machinelink.ui.machines

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.paris8.machinelink.R
import fr.paris8.machinelink.data.Machine
import fr.paris8.machinelink.ui.theme.MachineLinkTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MachinesScreen(
    uiState: MachinesUiState,
    modifier: Modifier = Modifier,
    onMachineClick: (String) -> Unit,
    onAjouterClick: () -> Unit,
    onRetry: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.machines_title)) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAjouterClick) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(id = R.string.ajouter_machine_fab_desc)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.systemBars),
            contentAlignment = Alignment.Center
        ) {
            when (uiState) {
                is MachinesUiState.Loading -> {
                    CircularProgressIndicator()
                }
                is MachinesUiState.Success -> {
                    if (uiState.machines.isEmpty()) {
                        Text(
                            text = stringResource(id = R.string.machines_empty),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(
                                items = uiState.machines,
                                key = { it.id }
                            ) { machine ->
                                MachineItem(
                                    machine = machine,
                                    onClick = { onMachineClick(machine.id) }
                                )
                            }
                        }
                    }
                }
                is MachinesUiState.Error -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = uiState.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = onRetry) {
                            Text(text = stringResource(id = R.string.retry))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MachineItem(
    machine: Machine,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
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
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MachinesScreenLoadingPreview() {
    MachineLinkTheme {
        MachinesScreen(
            uiState = MachinesUiState.Loading,
            onMachineClick = {},
            onAjouterClick = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MachinesScreenSuccessPreview() {
    MachineLinkTheme {
        MachinesScreen(
            uiState = MachinesUiState.Success(
                listOf(
                    Machine("1", "Cuve de fermentation A", 25.0, 10.0, true, false),
                    Machine("2", "Cuve de fermentation B", 25.0, 10.0, false, true)
                )
            ),
            onMachineClick = {},
            onAjouterClick = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MachinesScreenEmptyPreview() {
    MachineLinkTheme {
        MachinesScreen(
            uiState = MachinesUiState.Success(emptyList()),
            onMachineClick = {},
            onAjouterClick = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MachinesScreenErrorPreview() {
    MachineLinkTheme {
        MachinesScreen(
            uiState = MachinesUiState.Error("Erreur de connexion"),
            onMachineClick = {},
            onAjouterClick = {},
            onRetry = {}
        )
    }
}
