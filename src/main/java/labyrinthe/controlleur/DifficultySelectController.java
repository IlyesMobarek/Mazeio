package labyrinthe.controlleur;

import javafx.scene.input.KeyEvent;
import labyrinthe.vue.DifficultySelectView;

/**
 * Contrôleur léger pour {@link DifficultySelectView} : relaie les événements UI vers la vue ou le modèle.
 */
public class DifficultySelectController implements KeyControlleur{
    private final DifficultySelectView view;

    /** @param view vue portant la logique réelle */
    public DifficultySelectController(DifficultySelectView view) {
        this.view = view;
    }

    /** Redonne le focus clavier à la vue lorsque l'utilisateur clique dans la zone. */
    public void onMouseClicked() {
        view.requestFocus();
    }

    /** Transmet les événements clavier bruts pour gérer les raccourcis. */
    public void onKeyPressed(KeyEvent e) {
        view.handleKey(e);
    }

    /** Déplace la sélection horizontalement. */
    public void onMove(int dir) { view.move(dir); }
    /** Valide la difficulté choisie et lance la partie. */
    public void onStart() { view.startGame(); }
    /** Revient à l'écran de sélection des mondes. */
    public void onBack() { view.backToWorlds(); }
}
