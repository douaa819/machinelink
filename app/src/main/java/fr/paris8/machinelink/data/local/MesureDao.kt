package fr.paris8.machinelink.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MesureDao {

    @Query("SELECT * FROM mesures WHERE machineId = :machineId AND horodatage >= :depuis ORDER BY horodatage ASC")
    fun getMesures(machineId: String, depuis: Long): Flow<List<MesureEntity>>

    @Query("SELECT * FROM mesures WHERE machineId = :machineId ORDER BY horodatage DESC LIMIT 100")
    fun getHistoriqueMesures(machineId: String): Flow<List<MesureEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMesureSync(mesure: MesureEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMesuresSync(mesures: List<MesureEntity>)
}
