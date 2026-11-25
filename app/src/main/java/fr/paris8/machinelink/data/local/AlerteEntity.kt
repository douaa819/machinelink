package fr.paris8.machinelink.data.local

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import fr.paris8.machinelink.data.TypeAlerte

@Entity(
    tableName = "alertes",
    indices = [Index(value = ["machineId"])]
)
data class AlerteEntity(
    @PrimaryKey val id: String,
    val machineId: String,
    val type: TypeAlerte,
    val message: String,
    val horodatage: Long
)
