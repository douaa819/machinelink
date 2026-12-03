package fr.paris8.machinelink.ui.ajout

import fr.paris8.machinelink.R
import fr.paris8.machinelink.data.Alerte
import fr.paris8.machinelink.data.Machine
import fr.paris8.machinelink.data.MachineRepository
import fr.paris8.machinelink.data.Mesure
import fr.paris8.machinelink.data.ModeMachine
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
    fun idVide_afficheErreurEtNAjoutePas() = runTest {
        val viewModel = AjoutViewModel(testRepository)
        viewModel.onIdChanged("   ")
        viewModel.onNomChanged("Cuve A")
        viewModel.onSeuilTemperatureChanged("25.0")
        viewModel.onSeuilNiveauChanged("50.0")

        viewModel.enregistrerMachine()
        advanceUntilIdle()

        assertEquals(R.string.error_id_requis, viewModel.uiState.value.idError)
        assertNull(viewModel.uiState.value.nomError)
        assertNull(viewModel.uiState.value.seuilTemperatureError)
        assertNull(viewModel.uiState.value.seuilNiveauError)
        assertTrue(testRepository.addedMachines.isEmpty())
    }

    @Test
    fun idAvecCaracteresInterdits_afficheErreur() = runTest {
        val viewModel = AjoutViewModel(testRepository)
        viewModel.onIdChanged("Cuve_1!")
        viewModel.onNomChanged("Cuve A")
        viewModel.onSeuilTemperatureChanged("25.0")
        viewModel.onSeuilNiveauChanged("50.0")

        viewModel.enregistrerMachine()
        advanceUntilIdle()

        assertEquals(R.string.error_id_invalide, viewModel.uiState.value.idError)
        assertTrue(testRepository.addedMachines.isEmpty())
    }

    @Test
    fun idTropLong_afficheErreur() = runTest {
        val viewModel = AjoutViewModel(testRepository)
        viewModel.onIdChanged("a".repeat(31))
        viewModel.onNomChanged("Cuve A")
        viewModel.onSeuilTemperatureChanged("25.0")
        viewModel.onSeuilNiveauChanged("50.0")

        viewModel.enregistrerMachine()
        advanceUntilIdle()

        assertEquals(R.string.error_id_trop_long, viewModel.uiState.value.idError)
        assertTrue(testRepository.addedMachines.isEmpty())
    }

    @Test
    fun idDoublon_afficheErreurEtNAjoutePas() = runTest {
        testRepository.addedMachines.add(
            Machine("cuve1", "Cuve Existante", 20.0, 10.0, false, false)
        )
        val viewModel = AjoutViewModel(testRepository)
        viewModel.onIdChanged("cuve1")
        viewModel.onNomChanged("Nouvelle Cuve")
        viewModel.onSeuilTemperatureChanged("25.0")
        viewModel.onSeuilNiveauChanged("50.0")

        viewModel.enregistrerMachine()
        advanceUntilIdle()

        assertEquals(R.string.error_id_doublon, viewModel.uiState.value.idError)
        assertEquals(1, testRepository.addedMachines.size)
    }

    @Test
    fun nomVide_afficheErreurEtNAjoutePas() = runTest {
        val viewModel = AjoutViewModel(testRepository)
        viewModel.onIdChanged("cuve1")
        viewModel.onNomChanged("   ")
        viewModel.onSeuilTemperatureChanged("25.0")
        viewModel.onSeuilNiveauChanged("50.0")

        viewModel.enregistrerMachine()
        advanceUntilIdle()

        assertEquals(R.string.error_nom_requis, viewModel.uiState.value.nomError)
        assertNull(viewModel.uiState.value.idError)
        assertNull(viewModel.uiState.value.seuilTemperatureError)
        assertNull(viewModel.uiState.value.seuilNiveauError)
        assertTrue(testRepository.addedMachines.isEmpty())
    }

    @Test
    fun seuilTemperatureInvalide_afficheErreur() = runTest {
        val viewModel = AjoutViewModel(testRepository)
        viewModel.onIdChanged("cuve1")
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
        viewModel.onIdChanged("cuve1")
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
        viewModel.onIdChanged("  cuve-1  ")
        viewModel.onNomChanged("  Cuve Fermentation C  ")
        viewModel.onSeuilTemperatureChanged("22,5")
        viewModel.onSeuilNiveauChanged("80,0")

        viewModel.enregistrerMachine()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(StatutEnregistrement.Succes, state.statut)
        assertNull(state.idError)
        assertNull(state.nomError)
        assertNull(state.seuilTemperatureError)
        assertNull(state.seuilNiveauError)

        assertEquals(1, testRepository.addedMachines.size)
        val addedMachine = testRepository.addedMachines.first()
        assertEquals("cuve-1", addedMachine.id)
        assertEquals("Cuve Fermentation C", addedMachine.nom)
        assertEquals(22.5, addedMachine.seuilTemperature, 0.001)
        assertEquals(80.0, addedMachine.seuilNiveau, 0.001)
        assertFalse(addedMachine.enLigne)
        assertFalse(addedMachine.vanneOuverte)
    }

    @Test
    fun echecFirebase_statutSuccesAvecAvertissement() = runTest {
        testRepository.firebaseSuccess = false
        val viewModel = AjoutViewModel(testRepository)
        viewModel.onIdChanged("cuve2")
        viewModel.onNomChanged("Cuve B")
        viewModel.onSeuilTemperatureChanged("25.0")
        viewModel.onSeuilNiveauChanged("50.0")

        viewModel.enregistrerMachine()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(
            StatutEnregistrement.SuccesAvecAvertissement(R.string.avertissement_firebase),
            state.statut
        )
        assertEquals(1, testRepository.addedMachines.size)
        assertEquals("cuve2", testRepository.addedMachines.first().id)
    }

    @Test
    fun deuxiemeEnregistrementApresSucces_reinitialiseEtPermetNouvelAjout() = runTest {
        val viewModel = AjoutViewModel(testRepository)
        viewModel.onIdChanged("cuve-1")
        viewModel.onNomChanged("Cuve A")
        viewModel.onSeuilTemperatureChanged("25.0")
        viewModel.onSeuilNiveauChanged("50.0")

        viewModel.enregistrerMachine()
        advanceUntilIdle()

        assertEquals(StatutEnregistrement.Succes, viewModel.uiState.value.statut)
        assertEquals(1, testRepository.addedMachines.size)

        viewModel.reinitialiser()

        val stateApresReset = viewModel.uiState.value
        assertEquals(StatutEnregistrement.Saisie, stateApresReset.statut)
        assertEquals("", stateApresReset.id)
        assertEquals("", stateApresReset.nom)

        viewModel.onIdChanged("cuve-2")
        viewModel.onNomChanged("Cuve B")
        viewModel.onSeuilTemperatureChanged("30.0")
        viewModel.onSeuilNiveauChanged("40.0")

        viewModel.enregistrerMachine()
        advanceUntilIdle()

        assertEquals(StatutEnregistrement.Succes, viewModel.uiState.value.statut)
        assertEquals(2, testRepository.addedMachines.size)
        assertEquals("cuve-2", testRepository.addedMachines[1].id)
    }

    private class LocalTestMachineRepository : MachineRepository {
        val addedMachines = mutableListOf<Machine>()
        var firebaseSuccess = true

        override fun getMachines(): Flow<List<Machine>> = flowOf(addedMachines)
        override fun getMachine(id: String): Flow<Machine?> = flowOf(addedMachines.find { it.id == id })
        override fun getMesures(machineId: String, depuis: Long): Flow<List<Mesure>> = flowOf(emptyList())
        override fun getHistoriqueMesures(machineId: String): Flow<List<Mesure>> = flowOf(emptyList())
        override fun getAlertes(machineId: String): Flow<List<Alerte>> = flowOf(emptyList())

        override suspend fun existeMachine(id: String): Boolean {
            return addedMachines.any { it.id == id }
        }

        override suspend fun ajouterMachine(machine: Machine): Boolean {
            addedMachines.add(machine)
            return firebaseSuccess
        }

        override suspend fun setMode(machineId: String, mode: ModeMachine): Boolean = true
        override suspend fun setRefroidir(machineId: String, refroidir: Boolean): Boolean = true
    }
}
