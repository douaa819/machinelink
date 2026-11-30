# AGENTS.md — MachineLink

> Règles impératives pour tout assistant IA qui intervient sur ce dépôt.
> En cas de doute ou de conflit avec une demande : s'arrêter et poser la question.

## Objectif de l'application

MachineLink est une application Android de supervision de machines pour petites industries (cas concret : une cuve de fermentation). Le technicien surveille la température et le niveau à distance, reçoit des alertes et commande le refroidissement. Le code doit être proche d'une application publiable : stable, sans placeholder. L'étudiante doit pouvoir expliquer chaque ligne : le code reste simple et lisible.

Fonctions à implémenter : liste des machines, détail (température, niveau, courbe, historique), alertes avec notification, ajout d'une machine, commande « Refroidir ».
À ne pas implémenter sauf demande explicite : mise à jour OTA, configuration Wi-Fi de la carte, FCM, rôles, application bilingue.

## Stack technique

Kotlin, Jetpack Compose avec Material 3 (100 % Compose), Navigation 3, ViewModel avec StateFlow, Room, Firebase Realtime Database, notifications système.
Package `fr.paris8.machinelink`, un seul module `:app`, une seule Activity (`MainActivity`).
Les versions sont dans `gradle/libs.versions.toml`.

## Organisation du code

- Architecture MVVM : View (composables), ViewModel (état de l'écran), Model (données : repository, Room, Firebase).
- Code : `app/src/main/java/fr/paris8/machinelink/`. Textes : `app/src/main/res/values/strings.xml`. Versions des bibliothèques : `gradle/libs.versions.toml`.
- Un dossier par écran sous `ui/` (par exemple `ui/machines/`), contenant la Route, le Screen et le ViewModel de cet écran.
- `data/` contient les modèles, les DAO, le repository et la source Firebase. `navigation/` contient la navigation. `ui/theme/` contient le thème.
- Flux : Firebase vers Repository vers Room vers ViewModel vers écran. L'écran n'accède jamais directement aux données.

## Commandes utiles

- `./gradlew assembleDebug` : compiler.
- `./gradlew test` : tests unitaires.
- `./gradlew lint` : analyse statique, corriger chaque erreur.

## Conventions de code

- Compose : un écran = une Route (branche le ViewModel) + un Screen (sans état, reçoit l'état et des lambdas). L'état descend, les événements remontent.
- Chaque écran expose un UiState avec au moins Loading, Success (dont le cas liste vide) et Error. L'utilisateur voit toujours l'état courant ; l'interface ne reste jamais figée.
- ViewModel : état privé modifiable, état public en lecture seule (StateFlow), lu avec `collectAsStateWithLifecycle()`.
- Saisie et onglet : `rememberSaveable` ou ViewModel, pour survivre à la rotation.
- Navigation 3 uniquement, dans une seule Activity. On passe un identifiant, jamais un objet.
- Tout composable public prend un `modifier` en paramètre. Chaque état du UiState a une Preview.
- Aucun texte ni couleur en dur : `strings.xml` et `MaterialTheme`. Un `contentDescription` sur chaque icône.
- Kotlin : `val` par défaut, objets d'état immuables, jamais de `!!`. Travail lourd (réseau, base) hors du thread principal avec les coroutines.
- Classes qui représentent les concepts de l'application nommées en français (`Machine`, `Mesure`, `Alerte`).

## Ce que l'agent ne doit pas faire

- Ne jamais écrire du code avant que j'aie validé un plan.
- Ne pas ajouter de dépendance, ne pas changer de version, ne pas modifier les fichiers Gradle sans me le dire avant.
- Ne jamais utiliser `NavHost`, les Fragments, les layouts XML, `collectAsState()`, ni exposer un état modifiable publiquement.
- Ne jamais écrire, lire ou afficher de secret (clé d'API, mot de passe, `app/google-services.json`). Ne jamais toucher à `local.properties`.
- Ne pas commiter ni pousser : je le fais moi-même.
- Ne pas inventer d'API : en cas d'incertitude, le dire et renvoyer vers developer.android.com.
- Ne pas modifier de fichiers hors de la tâche demandée, ni refactorer au passage.

## Données (Room)
- Modèle : docs/donnees.md fait foi. Aucun champ, type ou nom différent
  sans mon accord.
- Room 3 uniquement : androidx.room3. KSP, jamais kapt.
- DAO : suspend ou Flow, jamais bloquant.
- Driver : AndroidSQLiteDriver.
- Jamais sans mon accord : allowMainThreadQueries,
  fallbackToDestructiveMigration.
- Entités et DAO dans data/local/.
- L'UI ne voit que Machine, Mesure, Alerte, jamais une @Entity.
- L'interface MachineRepository ne change pas sans mon accord.

## Données distantes (Firebase)
- Contrat : docs/firebase.md fait foi. Aucune clé ou chemin différent
  sans mon accord.
- Firebase Realtime Database via son SDK (pas de Retrofit).
- Room reste la source unique de vérité : l'écran ne lit jamais Firebase
  directement.
- Firebase écrit dans Room via le repository ; en cas d'erreur réseau,
  les données Room restent affichées.
- Code Firebase dans data/remote/ uniquement.
- Jamais lire, afficher ou citer google-services.json.
- Toute dépendance : me dire le nom et la version avant.
- 
## Fin de chaque tâche

Donner la liste des fichiers modifiés, expliquer simplement ce que fait chaque fichier, et indiquer comment tester (compiler, lancer, rotation de l'écran, cas limites).
