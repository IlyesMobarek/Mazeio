package labyrinthe.modele;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Small helper utilities for changing the scene root while preserving stage
 * properties such as fullscreen. Use replaceRoot to avoid calling setScene()
 * which may toggle fullscreen on some platforms.
 */
public final class SceneUtils {

    private SceneUtils() {}

    /**
     * Replace the current Scene root with a new root. If the Stage has no Scene yet,
     * a new Scene is created with the provided size. If the Stage was fullscreen
     * before the call, fullscreen will be restored afterwards to avoid toggling.
     */
    public static void replaceRoot(Stage stage, Parent newRoot, double width, double height) {
        boolean wasFull = stage.isFullScreen();
        if (stage.getScene() == null) {
            Scene sc = new Scene(newRoot, width, height);
            stage.setScene(sc);
        } else {
            stage.getScene().setRoot(newRoot);
        }
        if (wasFull) {
            // Re-assert fullscreen and keep the exit hint empty as other code expects
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("");
        }
    }
}
