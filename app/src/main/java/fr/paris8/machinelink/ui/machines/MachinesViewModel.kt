package fr.paris8.machinelink.ui.machines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.paris8.machinelink.data.AppContainer
import fr.paris8.machinelink.data.Machine
import fr.paris8.machinelink.data.MachineRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MachinesViewModel(
    private val repository: MachineRepository
) : ViewModel() {

    private val refreshTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<MachinesUiState> = refreshTrigger
        .flatMapLatest {
            repository.getMachines()
                .map<List<Machine>, MachinesUiState> { machines ->
                    MachinesUiState.Success(machines)
                }
                .catch { throwable ->
                    emit(MachinesUiState.Error(throwable.message ?: "Erreur inconnue"))
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MachinesUiState.Loading
        )

    fun retry() {
        refreshTrigger.value += 1
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                MachinesViewModel(AppContainer.machineRepository)
            }
        }
    }
}
