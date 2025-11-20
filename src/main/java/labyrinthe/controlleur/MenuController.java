package labyrinthe.controlleur;

import javafx.stage.Stage;
import labyrinthe.modele.GameProgressMode;
import labyrinthe.modele.SaveSession;
import labyrinthe.modele.SceneUtils;
import labyrinthe.vue.*;

/**
 * Contrôleur du menu principal. Toutes les actions issues de la vue Menu passent par lui.
 */
public class MenuController {

    private final Stage stage;
    private final Menu view;

    /**
     * @param stage scène principale hébergeant le menu
     * @param view vue Menu déclenchant les événements
     */
    public MenuController(Stage stage, Menu view) {
        this.stage = stage;
        this.view = view;
    }

    /** Lance le mode libre avec le formulaire de génération. */
    public void onLibre() {
        GameScreen screen = new GameScreen(true);
        SceneUtils.replaceRoot(stage, screen, 900, 700);
        stage.setTitle("Mode Libre");
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
    }

    /** Ouvre l'écran des sauvegardes de progression. */
    public void onProgression() {
        SaveSlotView saves = new SaveSlotView();
        SceneUtils.replaceRoot(stage, saves, 900, 700);
        stage.setTitle("Progression");
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
    }

    /** Ouvre l'écran des sauvegardes du mode parent (stockage séparé). */
    public void onParent() {
        ParentModeSelectView select = new ParentModeSelectView(stage);
        SceneUtils.replaceRoot(stage, select, 900, 700);
        stage.setTitle("Mode Parent");
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
    }

    public void onMemory() {
        SaveSession.set(null, -1, new labyrinthe.modele.SaveManager(), GameProgressMode.MEMORY);

        GameScreen screen = new GameScreen(false);

        SceneUtils.replaceRoot(stage, screen, 900, 700);
        stage.setTitle("Mode Mémoire (Memory Game)");
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
    }

    public void onEndless() {
        EndlessSelectView endless = new EndlessSelectView();
        SceneUtils.replaceRoot(stage, endless, 900, 700);
        stage.setTitle("Mode Endless");
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
    }

    /** Ferme l'application. */
    public void onQuit() {
        stage.close();
    }
}
