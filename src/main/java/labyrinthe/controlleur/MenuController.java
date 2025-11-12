package labyrinthe.controlleur;

import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import labyrinthe.modele.SceneUtils;
import labyrinthe.vue.Menu;
import labyrinthe.vue.SaveSlotView;
import labyrinthe.vue.GameScreen;

/**
 * Controller for the main menu. All user actions from the Menu view should call
 * methods of this controller.
 */
public class MenuController {

    private final Stage stage;
    private final Menu view;

    public MenuController(Stage stage, Menu view) {
        this.stage = stage;
        this.view = view;
    }

    public void onLibre() {
        GameScreen screen = new GameScreen(true);
        SceneUtils.replaceRoot(stage, screen, 900, 700);
        stage.setTitle("Mode Libre");
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
    }

    public void onProgression() {
        SaveSlotView saves = new SaveSlotView();
        SceneUtils.replaceRoot(stage, saves, 900, 700);
        stage.setTitle("Progression");
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
    }
    public void onPere(){
        GameScreen screen = new GameScreen(true);
        SceneUtils.replaceRoot(stage, screen, 900, 700);
        stage.setTitle("Mode Père");
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
        // Démarrer le mode père une fois l'écran affiché
        // Si on est déjà sur le JavaFX Application Thread, appeler immédiatement
        if (javafx.application.Platform.isFxApplicationThread()) {
            screen.startFatherMode();
        } else {
            javafx.application.Platform.runLater(screen::startFatherMode);
        }
    }
    public void onTemp(){
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setContentText("Mode need to be built");
        a.showAndWait();
    }

    public void onQuit() {
        stage.close();
    }
}
