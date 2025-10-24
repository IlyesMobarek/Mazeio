package labyrinthe.modele;

/**
 * Vérifie si un déplacement est autorisé.
 * La vue demande: "peut-on aller de A vers B ?"
 * L'implémentation (par exemple Maze) répond oui ou non.
 */
public interface MoveValidator {

    /**
     * Dit si on peut passer d'une case à une autre.
     * On regarde surtout si la case d'arrivée est dans la carte et pas un mur.
     *
     * @param from position de départ
     * @param to position d'arrivée
     * @return true si le déplacement est autorisé, false sinon
     */
    boolean canMove(Position from, Position to);
}
