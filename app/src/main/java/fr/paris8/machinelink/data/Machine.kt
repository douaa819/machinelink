package fr.paris8.machinelink.data

data class Machine(
    val id: String,
    val nom: String,
    val seuilTemperature: Double,
    val seuilNiveau: Double,
    val enLigne: Boolean,
    val vanneOuverte: Boolean,
    val temperature: Double? = null,
    val niveau: Double? = null,
    val mode: ModeMachine = ModeMachine.AUTO
)
