package fr.paris8.machinelink.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FauxMachineRepository : MachineRepository {

    private val machinesFlow = MutableStateFlow(
        listOf(
            Machine(
                id = "1",
                nom = "Cuve de fermentation A",
                seuilTemperature = 25.0,
                seuilNiveau = 10.0,
                enLigne = true,
                vanneOuverte = false,
                temperature = 23.0,
                niveau = 84.0
            ),
            Machine(
                id = "2",
                nom = "Cuve de fermentation B",
                seuilTemperature = 25.0,
                seuilNiveau = 10.0,
                enLigne = true,
                vanneOuverte = true,
                temperature = 27.1,
                niveau = 42.0
            )
        )
    )

    private val mesuresMap = MutableStateFlow(
        mapOf(
            "1" to listOf(
                Mesure(machineId = "1", temperature = 22.5, niveau = 85.0, horodatage = System.currentTimeMillis() - 3600000),
                Mesure(machineId = "1", temperature = 23.0, niveau = 84.0, horodatage = System.currentTimeMillis())
            ),
            "2" to listOf(
                Mesure(machineId = "2", temperature = 26.5, niveau = 45.0, horodatage = System.currentTimeMillis() - 3600000),
                Mesure(machineId = "2", temperature = 27.1, niveau = 42.0, horodatage = System.currentTimeMillis())
            )
        )
    )

    private val alertesMap = MutableStateFlow(
        mapOf(
            "2" to listOf(
                Alerte(
                    id = "a1",
                    machineId = "2",
                    type = TypeAlerte.TEMPERATURE_HAUTE,
                    message = "Température supérieure au seuil (27.1°C)",
                    horodatage = System.currentTimeMillis()
                )
            )
        )
    )

    override fun getMachines(): Flow<List<Machine>> {
        return machinesFlow
    }

    override fun getMachine(id: String): Flow<Machine?> {
        return machinesFlow.map { list -> list.find { it.id == id } }
    }

    override fun getMesures(machineId: String, depuis: Long): Flow<List<Mesure>> {
        return mesuresMap.map { map ->
            (map[machineId] ?: emptyList()).filter { it.horodatage >= depuis }
        }
    }

    override fun getHistoriqueMesures(machineId: String): Flow<List<Mesure>> {
        return mesuresMap.map { map ->
            (map[machineId] ?: emptyList()).sortedByDescending { it.horodatage }.take(100)
        }
    }

    override fun getAlertes(machineId: String): Flow<List<Alerte>> {
        return alertesMap.map { map -> map[machineId] ?: emptyList() }
    }

    override suspend fun existeMachine(id: String): Boolean {
        return machinesFlow.value.any { it.id == id }
    }

    override suspend fun ajouterMachine(machine: Machine): Boolean {
        val current = machinesFlow.value
        machinesFlow.value = current + machine
        return true
    }

    override suspend fun setMode(machineId: String, mode: ModeMachine): Boolean {
        return true
    }

    override suspend fun setRefroidir(machineId: String, refroidir: Boolean): Boolean {
        return true
    }
}
