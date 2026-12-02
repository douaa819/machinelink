package fr.paris8.machinelink.data.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "machines")
data class MachineEntity(
    @PrimaryKey val id: String,
    val nom: String,
    val seuilTemperature: Double,
    val seuilNiveau: Double,
    val enLigne: Boolean,
    val vanneOuverte: Boolean,
    val temperature: Double? = null,
    val niveau: Double? = null,
    val mode: String = "auto"
)
