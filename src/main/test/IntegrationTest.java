package labyrinthe.test;

import labyrinthe.modele.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d'intégration pour le système complet de labyrinthe.
 */
public class IntegrationTest {

    @Test
    @DisplayName("Intégration complète : Profil -> Génération -> Jeu -> Sauvegarde")
    void complete_integration_should_work() throws IOException {
        // 1. Créer un profil avec progression
        Profil profil = new Profil("IntegrationTest");

        // 2. Générer un labyrinthe selon les paramètres du profil
        MazeGenerator generator = new MazeGenerator();
        Maze maze = generator.generate(profil.getHauteur(), profil.getHauteur(), profil.getPct());

        // 3. Créer un joueur et une partie
        Player player = new Player(profil.getNom(), maze.getEntry());
        StandardGame StandardGame = new StandardGame(player, maze);

        // 4. Simuler une partie
        StandardGame.startTimer();

        // Simuler quelques mouvements
        int moves = 0;
        while (moves < 5 && !player.getPosition().equals(maze.getExit())) {
            boolean moved = false;
            // Essayer de se déplacer dans une direction aléatoire
            if (player.move(1, 0, maze)) moved = true;
            else if (player.move(0, 1, maze)) moved = true;
            else if (player.move(-1, 0, maze)) moved = true;
            else if (player.move(0, -1, maze)) moved = true;

            if (moved) moves++;
        }

        StandardGame.stopTimer();

        // 5. Sauvegarder la partie
        SaveManager saveManager = new SaveManager();
        Save save = saveManager.createNewSave(profil.getNom());
        saveManager.saveSlot(1, save);

        // 6. Vérifier que tout fonctionne
        assertTrue(moves > 0, "Le joueur doit avoir pu se déplacer");
        assertTrue(StandardGame.getElapsedSeconds() >= 0, "Le timer doit fonctionner");
        assertTrue(saveManager.loadSlot(1).isPresent(), "La sauvegarde doit exister");
    }

    @Test
    @DisplayName("Mode progression complet avec 3 étapes")
    void progression_mode_complete_flow() {
        Profil profil = new Profil("ProgressionTest");
        
        // Étape 1 : Monde facile
        assertEquals(0, profil.getMondeIndex());
        assertEquals("facile.csv", profil.getMonde());
        
        // Avancer dans l'étape 1
        profil.debloquerNiveauSuivant(); // Niveau 1
        assertEquals(0, profil.getMondeIndex());
        assertEquals(1, profil.getNiveauIndex());
        
        profil.debloquerNiveauSuivant(); // Niveau 2
        assertEquals(0, profil.getMondeIndex());
        assertEquals(2, profil.getNiveauIndex());
        
        // Passer à l'étape 2 : Monde moyen
        profil.debloquerNiveauSuivant(); // Monde 1, Niveau 0
        assertEquals(1, profil.getMondeIndex());
        assertEquals(0, profil.getNiveauIndex());
        assertEquals("moyens.csv", profil.getMonde());
        
        // Passer à l'étape 3 : Monde difficile
        profil.setNiveauIndex(2);
        profil.debloquerNiveauSuivant(); // Monde 2, Niveau 0
        assertEquals(2, profil.getMondeIndex());
        assertEquals(0, profil.getNiveauIndex());
        assertEquals("difficile.csv", profil.getMonde());
    }

    @ParameterizedTest
    @CsvSource({
        "5, 5, 20",
        "10, 10, 30", 
        "15, 15, 40",
        "20, 20, 50"
    })
    @DisplayName("Génération de labyrinthes avec différentes tailles et pourcentages")
    void maze_generation_with_different_parameters(int width, int height, int wallPercent) {
        MazeGenerator generator = new MazeGenerator();
        Maze maze = generator.generate(width, height, wallPercent);

        // Vérifier les dimensions
        assertEquals(width, maze.getWidth());
        assertEquals(height, maze.getHeight());

        // Vérifier que l'entrée et la sortie sont libres
        assertTrue(maze.isFree(maze.getEntry().getX(), maze.getEntry().getY()));
        assertTrue(maze.isFree(maze.getExit().getX(), maze.getExit().getY()));

        // Vérifier qu'il existe un chemin
        assertTrue(hasPath(maze), "Labyrinthe " + width + "x" + height + " avec " + wallPercent + "% de murs doit avoir un chemin");
    }

