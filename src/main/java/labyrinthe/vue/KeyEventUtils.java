package labyrinthe.vue;

import javafx.scene.Node;
import javafx.scene.input.KeyEvent;

/**
 * utilitaire pour gérer les événements clavier
 */
public final class KeyEventUtils {
    private KeyEventUtils() {}

    public static void bindSceneKeyHandler(Node node, javafx.event.EventHandler<KeyEvent> sceneKeyHandler) {
        if (node == null || sceneKeyHandler == null) return;
        node.setFocusTraversable(true);
        node.sceneProperty().addListener((obs, oldS, newS) -> {
            if (oldS != null) oldS.removeEventFilter(KeyEvent.KEY_PRESSED, sceneKeyHandler);
            if (newS != null) {
                newS.addEventFilter(KeyEvent.KEY_PRESSED, sceneKeyHandler);
                javafx.application.Platform.runLater(node::requestFocus);
            }
        });
    }
}


