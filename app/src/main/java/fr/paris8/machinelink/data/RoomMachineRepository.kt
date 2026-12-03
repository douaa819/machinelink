package fr.paris8.machinelink.data

 import android.content.Context
import fr.paris8.machinelink.R
import fr.paris8.machinelink.data.local.AlerteDao
import fr.paris8.machinelink.data.local.AlerteEntity
import fr.paris8.machinelink.data.local.MachineDao
import fr.paris8.machinelink.data.local.MachineEntity
import fr.paris8.machinelink.data.local.MesureDao
import fr.paris8.machinelink.data.local.MesureEntity
import fr.paris8.machinelink.data.remote.EtatFirebase
import fr.paris8.machinelink.data.remote.FirebaseMachineDataSource
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class RoomMachineRepository(
    private val machineDao: MachineDao,
    private val mesureDao: MesureDao,
    private val alerteDao: AlerteDao,
    private val notificationManager: MachineNotificationManager,
    private val firebaseDataSource: FirebaseMachineDataSource = FirebaseMachineDataSource(),
    private val context: Context,
    private val scope: CoroutineScope
) : MachineRepository {

    private val ecoutesActivesMap = ConcurrentHashMap<String, Job>()
    private val dernieresReceptionsMsMap = ConcurrentHashMap<String, Long>()
    private val dernieresMajSecMap = ConcurrentHashMap<String, Long>()
    private val derniersEtatsMap = ConcurrentHashMap<String, EtatFirebase>()
    private val derniersEnLigneMap = ConcurrentHashMap<String, Boolean>()

    init {
        scope.launch {
            machineDao.reinitialiserStatutEnLigne()
        }
        scope.launch {
            observerMachinesEtSynchroniser()
        }
        scope.launch {
            observerExpirationEnLigne()
        }
    }

    private suspend fun observerMachinesEtSynchroniser() {
        machineDao.getMachines().collect { listeMachines ->
            val idsActuels = listeMachines.map { it.id }.toSet()

            // Arrêter l'écoute des machines qui ne sont plus dans Room
            val idsAArreter = ecoutesActivesMap.keys.filter { it !in idsActuels }
            for (id in idsAArreter) {
                ecoutesActivesMap.remove(id)?.cancel()
                dernieresReceptionsMsMap.remove(id)
                dernieresMajSecMap.remove(id)
                derniersEtatsMap.remove(id)
                derniersEnLigneMap.remove(id)
            }

            // Démarrer l'écoute pour les nouvelles machines présentes dans Room
            for (machine in listeMachines) {
                if (!ecoutesActivesMap.containsKey(machine.id)) {
                    val job = scope.launch {
                        demarrerEcouteMachine(machine.id)
                    }
                    ecoutesActivesMap[machine.id] = job
                }
            }
        }
    }

    private fun demarrerEcouteMachine(machineId: String) {
        scope.launch {
            var premierEvenement = true
            firebaseDataSource.observerEtat(machineId).collect { etatRecu ->
                val dernierEtat = derniersEtatsMap[machineId]

                // Si un champ (temperature ou niveau) est absent, conserve la valeur précédente
                val temperatureFinal = etatRecu.temperature ?: dernierEtat?.temperature
                val niveauFinal = etatRecu.niveau ?: dernierEtat?.niveau

                val etatAEnregistrer = etatRecu.copy(
                    temperature = temperatureFinal,
                    niveau = niveauFinal
                )

                val estPremier = premierEvenement
                if (premierEvenement) {
                    premierEvenement = false
                }

                // Preuve de vie : (a) pas le premier événement, ET (b) maj, temperature, niveau ou vanneOuverte diffère du dernier message traité
                val estPreuveDeVie = !estPremier && (dernierEtat == null || etatAEnregistrer != dernierEtat)

                derniersEtatsMap[machineId] = etatAEnregistrer

                val enLigneActuel = derniersEnLigneMap.getOrPut(machineId) { false }
                val enLigneFinal: Boolean

                if (estPreuveDeVie) {
                    dernieresReceptionsMsMap[machineId] = System.currentTimeMillis()
                    enLigneFinal = true
                    derniersEnLigneMap[machineId] = true
                } else {
                    enLigneFinal = enLigneActuel
                }

                if (etatAEnregistrer.majSec != null) {
                    dernieresMajSecMap[machineId] = etatAEnregistrer.majSec
                }

                machineDao.updateEtatMachine(
                    id = machineId,
                    enLigne = enLigneFinal,
                    vanneOuverte = etatAEnregistrer.vanneOuverte,
                    temperature = etatAEnregistrer.temperature,
                    niveau = etatAEnregistrer.niveau,
                    mode = etatAEnregistrer.mode ?: dernierEtat?.mode ?: "auto"
                )
            }
        }

        scope.launch {
            firebaseDataSource.observerMesures(machineId).collect { mesuresFirebase ->
                val entities = mesuresFirebase.map { item ->
                    MesureEntity(
                        machineId = machineId,
                        temperature = item.temperature,
                        niveau = item.niveau,
                        horodatage = item.secondes * 1000L
                    )
                }
                mesureDao.insertMesuresSync(entities)
            }
        }

        scope.launch {
            var premierSnapshotAlertes = true
            firebaseDataSource.observerAlertes(machineId).collect { alertesFirebase ->
                val estPremier = premierSnapshotAlertes
                if (premierSnapshotAlertes) {
                    premierSnapshotAlertes = false
                }

                for (item in alertesFirebase) {
                    val typeEnum = try {
                        TypeAlerte.valueOf(item.typeStr)
                    } catch (_: Exception) {
                        null
                    }

                    val messageStr = when (typeEnum) {
                        TypeAlerte.TEMPERATURE_HAUTE -> context.getString(R.string.alerte_temp_haute)
                        TypeAlerte.NIVEAU_BAS -> context.getString(R.string.alerte_niveau_bas)
                        TypeAlerte.MONTEE_RAPIDE -> context.getString(R.string.alerte_montee_rapide)
                        null -> null
                    }

                    if (typeEnum != null && messageStr != null) {
                        val alerteEntity = AlerteEntity(
                            id = item.id,
                            machineId = machineId,
                            type = typeEnum,
                            message = messageStr,
                            horodatage = item.majSec * 1000L
                        )

                        val existeDeja = alerteDao.existeAlerte(item.id)
                        alerteDao.upsertAlerteSync(alerteEntity)

                        if (!estPremier && !existeDeja) {
                            val machineEntity = machineDao.getMachineEntity(machineId)
                            val machineNom = machineEntity?.nom ?: machineId
                            val notificationId = (machineId.hashCode() + item.id.hashCode()).let { if (it < 0) -it else it }
                            notificationManager.showAlerteNotification(
                                machineId = machineId,
                                machineNom = machineNom,
                                messageAlerte = messageStr,
                                notificationId = notificationId
                            )
                        }
                    }
                }
            }
        }
    }

    private suspend fun observerExpirationEnLigne() {
        while (scope.isActive) {
            delay(5_000L)
            val nowMs = System.currentTimeMillis()
            for (machineId in ecoutesActivesMap.keys) {
                val lastMs = dernieresReceptionsMsMap[machineId]
                if (lastMs == null || (nowMs - lastMs >= 20_000L)) {
                    derniersEnLigneMap[machineId] = false
                    machineDao.updateEnLigne(machineId, false)
                }
            }
        }
    }

    override fun getMachines(): Flow<List<Machine>> {
        return machineDao.getMachines().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getMachine(id: String): Flow<Machine?> {
        return machineDao.getMachine(id).map { entity ->
            entity?.toDomain()
        }
    }

    override fun getMesures(machineId: String, depuis: Long): Flow<List<Mesure>> {
        return mesureDao.getMesures(machineId, depuis).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getHistoriqueMesures(machineId: String): Flow<List<Mesure>> {
        return mesureDao.getHistoriqueMesures(machineId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getAlertes(machineId: String): Flow<List<Alerte>> {
        return alerteDao.getAlertes(machineId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun existeMachine(id: String): Boolean {
        return machineDao.existeMachine(id)
    }

    override suspend fun ajouterMachine(machine: Machine): Boolean {
        machineDao.insertMachine(machine.toEntity())
        return firebaseDataSource.ecrireSeuils(
            machineId = machine.id,
            tempMax = machine.seuilTemperature,
            niveauBas = machine.seuilNiveau
        )
    }

    override suspend fun setMode(machineId: String, mode: ModeMachine): Boolean {
        val modeStr = mode.toFirebaseString()
        val success = firebaseDataSource.ecrireMode(machineId, modeStr)
        if (success && mode == ModeMachine.AUTO) {
            firebaseDataSource.ecrireRefroidir(machineId, false)
        }
        return success
    }

    override suspend fun setRefroidir(machineId: String, refroidir: Boolean): Boolean {
        return firebaseDataSource.ecrireRefroidir(machineId, refroidir)
    }

    private fun MachineEntity.toDomain(): Machine = Machine(
        id = id,
        nom = nom,
        seuilTemperature = seuilTemperature,
        seuilNiveau = seuilNiveau,
        enLigne = enLigne,
        vanneOuverte = vanneOuverte,
        temperature = temperature,
        niveau = niveau,
        mode = ModeMachine.fromFirebaseString(mode)
    )

    private fun Machine.toEntity(): MachineEntity = MachineEntity(
        id = id,
        nom = nom,
        seuilTemperature = seuilTemperature,
        seuilNiveau = seuilNiveau,
        enLigne = enLigne,
        vanneOuverte = vanneOuverte,
        temperature = temperature,
        niveau = niveau,
        mode = mode.toFirebaseString()
    )

    private fun MesureEntity.toDomain(): Mesure = Mesure(
        machineId = machineId,
        temperature = temperature,
        niveau = niveau,
        horodatage = horodatage
    )

    private fun AlerteEntity.toDomain(): Alerte = Alerte(
        id = id,
        machineId = machineId,
        type = type,
        message = message,
        horodatage = horodatage
    )
}
