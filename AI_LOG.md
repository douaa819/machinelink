# AI_LOG : MachineLink

## Vue d'ensemble

| Étape | Date | Objectif | Outil / modèle | Erreurs de l'outil détectées |
|---|---|---|---|---|
| C | 16/11/2026 | Nettoyage de MainActivity + navigation initiale | Gemini (3.5 Flash Lite) | Plan flou avec un « placeholder » |
| D | 17/11/2026 | Modèles de données + repository factice | Gemini (3.5 Flash Lite) | Aucune détectée |
| E | 18/11/2026 | Écran Liste des machines | Gemini (3.5 Flash Lite) | Route et Screen regroupés ; ViewModel lié à une classe concrète |
| F | 19/11/2026 | Écran Détail d'une machine | Gemini (3.5 Flash Lite) | Texte en dur, marge doublée, faux avertissement, formats en dur |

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
refusé car mon AGENTS.md demande du code sans placeholder. J'ai demandé un
vrai début de Navigation 3 et la gestion du padding des barres système.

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

**Prompt clé :** structure Route / Screen / ViewModel / UiState, LazyColumn
avec `key`, une Preview par état, interdictions de l'AGENTS.md.

**Accepté :** UiState (Loading, Success, Error), LazyColumn, previews.

**Modifié / rejeté :**
- Route et Screen dans le même fichier : refusé, séparés pour garder le
  Screen sans état et prévisualisable.
- ViewModel qui crée directement `FauxMachineRepository` : refusé. Il doit
  recevoir l'interface `MachineRepository` via une `ViewModelProvider.Factory`,
  pour pouvoir remplacer le faux repository par Room puis Firebase.
- Je lui ai demandé où est créée l'instance unique du repository
  (réponse : `AppContainer`).

**Erreurs de l'outil :** les deux points ci-dessus, détectés en comparant
le plan à mon AGENTS.md.

**Dépendance ajoutée (décision personnelle) :** `kotlinx-coroutines-test`
en `testImplementation`, pour tester les états du ViewModel. Validée par
moi, uniquement pour les tests.

**Vérifications :** tests unitaires verts, émulateur, rotation.

---

## Étape F : Écran Détail (19/11/2026)

**Objectif :** écran Détail avec température, niveau, courbe, alertes et
historique, via un identifiant passé en navigation.

**Prompt clé :** analyse d'abord (sans modifier de fichier), puis plan
validé avec 6 précisions : nommage cohérent, `onBack`, `retry()` réellement
branché, un composable par bloc, cas limites du graphique, aucune nouvelle
dépendance.

**Accepté :** graphique dessiné avec `Canvas` (natif Compose, aucune
bibliothèque), UiState à 4 états, navigation par identifiant.

**Modifié / rejeté :** pas de bouton « Refroidir » à cette étape (prévu
plus tard, étape L).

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
   argument (`%1$.1f`), pour respecter « aucun texte en dur ».
5. `SimpleDateFormat` mémorisé avec `remember` : sans cela, il est recréé à
   chaque recomposition alors qu'il ne change pas.

**Vérifications :** tests unitaires, compilation, navigation Liste → Détail
→ retour, rotation.

**Rangement (décision personnelle) :** `DetailScreen.kt` faisait environ
400 lignes. J'ai décidé de créer le sous-dossier `ui/detail/composants/`
et d'y placer un composable par fichier (`StatusCard`, `KpiCard`,
`EvolutionChart`, `AlertesCard`, `HistoriqueMesures`) pour faciliter la
lecture. Déplacement pur, sans changer le comportement. Vérifié par le
build, les tests unitaires (même nombre) et l'émulateur.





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

## Bilan réflexif 

- Où l'IA m'a fait gagner le plus de temps :
- Où elle m'a induite en erreur :
- Ce que je ferais différemment 
---