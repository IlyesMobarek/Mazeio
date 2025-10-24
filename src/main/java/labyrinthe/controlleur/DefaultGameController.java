package labyrinthe.controlleur;

import labyrinthe.modele.Game;
import labyrinthe.modele.Player;

/**
 * Contrôleur branché par les vues (GameScreen, MazeView, LocalMazeView).
 * Traduit les entrées clavier en déplacements du joueur et délègue au modèle.
 * Intérêt côté UI : on isole la logique de move et on sait direct si on doit redraw.
 */
public class DefaultGameController implements GameController {
    private Game game;

    /**
     * Associe ce contrôleur à une partie afin que les appels de la vue
     * puissent déplacer le joueur.
     *
     * @param game partie active
     */
    @Override
    public void setGame(Game game) { this.game = game; }

    @Override
    public Game getGame() { return game; }
    /**
     * Déplacement vers le haut demandé par la vue (touche ↑).
     * @return {@code true} si le joueur a effectivement bougé (case libre et dans la grille)
     */
    @Override
    public boolean moveUp() { return move(0, -1); }

    /**
     * Déplacement vers le bas demandé par la vue (touche ↓).
     * @return {@code true} si le joueur a effectivement bougé
     */
    @Override
    public boolean moveDown() { return move(0, 1); }

    /**
     * Déplacement vers la gauche demandé par la vue (touche ←).
     * @return {@code true} si le joueur a effectivement bougé
     */
    @Override
    public boolean moveLeft() { return move(-1, 0); }

    /**
     * Déplacement vers la droite demandé par la vue (touche →).
     * @return {@code true} si le joueur a effectivement bougé
     */
    @Override
    public boolean moveRight() { return move(1, 0); }

    /**
     * Implémentation générique d’un déplacement relatif, utilisée par les méthodes
     * spécifiques appelées par la UI. Protège le cas où le jeu n’est pas encore
     * initialisé et délègue la validation au {@code MoveValidator} porté par le {@code Maze}.
     *
     * @param dx delta X (-1, 0, 1)
     * @param dy delta Y (-1, 0, 1)
     * @return {@code true} si le déplacement a été effectué, {@code false} sinon (mur, hors-bornes, pas de partie)
     */
    private boolean move(int dx, int dy) {
        if (game == null) return false;
        Player p = game.getPlayer();
        return p.move(dx, dy, game.getMaze());
    }
}


