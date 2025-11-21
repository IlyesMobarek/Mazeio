# SAE 3.02 – Développement d’applications

## Description du projet

Jeu de labyrinthes développé en **Java/JavaFX**. Deux modes sont proposés (Libre et Progression) avec plusieurs étapes (mondes) et trois niveaux de difficulté par étape. Le jalon 2 introduit les labyrinthes parfaits (chemin unique imposé) et de nouvelles mécaniques de visibilité.

## Lien utile

- [Suivi](suivi.md)
- [Rendu de Dev efficace](rendu_dev_efficace.md)
- [Explications]()



## Démarrage rapide

Pour lancer le projet sur votre machine, suivez les étapes ci-dessous.

**Prérequis**
* Un JDK (Java Development Kit), version 17 ou supérieure.
* Le SDK de JavaFX.
* Avoir Maven

## Lancer l’application

- [ ] **1. Cloner le dépôt**
  Poussez le projet existant depuis votre ligne de commande :

```bash
cd existing_repo
git remote add origin [https://gitlab.univ-lille.fr/aubin.cambier.etu/sae_s3.02.git](https://gitlab.univ-lille.fr/aubin.cambier.etu/sae_s3.02.git)
git branch -M main
git push -uf origin main
```


- [ ] **Lancer le jeu**
  - Exécutez la méthode `main` de la classe `labyrinthe.App`. Le menu principal se lance en plein écran.

## Fonctionnalités (Jalon 1 + Jalon 2)

- **Mode Libre**
  - Type de labyrinthe: Aléatoire ou Parfait.
  - Aléatoire: paramètres Largeur, Hauteur, % de murs.
  - Parfait: paramètres Largeur, Hauteur, Distance minimale entrée → sortie.
  - Génération instantanée via le bouton “Générer”.
- **Mode Progression**
  - 6 mondes (étapes) déverrouillables, chacun avec 3 défis (easy/medium/hard).
  - Étape 1 (monde 1): Aléatoire, petite taille, vue globale.
  - Étape 2 (monde 2): Aléatoire, moyenne taille, vue globale.
  - Étape 3 (monde 3): Aléatoire, vue locale + carte globale des murs; visibilité restreinte.
  - Étape 4 (monde 4): Parfait, petite taille, vue globale complète.
  - Étape 5 (monde 5): Parfait, grande taille, vision limitée (fenêtre locale).
  - Étape 6 (monde 6): Parfait, vue locale + carte globale “progressive” (murs/exit masqués, dévoilement au fil de l’exploration).
- **Contrôles**
  - Déplacements: flèches directionnelles.
  - Bascules vues (quand disponible): G pour revenir à la vue globale, L/local selon l’écran.
  - Menu: Échap.
  - En mode progression, retour automatique à la sélection après une victoire.
- **UI/UX**
  - Fond plein écran, thème cohérent via CSS (`styles/game.css`).
  - Slots/mondes/difficultés au style unifié (jaune).

## Structure du projet

Le code est organisé en suivant une architecture proche du modèle MVC :

- `labyrinthe.modele` (modèle)
  - `Maze`, `Player`, `Position`
  - `MazeGenerator` (aléatoire), `PerfectMazeGenerator` (parfait, distance minimale)
  - `Game` (timer/état), `PlayConfig` (type, tailles, distance, vision, étape), `Save`, `SaveManager`, `SaveSession`
- `labyrinthe.controlleur` (contrôleur)
  - `GameController`, `DefaultGameController` (mouvements, génération selon `PlayConfig`, notifications)
  - `MazeBuilder` + `DefaultMazeBuilder` (stratégies de construction), `GameSessionContext` + `StaticGameSessionContext` (accès aux sauvegardes/configs)
  - `GameObserver` (pattern observateur), `MazeCanvas` (rendu global/local, vision, carte progressive)
  - Contrôleurs de vue fins : `GameScreenController`, `MazeViewController`, `LocalMazeController`, `LocalMazeParentViewController`, `WorldSelectController`, `SaveSlotController`, `DifficultySelectController`, etc. (gestion clavier/souris côté vue)
- `labyrinthe.vue` (vues)
  - `Menu`, `SaveSlotView`, `WorldSelectView`, `DifficultySelectView`
  - `GameScreen` (compose vue globale + locale), `MazeView` (globale), `LocalMazeView` (locale)

## Détails des étapes (progression)

