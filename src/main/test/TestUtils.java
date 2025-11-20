import labyrinthe.modele.Maze;
import labyrinthe.modele.Position;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Pour les tests unitaires.
 */
public final class TestUtils {
    private TestUtils() {}

    public static boolean hasPath(Maze maze) {
        boolean[][] visited = new boolean[maze.getHeight()][maze.getWidth()];
        Queue<Position> q = new LinkedList<>();
        q.add(maze.getEntry());
        visited[maze.getEntry().getY()][maze.getEntry().getX()] = true;

        int[][] dirs = {{1,0}, {-1,0}, {0,1}, {0,-1}};

        while (!q.isEmpty()) {
            Position p = q.poll();
            if (p.equals(maze.getExit())) return true;

            for (int[] d : dirs) {
                int nx = p.getX() + d[0];
                int ny = p.getY() + d[1];
                if (maze.isInside(nx, ny) && maze.isFree(nx, ny) && !visited[ny][nx]) {
                    visited[ny][nx] = true;
                    q.add(new Position(nx, ny));
                }
            }
        }
        return false;
    }
}


