## Rendu UE2 – Développement efficace  
SAE 3.02 – Labyrinthes (BUT Informatique 2e année – UE2)  
Groupe: [à renseigner]

### 1. Investissement dans le projet

Ce projet a été réalisé en équipe de quatre étudiants. Les rôles ont été répartis de manière à couvrir la modélisation du labyrinthe, les algorithmes de génération, l’intégration JavaFX (MVC), ainsi que le mode progression et ses mécanismes de sauvegarde.

- Dimitri Kaimakliotis: conception du modèle de génération de labyrinthes, structures de données, algorithmes, design général, intégration avec JavaFX.  
- Tristan Roman Gouin: développement du modèle côté JavaFX, intégration de la logique dans l’interface, travail sur les modes progression et original.  
- Aubin Cambier: conception et gestion des modes originaux, variantes de jeu associées.  
- Ilyes Mobarek: gestion complète du mode progression, mécanismes de sauvegarde des scores et de la progression du joueur.

Répartition indicative de l’investissement (total = 100 %):

| Membre                    | Rôle principal                                                 | Investissement |
|--------------------------|----------------------------------------------------------------|----------------|
| Dimitri Kaimakliotis     | Structures de données, génération, design, intégration JavaFX | 30 %           |
| Tristan Roman Gouin      | Intégration UI/JavaFX, modes de jeu, MVC                       | 25 %           |
| Aubin Cambier            | Conception des variantes/modèles de jeu                         | 20 %           |
| Ilyes Mobarek            | Mode progression, sauvegardes et scores                         | 25 %           |

Style de travail: réutilisation de structures simples et robustes (tableaux 2D de booléens), algorithmes itératifs (pile/DFS, file/BFS), séparation claire des responsabilités (modèle/contrôleur/vue), instrumentation de la génération pour isoler le coût du rendu.

---

### 2. Structures de données pour les labyrinthes

Nous utilisons des structures claires et efficaces, adaptées à des parcours fréquents et à des vérifications de connectivité:

- Grille logique:
  - `boolean[][] free` (dans `labyrinthe.modele.Maze` et manipulé par `labyrinthe.modele.MazeGenerator`): indique si une case est libre (`true`) ou murée (`false`). Cette représentation est compacte et s’adapte bien à des parcours en 4-neighbours (N/S/E/O).
  - `boolean[][] visited` (local à la génération parfaite dans `MazeGenerator`): repérage des cases déjà visitées pendant le DFS.
- Collections:
  - `Deque<Position> stack` (pile) pour le DFS itératif, utilisée dans `generatePerfectMaze` (classe `MazeGenerator`).
  - `Queue<Position>` (file FIFO) pour le BFS de connectivité, utilisée dans `isStillConnected` (classe `MazeGenerator`).
- Coordonnées:
  - `labyrinthe.modele.Position`: encapsule les coordonnées (x, y) et fournit les utilitaires de translation.
- Objet Labyrinthe:
  - `labyrinthe.modele.Maze`: stocke largeur, hauteur, `free[][]`, entrée/sortie (`Position`), et implémente `MoveValidator` pour vérifier les déplacements.

Justification:
- Le tableau 2D de booléens est très simple à parcourir (accès index O(1)), ce qui rend les vérifications de connectivité (BFS) et la génération (DFS) efficaces et lisibles.  
- L’approche “une grille de cellules franchissables/obstruées” est aussi homogène avec le rendu (JavaFX) et la logique de jeu: la vue n’a pas besoin de convertir une structure de murs H/V; elle projette “cellule libre” ou “mur” directement.

---

### 3. Algorithmes de génération

#### 3.1 Labyrinthes aléatoires (classe `MazeGenerator`)
Principe: on génère d’abord un labyrinthe parfait (une unique composante connexte, sans cycles), puis on augmente la densité de murs pour atteindre un pourcentage cible, tout en préservant la connectivité globale.

Pseudo-code de haut niveau (méthode `generate(int width, int height, int wallPercent)`):

```
function generate(width, height, wallPercent):
  wallPercent ← clamp(wallPercent, 0, 100)
  free ← boolean[height][width] // false par défaut (murs)
  entry, exit ← choisir au hasard deux bords opposés (haut/bas ou gauche/droite)
  generatePerfectMaze(free, width, height) // DFS itératif
  addWalls(free, width, height, wallPercent, entry, exit) // densification
  free[entry] ← true; free[exit] ← true
  return new Maze(width, height, free, entry, exit)
```

