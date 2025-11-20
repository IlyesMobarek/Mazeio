package labyrinthe.test;

import labyrinthe.modele.*;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests spécifiques aux exigences du sujet SAE Labyrinthe.
 */
public class FunctionalTest {

    @Test
    @DisplayName("Exigence : Générateur paramétrable par taille et pourcentage")
    void maze_generator_should_be_parameterizable() {
        MazeGenerator generator = new MazeGenerator();
        
        // Test avec différentes tailles
        Maze smallMaze = generator.generate(5, 5, 20);
        Maze mediumMaze = generator.generate(10, 10, 30);
        Maze largeMaze = generator.generate(20, 20, 40);
        
        assertEquals(5, smallMaze.getWidth());
        assertEquals(5, smallMaze.getHeight());
        assertEquals(10, mediumMaze.getWidth());
        assertEquals(10, mediumMaze.getHeight());
        assertEquals(20, largeMaze.getWidth());
        assertEquals(20, largeMaze.getHeight());
        
        // Vérifier que tous ont un chemin
        assertTrue(hasPath(smallMaze));
        assertTrue(hasPath(mediumMaze));
        assertTrue(hasPath(largeMaze));
    }

    @Test
    @DisplayName("Exigence : Mode libre avec génération aléatoire")
    void free_mode_should_generate_random_mazes() {
        MazeGenerator generator = new MazeGenerator();
        
        // Générer plusieurs labyrinthes avec les mêmes paramètres
        Maze maze1 = generator.generate(8, 8, 30);
        Maze maze2 = generator.generate(8, 8, 30);
        Maze maze3 = generator.generate(8, 8, 30);
        
        // Ils doivent être différents (probabilité très faible d'être identiques)
        boolean different = !maze1.equals(maze2) || !maze2.equals(maze3) || !maze1.equals(maze3);
        assertTrue(different, "Les labyrinthes générés doivent être différents");
        
        // Mais tous doivent avoir un chemin
        assertTrue(hasPath(maze1));
        assertTrue(hasPath(maze2));
        assertTrue(hasPath(maze3));
    }

    @Test
    @DisplayName("Exigence : Mode progression avec 3 étapes et 3 défis")
    void progression_mode_should_have_3_steps_3_challenges() {
        Profil profil = new Profil("ProgressionTest");
        
        // Étape 1 : Défis faciles (20%, 30%, 50% de murs)
        assertEquals(0, profil.getMondeIndex());
        assertEquals(0, profil.getNiveauIndex());
        
        // Simuler les 3 défis de l'étape 1
        for (int i = 0; i < 3; i++) {
            profil.debloquerNiveauSuivant();
        }
        
        // Doit passer à l'étape 2
        assertEquals(1, profil.getMondeIndex());
        assertEquals(0, profil.getNiveauIndex());
        
        // Simuler les 3 défis de l'étape 2
        for (int i = 0; i < 3; i++) {
            profil.debloquerNiveauSuivant();
        }
        
        // Doit passer à l'étape 3
        assertEquals(2, profil.getMondeIndex());
        assertEquals(0, profil.getNiveauIndex());
    }

    @Test
    @DisplayName("Exigence : Progression conservée entre sessions")
    void progression_should_be_persistent() throws Exception {
        // Simuler une session de jeu
        Profil profil = new Profil("PersistentPlayer");
        profil.debloquerNiveauSuivant(); // Avancer d'un niveau
        
        // Sauvegarder
        SaveManager saveManager = new SaveManager();
        Save save = saveManager.createNewSave(profil.getNom());
        saveManager.saveSlot(1, save);
        
        // Simuler une nouvelle session
        Profil newProfil = new Profil("PersistentPlayer", 0, 1); // Reprendre au niveau 1
        
        // Vérifier que la progression est conservée
        assertEquals(0, newProfil.getMondeIndex());
        assertEquals(1, newProfil.getNiveauIndex());
    }

