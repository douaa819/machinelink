# AI_LOG

## Séance 1 

**Objectif :** mettre en place la structure du projet avec des données
factices et assurer la navigation entre les écrans.

**Outil et modèle :** Gemini dans Android Studio (modèle : 3.5 Flash Lite)

**Prompts clés :**
- Étape 1 : nettoyer MainActivity et préparer AppNavigation()
prompt structuré :
  Contexte : App Android MachineLink (Kotlin, 100 % Compose, Material 3, Navigation 3). Respecte strictement AGENTS.md à la racine du dépôt. 
- Objectif : supprimer le Greeting et son Preview de MainActivity.kt, et préparer l'appel à AppNavigation() dans setContent (dans MachineLinkTheme). 
- Contraintes : aucune dépendance ajoutée, aucun fichier Gradle modifié, ne rien modifier hors de cette tâche. 
- Étape : propose d'abord un plan. N'écris pas de code avant ma validation. 
- Vérification : explique comment je teste.


**Accepté / modifié / rejeté :**
j ai valide le plan avec ces 3 precisions : Plan validé avec trois précisions :
1.AppNavigation doit être un vrai début de Navigation 3 : clé Liste (@Serializable data object, NavKey), rememberNavBackStack(Liste), NavDisplay avec entryProvider et une entrée pour Liste.
2. L'écran de l'entrée Liste est temporaire : un Text avec un texte dans strings.xml (pas de texte en dur), qui respecte le padding des barres système (edge-to-edge).
3. Pas de !!, pas de NavHost, aucune dépendance ni fichier Gradle modifié. Applique ensuite ces modifications.
-> ./gradlew lint affiche build successfull et j ai lance l emulateur Liste des machines s affiche correctement meme avec la rotation de l ecran 
**Erreurs de l'outil et corrections :**
- 