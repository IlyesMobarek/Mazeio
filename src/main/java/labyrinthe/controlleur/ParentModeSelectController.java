package labyrinthe.controlleur;

import javafx.stage.Stage;
import labyrinthe.modele.GameProgressMode;
import labyrinthe.modele.SceneUtils;
import labyrinthe.vue.Menu;
import labyrinthe.vue.ParentModeSelectView;
import labyrinthe.vue.SaveSlotView;

/**
 * Contrôleur pour la sélection du mode parent (père vs mère).
 */
public class ParentModeSelectController {

    private final Stage stage;
    private final ParentModeSelectView view;

    public ParentModeSelectController(Stage stage, ParentModeSelectView view) {
        this.stage = stage;
        this.view = view;
    }

    public void onFather() {
        SaveSlotView saves = new SaveSlotView(GameProgressMode.PARENT, false);
        SceneUtils.replaceRoot(stage, saves, view.getWidth(), view.getHeight());
        stage.setTitle("Mode Parent - Père");
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
    }

    public void onMother() {
        SaveSlotView saves = new SaveSlotView(GameProgressMode.PARENT, true);
        SceneUtils.replaceRoot(stage, saves, view.getWidth(), view.getHeight());
        stage.setTitle("Mode Parent - Mère");
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
    }

    public void onBack() {
        Menu menu = new Menu(stage, false);
        SceneUtils.replaceRoot(stage, menu, view.getWidth(), view.getHeight());
    }
}
