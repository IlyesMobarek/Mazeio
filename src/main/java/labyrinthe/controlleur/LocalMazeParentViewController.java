package labyrinthe.controlleur;

import javafx.scene.input.KeyEvent;
import labyrinthe.vue.LocalMazeParentView;

public class LocalMazeParentViewController implements KeyControlleur {

    private final LocalMazeParentView view;
    private final GameController gameController;

    public LocalMazeParentViewController(LocalMazeParentView view, GameController controller) {
        this.view = view;
        this.gameController = controller;
    }

    // Quand l’utilisateur clique sur la vue, on reprend le focus clavier
    public void onMouseClicked() {
        view.requestFocus();
    }

    @Override
    public void onKeyPressed(KeyEvent e) {

        switch (e.getCode()) {

            case UP -> gameController.moveUp();
            case DOWN -> gameController.moveDown();
            case LEFT -> gameController.moveLeft();
            case RIGHT -> gameController.moveRight();

            case ESCAPE -> view.askBackToMenu();

            default -> { /* rien */ }
        }
    }
}
