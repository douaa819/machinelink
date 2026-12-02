package fr.paris8.machinelink.data.remote

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

data class EtatFirebase(
    val majSec: Long?,
    val vanneOuverte: Boolean,
    val temperature: Double? = null,
    val niveau: Double? = null,
    val mode: String? = null
)

data class MesureFirebase(
    val secondes: Long,
    val temperature: Double,
    val niveau: Double
)

data class AlerteFirebase(
    val id: String,
    val typeStr: String,
    val majSec: Long
)

class FirebaseMachineDataSource(
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
) {

    fun observerEtat(machineId: String): Flow<EtatFirebase> = callbackFlow {
        val ref = database.getReference("machines").child(machineId).child("etat")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    val majValue = snapshot.child("maj").value
                    val majSec = (majValue as? Number)?.toLong()
                        ?: (majValue as? String)?.toLongOrNull()

                    val vanneValue = snapshot.child("vanneOuverte").value
                    val vanneOuverte = when (vanneValue) {
                        is Boolean -> vanneValue
                        is Number -> vanneValue.toInt() != 0
                        is String -> vanneValue.equals("true", ignoreCase = true) || vanneValue == "1"
                        else -> false
                    }

                    val tempValue = snapshot.child("temperature").value
                    val temperature = (tempValue as? Number)?.toDouble()
                        ?: (tempValue as? String)?.toDoubleOrNull()

                    val nivValue = snapshot.child("niveau").value
                    val niveau = (nivValue as? Number)?.toDouble()
                        ?: (nivValue as? String)?.toDoubleOrNull()

                    val modeValue = snapshot.child("mode").value
                    val mode = when (modeValue) {
                        is String -> modeValue
                        else -> "auto"
                    }

                    trySend(
                        EtatFirebase(
                            majSec = majSec,
                            vanneOuverte = vanneOuverte,
                            temperature = temperature,
                            niveau = niveau,
                            mode = mode
                        )
                    )
                } catch (_: Exception) {
                    // Ignorer les erreurs de parsing de la donnée Firebase
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Ignorer l'erreur réseau Firebase, la source Room reste affichée
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    fun observerMesures(machineId: String): Flow<List<MesureFirebase>> = callbackFlow {
        val ref = database.getReference("machines").child(machineId).child("mesures")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    val liste = mutableListOf<MesureFirebase>()
                    for (childSnapshot in snapshot.children) {
                        val keySec = childSnapshot.key?.toLongOrNull()
                        val temp = (childSnapshot.child("temperature").value as? Number)?.toDouble()
                        val niv = (childSnapshot.child("niveau").value as? Number)?.toDouble()
                        if (keySec != null && temp != null && niv != null) {
                            liste.add(MesureFirebase(secondes = keySec, temperature = temp, niveau = niv))
                        }
                    }
                    if (liste.isNotEmpty()) {
                        trySend(liste)
                    }
                } catch (_: Exception) {
                    // Ignorer les erreurs de parsing
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Ignorer l'erreur réseau
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    fun observerAlertes(machineId: String): Flow<List<AlerteFirebase>> = callbackFlow {
        val ref = database.getReference("machines").child(machineId).child("journalAlertes")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    val liste = mutableListOf<AlerteFirebase>()
                    for (childSnapshot in snapshot.children) {
                        val key = childSnapshot.key ?: continue
                        val typeStr = childSnapshot.child("type").value as? String
                        val majSec = (childSnapshot.child("maj").value as? Number)?.toLong()
                            ?: key.substringBefore("_").toLongOrNull()
                        if (typeStr != null && majSec != null) {
                            liste.add(AlerteFirebase(id = key, typeStr = typeStr, majSec = majSec))
                        }
                    }
                    if (liste.isNotEmpty()) {
                        trySend(liste)
                    }
                } catch (_: Exception) {
                    // Ignorer les erreurs de parsing
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Ignorer l'erreur réseau
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    suspend fun ecrireSeuils(machineId: String, tempMax: Double, niveauBas: Double): Boolean {
        return try {
            withTimeoutOrNull(5_000L) {
                suspendCancellableCoroutine<Boolean> { continuation ->
                    val ref = database.getReference("machines").child(machineId).child("seuils")
                    val map = mapOf(
                        "tempMax" to tempMax,
                        "niveauBas" to niveauBas
                    )
                    ref.setValue(map).addOnCompleteListener { task ->
                        if (continuation.isActive) {
                            continuation.resume(task.isSuccessful)
                        }
                    }
                }
            } ?: false
        } catch (_: Exception) {
            false
        }
    }

    suspend fun ecrireMode(machineId: String, mode: String): Boolean {
        return try {
            withTimeoutOrNull(5_000L) {
                suspendCancellableCoroutine<Boolean> { continuation ->
                    val ref = database.getReference("machines").child(machineId).child("commande").child("mode")
                    ref.setValue(mode).addOnCompleteListener { task ->
                        if (continuation.isActive) {
                            continuation.resume(task.isSuccessful)
                        }
                    }
                }
            } ?: false
        } catch (_: Exception) {
            false
        }
    }

    suspend fun ecrireRefroidir(machineId: String, refroidir: Boolean): Boolean {
        return try {
            withTimeoutOrNull(5_000L) {
                suspendCancellableCoroutine<Boolean> { continuation ->
                    val ref = database.getReference("machines").child(machineId).child("commande").child("refroidir")
                    ref.setValue(refroidir).addOnCompleteListener { task ->
                        if (continuation.isActive) {
                            continuation.resume(task.isSuccessful)
                        }
                    }
                }
            } ?: false
        } catch (_: Exception) {
            false
        }
    }
}
