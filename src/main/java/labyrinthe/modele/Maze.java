package labyrinthe.modele;

/**
 * Représente la grille du labyrinthe.
 * Chaque case peut être libre (on peut marcher) ou mur (on ne peut pas).
 * Il y a une case d'entrée et une case de sortie.
 * La vue lit ces infos pour dessiner la carte.
 */
public class Maze implements MoveValidator {
    /** largeur en nombre de cases */
    private final int width;
    /** hauteur en nombre de cases */
    private final int height;
    /** true si la case est libre, false si c'est un mur. Indexation free[y][x] */
    private final boolean[][] free;
    /** position d'entrée du joueur */
    private final Position entry;
    /** position de la sortie à atteindre */
    private final Position exit;

    /**
     * Crée un nouveau labyrinthe.
     *
     * @param width largeur en cases
     * @param height hauteur en cases
     * @param free tableau des cases libres ou murs (free[y][x])
     * @param entry position de départ (entrée)
     * @param exit position d'arrivée (sortie)
     */
    public Maze(int width, int height, boolean[][] free, Position entry, Position exit) {
        this.width = width;
        this.height = height;
        this.free = free;
        this.entry = entry;
        this.exit = exit;
    }

    /**
     * Dit si on peut aller de la position from vers la position to.
     * On vérifie que to est bien dans la grille et que la case n'est pas un mur.
     *
     * @param from position de départ
     * @param to position d'arrivée
     * @return true si le déplacement est possible, false sinon
     */
    public boolean canMove(Position from, Position to) {
        return isInside(to.getX(), to.getY()) && isFree(to.getX(), to.getY());
    }

    /**
     * Donne la largeur en cases.
     *
     * @return largeur
     */
    public int getWidth() { return width; }

    /**
     * Donne la hauteur en cases.
     *
     * @return hauteur
     */
    public int getHeight() { return height; }

    /**
     * Donne la position d'entrée.
     *
     * @return position d'entrée
     */
    public Position getEntry() { return entry; }

    /**
     * Donne la position de sortie.
     *
     * @return position de sortie
     */
    public Position getExit() { return exit; }

    /**
     * Dit si des coordonnées (x, y) sont dans la grille.
     *
     * @param x colonne (0 à width-1)
     * @param y ligne (0 à height-1)
     * @return true si la case est dans la grille, false sinon
     */
    public boolean isInside(int x, int y) { return x >= 0 && y >= 0 && x < width && y < height; }

    /**
     * Dit si la case (x, y) est libre (on peut marcher).
     *
     * @param x colonne
     * @param y ligne
     * @return true si la case est libre, false si c'est un mur ou hors de la grille
     */
    public boolean isFree(int x, int y) {
        if (!isInside(x, y)) return false;
        return free[y][x];
    }

    /**
     * Change une case en libre ou mur.
     * Utilisé surtout pour générer ou modifier le labyrinthe.
     *
     * @param x colonne
     * @param y ligne
     * @param value true pour libre, false pour mur
     */
    public void setFree(int x, int y, boolean value) {
        if (isInside(x, y)) free[y][x] = value;
    }
}
