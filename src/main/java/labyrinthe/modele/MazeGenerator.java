package labyrinthe.modele;

import labyrinthe.controlleur.MazeBuilder;

import java.util.*;

public class MazeGenerator implements MazeBuilder {

    private final Random rnd = new Random();

    @Override
    public Maze build(int width, int height, int wallPercent) {
        wallPercent = Math.max(0, Math.min(100, wallPercent));

        boolean[][] free = new boolean[height][width];
        Position entry;
        Position exit;
        if (rnd.nextInt(2) == 0) {

            entry = new Position(rnd.nextInt(width), 0);
            exit  = new Position(rnd.nextInt(width), height - 1);
        } else {

            entry = new Position(0, rnd.nextInt(height));
            exit  = new Position(width - 1, rnd.nextInt(height));
        }


        generatePerfectMaze(free, width, height);

        addWalls(free, width, height, wallPercent, entry, exit);

        free[entry.getY()][entry.getX()] = true;
        free[exit.getY()][exit.getX()] = true;

        return new Maze(width, height, free, entry, exit);
    }


    private void generatePerfectMaze(boolean[][] free, int width, int height) {
        // Initialement : tout est mur
        for (int y = 0; y < height; y++) Arrays.fill(free[y], false);

        boolean[][] visited = new boolean[height][width];
        Deque<Position> stack = new ArrayDeque<>();

        Position start = new Position(0, 0);
        visited[start.getY()][start.getX()] = true;
        free[start.getY()][start.getX()] = true;
        stack.push(start);

        int[][] dirs = {{1,0}, {-1,0}, {0,1}, {0,-1}};

        while (!stack.isEmpty()) {
            Position cur = stack.peek();
            List<Position> neighbors = new ArrayList<>();

            for (int[] d : dirs) {
                int nx = cur.getX() + d[0];
                int ny = cur.getY() + d[1];
                if (isInside(nx, ny, width, height) && !visited[ny][nx]) {
                    neighbors.add(new Position(nx, ny));
                }
            }

            if (neighbors.isEmpty()) {
                stack.pop();
            } else {
                Position next = neighbors.get(rnd.nextInt(neighbors.size()));
                visited[next.getY()][next.getX()] = true;
                free[next.getY()][next.getX()] = true;
                stack.push(next);
            }
        }
    }

    private void addWalls(boolean[][] free, int width, int height, int targetWallPercent, Position entry, Position exit) {
        int total = width * height;
        int targetWalls = total * targetWallPercent / 100;

        int currentWalls = countWalls(free, width, height);
        int maxIterations = total * 10;

        for (int iter = 0; iter < maxIterations && currentWalls < targetWalls; iter++) {
            int x = rnd.nextInt(width);
            int y = rnd.nextInt(height);

            if (!free[y][x]) continue; // déjà mur
            if ((x == entry.getX() && y == entry.getY()) || (x == exit.getX() && y == exit.getY())) continue; // pas sur entrée/sortie

            // Teste si retirer cette cellule (la transformer en mur) casse la connectivité
            free[y][x] = false;
            if (!isStillConnected(free, width, height)) {
                free[y][x] = true; // revert
            } else {
                currentWalls++;
            }
        }
    }

    // Vérifie si toutes les cases libres sont encore connectées
    private boolean isStillConnected(boolean[][] free, int width, int height) {
        boolean[][] visited = new boolean[height][width];

        // Trouver un point libre pour commencer
        Position start = null;
        outer:
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (free[y][x]) {
                    start = new Position(x, y);
                    break outer;
                }
            }
        }
        if (start == null) return false;

        // BFS pour compter les cellules atteignables
        int reachable = 0;
        Queue<Position> q = new LinkedList<>();
        q.add(start);
        visited[start.getY()][start.getX()] = true;

        int[][] dirs = {{1,0}, {-1,0}, {0,1}, {0,-1}};
        while (!q.isEmpty()) {
            Position p = q.poll();
            reachable++;
            for (int[] d : dirs) {
                int nx = p.getX() + d[0];
                int ny = p.getY() + d[1];
                if (isInside(nx, ny, width, height) && free[ny][nx] && !visited[ny][nx]) {
                    visited[ny][nx] = true;
                    q.add(new Position(nx, ny));
                }
            }
        }

        int totalFree = countFree(free, width, height);
        return reachable == totalFree;
    }

    private int countWalls(boolean[][] free, int w, int h) {
        int c = 0;
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                if (!free[y][x]) c++;
        return c;
    }

    private int countFree(boolean[][] free, int w, int h) {
        int c = 0;
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                if (free[y][x]) c++;
        return c;
    }

    private boolean isInside(int x, int y, int w, int h) {
        return x >= 0 && y >= 0 && x < w && y < h;
    }


}
