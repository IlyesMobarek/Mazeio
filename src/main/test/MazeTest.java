import labyrinthe.modele.Maze;
import labyrinthe.modele.MazeGenerator;
import labyrinthe.modele.Player;
import labyrinthe.modele.Position;
import org.junit.jupiter.api.*;

import java.util.LinkedList;
import java.util.Queue;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;


/**
 * Tests unitaires pour la génération et le fonctionnement du labyrinthe.
 */
public class MazeTest {

    private MazeGenerator generator;
    private Maze maze;

    @BeforeEach
    void setup() {
        generator = new MazeGenerator();
        maze = generator.generate(10, 10, 30);
    }

    @Test
    void maze_should_have_entry_and_exit_free() {
        assertTrue(maze.isFree(maze.getEntry().getX(), maze.getEntry().getY()),
                "L'entrée doit être libre");
        assertTrue(maze.isFree(maze.getExit().getX(), maze.getExit().getY()),
                "La sortie doit être libre");
    }

    @Test
    void maze_should_have_path_between_entry_and_exit() {
        assertTrue(TestUtils.hasPath(maze), "Il devrait exister un chemin entre entrée et sortie");
    }

    @Test
    void player_should_move_only_on_free_cells() {
        Player player = new Player("Test", maze.getEntry());

        // se déplace vers une cellule libre
        Position pos = player.getPosition();
        Position next = pos.translate(1, 0);
        if (maze.isFree(next.getX(), next.getY())) {
            assertTrue(player.move(1, 0, maze), "Le joueur doit pouvoir se déplacer sur une case libre");
        }

        // essaie de sortir des limites
        player = new Player("Test", new Position(0, 0));
        assertFalse(player.move(-1, 0, maze), "Le joueur ne doit pas pouvoir sortir du labyrinthe");
    }

    // path check consolidated in TestUtils.hasPath
}
