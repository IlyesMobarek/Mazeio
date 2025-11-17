package labyrinthe.controlleur;

import javafx.scene.input.KeyEvent;
import labyrinthe.vue.LocalMazeView;

/**
 * Gère les raccourcis spécifiques à la vue locale (bascule, retour menu…) et les relaie vers {@link LocalMazeView}.
 */
public class LocalMazeController implements KeyControlleur{
    private final LocalMazeView view;
    private final GameController gameController;

    /**
     * @param view vue locale affichée
     * @param gameController contrôleur possédant le modèle partagé
     */
    public LocalMazeController(LocalMazeView view, GameController gameController) {
        this.view = view;
        this.gameController = gameController;
    }

    /** Garantit que la vue locale récupère le focus après un clic. */
    public void onMouseClicked() { view.requestFocus(); }

    @Override
    public void onKeyPressed(KeyEvent e) { view.handleKey(e); }

    /** Passe à la caméra globale. */
    public void onSwitchToGlobal() { view.switchToGlobal(); }

    /** Demande un retour au menu principal via la popup de confirmation. */
    public void onBackToMenu() { view.askBackToMenu(); }
}
