package fr.paris8.machinelink.ui.detail

import fr.paris8.machinelink.data.Alerte
import fr.paris8.machinelink.data.Machine
import fr.paris8.machinelink.data.Mesure

enum class PeriodeMesure {
    UNE_HEURE,
    VINGT_QUATRE_HEURES
}

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(
        val machine: Machine,
        val mesures: List<Mesure>,
        val historiqueMesures: List<Mesure>,
        val alertes: List<Alerte>,
        val periode: PeriodeMesure = PeriodeMesure.UNE_HEURE,
        val alertesVisibleCount: Int = 5,
        val mesuresVisibleCount: Int = 5,
        val isActionInProgress: Boolean = false,
        val errorResId: Int? = null
    ) : DetailUiState
    data object NotFound : DetailUiState
    data class Error(val message: String) : DetailUiState
}
