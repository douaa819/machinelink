# MachineLink

**Surveillez, alertez, pilotez.** Application Android de supervision de machines pour petites industries (cas concret : une cuve de fermentation), connectée à une carte ESP32.

Projet final du cours de développement mobile (Université Paris 8) · Douaa ZAMMIT

## Problème et public cible

Les brasseries artisanales, fromageries et petites caves doivent garder la température d'une cuve dans une plage précise (par exemple 18 à 22 °C). Au-delà, la production est ratée. Les solutions industrielles sont souvent trop génériques ou trop lourdes pour une petite installation.

MachineLink permet au technicien de surveiller ses cuves à distance, d'être alerté à temps et d'agir sur le refroidissement.

## Fonctionnalités

- **Liste des machines** : état en ligne ou hors ligne, accès au détail.
- **Ajout d'une machine** : nom, identifiant de la carte, seuils de température et de niveau. Les seuils sont envoyés à la carte.
- **Détail d'une machine** :
    - température et niveau en direct ;
    - courbes d'évolution sur 1 h ou 24 h, avec axes ;
    - historique des mesures (« Voir plus ») ;
    - historique des alertes.
- **Notifications système** quand une nouvelle alerte arrive (permission demandée au bon moment, comportement correct en cas de refus). Un clic ouvre la machine concernée.
- **Refroidissement** : mode automatique ou manuel, bouton Refroidir / Arrêter, état réel de la vanne.

## Captures d'écran

| Liste | Ajout | Détail | Détail | Notification |
|---|---|---|---|---|
| ![Liste](store/screenshots/liste.png) | ![Ajout](store/screenshots/ajout.png) | ![Détail 1](store/screenshots/detail1.png) | ![Détail 2](store/screenshots/detail2.png) | ![Notification](store/screenshots/notification.png) |
## Démonstration
Vidéo de démonstration (interaction entre application et carte ESP32) : https://drive.google.com/file/d/1r4qaG-MKml84uRDIksPMhfkKGxuBy3by/view?usp=sharing

## Architecture

```
ESP32 ──► Firebase Realtime Database ──► Repository ──► Room ──► ViewModel ──► Écran
              (SDK, écoute en direct)       (synchro)   (source     (UiState)   (Compose)
                                                         unique de
                                                         vérité)
```

MVVM, une seule Activity, un dossier par écran dans `ui/`.

| Couche | Rôle | Dossier |
|---|---|---|
| UI | Route (branche le ViewModel) + Screen (sans état, prévisualisable) | `ui/<écran>/` |
| État | `UiState` scellé (Loading, Success, Error…), `StateFlow` | `ViewModel` de chaque écran |
| Données | Interface `MachineRepository`, Room, source Firebase | `data/`, `data/local/`, `data/remote/` |
| Navigation | Pile d'écrans, identifiants passés (jamais d'objets) | `navigation/` |

**Room est la source unique de vérité** : l'écran lit toujours Room et jamais Firebase. Firebase ne fait que mettre Room à jour.

## Choix techniques

- **Kotlin** et **Jetpack Compose** (Material 3), 100 % Compose.
- **Navigation 3**, `ViewModel` + `StateFlow` + `collectAsStateWithLifecycle()`.
- **Room 3** (KSP) pour les machines, mesures et alertes. Les schémas exportés sont dans `app/schemas/`. Le modèle est décrit dans `docs/donnees.md`.
- **Firebase Realtime Database via son SDK** plutôt que Retrofit : il écoute les changements en direct et gère la reconnexion, ce qui convient à des mesures en temps réel. Le contrat est décrit dans `docs/firebase.md`.
- **Notifications système** (`NotificationCompat`), sans FCM.
- Dessin des courbes avec le `Canvas` de Compose, sans bibliothèque de graphiques.

## Gestion du hors ligne et des erreurs

Ces comportements ne se voient pas toujours à l'écran :

