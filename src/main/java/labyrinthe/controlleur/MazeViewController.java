package labyrinthe.controlleur;

import javafx.scene.input.KeyEvent;
import labyrinthe.vue.MazeView;

public class MazeViewController implements KeyControlleur{
    private final MazeView view;
    private final GameController gameController;

    public MazeViewController(MazeView view, GameController gameController) {
        this.view = view;
        this.gameController = gameController;
    }

    @Override
    public void onKeyPressed(KeyEvent e) {
        if (view.isExternalControl()) return;
        boolean moved = false;
        switch (e.getCode()) {
            case UP: moved = gameController.moveUp(); break;
            case DOWN: moved = gameController.moveDown(); break;
            case LEFT: moved = gameController.moveLeft(); break;
            case RIGHT: moved = gameController.moveRight(); break;
            default: break;
        }
        if (moved) {
            // Let observers update the views
        }
    }

}