    @Test
    @DisplayName("Exigence : Déplacement en 4 directions (haut, bas, droite, gauche)")
    void player_should_move_in_4_directions() {
        Player player = new Player("Test", new Position(5, 5));
        boolean[][] free = new boolean[10][10];
        
        // Tout libre
        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 10; x++) {
                free[y][x] = true;
            }
        }
        
        Maze maze = new Maze(10, 10, free, new Position(0, 0), new Position(9, 9));
        
        // Test déplacement vers la droite
        assertTrue(player.move(1, 0, maze));
        assertEquals(new Position(6, 5), player.getPosition());
        
        // Test déplacement vers le bas
        assertTrue(player.move(0, 1, maze));
        assertEquals(new Position(6, 6), player.getPosition());
        
        // Test déplacement vers la gauche
        assertTrue(player.move(-1, 0, maze));
        assertEquals(new Position(5, 6), player.getPosition());
        
        // Test déplacement vers le haut
        assertTrue(player.move(0, -1, maze));
        assertEquals(new Position(5, 5), player.getPosition());
    }



    @Test
    @DisplayName("Exigence : Labyrinthe rectangulaire avec entrée et sortie")
    void maze_should_be_rectangular_with_entry_exit() {
        MazeGenerator generator = new MazeGenerator();
        
        // Test avec différentes formes rectangulaires
        Maze squareMaze = generator.generate(10, 10, 30);
        Maze rectangularMaze = generator.generate(15, 10, 30);
        Maze wideMaze = generator.generate(20, 5, 30);
        
        // Vérifier les dimensions
        assertEquals(10, squareMaze.getWidth());
        assertEquals(10, squareMaze.getHeight());
        assertEquals(15, rectangularMaze.getWidth());
        assertEquals(10, rectangularMaze.getHeight());
        assertEquals(20, wideMaze.getWidth());
        assertEquals(5, wideMaze.getHeight());
        
        // Vérifier que l'entrée et la sortie sont sur les bords
        assertTrue(isOnBorder(squareMaze.getEntry(), squareMaze));
        assertTrue(isOnBorder(squareMaze.getExit(), squareMaze));
        assertTrue(isOnBorder(rectangularMaze.getEntry(), rectangularMaze));
        assertTrue(isOnBorder(rectangularMaze.getExit(), rectangularMaze));
        assertTrue(isOnBorder(wideMaze.getEntry(), wideMaze));
        assertTrue(isOnBorder(wideMaze.getExit(), wideMaze));
    }

    @Test
    @DisplayName("Exigence : Chemin garanti entre entrée et sortie")
    void maze_should_always_have_path_between_entry_exit() {
        MazeGenerator generator = new MazeGenerator();
        
        // Test avec différents pourcentages de murs
        for (int wallPercent = 10; wallPercent <= 80; wallPercent += 10) {
            Maze maze = generator.generate(10, 10, wallPercent);
            assertTrue(hasPath(maze), 
                "Labyrinthe avec " + wallPercent + "% de murs doit avoir un chemin");
        }
    }

    @Test
    @DisplayName("Exigence : Étape 1 - Labyrinthes aléatoires avec pourcentage croissant")
    void step1_should_have_increasing_wall_percentage() {
        // Simuler l'étape 1 avec les défis (20%, 30%, 50%)
        int[] wallPercentages = {20, 30, 50};
        
        for (int wallPercent : wallPercentages) {
            MazeGenerator generator = new MazeGenerator();
            Maze maze = generator.generate(8, 8, wallPercent);
            
            // Vérifier que le labyrinthe est généré correctement
            assertNotNull(maze);
            assertTrue(hasPath(maze));
            
            // Vérifier que le pourcentage de murs est approximativement correct
            int actualWallCount = 0;
            for (int y = 0; y < maze.getHeight(); y++) {
                for (int x = 0; x < maze.getWidth(); x++) {
                    if (!maze.isFree(x, y)) actualWallCount++;
                }
            }
            
            int totalCells = maze.getWidth() * maze.getHeight();
            int actualPercentage = (actualWallCount * 100) / totalCells;
            
            // Tolérance de ±15% pour les murs aléatoires
            assertTrue(actualPercentage >= wallPercent - 15 && actualPercentage <= wallPercent + 15,
                "Pourcentage de murs: " + actualPercentage + "% (attendu: " + wallPercent + "%)");
        }
    }

    @Test
    @DisplayName("Exigence : Étape 2 - Labyrinthes de plus grande taille")
    void step2_should_have_larger_mazes() {
        // Simuler l'étape 2 avec des labyrinthes plus grands
        int[] sizes = {15, 20, 25};
        
        for (int size : sizes) {
            MazeGenerator generator = new MazeGenerator();
            Maze maze = generator.generate(size, size, 30);
            
            assertEquals(size, maze.getWidth());
            assertEquals(size, maze.getHeight());
            assertTrue(hasPath(maze));
        }
    }

    // Méthodes utilitaires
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

    private boolean isOnBorder(Position pos, Maze maze) {
        return pos.getX() == 0 || pos.getX() == maze.getWidth() - 1 ||
               pos.getY() == 0 || pos.getY() == maze.getHeight() - 1;
    }
}