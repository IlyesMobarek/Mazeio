
import labyrinthe.modele.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


/**
 * Tests spécifiques aux attendus du Jalon 2 :
 * - Labyrinthes Parfaits (Perfect Maze)
 * - Stratégies de génération
 * - Intégrité structurelle
 */
public class Jalon2Test {

    @Test
    @DisplayName("Factory : Doit retourner la stratégie Parfaite quand demandé")
    void factory_should_return_perfect_strategy() {
        PlayConfig randomCfg = new PlayConfig(0, "test", 10, 10, PlayConfig.MazeType.RANDOM, 30, null, 1, null);
        PlayConfig perfectCfg = new PlayConfig(0, "test", 10, 10, PlayConfig.MazeType.PERFECT, 0, 10, 1, null);

        MazeGeneratorStrategy strategyRandom = MazeGeneratorFactory.forConfig(randomCfg);
        MazeGeneratorStrategy strategyPerfect = MazeGeneratorFactory.forConfig(perfectCfg);

        assertTrue(strategyRandom instanceof RandomMazeGeneratorStrategy, "Devrait être une stratégie aléatoire");
        assertTrue(strategyPerfect instanceof PerfectMazeGeneratorStrategy, "Devrait être une stratégie parfaite");
    }

    @Test
    @DisplayName("Génération Parfaite : Doit respecter les dimensions")
    void perfect_maze_should_respect_dimensions() {
        PlayConfig cfg = new PlayConfig(0, "test", 15, 25, PlayConfig.MazeType.PERFECT, 0, 5, 1, null);
        MazeGeneratorStrategy strategy = MazeGeneratorFactory.forConfig(cfg);
        Maze maze = strategy.generate(cfg);

        assertNotNull(maze);
        assertEquals(15, maze.getWidth());
        assertEquals(25, maze.getHeight());

        // L'entrée et la sortie doivent être valides
        assertTrue(maze.isFree(maze.getEntry().getX(), maze.getEntry().getY()));
        assertTrue(maze.isFree(maze.getExit().getX(), maze.getExit().getY()));
    }

    @Test
    @DisplayName("Génération Parfaite : Doit être entièrement connexe (Pas de zones isolées)")
    void perfect_maze_should_be_fully_connected() {
        // Un labyrinthe parfait est un arbre couvrant : toutes les cases libres sont reliées.
        // Il ne doit pas y avoir d'îlots inaccessibles.

        int w = 21;
        int h = 21;
        PlayConfig cfg = new PlayConfig(0, "test", w, h, PlayConfig.MazeType.PERFECT, 0, 10, 1, null);
        Maze maze = MazeGeneratorFactory.forConfig(cfg).generate(cfg);

        // 1. Compter toutes les cases libres théoriques
        int totalFreeCells = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (maze.isFree(x, y)) totalFreeCells++;
            }
        }

        // 2. Compter les cases accessibles depuis l'entrée via un parcours (BFS)
        int reachableCells = countReachableCells(maze);

        // 3. Vérification
        assertEquals(totalFreeCells, reachableCells,
                "Dans un labyrinthe parfait, toutes les cases libres doivent être accessibles depuis l'entrée.");
    }

    @Test
    @DisplayName("Génération Parfaite : Doit avoir un chemin vers la sortie")
    void perfect_maze_should_have_solution() {
        PlayConfig cfg = new PlayConfig(0, "test", 31, 31, PlayConfig.MazeType.PERFECT, 0, 10, 1, null);
        Maze maze = MazeGeneratorFactory.forConfig(cfg).generate(cfg);

        assertTrue(TestUtils.hasPath(maze), "Le labyrinthe parfait doit être résoluble");
    }

    // --- Méthodes Utilitaires pour ce test ---

    private int countReachableCells(Maze maze) {
        if (maze == null) return 0;

        boolean[][] visited = new boolean[maze.getHeight()][maze.getWidth()];
        Queue<Position> queue = new LinkedList<>();

        Position start = maze.getEntry();
        queue.add(start);
        visited[start.getY()][start.getX()] = true;

        int count = 0;
        int[][] dirs = {{0,1}, {0,-1}, {1,0}, {-1,0}};

        while (!queue.isEmpty()) {
            Position p = queue.poll();
            count++;

            for (int[] d : dirs) {
                int nx = p.getX() + d[0];
                int ny = p.getY() + d[1];

                if (maze.isInside(nx, ny) && maze.isFree(nx, ny) && !visited[ny][nx]) {
                    visited[ny][nx] = true;
                    queue.add(new Position(nx, ny));
                }
            }
        }
        return count;
    }
}