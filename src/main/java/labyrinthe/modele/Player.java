package labyrinthe.modele;

/**
 * Représente le joueur.
 * Il a un nom et une position dans le labyrinthe.
 * La vue lit sa position pour dessiner où il est.
 */
public class Player {
    /** nom du joueur (affichage) */
    private final String name;
    /** position actuelle du joueur dans la grille */
    private Position position;

    /**
     * Crée un joueur avec un nom et une position de départ.
     *
     * @param name nom du joueur (affiché dans la vue si besoin)
     * @param start position de départ dans le labyrinthe
     */
    public Player(String name, Position start) {
        this.name = name;
        this.position = start;
    }

    /**
     * Donne le nom du joueur.
     *
     * @return nom du joueur
     */
    public String getName() { return name; }

    /**
     * Donne la position actuelle du joueur.
     *
     * @return position du joueur
     */
    public Position getPosition() { return position; }

    /**
     * Tente de déplacer le joueur d'un petit pas.
     * On calcule la case d'arrivée avec dx, dy, puis on demande au validateur
     * si on a le droit d'y aller (pas de mur, dans la carte).
     * Si c'est autorisé, on change la position.
     *
     * @param dx déplacement en x (-1 gauche, 0, +1 droite)
     * @param dy déplacement en y (-1 haut, 0, +1 bas)
     * @param validator vérifie si le déplacement est possible
     * @return true si le joueur a bougé, false sinon
     */
    public boolean move(int dx, int dy, MoveValidator validator) {
        Position n = position.translate(dx, dy);
        if (validator.canMove(position, n)) {
            position = n;
            return true;
        }
        return false;
    }
}
