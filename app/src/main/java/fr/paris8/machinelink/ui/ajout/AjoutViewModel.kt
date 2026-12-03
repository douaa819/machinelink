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

class AjoutViewModel(
    private val repository: MachineRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AjoutUiState())
    val uiState: StateFlow<AjoutUiState> = _uiState.asStateFlow()

    fun reinitialiser() {
        _uiState.value = AjoutUiState()
    }

    fun onIdChanged(id: String) {
        _uiState.update { current ->
            current.copy(
                id = id,
                idError = null
            )
        }
    }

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

    fun enregistrerMachine() {
        val current = _uiState.value
        if (current.statut is StatutEnregistrement.Enregistrement ||
            current.statut is StatutEnregistrement.Succes ||
            current.statut is StatutEnregistrement.SuccesAvecAvertissement
        ) {
            return
        }

        val idTrimmed = current.id.trim()
        val idError = when {
            idTrimmed.isEmpty() -> R.string.error_id_requis
            idTrimmed.length > 30 -> R.string.error_id_trop_long
            !idTrimmed.matches(Regex("^[a-z0-9-]+$")) -> R.string.error_id_invalide
            else -> null
        }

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

        if (idError != null || nomError != null || tempError != null || niveauError != null || tempParsed == null || niveauParsed == null) {
            _uiState.update {
                it.copy(
                    idError = idError,
                    nomError = nomError,
                    seuilTemperatureError = tempError,
                    seuilNiveauError = niveauError
                )
            }
            return
        }

        viewModelScope.launch {
            if (repository.existeMachine(idTrimmed)) {
                _uiState.update { it.copy(idError = R.string.error_id_doublon) }
                return@launch
            }

            _uiState.update { it.copy(statut = StatutEnregistrement.Enregistrement) }

            try {
                val machine = Machine(
                    id = idTrimmed,
                    nom = nomTrimmed,
                    seuilTemperature = tempParsed,
                    seuilNiveau = niveauParsed,
                    enLigne = false,
                    vanneOuverte = false
                )
                val firebaseOk = repository.ajouterMachine(machine)
                if (firebaseOk) {
                    _uiState.update { it.copy(statut = StatutEnregistrement.Succes) }
                } else {
                    _uiState.update {
                        it.copy(statut = StatutEnregistrement.SuccesAvecAvertissement(R.string.avertissement_firebase))
                    }
                }
            } catch (e: Exception) {
                val isConstraint = e is android.database.sqlite.SQLiteConstraintException ||
                        e.message?.contains("UNIQUE", ignoreCase = true) == true ||
                        e.message?.contains("PRIMARY KEY", ignoreCase = true) == true ||
                        e.message?.contains("1555", ignoreCase = true) == true ||
                        e.message?.contains("2067", ignoreCase = true) == true

                if (isConstraint) {
                    _uiState.update {
                        it.copy(
                            idError = R.string.error_id_doublon,
                            statut = StatutEnregistrement.Saisie
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(statut = StatutEnregistrement.Error(e.message ?: "Erreur lors de l'enregistrement"))
                    }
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
