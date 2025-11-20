package labyrinthe.controlleur;

import javafx.stage.Stage;
import labyrinthe.modele.SceneUtils;
import labyrinthe.vue.LocalMazeParentView;
import labyrinthe.vue.Menu;
import labyrinthe.vue.SaveSlotView;
import labyrinthe.vue.GameScreen;
import labyrinthe.vue.EndlessSelectView;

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
        // Contrôleur du jeu
        DefaultGameController controller = new DefaultGameController();

        // Vue parent locale
        LocalMazeParentView view = new LocalMazeParentView(controller);

        // Changer la scène
        SceneUtils.replaceRoot(stage, view, 900, 700);
        stage.setTitle("Mode Parent");
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");

        // Générer
        controller.generateParentGame(15, 15, 30);
    }

    public void onEndless() {
        EndlessSelectView endless = new EndlessSelectView();
        SceneUtils.replaceRoot(stage, endless, 900, 700);
        stage.setTitle("Mode Endless");
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
    }


    public void onQuit() {
        stage.close();
    }
}
