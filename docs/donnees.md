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

## À ajouter à l'étape Firebase
6. Ajouter une mesure → suspend
7. Ajouter une alerte → suspend