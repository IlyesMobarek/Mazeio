package labyrinthe.controlleur;

import javafx.scene.input.KeyEvent;
import labyrinthe.vue.LocalMazeView;

public class LocalMazeController implements KeyControlleur{
    private final LocalMazeView view;
    private final GameController gameController;

    public LocalMazeController(LocalMazeView view, GameController gameController) {
        this.view = view;
        this.gameController = gameController;
    }

    public void onMouseClicked() { view.requestFocus(); }

    @Override
    public void onKeyPressed(KeyEvent e) { view.handleKey(e); }

    public void onSwitchToGlobal() { view.switchToGlobal(); }
    public void onBackToMenu() { view.askBackToMenu(); }
}
