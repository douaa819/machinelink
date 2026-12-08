# AI_LOG : MachineLink

## Vue d'ensemble

| Étape | Date | Objectif | Outil / modèle | Erreurs de l'outil détectées |
|---|---|---|---|---|
| C | `16/11/2026` | Nettoyage de MainActivity + navigation initiale | Gemini (3.5 Flash Lite) | Plan flou avec un « placeholder » |
| D | `17/11/2026` | Modèles de données + repository factice | Gemini (3.5 Flash Lite) | Aucune détectée |
| E | `18/11/2026` | Écran Liste des machines | Gemini (3.5 Flash Lite) | Route et Screen regroupés ; ViewModel lié à une classe concrète |
| F | `19/11/2026` | Écran Détail d'une machine | Gemini (3.5 Flash Lite) | Texte en dur, marge doublée, faux avertissement, formats en dur |
| G | `20/11/2026` | Écran Ajout d'une machine | Gemini (3.5 Flash Lite) | Chaîne en double, statut séparé du formulaire, risque de double retour et de double clic|
| H | `23/11/2026` | Persistance locale avec Room 3 | Gemini (3.5 Flash Lite) | `REPLACE` ajouté sans demande, tri des machines oublié, convertisseur d'enum inutile, écriture Room 2 de `databaseBuilder` |
| I | `30/11/2026` | Firebase et synchronisation (ESP32, Room source unique) | Gemini (3.5 Flash Lite) | Horloges ESP32 / téléphone mélangées pour `enLigne` ; règle « `maj` identique » fausse ; `fallbackToDestructiveMigration` refusé ; bugs vus seulement sur matériel réel ; période filtrant l'historique |
| J | `03/12/2026` | Notifications d'alertes, clic vers le Détail | Gemini (3.5 Flash Lite) | Code écrit sans réponse à mes questions ; ViewModels sans `key` ; extra d'Intent relu à la rotation |
| K | `04/12/2026` | Design : palette, splash, icône | Gemini (3.5 Flash Lite) | Minimum fait, plans à corriger ; `dynamicColor = true` ; deux bandes bleues ; double padding |


---

## Étape C : Nettoyage de MainActivity (16/11/2026)

**Objectif :** supprimer le code d'exemple et mettre en place le point
d'entrée de la navigation (Navigation 3).

**Prompt clé :**
```
Contexte : App MachineLink (Kotlin, Compose, Navigation 3). Respecte AGENTS.md.
Objectif : supprimer Greeting et préparer l'appel à AppNavigation().
Contraintes : aucune dépendance, aucun fichier Gradle modifié.
Étape : plan d'abord, pas de code avant ma validation.
```

**Accepté :** la suppression de Greeting, la création de AppNavigation dans
navigation/, l'absence de modification Gradle.

**Modifié / rejeté :** le plan proposait un « placeholder ». Je l'ai
refusé. J'ai demandé un vrai début de Navigation 3 et la gestion du padding des barres système.

**Erreurs de l'outil :** plan flou (« blank/nav structure »). Détecté en
relisant le plan avant de valider.

**Vérifications :** lint OK ; émulateur : l'écran s'affiche, la rotation
ne casse rien.

---

## Étape D : Modèles et repository factice (17/11/2026)

**Objectif :** créer la couche de données avec des données factices, pour
construire les écrans de bas en haut et remplacer le factice par le vrai
à la fin.

**Prompt clé :** voir le détail ci-dessous.
```
Objectif : package data avec Machine, Mesure, Alerte (data class immuables),
interface MachineRepository (Flow + suspend), FauxMachineRepository en mémoire.
Champs précisés dans le prompt (types, enum TypeAlerte).
Contraintes : aucune dépendance, pas de Room ni Firebase, pas de !!.
Étape : plan d'abord.
```

**Accepté :** le plan et le code, conformes aux champs demandés.

**Erreurs de l'outil :** aucune détectée. Relecture faite : data class
immuables, pas de `!!`, repository exposé en `Flow`.

**Vérifications :** `./gradlew test` et `assembleDebug` : build réussi.

---

## Étape E : Écran Liste (18/11/2026)

**Objectif :** premier écran complet (Route, Screen, ViewModel, UiState).
```
**Prompt clé :** structure Route / Screen / ViewModel / UiState, LazyColumn
avec `key`, une Preview par état, interdictions de l'AGENTS.md.
```
**Accepté :** UiState (Loading, Success, Error), LazyColumn, previews.

**Modifié / rejeté :**
- Route et Screen dans le même fichier : refusé, séparés pour garder le
  Screen sans état et prévisualisable.
