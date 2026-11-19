package fr.paris8.machinelink.ui.machines

import fr.paris8.machinelink.data.Machine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

@OptIn(ExperimentalCoroutinesApi::class)
class MachinesViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeMachineRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeMachineRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialStateIsLoading() = runTest {
        val viewModel = MachinesViewModel(fakeRepository)
        assertEquals(MachinesUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun successStateWithTwoMachines() = runTest {
        val machine1 = Machine(id = "1", nom = "Cuve A", seuilTemperature = 25.0, seuilNiveau = 10.0, enLigne = true, vanneOuverte = false)
        val machine2 = Machine(id = "2", nom = "Cuve B", seuilTemperature = 25.0, seuilNiveau = 10.0, enLigne = true, vanneOuverte = true)
        fakeRepository.machinesResult = Result.success(listOf(machine1, machine2))

        val viewModel = MachinesViewModel(fakeRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is MachinesUiState.Success)
        assertEquals(2, (state as MachinesUiState.Success).machines.size)
        assertEquals("Cuve A", state.machines[0].nom)
    }

    @Test
    fun successStateWithEmptyList() = runTest {
        fakeRepository.machinesResult = Result.success(emptyList())

        val viewModel = MachinesViewModel(fakeRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is MachinesUiState.Success)
        assertTrue((state as MachinesUiState.Success).machines.isEmpty())
    }

    @Test
    fun errorStateAfterException() = runTest {
        val errorMessage = "Erreur réseau simulée"
        fakeRepository.machinesResult = Result.failure(RuntimeException(errorMessage))

        val viewModel = MachinesViewModel(fakeRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is MachinesUiState.Error)
        assertEquals(errorMessage, (state as MachinesUiState.Error).message)
    }

    @Test
    fun retryFunctionalityReloadsSuccessfully() = runTest {
        val errorMessage = "Erreur temporaire"
        fakeRepository.machinesResult = Result.failure(RuntimeException(errorMessage))

        val viewModel = MachinesViewModel(fakeRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is MachinesUiState.Error)

        val machine = Machine(id = "1", nom = "Cuve A", seuilTemperature = 25.0, seuilNiveau = 10.0, enLigne = true, vanneOuverte = false)
        fakeRepository.machinesResult = Result.success(listOf(machine))

        viewModel.retry()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is MachinesUiState.Success)
        assertEquals(1, (state as MachinesUiState.Success).machines.size)
        assertEquals("Cuve A", state.machines[0].nom)
    }
}