- **Étape 1**: labyrinthe aléatoire (ex: 15×15), vue globale, joueur visible.
- **Étape 2**: labyrinthe aléatoire (ex: 21×21), vue globale, joueur visible.
- **Étape 3**: labyrinthe aléatoire, carte globale des murs + vue locale mobile; joueur non visible sur la carte globale.
- **Étape 4**: labyrinthe parfait (ex: 10×7), distance minimale selon difficulté; vue globale.
- **Étape 5**: labyrinthe parfait (ex: 25×17), vision limitée (rayon dépend de la difficulté); rendu en vue locale.
- **Étape 6**: labyrinthe parfait (ex: 21×15), carte globale progressive sans murs/exit affichés (uniquement zones explorées); joueur visible sur la carte, vue locale pour jouer.

Le déverrouillage des mondes s’effectue en réussissant un défi au moins dans le monde précédent. Les sauvegardes existantes sont automatiquement migrées pour supporter 6 mondes.

## Notes techniques (Jalon 2)

- Pattern Observateur: les vues (`MazeView`, `LocalMazeView`) s’abonnent au contrôleur (`DefaultGameController`) via `GameObserver` et réagissent aux événements `onGameCreated`, `onPlayerMoved`, `onGameWon`.
- Injection contrôleur: `DefaultGameController` accepte désormais un `MazeBuilder` (fabrication du labyrinthe) et un `GameSessionContext` (config + sauvegarde active). Par défaut, `DefaultMazeBuilder` et `StaticGameSessionContext` branchent respectivement le générateur existant et `SaveSession`, mais on peut les remplacer pour tester ou ajouter d’autres stratégies.
- Rendu:
  - Vue globale: murs/sols/entrée/sortie; joueur visible en étapes 1,2,4,5; caché en 3; visible en 6 (mode carte).
  - Vue locale: fenêtre centrée sur le joueur avec brouillard (mémoire) et rayon de vision configurable.
  - Carte progressive (étape 6): les cellules explorées sont mémorisées et révélées progressivement, murs/sortie masqués.
- Génération:
  - Aléatoire: `% murs` respecté et connectivité préservée (entrée/sortie toujours accessibles).
  - Parfait: génération “perfect-like” avec contrainte de distance minimale entrée → sortie.
  - Parent: `DefaultGameController.generateParentGame` s’appuie sur le même `MazeBuilder` pour produire un labyrinthe “MazeFather”, puis enregistre automatiquement les temps si un `Save` actif est présent dans le `GameSessionContext`.
- Entretien des sauvegardes: le script `scripts/reset-saves.sh` supprime les fichiers `slot*.json` des dossiers `~/.maze_sae_saves` et `~/.maze_sae_parent_saves` sans effacer les répertoires. À lancer (`./scripts/reset-saves.sh`) avant un `git add` si vous voulez garantir qu’aucune partie locale n’est committée.

## Utilisation – Mode Libre

1. Choisir le “Type”: Aléatoire ou Parfait.
2. Renseigner Largeur/Hauteur.
3. Si “Aléatoire”: choisir `% murs`. Si “Parfait”: choisir “Distance”.
4. Cliquez sur “Générer”.

## Limitations connues

* Le générateur “parfait” vise un chemin unique entrée -> sortie et un rendu jouable, selon les paramètres extrêmes, l’unicité globale entre toutes paires peut différer de la définition théorique stricte.


## Modes de Jeu Originaux

**Mode Parent (Poursuite)** : Incarnez un parent qui doit rattraper son enfant.
- **Mode Père** : L'enfant est turbulent et se déplace aléatoirement à chaque tour.
- **Mode Mère** : Variante stratégique où l'enfant tente de se rapprocher de vous à chaque tour.

**Memory Game (Hardcore)** :
- **Phase 1** : Vous avez 15 secondes pour mémoriser le chemin en vue globale.
- **Phase 2** : La vue bascule en local avec brouillard. Vous avez **40 secondes** pour retrouver la sortie de mémoire.
  *Un challenge visuel et chronométré sous pression.*

## Audio & Ambiance

- **Musique de fond** : Composition originale (créée uniquement pour ce jeu par Ilyes MOBAREK) intégrée via la bibliothèque `javafx-media`.
- **Gestion sonore** : Bouton mute dynamique et arrêt automatique des flux audio lors du retour au menu pour éviter les superpositions.


## Crédits

**Dimitri Kaimakliotis**
**Tristan Roman-Gouin**
**Aubin Cambier**
**Ilyes Mobarek**

Développement du projet SAE 3.02 – 2025–2026
