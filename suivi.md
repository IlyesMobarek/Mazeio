# Suivi de projet SAE 3.3 : MAZEIO

Groupe : G3
Date de mise à jour : 23 octobre 2025

## Membres du groupe

* Ilyes Mobarek
* Aubin Cambier
* Tristan Roman-Gouin
* Dimitri Kaimakliotis


## Suivi Jalon 1

### Semaine du 7 au 13 octobre

* Avant toute chose, il faut savoir que nous avons commencer le projet sur un autre git, on a donc push ce que l'on avait déja.


* Ilyes Mobarek
  Création de la base du projet en JavaFX : App.java, MazeView.
  Mise en place du README et du .gitignore.

* Aubin Cambier
  Mise en place du système de génération automatique :
  - Création de la classe `MazeGenerator` avec un algorithme capable de remplir la grille en respectant les tailles demandées et en garantissant une entrée/sortie accessibles.
  - Extension de `Maze` pour stocker les données nécessaires au générateur (matrice de cellules, entrée/sortie, utilitaires de lecture).

* Tristan Roman-Gouin
  Création des premières méthodes de test et des dossiers de validation.
  Début du dessin graphique du labyrinthe : murs, entrée, sortie et joueur.

* Dimitri Kaimakliotis
  Mise en place de la logique du joueur (déplacement, position, interactions).

Résultat : base fonctionnelle du projet avec une génération simple de labyrinthe et un affichage minimaliste via JavaFX.

### Semaine du 14 au 20 octobre 2025 - Phase de développement fonctionnel

* Ilyes Mobarek
  Démarrage de la scène WorldSelection avec SceneBuilder.
  Après test, nous avons décidé de refaire le WorldSelection en JavaFX plus adaptée pour la suite.
  Collaboration avec Dimitri sur la conception graphique du jeu : création du design et du pixel art des personnages.
  Finalisation du document d’analyse et intégration du PDF associé.
  Résolution de problèmes liés au .idea/ et amélioration du .gitignore.

* Aubin Cambier
  Ajout du **mode progression** (sélection des mondes/difficultés, chargement des CSV) avec les premières ressources `monde/*.csv`, et modification de `Menu`/`MazeView` pour relier l’UI à ce nouveau mode.
  Création des interfaces `MoveValidator` et `MazeBuilder` pour mieux séparer la génération/validation des déplacements du reste du modèle, puis mise à jour des classes (`Maze`, `Player`, `MazeGenerator`, `MazeView`, `MazeTest`) pour utiliser ces abstractions.
  Corrections Maven : nettoyage de `pom.xml` et de la configuration IntelliJ pour stabiliser le build multi-profils (commit “mode progression fait” + fix “correction erreur mauvais pom.xml”).

* Tristan Roman-Gouin
  Ajout du mode libre et correction de bugs liés à la génération.
  Amélioration du menu et ajout de la relance automatique à la fin d’un labyrinthe.

* Dimitri Kaimakliotis
  Début et refonte du design global du menu et du jeu.
  Ajustement des comportements graphiques pour une meilleure cohérence visuelle.

Résultat : l’application devient navigable, avec deux modes de jeu et une interface améliorée.
Les principaux problèmes d’affichage et de structure de code ont été corrigés collectivement.

### Semaine du 21 au 27 octobre 2025

* Ilyes Mobarek
  Création de la classe Save pour gérer la progression du joueur : mondes débloqués, difficultés terminées, meilleur temps et nombre d’essais.
  La classe interne Meta conserve les métadonnées (date de création, dernière mise à jour, dernière difficulté jouée).
  La méthode recordCompletion() met à jour automatiquement les statistiques et débloque le monde suivant, tandis que touch() actualise la date de modification.
  Les attributs numériques (tries, bestTime, bestPathLen) sont en Integer pour pouvoir gérer les valeurs non initialisées (null).


  
* Tristan Roman-Gouin
  Modification de MazeView et GameScreen permettant de lancer la vue local(étape 3)
  Fix d'un problème qui ne nous ramenais pas à la séléction des mondes à la fin d'un niveau en mode progressif
  
* Dimitri Kaimakliotis
  Modification et ajouts des differentes vues suivant les etapes a implementer pour le jalon 1. 
  Modification des algorithmes de generation du labyrithme pour corresspondre aux attendus du jalon 1.
  
