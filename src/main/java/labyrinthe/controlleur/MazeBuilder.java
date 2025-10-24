package labyrinthe.controlleur;

import labyrinthe.modele.Maze;

/**
 * Contrat de génération de labyrinthe pour l’affichage.
 * La vue demande un Maze (taille + densité de murs) pour lancer une partie.
 */
public interface MazeBuilder {
    public Maze build(int width, int height, int wallPercent);
}
