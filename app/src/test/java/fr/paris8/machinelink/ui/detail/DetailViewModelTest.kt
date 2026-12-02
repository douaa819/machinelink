package fr.paris8.machinelink.ui.detail

import fr.paris8.machinelink.R
import fr.paris8.machinelink.data.Alerte
import fr.paris8.machinelink.data.Machine
import fr.paris8.machinelink.data.MachineRepository
import fr.paris8.machinelink.data.Mesure
import fr.paris8.machinelink.data.ModeMachine
import fr.paris8.machinelink.data.TypeAlerte
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DetailTestMachineRepository : MachineRepository {

    var machineResult: Result<Machine?> = Result.success(null)
    var mesuresResult: Result<List<Mesure>> = Result.success(emptyList())
    var historiqueMesuresResult: Result<List<Mesure>> = Result.success(emptyList())
    var alertesResult: Result<List<Alerte>> = Result.success(emptyList())
    var setModeResult = true
    var setRefroidirResult = true

    override fun getMachines(): Flow<List<Machine>> = flow { emit(emptyList()) }

    override fun getMachine(id: String): Flow<Machine?> = flow {
        machineResult.fold(
            onSuccess = { emit(it) },
            onFailure = { throw it }
        )
    }

    override fun getMesures(machineId: String, depuis: Long): Flow<List<Mesure>> = flow {
        mesuresResult.fold(
            onSuccess = { emit(it.filter { m -> m.horodatage >= depuis }) },
            onFailure = { throw it }
        )
    }

    override fun getHistoriqueMesures(machineId: String): Flow<List<Mesure>> = flow {
        historiqueMesuresResult.fold(
            onSuccess = { emit(it.sortedByDescending { m -> m.horodatage }.take(100)) },
            onFailure = { throw it }
        )
    }

    override fun getAlertes(machineId: String): Flow<List<Alerte>> = flow {
        alertesResult.fold(
            onSuccess = { emit(it) },
            onFailure = { throw it }
        )
    }

    override suspend fun existeMachine(id: String): Boolean = false

    override suspend fun ajouterMachine(machine: Machine): Boolean = true

    override suspend fun setMode(machineId: String, mode: ModeMachine): Boolean = setModeResult

    override suspend fun setRefroidir(machineId: String, refroidir: Boolean): Boolean = setRefroidirResult
}

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: DetailTestMachineRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = DetailTestMachineRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialStateIsLoading() = runTest {
        val viewModel = DetailViewModel("1", repository)
        assertEquals(DetailUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun successStateWhenMachineExists() = runTest {
        val machine = Machine("1", "Cuve A", 25.0, 10.0, true, false, mode = ModeMachine.AUTO)
        val now = System.currentTimeMillis()
        val mesure = Mesure("1", 22.5, 85.0, now)
        val alerte = Alerte("a1", "1", TypeAlerte.TEMPERATURE_HAUTE, "Alerte test", now)

        repository.machineResult = Result.success(machine)
        repository.mesuresResult = Result.success(listOf(mesure))
        repository.historiqueMesuresResult = Result.success(listOf(mesure))
        repository.alertesResult = Result.success(listOf(alerte))

        val viewModel = DetailViewModel("1", repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is DetailUiState.Success)
        val successState = state as DetailUiState.Success
        assertEquals("Cuve A", successState.machine.nom)
        assertEquals(1, successState.mesures.size)
        assertEquals(1, successState.historiqueMesures.size)
        assertEquals(1, successState.alertes.size)
        assertEquals(ModeMachine.AUTO, successState.machine.mode)
    }

    @Test
    fun notFoundStateWhenMachineIsNull() = runTest {
        repository.machineResult = Result.success(null)

        val viewModel = DetailViewModel("1", repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceUntilIdle()

        assertEquals(DetailUiState.NotFound, viewModel.uiState.value)
    }

    @Test
    fun errorStateWhenFlowThrows() = runTest {
        val errorMessage = "Erreur base de données"
        repository.machineResult = Result.failure(RuntimeException(errorMessage))

        val viewModel = DetailViewModel("1", repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is DetailUiState.Error)
        assertEquals(errorMessage, (state as DetailUiState.Error).message)
    }

    @Test
    fun retryReloadsDataSuccessfully() = runTest {
        val errorMessage = "Erreur temporaire"
        repository.machineResult = Result.failure(RuntimeException(errorMessage))

        val viewModel = DetailViewModel("1", repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is DetailUiState.Error)

        val machine = Machine("1", "Cuve A", 25.0, 10.0, true, false)
        repository.machineResult = Result.success(machine)

        viewModel.retry()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is DetailUiState.Success)
        assertEquals("Cuve A", (state as DetailUiState.Success).machine.nom)
    }

    @Test
    fun periodFilteringFiltersMesures() = runTest {
        val machine = Machine("1", "Cuve A", 25.0, 10.0, true, false)
        val now = System.currentTimeMillis()
        val oldMesure = Mesure("1", 20.0, 80.0, now - 72 * 3600_000L)
        val recentMesure = Mesure("1", 22.5, 85.0, now - 1800_000L)

        repository.machineResult = Result.success(machine)
        repository.mesuresResult = Result.success(listOf(oldMesure, recentMesure))
        repository.historiqueMesuresResult = Result.success(listOf(oldMesure, recentMesure))
        repository.alertesResult = Result.success(emptyList())

        val viewModel = DetailViewModel("1", repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceUntilIdle()

        val state = viewModel.uiState.value as DetailUiState.Success
        assertEquals(1, state.mesures.size)
        assertEquals(recentMesure.horodatage, state.mesures[0].horodatage)

        viewModel.setPeriode(PeriodeMesure.VINGT_QUATRE_HEURES)
        advanceUntilIdle()

        val state2 = viewModel.uiState.value as DetailUiState.Success
        assertEquals(1, state2.mesures.size)
    }

    @Test
    fun historiqueMesuresUnaffectedByPeriodChange() = runTest {
        val machine = Machine("1", "Cuve A", 25.0, 10.0, true, false)
        val now = System.currentTimeMillis()
        val oldMesure = Mesure("1", 20.0, 80.0, now - 72 * 3600_000L)
        val recentMesure = Mesure("1", 22.5, 85.0, now - 1800_000L)

        repository.machineResult = Result.success(machine)
        repository.mesuresResult = Result.success(listOf(oldMesure, recentMesure))
        repository.historiqueMesuresResult = Result.success(listOf(oldMesure, recentMesure))
        repository.alertesResult = Result.success(emptyList())

        val viewModel = DetailViewModel("1", repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceUntilIdle()

        val state1 = viewModel.uiState.value as DetailUiState.Success
        assertEquals(1, state1.mesures.size)
        assertEquals(2, state1.historiqueMesures.size)

        viewModel.setPeriode(PeriodeMesure.VINGT_QUATRE_HEURES)
        advanceUntilIdle()

        val state2 = viewModel.uiState.value as DetailUiState.Success
        assertEquals(2, state2.historiqueMesures.size)
    }

    @Test
    fun setModeFailureSetsErrorResId() = runTest {
        val machine = Machine("1", "Cuve A", 25.0, 10.0, true, false)
        repository.machineResult = Result.success(machine)
        repository.setModeResult = false

        val viewModel = DetailViewModel("1", repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceUntilIdle()

        viewModel.setMode(ModeMachine.MANUEL)
        advanceUntilIdle()

        val state = viewModel.uiState.value as DetailUiState.Success
        assertEquals(R.string.erreur_commande_echouee, state.errorResId)

        viewModel.clearError()
        advanceUntilIdle()
        val state2 = viewModel.uiState.value as DetailUiState.Success
        assertEquals(null as Int?, state2.errorResId)
    }
}
