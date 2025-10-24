package labyrinthe.modele;

import java.util.Objects;

/**
 * Représente une case dans la grille.
 * x est la colonne, y est la ligne.
 * La vue s'en sert pour savoir où dessiner les choses.
 */
public class Position {
    /** colonne (0, 1, 2, ...) */
    private final int x;
    /** ligne (0, 1, 2, ...) */
    private final int y;

    /**
     * Crée une position avec une colonne et une ligne.
     *
     * @param x colonne
     * @param y ligne
     */
    public Position(int x, int y) { this.x = x; this.y = y; }

    /**
     * Donne la colonne.
     *
     * @return x (colonne)
     */
    public int getX() { return x; }

    /**
     * Donne la ligne.
     *
     * @return y (ligne)
     */
    public int getY() { return y; }

    /**
     * Calcule une nouvelle position en ajoutant un petit déplacement.
     * Ne change pas l'objet actuel, crée un nouvel objet.
     *
     * @param dx déplacement en x (par exemple -1, 0, +1)
     * @param dy déplacement en y (par exemple -1, 0, +1)
     * @return une nouvelle Position avec x+dx, y+dy
     */
    public Position translate(int dx, int dy) { return new Position(x + dx, y + dy); }

    /**
     * Donne la position sous forme de texte "(x,y)".
     * Pratique pour l'afficher dans la vue.
     *
     * @return une chaîne comme "(3,5)"
     */
    @Override
    public String toString() { return "(" + x + "," + y + ")"; }

    /**
     * Compare deux positions.
     * Elles sont égales si x et y sont les mêmes.
     *
     * @param o autre objet à comparer
     * @return true si même x et même y, false sinon
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position)) return false;
        Position p = (Position) o;
        return p.x == x && p.y == y;
    }

    /**
     * Donne un nombre qui représente cette position (utile dans des tableaux de hachage).
     *
     * @return code de hachage basé sur x et y
     */
    @Override
    public int hashCode() { return Objects.hash(x, y); }
}