Pseudo-code (méthode `addWalls`): ajout progressif de murs, avec test de connectivité.

```
function addWalls(free, width, height, targetWallPercent, entry, exit):
  total ← width * height
  targetWalls ← total * targetWallPercent / 100
  currentWalls ← countWalls(free)

  maxIterations ← total * 10
  iter ← 0

  while currentWalls < targetWalls and iter < maxIterations:
    (x, y) ← cellule libre aléatoire avec (x,y) ≠ entry et (x,y) ≠ exit
    if free[y][x] == true:
      free[y][x] ← false // on tente de mettre un mur
      if isStillConnected(free) == false:
        free[y][x] ← true // revert: on garde la connectivité
      else:
        currentWalls ← currentWalls + 1
    iter ← iter + 1
```

Pseudo-code (méthode `isStillConnected`): vérification complète via BFS.

```
function isStillConnected(free):
  start ← première cellule avec free == true (si aucune, return false)
  visited ← boolean[height][width] initialisé à false
  queue ← nouvelle file vide
  enqueue(queue, start)
  visited[start] ← true
  reachable ← 1

  while queue non vide:
    p ← dequeue(queue)
    pour chaque voisin v de p (4 directions) tel que free[v] == true et visited[v] == false:
      visited[v] ← true
      enqueue(queue, v)
      reachable ← reachable + 1

  return reachable == countFree(free)
```

Structures utilisées:
- `boolean[][] free` pour la grille.
- `Queue<Position>` pour le BFS.
- `Deque<Position>` (pile) dans la partie parfaite (cf. §3.2).

Localisation dans le code:
- `labyrinthe.modele.MazeGenerator.generate`
- `labyrinthe.modele.MazeGenerator.addWalls`
- `labyrinthe.modele.MazeGenerator.isStillConnected`

Justification:
- Processus en deux temps: un labyrinthe parfait (très rapide, O(N)), puis densification (plus coûteuse car répétée et vérifiée en O(N) par BFS).
- Structures simples; lisibilité et maintenance élevées.

#### 3.2 Labyrinthes parfaits (DFS itératif, `generatePerfectMaze`)
Principe: on initialise tout en mur, puis on ouvre des cellules selon un parcours en profondeur (DFS) aléatoire, en assurant un graphe sans cycles (labyrinthe parfait).

Pseudo-code (méthode `generatePerfectMaze`):

```
function generatePerfectMaze(free, width, height):
  // initialiser tout en mur
  pour y de 0 à height-1:
    pour x de 0 à width-1:
      free[y][x] ← false

  visited ← boolean[height][width] ← false
  stack ← pile vide
  start ← (0, 0)
  push(stack, start)
  visited[0][0] ← true
  free[0][0] ← true

  while stack non vide:
    cur ← top(stack)
    neighbors ← liste des voisins de cur dans les 4 directions tels que:
                 0 ≤ nx < width, 0 ≤ ny < height, visited[ny][nx] == false
    if neighbors est vide:
      pop(stack)
    else:
      next ← voisin aléatoire dans neighbors
      visited[next] ← true
      free[next] ← true
      push(stack, next)
```

Structures utilisées:
- `boolean[][] free`, `boolean[][] visited`, `Deque<Position> stack`, tableau de directions (4 voisins).

Localisation dans le code:
- `labyrinthe.modele.MazeGenerator.generatePerfectMaze`.

Remarque: Pour les “labyrinthes parfaits” de l’étape 4–6 du mode progression, le projet propose également un générateur parfait dédié (`labyrinthe.modele.PerfectMazeGenerator`) et une sélection par stratégie (`MazeGeneratorStrategy`), mais la logique DFS avec pile reste la base de notre implémentation classique.

---

### 4. Efficacité

Hypothèses de mesure: la génération est évaluée sans affichage (pas de JavaFX), en mesurant uniquement la construction du modèle (grille `free[][]`, calculs). Pour chaque point, on réalise k mesures et on retient la moyenne.

#### 4.1 Labyrinthes aléatoires (génération + densification)

Méthode: tailles `(n, 2n)` avec trois pourcentages de murs (20 %, 30 %, 50 %), mesure du temps de génération (en ms), sans rendu. Résultats mesurés avec `GenerationBenchmark`:

| Taille (n x 2n) | 20% Murs (ms) | 30% Murs (ms) | 50% Murs (ms) |
|-----------------|---------------|---------------|---------------|
| (10 x 20)       | 3             | 11            | 2             |
| (50 x 100)      | 224           | 225           | 587           |
| (100 x 200)     | 2204          | 3465          | 7949          |
| (200 x 400)     | 34115         | 55537         | 126582        |

