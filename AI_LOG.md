# AI_LOG

## Séance 1 : 16/11/2026 : Nettoyage de MainActivity et navigation initiale

**Objectif :** supprimer le code d'exemple d'Android Studio et mettre en
place le point d'entrée de la navigation (Navigation 3), première brique
de la structure du projet.

**Outil et modèle :** Gemini dans Android Studio (3.5 Flash Lite),
en mode planification.

**Prompt clé :**

Contexte : App Android MachineLink (Kotlin, 100 % Compose, Material 3,
Navigation 3). Respecte strictement AGENTS.md.
Objectif : supprimer Greeting et son Preview de MainActivity.kt, et
préparer l'appel à AppNavigation() dans setContent.
Contraintes : aucune dépendance, aucun fichier Gradle modifié, rien hors
de cette tâche.
Étape : propose d'abord un plan, pas de code avant ma validation.
Vérification : explique comment je teste.


**Accepté / modifié / rejeté :**
- Accepté : la suppression de Greeting, la création de AppNavigation dans
  navigation/, et le fait qu'aucun fichier Gradle ne soit touché.
- Modifié : le plan parlait d'un « placeholder ». Je l'ai refusé car mon
  AGENTS.md demande du code sans placeholder. J'ai demandé un vrai début
  de Navigation 3 (clé Liste en @Serializable data object, NavKey,
  rememberNavBackStack, NavDisplay).
- Modifié : le Scaffold disparaissait. J'ai accepté car chaque écran aura
  le sien, mais j'ai demandé de gérer le padding des barres système
  (edge-to-edge), et un texte dans strings.xml plutôt qu'en dur.

**Erreurs de l'outil et corrections :**
- Le plan initial était flou (« blank/nav structure ») et proposait un
  placeholder contraire à mes règles. Détecté en relisant le plan avant
  de valider ; corrigé en précisant mon prompt de validation.
- Aucune erreur de compilation.

**Vérifications :**
- `./gradlew lint` : build réussi.
- Émulateur : « Liste des machines » s'affiche au centre, sous la barre
  de statut ; la rotation ne casse rien.

## Séance 2 : 17/11/2026 : Creation de modele et le repository factile 
je developpe de bas en haut et a la fin je remplace le factile par le vrai

**Prompt clé :**
Contexte : App Android MachineLink (Kotlin, 100 % Compose, Material 3,
Navigation 3, MVVM). Respecte strictement AGENTS.md.
Objectif : créer le package data avec :
- Machine.kt, Mesure.kt, Alerte.kt : des data class immuables (val
  uniquement).
  Machine : id (String), nom, seuilTemperature (Double), seuilNiveau
  (Double), enLigne (Boolean), vanneOuverte (Boolean).
  Mesure : machineId, temperature (Double), niveau (Double), horodatage (Long).
  Alerte : id, machineId, type (enum TypeAlerte : TEMPERATURE_HAUTE,
  NIVEAU_BAS, MONTEE_RAPIDE), message, horodatage (Long).
- MachineRepository.kt : une interface qui expose des Flow (liste des
  machines, une machine par id, mesures d'une machine, alertes d'une
  machine) et une fonction suspend pour ajouter une machine.
- FauxMachineRepository.kt : implémentation en mémoire avec quelques
  machines factices, temporaire, remplacée plus tard par Room et Firebase.
  Contraintes : aucune dépendance ajoutée, aucun fichier Gradle modifié,
  pas de Room ni de Firebase, pas de !!, rien hors de cette tâche.
  Nommage : PascalCase pour les classes, un fichier par classe, concepts
  métier en français (Machine, Mesure, Alerte), noms de membres en camelCase.
  Étape : propose d'abord un plan. N'écris pas de code avant ma validation.
  Vérification : explique comment je teste.


**Accepté / modifié / rejeté :**

l'ajout du package Data avec les data class et leur etat demandé et le faux repository des données factiles.


**Erreurs de l'outil et corrections :**



**Vérifications :**