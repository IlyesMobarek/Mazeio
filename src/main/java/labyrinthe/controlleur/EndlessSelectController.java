package labyrinthe.controlleur;

import javafx.scene.input.KeyEvent;
import labyrinthe.vue.EndlessSelectView;

/** Thin controller for EndlessSelectView. */
public class EndlessSelectController implements KeyControlleur {
    private final EndlessSelectView view;

    public EndlessSelectController(EndlessSelectView view) {
        this.view = view;
    }

    public void onMouseClicked() {
        view.requestFocus();
    }

    @Override
    public void onKeyPressed(KeyEvent e) {
        view.handleKey(e);
    }

    public void onMove(int dir) { view.move(dir); }
    public void onStart() { view.startGame(); }
    public void onBack() { view.backToMenu(); }
}


