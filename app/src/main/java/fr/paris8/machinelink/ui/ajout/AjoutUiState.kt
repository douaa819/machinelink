package fr.paris8.machinelink.ui.ajout

import androidx.annotation.StringRes

sealed interface StatutEnregistrement {
    data object Saisie : StatutEnregistrement
    data object Enregistrement : StatutEnregistrement
    data object Succes : StatutEnregistrement
    data class SuccesAvecAvertissement(@param:StringRes val messageResId: Int) : StatutEnregistrement
    data class Error(val message: String) : StatutEnregistrement
}

data class AjoutUiState(
    val id: String = "",
    val nom: String = "",
    val seuilTemperature: String = "",
    val seuilNiveau: String = "",
    val idError: Int? = null,
    val nomError: Int? = null,
    val seuilTemperatureError: Int? = null,
    val seuilNiveauError: Int? = null,
    val statut: StatutEnregistrement = StatutEnregistrement.Saisie
)