* Aubin Cambier
  Écriture complète de la Javadoc autour des différentes classes développées pour le jalon 1 :
  - **Couche modèle** : documentation détaillée de `Maze`, `MazeGenerator`, `MoveValidator`, `PlayConfig`, `Player`, `Position`, `Profil`, `Save`, `SaveManager` et `SaveSession` afin d’expliquer clairement les responsabilités de chaque classe (génération, validation des déplacements, progression, persistance).
  - **Couche vue** : ajout de commentaires pédagogiques sur `GameScreen`, `MazeView`, `LocalMazeView`, `Menu`, `SaveSlotView`, `WorldSelectView` et `DifficultySelectView` pour consolider l’architecture MVC et faciliter l’onboarding.
  - **Outillage** : création des premières versions de `LocalMazeView` et `SaveSession` pour supporter la vue locale et la gestion de sauvegarde ; chaque classe a été entièrement décrite pour qu’on puisse l’étendre sereinement aux jalons suivants.
  - **Contrôleurs** : ajout et enrichissement des Javadocs de `DefaultGameController`, `GameController`, `MazeBuilder` et `MazeCanvas` pour formaliser le rôle de chaque composant côté contrôleur, plus insertion de la vue locale (commit “ajout LocalMazeView”) branchée au contrôleur via les observateurs.
 

### Semaine du 3 au 7 novembre 2025

* Ilyes Mobarek
  Implémentation d'une suite de tests complète (4 classes) pour valider la conformité aux spécifications fonctionnelles, assurer l'intégrité du système de sauvegarde et vérifier la cohérence des algorithmes de génération de labyrinthe.* Tristan Roman-Gouin
  Création des nouvelles classes Controlleur pour correspondre au MVC. Placeholder d'une méthode de génération de labyrinthe plus poussé en attendant une complète.

* Tristan Roman-Gouin
  Création des classe Controlleur pour que l'on ait le moins d'intéraction possible dans les vues

* Aubin Cambier
  Finalisation fonctionnelle du mode Parent (avant refactor) :
  - Côté modèle : ajout de `GameParent`, `MazeFather`, de la gestion de l’enfant dans `DefaultGameController` (`generateParentGame(...)`, détection de victoire, alternance des déplacements, timer).
  - Côté vues : création de `LocalMazeParentView` (UI dédiée avec caméra locale + focus + HUD) et `LocalMazeParentViewController` (raccourcis clavier, retour menu, synchronisation des mouvements).
  - Côté écran principal : adaptation de `GameScreen`, de `MazeCanvas` et des contrôleurs existants pour intégrer cette nouvelle vue, partager le même `GameController` et propager les événements via `GameObserver` (mise à jour simultanée des vues globale et parent).

### Semaine du 10 au 14 novembre 2025
* Ilyes Mobarek
Nettoyage du dépôt (suppression des binaires) et correction du .gitignore pour résoudre les conflits.
UX : Support de la touche "Entrée" sur les popups et ajout d'une confirmation de sortie.
Graphisme : Implémentation visuelle du Brouillard (sprites de nuages) et correction de la superposition des murs.

* Tristan Roman-Gouin
  Suppression de textes inutiles en jeu et commencement d'un mode endless