- ViewModel qui crée directement `FauxMachineRepository` : refusé. Il doit
  recevoir l'interface `MachineRepository` via une `ViewModelProvider.Factory`,
  pour pouvoir remplacer le faux repository par Room puis Firebase.


**Dépendance ajoutée (décision personnelle) :** `kotlinx-coroutines-test`
en `testImplementation`, pour tester les états du ViewModel. Validée par
moi, uniquement pour les tests.

**Vérifications :** tests unitaires verts, émulateur, rotation.

---

## Étape F : Écran Détail (19/11/2026)

**Objectif :** écran Détail avec température, niveau, courbe, alertes et
historique, via un identifiant passé en navigation.
```
**Prompt clé :** analyse d'abord (sans modifier de fichier), puis plan
validé avec 6 précisions : nommage cohérent, `onBack`, `retry()` réellement
branché, un composable par bloc,  aucune nouvelle
dépendance.
```

**Accepté :** graphique dessiné avec `Canvas` (natif Compose, aucune
bibliothèque), UiState à 4 états, navigation par identifiant.


**Erreurs de l'outil détectées à la relecture du code :**
1. `Text("←")` pour le bouton retour : texte en dur, pas d'icône ni de
   `contentDescription` conforme.
2. Marge système appliquée deux fois (`innerPadding` + `windowInsetsPadding`).
3. Sans mesure, la valeur vaut 0.0 donc le niveau s'affiche en alerte à tort.
4. Formats `"%.1f °C"` en dur dans le code, et `SimpleDateFormat` recréé à
   chaque recomposition.
5. Tout l'écran dans un seul fichier d'environ 400 lignes.

**Corrections :**
1. Bouton retour : `Text("←")` remplacé par une `Icon` de flèche retour avec
   `contentDescription` issu de `strings.xml`.
2. Padding doublé : retrait de `windowInsetsPadding(systemBars)`, car
   `Scaffold` fournit déjà `innerPadding`.
3. Cas sans mesure : affichage de « -- » et aucun avertissement, au lieu de
   0.0 qui déclenchait une fausse alerte de niveau.
4. Formats : `"%.1f °C"` et `"%.1f %%"` déplacés dans `strings.xml` avec un
   argument (`%1$.1f`).
5. `SimpleDateFormat` mémorisé avec `remember` : sans cela, il est recréé à
   chaque recomposition alors qu'il ne change pas.

**Vérifications :** tests unitaires, compilation, navigation Liste → Détail
→ retour, rotation.

**Rangement (décision personnelle) :** `DetailScreen.kt` faisait environ
400 lignes. J'ai décidé de créer le sous-dossier `ui/detail/composants/`
et d'y placer un composable par fichier (`StatusCard`, `KpiCard`,
`EvolutionChart`, `AlertesCard`, `HistoriqueMesures`) pour faciliter la
lecture. Déplacement pur, sans changer le comportement. Vérifié par le
build, les tests unitaires et l'émulateur.





## Étape G : Écran Ajout d'une machine (20/11/2026)

**Objectif :** formulaire d'ajout d'une machine (nom, seuil de température,
seuil de niveau) avec validation, accessible depuis un bouton « + » de la
liste.

**Prompt clé :** création de `ui/ajout/` (UiState, ViewModel, Route, Screen,
composants), id généré dans le ViewModel, virgule française acceptée,
validation (nom non vide, seuils numériques, niveau entre 0 et 100),
bouton « + » dans la liste, test unitaire de validation.

**Accepté :** découpage en composants (`AjoutTopBar`, `AjoutForm`,
`AjoutSaveButton`), id généré par le ViewModel, une Preview par état.

**Modifié / rejeté (7 précisions demandées avant de valider) :**
- Chaîne en double (`back_button_desc_ajout`) : réutilisation de
  `back_button_desc`.
- Statut d'enregistrement placé dans `AjoutUiState` pour que saisie et
  statut survivent ensemble à la rotation.
- Risque de double retour à la liste après succès : explication demandée.
- Protection contre le double clic sur Enregistrer.
- Validation : niveau 0 à 100 inclus, refus de NaN et Infinity, `trim()`
  sur le nom.
- Test sans comparer l'id aléatoire, sans bibliothèque de mock.

**Décision personnelle :** le nom accepte les chiffres, car un code
numérique est un nom valide pour une machine ; seul un nom vide est refusé.

**Erreurs de l'outil :** aucune dans le code ; les
7 points ci-dessus ont été corrigés au niveau du plan 

**Vérifications :** tests unitaires et compilation OK ; sur l'émulateur :
rotation en plein remplissage, messages d'erreur (nom vide, niveau 150),
virgule française, retour à la liste avec la nouvelle machine.

