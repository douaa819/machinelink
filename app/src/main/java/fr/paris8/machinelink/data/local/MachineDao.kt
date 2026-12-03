package fr.paris8.machinelink.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MachineDao {

    @Query("SELECT * FROM machines ORDER BY nom ASC")
    fun getMachines(): Flow<List<MachineEntity>>

    @Query("SELECT * FROM machines WHERE id = :id")
    fun getMachine(id: String): Flow<MachineEntity?>

    @Query("SELECT * FROM machines WHERE id = :id")
    suspend fun getMachineEntity(id: String): MachineEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM machines WHERE id = :id)")
    suspend fun existeMachine(id: String): Boolean

    @Insert
    suspend fun insertMachine(machine: MachineEntity)

    @Query("UPDATE machines SET enLigne = :enLigne, vanneOuverte = :vanneOuverte, temperature = :temperature, niveau = :niveau, mode = :mode WHERE id = :id")
    suspend fun updateEtatMachine(
        id: String,
        enLigne: Boolean,
        vanneOuverte: Boolean,
        temperature: Double?,
        niveau: Double?,
        mode: String
    )

    @Query("UPDATE machines SET enLigne = :enLigne WHERE id = :id")
    suspend fun updateEnLigne(id: String, enLigne: Boolean)

    @Query("UPDATE machines SET enLigne = 0")
    suspend fun reinitialiserStatutEnLigne()
}
