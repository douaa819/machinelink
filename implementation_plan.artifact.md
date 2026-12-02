# Amélioration de l'écran Détail de MachineLink

Ce plan détaille les améliorations à apporter à l'écran de détail d'une machine (`ui/detail/`) et à sa couche de données conformément aux instructions (`AGENTS.md`).

## User Review Required

> [!IMPORTANT]
> - Aucun changement de dépendance Gradle n'est requis.
> - La pagination de l'historique des alertes et des mesures affiche 5 éléments par défaut avec des boutons « Voir plus » / « Voir moins », et l'état persiste lors de la rotation de l'appareil via le ViewModel.
> - Le graphique `EvolutionChart` devient réutilisable pour la température et le niveau, en utilisant `TextMeasurer` / `drawText` pour les axes.
> - Un sélecteur de période (1h / 24h) filtre les mesures en base de données (`Room`) et sur le graphique, avec une valeur par défaut de 1h, persistante à la rotation.

## Open Questions

- Aucune question ouverte, les spécifications sont claires et conformes aux instructions du projet.

## Proposed Changes

### Couche Données (Data)

#### [MODIFY] [MesureDao.kt](file:///D:/projet_mobile_machineLink/app/src/main/java/fr/paris8/machinelink/data/local/MesureDao.kt)
- Ajouter la méthode `getMesures(machineId: String, depuis: Long): Flow<List<MesureEntity>>` avec filtre `horodatage >= :depuis` et tri `ORDER BY horodatage ASC`.

#### [MODIFY] [MachineRepository.kt](file:///D:/projet_mobile_machineLink/app/src/main/java/fr/paris8/machinelink/data/MachineRepository.kt)
- Ajouter la méthode `getMesures(machineId: String, depuis: Long): Flow<List<Mesure>>`.

#### [MODIFY] [RoomMachineRepository.kt](file:///D:/projet_mobile_machineLink/app/src/main/java/fr/paris8/machinelink/data/RoomMachineRepository.kt)
- Implémenter `getMesures(machineId: String, depuis: Long)` appelant `mesureDao.getMesures(machineId, depuis)`.

#### [MODIFY] [FauxMachineRepository.kt](file:///D:/projet_mobile_machineLink/app/src/main/java/fr/paris8/machinelink/data/FauxMachineRepository.kt)
- Implémenter `getMesures(machineId: String, depuis: Long)` filtrant les mesures en mémoire par `horodatage >= depuis`.

### ViewModel & État (`ui/detail/`)

#### [MODIFY] [DetailUiState.kt](file:///D:/projet_mobile_machineLink/app/src/main/java/fr/paris8/machinelink/ui/detail/DetailUiState.kt)
- Ajouter l'énumération `PeriodeMesure` (`UNE_HEURE` (1h), `VINGT_QUATRE_HEURES` (24h)).
- Enrichir l'état `Success` ou ajouter des propriétés dans le ViewModel pour la période active, le nombre d'alertes visibles et le nombre de mesures visibles dans l'historique.

#### [MODIFY] [DetailViewModel.kt](file:///D:/projet_mobile_machineLink/app/src/main/java/fr/paris8/machinelink/ui/detail/DetailViewModel.kt)
- Gérer l'état de la période (défaut : 1h) et du nombre d'éléments visibles (alertes, historique).
- Exposer des méthodes pour changer la période (`setPeriode`) et ajuster la visibilité (« Voir plus » / « Voir moins »).
- Utiliser `repository.getMesures(machineId, depuis)` basé sur la période sélectionnée.

### Composants UI (`ui/detail/composants/`)

#### [NEW] [PeriodeSelector.kt](file:///D:/projet_mobile_machineLink/app/src/main/java/fr/paris8/machinelink/ui/detail/composants/PeriodeSelector.kt)
- Sélecteur de période (1h / 24h) utilisant `SingleChoiceSegmentedButtonRow` ou `FilterChip`.

#### [MODIFY] [EvolutionChart.kt](file:///D:/projet_mobile_machineLink/app/src/main/java/fr/paris8/machinelink/ui/detail/composants/EvolutionChart.kt)
- Rendre le graphique réutilisable (prend `title`, `unit`, `mesures`, `valueSelector` en paramètre).
- Axe Y : valeurs min, milieu, max à gauche avec marge et protection anti-division par zéro.
- Axe X : proportionnel à l'horodatage, heures de début et de fin sous la courbe.
- Utilisation de `TextMeasurer` / `drawText` et de `MaterialTheme` (aucun texte/couleur en dur).

#### [MODIFY] [AlertesCard.kt](file:///D:/projet_mobile_machineLink/app/src/main/java/fr/paris8/machinelink/ui/detail/composants/AlertesCard.kt)
- Renommer le titre en « Historique des alertes ».
- Afficher les 5 plus récentes par défaut avec un bouton « Voir plus » (ou « Voir moins »).

#### [MODIFY] [HistoriqueMesures.kt](file:///D:/projet_mobile_machineLink/app/src/main/java/fr/paris8/machinelink/ui/detail/composants/HistoriqueMesures.kt)
- Afficher les 5 mesures les plus récentes par défaut avec un bouton « Voir plus » (ou « Voir moins »).

#### [MODIFY] [DetailScreen.kt](file:///D:/projet_mobile_machineLink/app/src/main/java/fr/paris8/machinelink/ui/detail/DetailScreen.kt)
- Intégrer le `PeriodeSelector`.
- Afficher deux graphiques séparés : un pour la température (`EvolutionChart` pour température) et un pour le niveau (`EvolutionChart` pour niveau).
- Transmettre les états de pagination aux composants d'alertes et d'historique.

### Ressources & Tests

#### [MODIFY] [strings.xml](file:///D:/projet_mobile_machineLink/app/src/main/res/values/strings.xml)
- Ajouter les chaînes nécessaires (`periode_1h`, `periode_24h`, `historique_alertes_title`, `chart_niveau_title`, `voir_plus`, `voir_moins`, etc.).

#### [MODIFY] [DetailViewModelTest.kt](file:///D:/projet_mobile_machineLink/app/src/test/java/fr/paris8/machinelink/ui/detail/DetailViewModelTest.kt) & [FakeMachineRepository.kt](file:///D:/projet_mobile_machineLink/app/src/test/java/fr/paris8/machinelink/ui/machines/FakeMachineRepository.kt)
- Mettre à jour les fausses implémentations pour supporter la nouvelle méthode `getMesures(machineId, depuis)`.
- Ajouter un test unitaire vérifiant le filtrage par période dans le ViewModel.

## Verification Plan

### Automated Tests
- Exécuter `./gradlew test` pour vérifier la compilation et tous les tests unitaires (y compris le nouveau test de filtrage par période).
- Exécuter `./gradlew lint` pour s'assurer de l'absence d'erreurs de lissage/lint.

### Manual Verification
- Déployer l'application et ouvrir l'écran de détail d'une machine.
- Vérifier le sélecteur 1h / 24h et la mise à jour des graphiques et mesures.
- Effectuer une rotation de l'écran et vérifier que la période sélectionnée et l'état de pagination (« Voir plus » / « Voir moins ») sont conservés.
- Tester avec 0, 1 et plusieurs mesures pour valider le comportement du graphique et des messages d'absence de données.