## Étape H : Persistance locale avec Room 3 (23/11/2026)

**Objectif :** conserver machines, mesures et alertes sur le téléphone,
pour qu'elles survivent à la fermeture de l'application, en remplaçant le
repository factice sans modifier les écrans ni les ViewModels.

**Travail fait par moi, sans IA :**
- Rédaction du dictionnaire de données `docs/donnees.md` (3 entités,
  champs, types, requêtes, tris), committé avant tout code.
- Ajout de la section « Données (Room) » dans `AGENTS.md`.
- Ajout des dépendances Room 3, SQLite et KSP dans les fichiers Gradle,
  puis Sync.

**Décisions personnelles :**
- `@Insert` simple, sans `REPLACE`, pour qu'un conflit d'identifiant
  provoque une erreur visible au lieu d'écraser une donnée en silence.
- Pas de clé étrangère entre mesures et machines : l'app ne supprime pas
  de machines, un index sur `machineId` suffit.
- Mesures triées de la plus ancienne à la plus récente, car l'écran Détail
  lit la dernière mesure avec `lastOrNull()`.
- Requêtes d'insertion de mesures et d'alertes repoussées à l'étape
  Firebase, pour ne pas écrire de code inutilisé.

**Prompts clés :**

H4 : entités, DAO et base
```
Contexte : App MachineLink (Kotlin, 100 % Compose, MVVM). Respecte
strictement AGENTS.md. Room 3 est déjà configuré dans Gradle.
Objectif : dans data/local/, créer exactement ce que décrit
docs/donnees.md : MachineEntity, MesureEntity, AlerteEntity, trois DAO,
AppDatabase (version 1, exportSchema activé).
Contraintes : aucun champ, type ou nom différent du dictionnaire. Aucun
fichier existant ni Gradle modifié. Pas de !!.
Étape : reformule les tables et requêtes, propose un plan, attends ma
validation.
Vérification : liste chaque écart avec docs/donnees.md.
```

H5 : repository Room et branchement
```
Objectif : créer RoomMachineRepository qui implémente MachineRepository
en déléguant aux DAO ; créer UNE seule instance de la base dans
AppContainer (Room.databaseBuilder<AppDatabase> avec AndroidSQLiteDriver) ;
analyser comment obtenir un Context sans nouvelle dépendance.
Contraintes : MachineRepository, ViewModels et écrans inchangés ; aucun
Gradle ; pas de allowMainThreadQueries ni fallbackToDestructiveMigration.
Étape : analyse puis plan, pas de code avant ma validation.
```

**Accepté :**
- Création des 3 entités, 3 DAO et `AppDatabase` dans `data/local/`.
- `RoomMachineRepository` avec conversions entité ↔ modèle.
- Classe `MachineLinkApplication` pour obtenir le `Context` sans
  dépendance, et `AppContainer` conservé en `object` (justifié : les trois
  ViewModels l'utilisent en paramètre par défaut, le changer aurait imposé
  de les modifier).

**Modifié / rejeté :**
- `OnConflictStrategy.REPLACE` refusé : non prévu au dictionnaire.
- `ORDER BY nom ASC` ajouté à `getMachines()`.
- Écriture de `databaseBuilder` : le premier plan utilisait la forme
  Room 2 (`AppDatabase::class.java`). J'ai refusé de valider
- Convertisseur `TypeAlerte` : prévu par Gemini puis supprimé après
  vérification, car Room 3 gère l'enum seul.

**Erreurs de l'outil et corrections :**
1. `REPLACE` ajouté sans demande : détecté en relisant le plan, corrigé
   avant le code.
2. Tri des machines oublié
3. Convertisseur d'enum inutile : détecté en questionnant sa nécessité,
   confirmé par le schéma exporté (`type TEXT NOT NULL`).
4. Syntaxe Room 2 pour `databaseBuilder` : détectée et corrigée en refaisant le plan.


**Écart repéré dans le code de l'agent :** le plan
H4 déclarait « aucun écart avec docs/donnees.md » alors que le tri des
machines et la stratégie `REPLACE` n'étaient pas conformes.

**Vérifications :**
- Schéma exporté `app/schemas/.../1.json` comparé colonne par colonne au
  dictionnaire : types, `NOT NULL`, clés primaires et index conformes.
- `./gradlew assembleDebug`, `test` et `lint` réussis.
- Machine ajoutée, application fermée complètement puis rouverte : la
  machine est toujours présente.
- Database Inspector : ligne présente dans la table `machines`.
- Rotation sur la Liste et le Détail sans perte.


## Étape I : Firebase et synchronisation (30-11-2026)

