package fr.paris8.machinelink.data

enum class TypeAlerte {
    TEMPERATURE_HAUTE,
    NIVEAU_BAS,
    MONTEE_RAPIDE
}

data class Alerte(
    val id: String,
    val machineId: String,
    val type: TypeAlerte,
    val message: String,
    val horodatage: Long
)
