package fr.paris8.machinelink.data

import kotlinx.coroutines.flow.Flow

interface MachineRepository {
    fun getMachines(): Flow<List<Machine>>
    fun getMachine(id: String): Flow<Machine?>
    fun getMesures(machineId: String): Flow<List<Mesure>>
    fun getAlertes(machineId: String): Flow<List<Alerte>>
    suspend fun existeMachine(id: String): Boolean
    suspend fun ajouterMachine(machine: Machine): Boolean
}
