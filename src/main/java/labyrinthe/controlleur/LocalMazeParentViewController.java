package labyrinthe.controlleur;

import javafx.scene.input.KeyEvent;
import labyrinthe.vue.LocalMazeParentView;

/**
 * Gestionnaire clavier dédié à {@link LocalMazeParentView}.
 * Il maintient le focus et relaie les déplacements vers le {@link GameController}.
 */
public class LocalMazeParentViewController implements KeyControlleur {

    private final LocalMazeParentView view;
    private final GameController gameController;

    /**
     * @param view vue locale du mode parent
     * @param controller contrôleur possédant la partie en cours
     */
    public LocalMazeParentViewController(LocalMazeParentView view, GameController controller) {
        this.view = view;
        this.gameController = controller;
    }

    /** Reprend le focus clavier dès que l'utilisateur clique dans la vue. */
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
