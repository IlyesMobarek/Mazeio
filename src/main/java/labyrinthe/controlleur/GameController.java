package labyrinthe.controlleur;

import labyrinthe.modele.Game;
/**
 * interface pour gerer les controlleurs de la game
 * Traduit les actions de la vue (flèches, etc.) en déplacements du joueur.
 * Permet de brancher la UI sans dépendre d’une implé précise.
 */
public interface GameController {
    /**
     * Associe ce contrôleur à une partie afin que les appels de la vue
     * puissent déplacer le joueur.
     *
     * @param game partie active
     */
    void setGame(Game game);
    Game getGame();

    /**
     * Déplacement vers le haut demandé par la vue (touche ↑).
     * @return {@code true} si le joueur a effectivement bougé (case libre et dans la grille)
     */
    boolean moveUp();
    /**
     * Déplacement vers le bas demandé par la vue (touche ↓).
     * @return {@code true} si le joueur a effectivement bougé
     */
    boolean moveDown();
    /**
     * Déplacement vers la gauche demandé par la vue (touche ←).
     * @return {@code true} si le joueur a effectivement bougé
     */
    boolean moveLeft();
    /**
     * Déplacement vers la droite demandé par la vue (touche →).
     * @return {@code true} si le joueur a effectivement bougé
     */
    boolean moveRight();
}


