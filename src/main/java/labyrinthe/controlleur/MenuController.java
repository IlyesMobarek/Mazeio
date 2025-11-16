package labyrinthe.controlleur;

import javafx.scene.control.Alert;
import javafx.stage.Stage;
import labyrinthe.modele.GameProgressMode;
import labyrinthe.modele.SceneUtils;
import labyrinthe.vue.*;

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

    public void onFather() {
        SaveSlotView saves = new SaveSlotView(GameProgressMode.PARENT);
        SceneUtils.replaceRoot(stage, saves, 900, 700);
        stage.setTitle("Mode Parent");
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
    }


    public void onQuit() {
        stage.close();
    }
}
