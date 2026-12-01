package fr.paris8.machinelink.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MesureDao {

    @Query("SELECT * FROM mesures WHERE machineId = :machineId ORDER BY horodatage ASC")
    fun getMesures(machineId: String): Flow<List<MesureEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMesureSync(mesure: MesureEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMesuresSync(mesures: List<MesureEntity>)
}
