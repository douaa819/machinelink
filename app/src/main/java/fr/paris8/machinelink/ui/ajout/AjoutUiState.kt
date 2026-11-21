package fr.paris8.machinelink.ui.ajout

sealed interface StatutEnregistrement {
    data object Saisie : StatutEnregistrement
    data object Enregistrement : StatutEnregistrement
    data object Succes : StatutEnregistrement
    data class Error(val message: String) : StatutEnregistrement
}

data class AjoutUiState(
    val nom: String = "",
    val seuilTemperature: String = "",
    val seuilNiveau: String = "",
    val nomError: Int? = null,
    val seuilTemperatureError: Int? = null,
    val seuilNiveauError: Int? = null,
    val statut: StatutEnregistrement = StatutEnregistrement.Saisie
)