Conclusion: la génération aléatoire devient rapidement coûteuse quand la taille et le pourcentage de murs augmentent. Cela est cohérent avec l’algorithme: chaque tentative d’ajout de mur vérifie la connectivité par BFS, en O(N) par appel, répété de nombreuses fois. À l’inverse, la génération parfaite visite linéairement les cases (O(N)).

#### 4.2 Labyrinthes parfaits (DFS)

Méthode: mêmes tailles `(n, 2n)`, pas de visualisation. Distance minimale fixée à `n`. Résultats mesurés:

| Taille (n x 2n) | Distance (n) | Temps (ms) |
|-----------------|--------------|------------|
| (10 x 20)       | 10           | 0          |
| (50 x 100)      | 50           | 2          |
| (100 x 200)     | 100          | 8          |
| (200 x 400)     | 200          | 9          |

Commentaires: la génération parfaite (DFS itératif) reste très rapide et évolue linéairement avec `N = width * height`. Les temps constatés sont significativement inférieurs à ceux de la génération aléatoire pour des tailles comparables.

---

### 5. Complément et Bilan

#### 5.1 Complément (efficacité et qualité)

- Choix de structures simples:
  - Utilisation de `boolean[][] free`, `visited[][]`, `Deque` pour DFS et `Queue` pour BFS: structures avec surcoût minimal et accès O(1).
- Algorithmes itératifs:
  - DFS itératif (pile) et BFS itératif (file), évitent les récursions profondes et réduisent les risques de débordement de pile.
- Séparation des responsabilités (qualité / testabilité):
  - Modèle: `Maze`, `Player`, `MazeGenerator`, `PerfectMazeGenerator`, `PlayConfig`.  
  - Contrôleur: `DefaultGameController`, `GameController` (interface), sélection de stratégie de génération via `MazeGeneratorStrategy` / `MazeGeneratorFactory`.  
  - Vue: `MazeView`, `LocalMazeView`, `GameScreen` (JavaFX), avec un rendu dédié (`MazeCanvas`).
- Stratégies de génération:
  - `MazeGeneratorStrategy` (OCP/DIP) permet d’ajouter des générateurs sans modifier le contrôleur (extensibilité).
- Tests d’efficacité (procédure):
  - Génération hors rendu (isolation des coûts de calcul), moyennes sur plusieurs échantillons, paramétrage ( tailles, % murs, etc.).

Classes et méthodes pertinentes:
- `labyrinthe.modele.MazeGenerator.generate`, `addWalls`, `isStillConnected`, `generatePerfectMaze`.
- `labyrinthe.modele.PerfectMazeGenerator` (variante parfaite).
- `labyrinthe.modele.MazeGeneratorStrategy`, `MazeGeneratorFactory`.
- `labyrinthe.controlleur.DefaultGameController`.

#### 5.2 Bilan

- Difficultés rencontrées:
  - Conception d’algorithmes robustes, équilibrant qualité visuelle et performance.
  - Intégration MVC avec JavaFX (synchronisation modèle/vue), gestion des modes de jeu et de la progression.
  - Arbitrage entre simplicité (booléen par cellule) et granularité (murs H/V).
- Limites actuelles:
  - Le processus d’augmentation du taux de murs implique de nombreux tests de connectivité (BFS), ce qui ralentit la génération pour de très grandes tailles et hauts pourcentages.
  - Taille maximale raisonnable dépendante de la machine; au-delà, l’expérience peut se dégrader.
- Pistes d’amélioration:
  - Alternatives de génération aléatoire (Prim/Kruskal/Wilson) permettent de contrôler cycliquement la structure avec des garanties de complexité.  
  - Amélioration de `addWalls`: heuristiques (murs choisis loin de l’entrée/sortie, limitation du nombre de BFS), structures de connectivité (Union-Find) pour des tests plus légers.  
  - Parallélisation des vérifications (avec prudence), cache de connectivité local, et instrumentation plus fine pour profiler la génération.
  - Paramétrage plus riche (contrôle de la distance entrée→sortie même pour l’aléatoire, distributions de murs).

---

Document rédigé sur la base du code réel du dépôt (Maze, MazeGenerator, PerfectMazeGenerator, MVC JavaFX) et des algorithmes effectivement implémentés. Les pseudo-codes visent la clarté et correspondent aux méthodes citées. Le style retenu privilégie la simplicité, la maintenabilité et l’extensibilité (principes SOLID).

