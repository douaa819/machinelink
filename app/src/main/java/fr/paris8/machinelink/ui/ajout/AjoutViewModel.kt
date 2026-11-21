package fr.paris8.machinelink.ui.ajout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.paris8.machinelink.R
import fr.paris8.machinelink.data.AppContainer
import fr.paris8.machinelink.data.Machine
import fr.paris8.machinelink.data.MachineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class AjoutViewModel(
    private val repository: MachineRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AjoutUiState())
    val uiState: StateFlow<AjoutUiState> = _uiState.asStateFlow()

    fun onNomChanged(nom: String) {
        _uiState.update { current ->
            current.copy(
                nom = nom,
                nomError = null
            )
        }
    }

    fun onSeuilTemperatureChanged(seuilTemp: String) {
        _uiState.update { current ->
            current.copy(
                seuilTemperature = seuilTemp,
                seuilTemperatureError = null
            )
        }
    }

    fun onSeuilNiveauChanged(seuilNiveau: String) {
        _uiState.update { current ->
            current.copy(
                seuilNiveau = seuilNiveau,
                seuilNiveauError = null
            )
        }
    }
    // 1. VÉRIFICATION DU STATUT COURANT :
    // Si un enregistrement est DÉJÀ en cours ou DÉJÀ réussi, on IGNORE immédiatement le clic
    fun enregistrerMachine() {
        val current = _uiState.value
        if (current.statut is StatutEnregistrement.Enregistrement || current.statut is StatutEnregistrement.Succes) {
            return
        }
        // Validation des champs
        val nomTrimmed = current.nom.trim()
        val nomError = if (nomTrimmed.isEmpty()) {
            R.string.error_nom_requis
        } else {
            null
        }

        val tempParsed = current.seuilTemperature.replace(',', '.').toDoubleOrNull()
        val tempError = if (tempParsed == null || !tempParsed.isFinite()) {
            R.string.error_seuil_temp_invalide
        } else {
            null
        }

        val niveauParsed = current.seuilNiveau.replace(',', '.').toDoubleOrNull()
        val niveauError = if (niveauParsed == null || !niveauParsed.isFinite() || niveauParsed !in 0.0..100.0) {
            R.string.error_seuil_niveau_invalide
        } else {
            null
        }

        if (nomError != null || tempError != null || niveauError != null) {
            _uiState.update {
                it.copy(
                    nomError = nomError,
                    seuilTemperatureError = tempError,
                    seuilNiveauError = niveauError
                )
            }
            return
        }
        // 2. PASSAGE DE L'ÉTAT À "ENREGISTREMENT" :
        _uiState.update { it.copy(statut = StatutEnregistrement.Enregistrement) }

        // 3. LANCEMENT DE L'AJOUT
        viewModelScope.launch {
            try {
                val machine = Machine(
                    id = UUID.randomUUID().toString(),
                    nom = nomTrimmed,
                    seuilTemperature = tempParsed!!,
                    seuilNiveau = niveauParsed!!,
                    enLigne = false,
                    vanneOuverte = false
                )
                repository.ajouterMachine(machine)
                _uiState.update { it.copy(statut = StatutEnregistrement.Succes) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(statut = StatutEnregistrement.Error(e.message ?: "Erreur lors de l'enregistrement"))
                }
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                AjoutViewModel(AppContainer.machineRepository)
            }
        }
    }
}
