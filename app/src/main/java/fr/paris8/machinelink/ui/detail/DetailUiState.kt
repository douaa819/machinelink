package fr.paris8.machinelink.ui.detail

import fr.paris8.machinelink.data.Alerte
import fr.paris8.machinelink.data.Machine
import fr.paris8.machinelink.data.Mesure

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(
        val machine: Machine,
        val mesures: List<Mesure>,
        val alertes: List<Alerte>
    ) : DetailUiState
    data object NotFound : DetailUiState
    data class Error(val message: String) : DetailUiState
}
