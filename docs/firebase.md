# Contrat Firebase

## Décisions (mise à jour)
- L'historique est écrit par l'ESP32 dans Firebase, puis copié dans Room
  par l'app (au démarrage et en continu). Il persiste app fermée.
- L'app écrit les seuils dans machines/{id}/seuils à l'ajout ; l'ESP32
  les lit. Mêmes valeurs des deux côtés.
- L'identifiant est saisi dans l'écran Ajout (champ séparé) et doit être identique à MACHINE_ID dans secrets.h. 
  L'app écrit seuils/tempMax et seuils/niveauBas à l'ajout


## Chemins lus
| Chemin | Utilisation |
|---|---|
| machines/{id}/etat/* | valeur courante, vanneOuverte, enLigne = message reçu dans les 20 dernières secondes |
| machines/{id}/mesures/{secondes} : temperature, niveau | Mesure (horodatage = clé × 1000) |
| machines/{id}/journalAlertes/{secondes}_{TYPE} : type, maj | Alerte (id = clé) |

## Chemins écrits par l'app
| Chemin | Utilisation |
|---|---|
| machines/{id}/seuils/tempMax, niveauBas | à l'ajout |
| machines/{id}/commande/mode, refroidir | bouton Refroidir (plus tard) |