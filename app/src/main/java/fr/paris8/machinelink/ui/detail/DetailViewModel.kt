package fr.paris8.machinelink.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.paris8.machinelink.R
import fr.paris8.machinelink.data.AppContainer
import fr.paris8.machinelink.data.MachineRepository
import fr.paris8.machinelink.data.ModeMachine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailViewStateHolder(
    val periode: PeriodeMesure,
    val alertesCount: Int,
    val mesuresCount: Int,
    val isActionInProgress: Boolean,
    val errorResId: Int?
)

class DetailViewModel(
    private val machineId: String,
    private val repository: MachineRepository
) : ViewModel() {

    private val selectedPeriode = MutableStateFlow(PeriodeMesure.UNE_HEURE)
    private val alertesVisibleCount = MutableStateFlow(5)
    private val mesuresVisibleCount = MutableStateFlow(5)
    private val actionInProgress = MutableStateFlow(false)
    private val actionErrorResId = MutableStateFlow<Int?>(null)
    private val refreshTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<DetailUiState> = combine(
        selectedPeriode,
        alertesVisibleCount,
        mesuresVisibleCount
    ) { periode, alertesCount, mesuresCount ->
        Triple(periode, alertesCount, mesuresCount)
    }.combine(actionInProgress) { triple, inProgress ->
        Pair(triple, inProgress)
    }.combine(actionErrorResId) { pair, errorId ->
        Pair(pair, errorId)
    }.combine(refreshTrigger) { pair, _ ->
        val (p, errorId) = pair
        val (triple, inProgress) = p
        val (periode, alertesCount, mesuresCount) = triple
        DetailViewStateHolder(periode, alertesCount, mesuresCount, inProgress, errorId)
    }.flatMapLatest { holder ->
        val depuis = when (holder.periode) {
            PeriodeMesure.UNE_HEURE -> System.currentTimeMillis() - 3600_000L
            PeriodeMesure.VINGT_QUATRE_HEURES -> System.currentTimeMillis() - 24 * 3600_000L
        }
        combine(
            repository.getMachine(machineId),
            repository.getMesures(machineId, depuis),
            repository.getAlertes(machineId),
            repository.getHistoriqueMesures(machineId)
        ) { machine, mesures, alertes, historique ->
            if (machine == null) {
                DetailUiState.NotFound
            } else {
                DetailUiState.Success(
                    machine = machine,
                    mesures = mesures,
                    historiqueMesures = historique,
                    alertes = alertes,
                    periode = holder.periode,
                    alertesVisibleCount = holder.alertesCount,
                    mesuresVisibleCount = holder.mesuresCount,
                    isActionInProgress = holder.isActionInProgress,
                    errorResId = holder.errorResId
                )
            }
        }.catch { throwable ->
            emit(DetailUiState.Error(throwable.message ?: "Erreur inconnue"))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DetailUiState.Loading
    )

    fun setPeriode(periode: PeriodeMesure) {
        selectedPeriode.value = periode
    }

    fun setMode(mode: ModeMachine) {
        viewModelScope.launch {
            actionInProgress.value = true
            actionErrorResId.value = null
            val success = repository.setMode(machineId, mode)
            actionInProgress.value = false
            if (!success) {
                actionErrorResId.value = R.string.erreur_commande_echouee
            }
        }
    }

    fun setRefroidir(refroidir: Boolean) {
        viewModelScope.launch {
            actionInProgress.value = true
            actionErrorResId.value = null
            val success = repository.setRefroidir(machineId, refroidir)
            actionInProgress.value = false
            if (!success) {
                actionErrorResId.value = R.string.erreur_commande_echouee
            }
        }
    }

    fun clearError() {
        actionErrorResId.value = null
    }

    fun voirPlusAlertes() {
        alertesVisibleCount.value += 5
    }

    fun voirMoinsAlertes() {
        alertesVisibleCount.value = maxOf(5, alertesVisibleCount.value - 5)
    }

    fun voirPlusMesures() {
        mesuresVisibleCount.value += 5
    }

    fun voirMoinsMesures() {
        mesuresVisibleCount.value = maxOf(5, mesuresVisibleCount.value - 5)
    }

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
