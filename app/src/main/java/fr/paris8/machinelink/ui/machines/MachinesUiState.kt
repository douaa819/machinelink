package fr.paris8.machinelink.ui.machines

import fr.paris8.machinelink.data.Machine

sealed interface MachinesUiState {
    data object Loading : MachinesUiState
    data class Success(val machines: List<Machine>) : MachinesUiState
    data class Error(val message: String) : MachinesUiState
}
