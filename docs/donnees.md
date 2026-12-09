# Dictionnaire de données

## Décision
Room stocke les machines, les mesures et les alertes, pour consulter
l'historique hors connexion et garder les machines ajoutées.
L'interface ne voit que Machine, Mesure, Alerte (jamais les entités).

## MachineEntity · table machines
| Champ | Type Kotlin → SQLite | Signification |
|---|---|---|
| id | String → TEXT, clé primaire | Identifiant (généré par l'app) |
| nom | String → TEXT | Nom de la cuve |
| seuilTemperature | Double → REAL | Seuil max de température |
| seuilNiveau | Double → REAL | Seuil min de niveau |
| enLigne | Boolean → INTEGER | 0 ou 1 |
| vanneOuverte | Boolean → INTEGER | 0 ou 1 |
| temperature | Double? → REAL | Température courante (°C) de l'état |
| niveau | Double? → REAL | Niveau courant (%) de l'état |
| mode | String → TEXT | Mode de fonctionnement (AUTO / MANUEL) |

## MesureEntity · table mesures
| id | Long → INTEGER, clé primaire autoGenerate | Identifie la mesure |
| machineId | String → TEXT | Machine concernée (index) |
| temperature | Double → REAL | °C |
| niveau | Double → REAL | % |
| horodatage | Long → INTEGER | ms depuis 1970 |

## AlerteEntity · table alertes
| id | String → TEXT, clé primaire | Identifiant |
| machineId | String → TEXT | Machine concernée (index) |
| type | TypeAlerte → TEXT | Nom de la constante (ne pas la renommer) |
| message | String → TEXT | Texte de l'alerte |
| horodatage | Long → INTEGER | ms depuis 1970 |

## Requêtes nécessaires
1. Observer toutes les machines → Flow
2. Observer une machine par id → Flow (peut être absente)
3. Ajouter une machine → suspend
4. Observer les mesures d'une machine, **de la plus ancienne à la plus
   récente** → Flow
5. Observer les alertes d'une machine, de la plus récente à la plus
   ancienne → Flow

## Mise à jour : synchronisation Firebase

### Décision
Firebase alimente Room (source unique de vérité). La synchro rejoue des
données déjà reçues : les insertions de synchro ignorent ou remplacent
les doublons. L'écran Ajout garde un @Insert simple (un conflit = erreur).

### Modifications des tables
- mesures : index UNIQUE sur (machineId, horodatage).
- alertes : id = clé Firebase (`{secondes}_{TYPE}`), clé primaire.
- machines : inchangée.

### Requêtes ajoutées
6. Synchroniser une mesure → suspend, ignore le doublon
   (@Insert avec stratégie IGNORE, ou @Upsert)
7. Synchroniser une alerte → suspend, remplace si même id (@Upsert)
8. Mettre à jour l'état d'une machine (enLigne, vanneOuverte) → suspend
   (@Query UPDATE ... WHERE id = :id)

### Conversions depuis Firebase
- horodatage mesure = clé Firebase (secondes) × 1000
- horodatage alerte = `maj` (secondes) × 1000
- enLigne = dernière `etat/maj` datant de moins de 60 s

```