- **Sans réseau**, l'application affiche les dernières données stockées dans Room (machines, mesures, alertes).
- **Une machine passe « Hors ligne »** après 20 s sans message de la carte. Les valeurs en direct sont alors remplacées par « -- » et les contrôles de refroidissement sont désactivés.
- **Statut en ligne** : décidé à un seul endroit, avec l'heure de réception locale. L'horloge de la carte n'est jamais comparée à celle du téléphone.
- **Écritures Firebase** (seuils, mode, refroidissement) : timeout de 5 s, message d'erreur et aucun crash.
- **Données mal formées** reçues de Firebase : ignorées, sans arrêt de l'application.
- **Synchronisation sans doublon** : index unique sur les mesures et `@Upsert` sur les alertes, car les mêmes données sont rejouées à chaque ouverture.
- **Cycle de vie** : rotation et arrière-plan sans perte de données. La saisie et l'état des écrans vivent dans les `ViewModel`.
- **Validation des entrées** : nom non vide, identifiant (minuscules, chiffres, tirets, 30 caractères, sans doublon), seuils numériques (virgule française acceptée), niveau entre 0 et 100, protection contre le double clic.

## Tests

24 tests unitaires, lancés avec `./gradlew test`. Ils couvrent :

- la validation complète du formulaire d'ajout (ID trop long/interdit/doublon, nom requis, seuils invalides, virgule française, avertissement si Firebase hors ligne, et réinitialisation pour second ajout) ;
- les états des ViewModels (`Loading`, `Success` avec ou sans données, `NotFound`, `Error`, et la reprise via `retry()`) ;
- le filtrage par période des courbes (1 h vs 24 h) et l'indépendance du tableau d'historique ;
- l'exécution des commandes (mode, refroidissement) et la gestion de leurs erreurs (`clearError()`).

## Matériel (ESP32)

| Composant | Rôle |
|---|---|
| Potentiomètre | simule la température de la cuve |
| Capteur ultrasonique | mesure le niveau de liquide |
| Servomoteur | simule la vanne de refroidissement |
| LED | signale une alerte |

Le code est dans `esp32/`. 

La carte :

- écrit `etat` toutes les 5 s, une mesure par minute (`mesures`) et un événement par alerte (`journalAlertes`) ;
- lit `commande` (mode, refroidir) et `seuils`.

L'historique est écrit par la carte, donc il continue même application fermée. L'application le copie dans Room.

## Évolution du scope par rapport au pitch

- **Non réalisé** : mise à jour OTA du firmware, configuration Wi-Fi de la carte par point d'accès, rôles administrateur, notifications push FCM, application bilingue.
- **Pourquoi** : priorité à une application stable et complète sur le cœur du besoin (surveiller, alerter, piloter), dans le temps disponible.
- **Ajouté** : l'identifiant de la machine saisi à l'ajout, qui relie l'application à la carte.

## Limites connues

- Règles de la base Firebase ouvertes pendant le développement. Une vraie mise en ligne demande l'authentification.
- Notifications tant que le processus de l'application est actif (pas de service au premier plan ni de FCM).
- Pas de nettoyage des anciennes mesures. L'écran affiche les 100 dernières lignes.
- Ajout hors connexion : la machine est enregistrée et les seuils partent à la reconnexion, sans message dédié.
- Prototype : température simulée par un potentiomètre, niveau par un capteur ultrasonique.

## Compiler et lancer

1. Android Studio récent, JDK fourni, SDK Android 37.
2. Créer un projet Firebase (Realtime Database), enregistrer l'application `fr.paris8.machinelink` et placer **son propre** `google-services.json` dans `app/`. Ce fichier n'est pas dans le dépôt.
3. `./gradlew assembleDebug` puis lancer sur un émulateur ou un téléphone.
4. Ajouter une machine avec le même identifiant que `MACHINE_ID` dans le code de la carte.

## Utilisation de l'IA

Gemini dans Android Studio, toujours en deux temps : plan d'abord, code après ma validation. Les règles sont dans `AGENTS.md`, les spécifications dans `docs/`. Le détail des prompts, des erreurs de l'outil et de leurs corrections est dans `AI_LOG.md`.

## Structure du dépôt

```
app/            code Kotlin, schémas Room (app/schemas)
docs/           donnees.md, firebase.md
esp32/          code de la carte
store/          store listing (textes, icône 512, captures)
AGENTS.md  AI_LOG.md  README.md

```