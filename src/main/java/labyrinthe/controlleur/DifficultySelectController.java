package labyrinthe.controlleur;

import javafx.scene.input.KeyEvent;
import labyrinthe.vue.DifficultySelectView;

/** Thin controller for DifficultySelectView: receives UI events and forwards them to the view or model. */
public class DifficultySelectController implements KeyControlleur{
    private final DifficultySelectView view;

    public DifficultySelectController(DifficultySelectView view) {
        this.view = view;
    }

    public void onMouseClicked() {
        view.requestFocus();
    }

    public void onKeyPressed(KeyEvent e) {
        view.handleKey(e);
    }

    public void onMove(int dir) { view.move(dir); }
    public void onStart() { view.startGame(); }
    public void onBack() { view.backToWorlds(); }
}
