package fr.paris8.machinelink.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.paris8.machinelink.data.AppContainer
import fr.paris8.machinelink.data.MachineRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

class DetailViewModel(
    private val machineId: String,
    private val repository: MachineRepository
) : ViewModel() {

    private val refreshTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<DetailUiState> = refreshTrigger
        .flatMapLatest {
            combine(
                repository.getMachine(machineId),
                repository.getMesures(machineId),
                repository.getAlertes(machineId)
            ) { machine, mesures, alertes ->
                if (machine == null) {
                    DetailUiState.NotFound
                } else {
                    DetailUiState.Success(
                        machine = machine,
                        mesures = mesures,
                        alertes = alertes
                    )
                }
            }.catch { throwable ->
                emit(DetailUiState.Error(throwable.message ?: "Erreur inconnue"))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DetailUiState.Loading
        )

    fun retry() {
        refreshTrigger.value += 1
    }

    companion object {
        fun provideFactory(machineId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                DetailViewModel(
                    machineId = machineId,
                    repository = AppContainer.machineRepository
                )
            }
        }
    }
}
