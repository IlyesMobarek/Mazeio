package labyrinthe.modele;

import labyrinthe.controlleur.MazeBuilder;

import java.util.*;

/**
 * Fabrique un labyrinthe jouable.
 * On choisit la taille et le pourcentage de murs.
 * Il y a toujours un chemin entre l'entrée et la sortie.
 */
public class MazeGenerator implements MazeBuilder {

    /** hasard pour placer entrée/sortie et des murs */
    private final Random rnd = new Random();

    /**
     * Crée un labyrinthe.
     * 1) Choisit entrée et sortie sur des bords opposés.
     * 2) Met des murs au hasard selon le pourcentage demandé.
     * 3) Ouvre un chemin garanti entre entrée et sortie.
     *
     * @param width largeur en cases
     * @param height hauteur en cases
     * @param wallPercent pourcentage de murs entre 0 et 100
     * @return un Maze prêt à être dessiné et joué
     */
    @Override
    public Maze build(int width, int height, int wallPercent) {
        wallPercent = Math.max(0, Math.min(100, wallPercent));

        boolean[][] free = new boolean[height][width];
        Position entry;
        Position exit;

        // entrée/sortie sur haut/bas ou gauche/droite
        if (rnd.nextInt(2) == 0) {
            entry = new Position(rnd.nextInt(width), 0);
            exit  = new Position(rnd.nextInt(width), height - 1);
        } else {
            entry = new Position(0, rnd.nextInt(height));
            exit  = new Position(width - 1, rnd.nextInt(height));
        }

        // base : tout libre
        for (int y = 0; y < height; y++) Arrays.fill(free[y], true);

        // ajoute des murs puis garantit un chemin
        addWalls(free, width, height, wallPercent, entry, exit);
        carveGuaranteedPath(free, entry, exit);

        // sécurité : entrée/sortie sont toujours libres
        free[entry.getY()][entry.getX()] = true;
        free[exit.getY()][exit.getX()] = true;

        return new Maze(width, height, free, entry, exit);
    }

    /**
     * Ajoute des murs au hasard jusqu'à atteindre le pourcentage cible.
     * Ne touche pas à l'entrée ni à la sortie.
     *
     * @param free tableau libre/mur (free[y][x])
     * @param width largeur du labyrinthe
     * @param height hauteur du labyrinthe
     * @param targetWallPercent pourcentage de murs souhaité
     * @param entry position d'entrée à préserver
     * @param exit position de sortie à préserver
     */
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

    /**
     * Compte combien de cases sont des murs.
     *
     * @param free tableau libre/mur (free[y][x])
     * @param w largeur
     * @param h hauteur
     * @return nombre de murs
     */
    private int countWalls(boolean[][] free, int w, int h) {
        int c = 0;
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                if (!free[y][x]) c++;
        return c;
    }

    /**
     * Ouvre un chemin sûr entre l'entrée et la sortie.
     * Le chemin est en L simple: on va d'abord en x, puis en y (ou l'inverse).
     *
     * @param free tableau libre/mur (free[y][x]) modifié sur place
     * @param entry position de départ
     * @param exit position d'arrivée
     */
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

    /**
     * Dit si des coordonnées sont dans le rectangle [0..w-1] x [0..h-1].
     *
     * @param x colonne
     * @param y ligne
     * @param w largeur max
     * @param h hauteur max
     * @return true si la case est dedans, false sinon
     */
    private boolean isInside(int x, int y, int w, int h) {
        return x >= 0 && y >= 0 && x < w && y < h;
    }
}
