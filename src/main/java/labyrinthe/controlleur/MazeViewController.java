package labyrinthe.controlleur;

import javafx.scene.input.KeyEvent;
import labyrinthe.vue.MazeView;

/**
 * Gère les contrôles clavier directs de {@link MazeView} lorsqu'elle fonctionne en mode autonome.
 */
public class MazeViewController implements KeyControlleur{
    private final MazeView view;
    private final GameController gameController;

    /**
     * @param view composant labyrinthe réagissant aux entrées
     * @param gameController contrôleur partagé pilotant le modèle
     */
    public MazeViewController(MazeView view, GameController gameController) {
        this.view = view;
        this.gameController = gameController;
    }

    @Override
    public void onKeyPressed(KeyEvent e) {
        if (view.isExternalControl()) return;
        switch (e.getCode()) {
            case UP -> gameController.moveUp();
            case DOWN -> gameController.moveDown();
            case LEFT -> gameController.moveLeft();
            case RIGHT -> gameController.moveRight();
            default -> { }
        }
    }

}