    @Test
    @DisplayName("Test de performance avec gros labyrinthe")
    @Timeout(5) // 5 secondes max
    void performance_test_large_maze() {
        MazeGenerator generator = new MazeGenerator();

        long startTime = System.currentTimeMillis();
        Maze maze = generator.generate(100, 100, 30);
        long endTime = System.currentTimeMillis();

        long duration = endTime - startTime;
        assertTrue(duration < 3000, "Génération de labyrinthe 100x100 trop lente: " + duration + "ms");

        // Vérifier que le chemin existe même pour un gros labyrinthe
        assertTrue(hasPath(maze), "Gros labyrinthe doit avoir un chemin");
    }

    @Test
    @DisplayName("Test de robustesse avec paramètres limites")
    void robustness_test_edge_cases() {
        MazeGenerator generator = new MazeGenerator();

        // Test avec pourcentage de murs très élevé
        Maze maze1 = generator.generate(10, 10, 90);
        assertTrue(hasPath(maze1), "Labyrinthe avec 90% de murs doit avoir un chemin");

        // Test avec pourcentage de murs très faible
        Maze maze2 = generator.generate(10, 10, 5);
        assertTrue(hasPath(maze2), "Labyrinthe avec 5% de murs doit avoir un chemin");

        // Test avec labyrinthe très petit
        Maze maze3 = generator.generate(3, 3, 30);
        assertTrue(hasPath(maze3), "Petit labyrinthe doit avoir un chemin");
    }

    @Test
    @DisplayName("Test de sauvegarde/chargement avec données complexes")
    void save_load_complex_data() throws IOException {
        SaveManager saveManager = new SaveManager();
        
        // Créer plusieurs profils avec différents états
        Profil profil1 = new Profil("Player1", 0, 0);
        Profil profil2 = new Profil("Player2", 1, 2);
        Profil profil3 = new Profil("Player3", 2, 1);
        
        // Créer des sauvegardes
        Save save1 = saveManager.createNewSave(profil1.getNom());
        Save save2 = saveManager.createNewSave(profil2.getNom());
        Save save3 = saveManager.createNewSave(profil3.getNom());
        
        // Sauvegarder dans différents slots
        saveManager.saveSlot(1, save1);
        saveManager.saveSlot(2, save2);
        saveManager.saveSlot(3, save3);
        
        // Charger et vérifier
        Optional<Save> loaded1 = saveManager.loadSlot(1);
        Optional<Save> loaded2 = saveManager.loadSlot(2);
        Optional<Save> loaded3 = saveManager.loadSlot(3);
        
        assertTrue(loaded1.isPresent());
        assertTrue(loaded2.isPresent());
        assertTrue(loaded3.isPresent());
        
        assertEquals("Player1", loaded1.get().getName());
        assertEquals("Player2", loaded2.get().getName());
        assertEquals("Player3", loaded3.get().getName());
    }

    @Test
    @DisplayName("Test de récupération après erreur")
    void error_recovery_test() throws IOException {
        SaveManager saveManager = new SaveManager();
        
        // Sauvegarder quelque chose
        Save save = saveManager.createNewSave("RecoveryTest");
        saveManager.saveSlot(1, save);
        
        // Vérifier que ça fonctionne
        assertTrue(saveManager.loadSlot(1).isPresent());
        
        // Supprimer et recréer
        saveManager.deleteSlot(1);
        assertFalse(saveManager.loadSlot(1).isPresent());
        
        // Recréer
        Save newSave = saveManager.createNewSave("RecoveryTest2");
        saveManager.saveSlot(1, newSave);
        assertTrue(saveManager.loadSlot(1).isPresent());
    }

    // Méthode utilitaire pour vérifier l'existence d'un chemin
    private boolean hasPath(Maze maze) {
        boolean[][] visited = new boolean[maze.getHeight()][maze.getWidth()];
        java.util.Queue<Position> queue = new java.util.LinkedList<>();
        queue.add(maze.getEntry());
        visited[maze.getEntry().getY()][maze.getEntry().getX()] = true;

        int[][] directions = {{1,0}, {-1,0}, {0,1}, {0,-1}};

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            if (current.equals(maze.getExit())) return true;

            for (int[] dir : directions) {
                int newX = current.getX() + dir[0];
                int newY = current.getY() + dir[1];
                if (maze.isInside(newX, newY) && maze.isFree(newX, newY) && !visited[newY][newX]) {
                    visited[newY][newX] = true;
                    queue.add(new Position(newX, newY));
                }
            }
        }
        return false;
    }
}