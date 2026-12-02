package fr.paris8.machinelink.ui.machines

import fr.paris8.machinelink.data.Alerte
import fr.paris8.machinelink.data.Machine
import fr.paris8.machinelink.data.MachineRepository
import fr.paris8.machinelink.data.Mesure
import fr.paris8.machinelink.data.ModeMachine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

class FakeMachineRepository : MachineRepository {

    var machinesResult: Result<List<Machine>> = Result.success(emptyList())

    override fun getMachines(): Flow<List<Machine>> = flow {
        machinesResult.fold(
            onSuccess = { emit(it) },
            onFailure = { throw it }
        )
    }

    override fun getMachine(id: String): Flow<Machine?> = flowOf(null)

    override fun getMesures(machineId: String, depuis: Long): Flow<List<Mesure>> = flowOf(emptyList())
    override fun getHistoriqueMesures(machineId: String): Flow<List<Mesure>> = flowOf(emptyList())

    override fun getAlertes(machineId: String): Flow<List<Alerte>> = flowOf(emptyList())

    override suspend fun existeMachine(id: String): Boolean = false

    override suspend fun ajouterMachine(machine: Machine): Boolean {
        return true
    }

    override suspend fun setMode(machineId: String, mode: ModeMachine): Boolean = true

    override suspend fun setRefroidir(machineId: String, refroidir: Boolean): Boolean = true
}