### Semaine du 17 au 21 novembre 2025 (Dernière Semaine)
* Aubin Cambier
  Refactoring final pour stabiliser le mode Parent et simplifier l’architecture :
  - `DefaultGameController` ne dépend plus de singletons (`SaveSession`). J’ai introduit deux nouveaux objets qu’on peut lui injecter : un `MazeBuilder` (responsable de créer les labyrinthes à partir d’une `PlayConfig`) et un `GameSessionContext` (expose la sauvegarde courante, la config et le gestionnaire de slots). Par défaut, on instancie `DefaultMazeBuilder` et `StaticGameSessionContext`, ce qui conserve l’ancien comportement mais permet aussi de brancher d’autres implémentations pour les tests.
  - `DefaultGameController` propose maintenant trois constructeurs (par défaut, avec builder, et avec builder + contexte) et tous les chemins de génération (`generateGame`, `generateParentGame`) utilisent le builder pour produire le labyrinthe. Le `stageStep` vient systématiquement de la `PlayConfig`, ce qui évite les divergences entre les modes.
  - Lorsqu’une partie est gagnée, on ne va plus chercher la sauvegarde via des méthodes statiques : on passe par le `GameSessionContext` pour connaître le slot actif, récupérer le `SaveManager` et enregistrer le temps d’une manière uniforme. Ça règle les cas où le mode parent n’écrivait pas correctement les progrès.
  - Afin d’aider l’équipe à comprendre les responsabilités, j’ai documenté toutes les interfaces/contrôleurs principaux : `GameController`, `GameObserver`, `KeyControlleur`, `GameScreenController`, `DifficultySelectController`, `LocalMazeController`, `LocalMazeParentViewController`, `MazeViewController`, `WorldSelectController`, `SaveSlotController`, `MenuController`, ainsi que `MazeCanvas`. Chaque classe indique clairement son rôle (pont UI ↔ modèle, rendu, etc.) et les méthodes publiques sont décrites en français simple.
  - Ajustement du mode Parent : la génération passe désormais systématiquement par un labyrinthe parfait (`PlayConfig` forcée en `MazeType.PERFECT`) pour garantir une expérience de recherche cohérente entre la vue globale et la vue locale.
  - Mode Parent enrichi : conversion des sauvegardes en trois “mondes” (facile/moyen/difficile) dédiés au parent, meilleur temps enregistré pour chaque difficulté et affichage de ces chronos directement dans la sélection des mondes.
  - Ajout d’un écran de sélection Père/Mère dans le menu. Chaque bouton ouvre ses sauvegardes dédiées (dossiers séparés) et positionne un indicateur dans la session.
  - Adaptation des vues `SaveSlot`, `WorldSelect`, `DifficultySelect` et `LocalMazeParent` pour prendre en compte le sous-mode choisi : affichage des chronos en mode père, compteur de bébés sauvés et accès direct aux trois mondes en difficulté medium pour le mode mère.
  - Mise à jour du modèle (`GameParent`, `Save`, `DefaultGameController`) pour gérer le déplacement spécifique de l’enfant en mode mère et enregistrer soit le meilleur temps, soit le nombre de bébés sauvés, selon le sous-mode.

* Ilyes Mobarek
- Audio & Ambiance :Développement du singleton AudioPlayer pour la gestion de la musique de fond (mazeiosong.mp3).
-  Nouveaux Modes de Jeu : "Memory Game" (mémorisation chronométrée avec brouillard).

* Tristan Roman-Gouin: Fusion de la branche
  - Merge du mode Endless dans le master tout en ajoutant le mode memory à la liste des modes.

#### 20 novembre 2025 — Dimitri Kaimakliotis
- Consolidation UI (réduction des duplications) :
  - Création de `ViewUtils` (fond plein écran, barre de logo, styles partagés) et `KeyEventUtils` (gestion centralisée des handlers clavier au niveau de la scène).
  - Adoption de ces utilitaires dans `Menu`, `SaveSlotView`, `WorldSelectView`, `DifficultySelectView`, `EndlessSelectView`, `GameScreen`, `MazeView`, `LocalMazeView`, `ParentGameScreen`.
- Chargement de ressources unifié : `ResourceUtils.must(...)` remplace les duplications de méthodes `must()` dans les vues.
- Presets de génération centralisés : `PlayConfigPresets` mappe monde/difficulté → `PlayConfig` (monde 4 proche, 5 moyen, 6 très éloigné) pour la distance entrée-sortie; `DifficultySelectView` utilise désormais ces presets.
- Respect MVC : assemblage de la config du mode libre déplacé de `GameScreen` vers `GameScreenController` (les vues ne font plus de logique de construction).
- Navigation/victoire unifiées : extraction dans `NavigationUtils`, réutilisée par `MazeView` et `LocalMazeView` (retour monde, endless, memory, ou régénération en mode libre).
- Tests : déduplication de la logique BFS via `TestUtils.hasPath(...)` et mise à jour des tests existants pour l’utiliser.
- FXML : renommage du contrôleur FXML en `WorldSelectFXMLController` et correction du binding dans `WorldSelectView.fxml` pour éviter la confusion avec `controlleur.WorldSelectController`.
- Renommages techniques pour cohérence des noms:
  - `KeyControlleur` → `KeyController` et mise à jour de tous les contrôleurs qui l’implémentent.
  - `MazeFather` → `MazeParent` (classe supprimée et remplacée) ; `GameParent` → `ParentGame` (classe supprimée et remplacée).
  - Ajustements associés dans `DefaultGameController`, `Player`, `LocalMazeParentView` et génération du mode parent.
  - Note: futur déplacement envisagé de `MazeCanvas` depuis `controlleur` vers `vue` (non réalisé dans cette passe).


## Avancement global

Interface utilisateur : en cours (menu et sélection de monde fonctionnels)
Génération de labyrinthe : stable et modulaire
Modes de jeu : les deux mode sont jouable
Gestion des profils : à faire
