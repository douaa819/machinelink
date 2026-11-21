package fr.paris8.machinelink.ui.ajout

import fr.paris8.machinelink.R
import fr.paris8.machinelink.data.Alerte
import fr.paris8.machinelink.data.Machine
import fr.paris8.machinelink.data.MachineRepository
import fr.paris8.machinelink.data.Mesure
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AjoutViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var testRepository: LocalTestMachineRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        testRepository = LocalTestMachineRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun nomVide_afficheErreurEtNAjoutePas() = runTest {
        val viewModel = AjoutViewModel(testRepository)
        viewModel.onNomChanged("   ")
        viewModel.onSeuilTemperatureChanged("25.0")
        viewModel.onSeuilNiveauChanged("50.0")

        viewModel.enregistrerMachine()
        advanceUntilIdle()

        assertEquals(R.string.error_nom_requis, viewModel.uiState.value.nomError)
        assertNull(viewModel.uiState.value.seuilTemperatureError)
        assertNull(viewModel.uiState.value.seuilNiveauError)
        assertTrue(testRepository.addedMachines.isEmpty())
    }

    @Test
    fun seuilTemperatureInvalide_afficheErreur() = runTest {
        val viewModel = AjoutViewModel(testRepository)
        viewModel.onNomChanged("Cuve A")
        viewModel.onSeuilTemperatureChanged("abc")
        viewModel.onSeuilNiveauChanged("50.0")

        viewModel.enregistrerMachine()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.nomError)
        assertEquals(R.string.error_seuil_temp_invalide, viewModel.uiState.value.seuilTemperatureError)
        assertTrue(testRepository.addedMachines.isEmpty())
    }

    @Test
    fun seuilNiveauHorsLimites_afficheErreur() = runTest {
        val viewModel = AjoutViewModel(testRepository)
        viewModel.onNomChanged("Cuve A")
        viewModel.onSeuilTemperatureChanged("25.0")
        viewModel.onSeuilNiveauChanged("150.0")

        viewModel.enregistrerMachine()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.nomError)
        assertEquals(R.string.error_seuil_niveau_invalide, viewModel.uiState.value.seuilNiveauError)
        assertTrue(testRepository.addedMachines.isEmpty())
    }

    @Test
    fun casValideAvecVirguleFrancaise_ajouteMachineEtStatutSucces() = runTest {
        val viewModel = AjoutViewModel(testRepository)
        viewModel.onNomChanged("  Cuve Fermentation C  ")
        viewModel.onSeuilTemperatureChanged("22,5")
        viewModel.onSeuilNiveauChanged("80,0")

        viewModel.enregistrerMachine()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(StatutEnregistrement.Succes, state.statut)
        assertNull(state.nomError)
        assertNull(state.seuilTemperatureError)
        assertNull(state.seuilNiveauError)

        assertEquals(1, testRepository.addedMachines.size)
        val addedMachine = testRepository.addedMachines.first()
        assertTrue(addedMachine.id.isNotEmpty())
        assertEquals("Cuve Fermentation C", addedMachine.nom)
        assertEquals(22.5, addedMachine.seuilTemperature, 0.001)
        assertEquals(80.0, addedMachine.seuilNiveau, 0.001)
        assertFalse(addedMachine.enLigne)
        assertFalse(addedMachine.vanneOuverte)
    }

    private class LocalTestMachineRepository : MachineRepository {
        val addedMachines = mutableListOf<Machine>()

        override fun getMachines(): Flow<List<Machine>> = flowOf(addedMachines)
        override fun getMachine(id: String): Flow<Machine?> = flowOf(null)
        override fun getMesures(machineId: String): Flow<List<Mesure>> = flowOf(emptyList())
        override fun getAlertes(machineId: String): Flow<List<Alerte>> = flowOf(emptyList())

        override suspend fun ajouterMachine(machine: Machine) {
            addedMachines.add(machine)
        }
    }
}
