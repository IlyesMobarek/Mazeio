# Suivi de projet SAE 3.3 : MAZEIO

Groupe : G33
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
  Début de l’implémentation du système de génération automatique du labyrinthe.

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
  Conception et correction des classes principales : MazeBuilder, MoveValidator et MazeView.
  Ajout du mode progression et correction d’erreurs dans pom.xml.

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

* Aubin Cambier
  
* Tristan Roman-Gouin
  Modification de MazeView et GameScreen permettant de lancer la vue local(étape 3)
  Fix d'un problème qui ne nous ramenais pas à la séléction des mondes à la fin d'un niveau en mode progressif
  
* Dimitri Kaimakliotis
  
## Avancement global

Interface utilisateur : en cours (menu et sélection de monde fonctionnels)
Génération de labyrinthe : stable et modulaire
Modes de jeu : les deux mode sont jouable
Gestion des profils : à faire


