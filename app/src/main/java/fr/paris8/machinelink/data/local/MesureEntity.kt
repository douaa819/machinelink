package fr.paris8.machinelink.data.local

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "mesures",
    indices = [
        Index(value = ["machineId"]),
        Index(value = ["machineId", "horodatage"], unique = true),
    ]
)
data class MesureEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val machineId: String,
    val temperature: Double,
    val niveau: Double,
    val horodatage: Long
)
