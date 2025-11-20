package labyrinthe.vue;

import javafx.scene.Node;
import javafx.scene.input.KeyEvent;

/**
 * Helpers for consistently wiring scene-level key handlers and focus.
 */
public final class KeyEventUtils {
    private KeyEventUtils() {}

    /**
     * Attach a scene-level key handler that is added when the node is attached
     * to a Scene and removed when detached. Also ensures focus is requested.
     */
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


