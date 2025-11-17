package labyrinthe.controlleur;

import javafx.scene.input.KeyEvent;
import labyrinthe.vue.GameScreen;

/**
 * Sert de pont entre les entrées de {@link GameScreen} et le {@link GameController} qui pilote le labyrinthe.
 */
public class GameScreenController implements KeyControlleur{
    private final GameScreen view;
    private final GameController gameController; // model controller

    /**
     * @param view composant UI de l'écran à double vue
     * @param gameController contrôleur partagé gérant le modèle
     */
    public GameScreenController(GameScreen view, GameController gameController) {
        this.view = view;
        this.gameController = gameController;
    }

    /** Déclenche la régénération du labyrinthe selon les valeurs du formulaire. */
    public void onGenerate() { view.generateMaze(); }

    /** Transmet les raccourcis clavier à la vue pour qu'elle gère les bascules (caméra, etc.). */
    public void onKeyPressed(KeyEvent e) { view.onKey(e); }
}
