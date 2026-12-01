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

    @Insert
    suspend fun insertMachine(machine: MachineEntity)

    @Query("UPDATE machines SET enLigne = :enLigne, vanneOuverte = :vanneOuverte WHERE id = :id")
    suspend fun updateEtatMachine(id: String, enLigne: Boolean, vanneOuverte: Boolean)

    @Query("UPDATE machines SET enLigne = :enLigne WHERE id = :id")
    suspend fun updateEnLigne(id: String, enLigne: Boolean)
}
