package labyrinthe.vue;

import javafx.stage.Stage;
import labyrinthe.modele.*;

/**
 * Code qui gère la navigation entre les différentes vues. (pour éviter d'avoir à dupliquer le code)
 */
public final class NavigationUtils {
    private NavigationUtils() {}

    public static void showVictory(Stage stage, boolean estLibre, PlayConfig cfg, Game game, Runnable onFreeRegenerateOrSwitch) {
        String msg;
        if (game instanceof MemoryGame) {
            int seconds = game.getElapsedSeconds();
            int minutes = seconds / 60;
            int secs = seconds % 60;
            String timeStr = String.format("%02d:%02d", minutes, secs);
            msg = "Bébé retrouvé en " + timeStr;
        } else {
            msg = "Sortie atteinte en " + (game != null ? game.getFormattedTime() : "");
        }

        PopupOverlay.showInfo(stage, "Victoire", msg, () -> {
            if (estLibre) {
                if (onFreeRegenerateOrSwitch != null) onFreeRegenerateOrSwitch.run();
                return;
            }
            // Progression / other modes
            if (cfg != null && ("endless".equalsIgnoreCase(cfg.difficulty) ||
                    ("memory".equalsIgnoreCase(cfg.difficulty) && cfg.worldIndex == 0))) {
                SaveSession.incrementLabyrinthFinished();
                EndlessSelectView endless = new EndlessSelectView();
                SceneUtils.replaceRoot(stage, endless, stage.getScene().getWidth(), stage.getScene().getHeight());
                return;
            } else if (cfg != null && "memory".equalsIgnoreCase(cfg.difficulty)) {
                Menu menu = new Menu(stage, false);
                SceneUtils.replaceRoot(stage, menu, stage.getScene().getWidth(), stage.getScene().getHeight());
                return;
            } else {
                Save active = SaveSession.get();
                WorldSelectView w = new WorldSelectView(active != null ? active : new Save("temp", "temp", 3));
                SceneUtils.replaceRoot(stage, w, stage.getScene().getWidth(), stage.getScene().getHeight());
            }
        });
    }
}


