package fr.paris8.machinelink.data.local

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AlerteDao {

    @Query("SELECT * FROM alertes WHERE machineId = :machineId ORDER BY horodatage DESC")
    fun getAlertes(machineId: String): Flow<List<AlerteEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM alertes WHERE id = :id)")
    suspend fun existeAlerte(id: String): Boolean

    @Upsert
    suspend fun upsertAlerteSync(alerte: AlerteEntity)
}
