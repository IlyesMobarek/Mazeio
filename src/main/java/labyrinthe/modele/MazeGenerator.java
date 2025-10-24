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

        // Jalon 1: base simple (tout libre) + murs aléatoires + chemin garanti
        for (int y = 0; y < height; y++) Arrays.fill(free[y], true);
        addWalls(free, width, height, wallPercent, entry, exit);
        carveGuaranteedPath(free, entry, exit);

        free[entry.getY()][entry.getX()] = true;
        free[exit.getY()][exit.getX()] = true;

        return new Maze(width, height, free, entry, exit);
    }


    // (jalon 1) pas de génération « perfect maze » ni vérification BFS de connectivité

    private void addWalls(boolean[][] free, int width, int height, int targetWallPercent, Position entry, Position exit) {
        int total = width * height;
        int targetWalls = total * targetWallPercent / 100;

        int currentWalls = countWalls(free, width, height);
        int maxIterations = total * 5;

        for (int iter = 0; iter < maxIterations && currentWalls < targetWalls; iter++) {
            int x = rnd.nextInt(width);
            int y = rnd.nextInt(height);

            if ((x == entry.getX() && y == entry.getY()) || (x == exit.getX() && y == exit.getY())) continue;
            if (!free[y][x]) continue; // déjà mur
            free[y][x] = false;
            currentWalls++;
        }
    }

    private int countWalls(boolean[][] free, int w, int h) {
        int c = 0;
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                if (!free[y][x]) c++;
        return c;
    }

    private void carveGuaranteedPath(boolean[][] free, Position entry, Position exit) {
        int x = entry.getX();
        int y = entry.getY();
        while (x != exit.getX()) {
            free[y][x] = true;
            x += (exit.getX() > x ? 1 : -1);
        }
        while (y != exit.getY()) {
            free[y][x] = true;
            y += (exit.getY() > y ? 1 : -1);
        }
        free[exit.getY()][exit.getX()] = true;
    }

    private boolean isInside(int x, int y, int w, int h) {
        return x >= 0 && y >= 0 && x < w && y < h;
    }


}
