package labyrinthe.controlleur;

import labyrinthe.modele.Maze;
import labyrinthe.modele.PlayConfig;

/**
 * Stratégie permettant aux contrôleurs de déléguer la création du labyrinthe.
 */
public interface MazeBuilder {
    /**
     * Construit un labyrinthe selon une configuration de jeu.
     * @param config configuration (monde, taille, difficulté…)
     * @return labyrinthe prêt à être utilisé
     */
    Maze build(PlayConfig config);
}
