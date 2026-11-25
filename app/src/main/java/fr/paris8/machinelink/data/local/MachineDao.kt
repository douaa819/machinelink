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
}
