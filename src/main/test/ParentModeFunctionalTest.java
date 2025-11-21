import labyrinthe.controlleur.DefaultGameController;
import labyrinthe.modele.ParentGame;
import labyrinthe.modele.Maze;
import labyrinthe.modele.MazeParent;
import labyrinthe.modele.Player;
import labyrinthe.modele.Position;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Functional tests dedicated to the Parent mode specific rules.
 */
public class ParentModeFunctionalTest {

    @Test
    @DisplayName("Parent reaching the child should immediately finish the game and freeze the child")
    void parent_reaching_child_should_finish_and_stop_child() {
        MazeParent maze = createOpenParentMaze(3, 3);
        Player parent = new Player("Parent", maze.getEntry());
        ParentGame parentGame = new ParentGame(maze, parent);

        Position childStart = new Position(1, 0);
        parentGame.setEnfantPosition(childStart);

        DefaultGameController controller = new DefaultGameController();
        controller.setGame(parentGame);

        boolean moved = controller.moveRight(); // parent moves from (0,0) to (1,0)
        assertTrue(moved);
        assertEquals(childStart, parent.getPosition(), "Parent should be on the child's tile");
        assertEquals(childStart, parentGame.getEnfantPosition(), "Child must remain on its tile once caught");
        assertTrue(parentGame.isFinished(), "Game should be flagged as finished when parent finds the child");
    }

    @Test
    @DisplayName("While searching, child should move each time the parent makes a move")
    void child_should_move_when_parent_is_searching() {
        MazeParent maze = createOpenParentMaze(4, 4);
        Player parent = new Player("Parent", maze.getEntry());
        ParentGame parentGame = new ParentGame(maze, parent);

        Position childStart = new Position(3, 3);
        parentGame.setEnfantPosition(childStart);

        DefaultGameController controller = new DefaultGameController();
        controller.setGame(parentGame);

        Position before = parentGame.getEnfantPosition();
        boolean moved = controller.moveRight(); // parent now at (1,0), should trigger child movement
        assertTrue(moved);
        Position after = parentGame.getEnfantPosition();

        assertNotEquals(before, after, "Child should move to another tile while the parent is still searching");
        assertFalse(parentGame.isFinished(), "Game must continue until the parent actually reaches the child");
    }

    private MazeParent createOpenParentMaze(int width, int height) {
        boolean[][] free = new boolean[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                free[y][x] = true;
            }
        }
        Maze base = new Maze(width, height, free, new Position(0, 0), new Position(width - 1, height - 1));
        return new MazeParent(base);
    }
}
