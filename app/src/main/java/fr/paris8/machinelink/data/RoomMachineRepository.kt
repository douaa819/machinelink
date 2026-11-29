package fr.paris8.machinelink.data

import fr.paris8.machinelink.data.local.AlerteDao
import fr.paris8.machinelink.data.local.AlerteEntity
import fr.paris8.machinelink.data.local.MachineDao
import fr.paris8.machinelink.data.local.MachineEntity
import fr.paris8.machinelink.data.local.MesureDao
import fr.paris8.machinelink.data.local.MesureEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomMachineRepository(
    private val machineDao: MachineDao,
    private val mesureDao: MesureDao,
    private val alerteDao: AlerteDao
) : MachineRepository {

    override fun getMachines(): Flow<List<Machine>> {
        return machineDao.getMachines().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getMachine(id: String): Flow<Machine?> {
        return machineDao.getMachine(id).map { entity ->
            entity?.toDomain()
        }
    }

    override fun getMesures(machineId: String): Flow<List<Mesure>> {
        return mesureDao.getMesures(machineId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getAlertes(machineId: String): Flow<List<Alerte>> {
        return alerteDao.getAlertes(machineId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun ajouterMachine(machine: Machine) {
        machineDao.insertMachine(machine.toEntity())
    }

    private fun MachineEntity.toDomain(): Machine = Machine(
        id = id,
        nom = nom,
        seuilTemperature = seuilTemperature,
        seuilNiveau = seuilNiveau,
        enLigne = enLigne,
        vanneOuverte = vanneOuverte
    )

    private fun Machine.toEntity(): MachineEntity = MachineEntity(
        id = id,
        nom = nom,
        seuilTemperature = seuilTemperature,
        seuilNiveau = seuilNiveau,
        enLigne = enLigne,
        vanneOuverte = vanneOuverte
    )

    private fun MesureEntity.toDomain(): Mesure = Mesure(
        machineId = machineId,
        temperature = temperature,
        niveau = niveau,
        horodatage = horodatage
    )

    private fun AlerteEntity.toDomain(): Alerte = Alerte(
        id = id,
        machineId = machineId,
        type = type,
        message = message,
        horodatage = horodatage
    )
}
