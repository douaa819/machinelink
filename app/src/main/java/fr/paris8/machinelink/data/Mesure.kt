package fr.paris8.machinelink.data

data class Mesure(
    val machineId: String,
    val temperature: Double,
    val niveau: Double,
    val horodatage: Long
)