**Objectif :** relier l'ESP32 à l'app via Firebase Realtime Database : valeurs en direct, historique, alertes, seuils, commande de refroidissement. Room reste la source unique de vérité.

**Travail fait par moi :** Gradle et plugin Firebase, `google-services.json` (ignoré par Git), permission INTERNET, `docs/firebase.md`, mise à jour de `donnees.md` et `AGENTS.md`, modification du code ESP32 (historique `mesures`, `journalAlertes`).

**Décisions personnelles :**
- L'ESP32 écrit l'historique (il persiste app fermée) ; l'app le copie dans Room.
- Identifiant saisi dans l'écran Ajout, identique à `MACHINE_ID` ; l'app écrit les seuils dans Firebase.
- L'ESP32 décide des alertes ; l'app les affiche sans les recalculer.
- `@Insert` simple pour Ajout, IGNORE/@Upsert pour la synchro.
- Refus de `fallbackToDestructiveMigration`.

**Erreurs de l'outil et corrections :**
1. Plan de `enLigne` mélangeant l'horloge de l'ESP32 et du téléphone : corrigé par une heure de réception locale.
4. Règle « ignorer un `maj` identique » : ignorait des messages vivants, `enLigne` alternait ; diagnostic demandé avant le code, règle corrigée.
5. `fallbackToDestructiveMigration` proposé : refusé.
6. Tests unitaires verts mais bugs détectés seulement sur matériel réel (alternance, absence de rafraîchissement, courbe, fuseau de l'émulateur).
7. Sélecteur de période qui filtrait aussi l'historique : séparé.

**Vérifications :** test de bout en bout avec l'ESP32 (ajout, valeurs en direct, courbe, alertes, hors ligne en ~20 s, Refroidir), mode avion, rotation, `test` et `lint`.


## Étape J : Notifications d'alertes (03-12-2026)

**Objectif :** notification système à l'arrivée d'une nouvelle alerte, clic ouvrant l'écran Détail de la machine.

**Prompt clé :** notification des alertes nouvelles uniquement (absentes de Room, 
reçues après le premier snapshot),
canal, permission POST_NOTIFICATIONS, clic vers le Détail avec identifiant.

**Accepté :** `MachineNotificationManager`, icône `ic_notification` dédiée, demande de permission avec explication préalable.

**Modifié / rejeté :** j'ai demandé une icône monochrome au lieu de l'icône d'application.

**Erreurs de l'outil :**
1. Gemini a codé sans répondre à mes deux questions préalables (entorse à ma règle « plan avant code »).
2. `DetailViewModel` et `AjoutViewModel` créés sans `key` : le Détail de la machine 2 affichait la machine 1, et le second « + » 
revenait aussitôt à la liste (statut `Succes` conservé). Détecté en test manuel, corrigé.
3. L'extra de l'Intent relu à chaque rotation pouvait ré-empiler un Détail : corrigé.

**Vérifications :** test sur émulateur Android 13+, alerte par le potentiomètre, clic sur la notification, 
trois ajouts d'affilée, rotation. 

**Limites :** notification seulement tant que le processus de l'app est actif (pas de service au premier plan ni FCM).

## Etape K: Design ; palette, splash, icône (04-12-2026) 

**Objectif** : rendre l'interface plus sobre et professionnelle.

**Résumé** : j'ai fait plusieurs essais de design avec l'agent. Le résultat n'était pas satisfaisant.
Il n'a fait que le minimum, j'ai donc dû corriger ses plans et préciser mes prompts à chaque fois.


## Bilan réflexif 

**Où l'IA m'a fait gagner le plus de temps :**
- Le code répétitif : entités, DAO, écrans Compose, ViewModels, tests unitaires.
- La mise en place de l'architecture une fois mes règles écrites dans AGENTS.md
  et mes spécifications (docs/donnees.md, docs/firebase.md) fournies.
- Les tâches de rangement (composants séparés, strings.xml, etc).

**Où elle m'a induite en erreur :**
- Elle a ajouté des choix que je n'avais pas demandés : REPLACE à l'insertion,
  fallbackToDestructiveMigration, dépendance Firebase Analytics copiée de la console.
- Elle a mélangé l'horloge de l'ESP32 et celle du téléphone pour décider
  « en ligne », ce qui faisait alterner l'état.
- Des bugs invisibles aux tests unitaires : ViewModel réutilisé sans key
  (la machine 2 affichait la machine 1), écran Ajout fermé aussitôt,
  courbe mal échelonnée. Je les ai trouvés en testant sur émulateur
  avec la vraie carte.
- Elle a parfois codé avant ma validation du plan.

**Ce que je ferais différemment :**
- Préparer le thème et la palette dès le début.
---