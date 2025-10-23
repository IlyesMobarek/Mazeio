package labyrinthe.vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import labyrinthe.controlleur.DefaultGameController;
import labyrinthe.controlleur.GameController;
import labyrinthe.modele.Game;

/**
 * Affiche deux vues : globale (grande) et locale (petite) côte à côte.
 */
public class GameScreen extends BorderPane {
    private final boolean estLibre;
    private final GameController controller = new DefaultGameController();
    private final MazeView globalView;
    private LocalMazeView localView;

    public GameScreen(boolean estLibre) {
        this.estLibre = estLibre;

        setPadding(new Insets(10));

        // Vue globale (principale)
        globalView = new MazeView(estLibre);
        globalView.setExternalControl(true);

        // Conteneur principal : global à gauche, local à droite
        HBox content = new HBox(10);
        content.setAlignment(Pos.CENTER);
        HBox.setHgrow(globalView, Priority.ALWAYS);
        content.getChildren().add(globalView);

        // Local sera instanciée après génération
        setCenter(content);

        // Callback après que le centre soit en place
        globalView.setOnGameCreated(this::attachGame);

        // Clavier (redirigé vers le contrôleur)
        setOnKeyPressed(this::onKey);
        sceneProperty().addListener((o, a, b) -> {
            if (b != null) {
                b.addEventFilter(KeyEvent.KEY_PRESSED, this::onKey);
                javafx.application.Platform.runLater(this::requestFocus);
            }
        });
    }

    // Doit être appelée une fois la partie prête dans MazeView
    public void attachGame(Game game) {
        controller.setGame(game);
        if (localView == null) {
            localView = new LocalMazeView(game, estLibre);
            localView.setMaxWidth(360);
            localView.setExternalControl(true);
            Node center = getCenter();
            if (!(center instanceof HBox)) {
                HBox newContent = new HBox(10);
                newContent.setAlignment(Pos.CENTER);
                HBox.setHgrow(globalView, Priority.ALWAYS);
                newContent.getChildren().add(globalView);
                setCenter(newContent);
                center = newContent;
            }
            HBox box = (HBox) center;
            if (box.getChildren().size() > 1) box.getChildren().set(1, localView);
            else box.getChildren().add(localView);
        }
    }

    private void onKey(KeyEvent e) {
        boolean moved = false;
        if (controller.getGame() != null) {
            if (e.getCode() == KeyCode.UP) { moved = controller.moveUp(); e.consume(); }
            if (e.getCode() == KeyCode.DOWN) { moved = controller.moveDown(); e.consume(); }
            if (e.getCode() == KeyCode.LEFT) { moved = controller.moveLeft(); e.consume(); }
            if (e.getCode() == KeyCode.RIGHT) { moved = controller.moveRight(); e.consume(); }
            if (moved) {
                // Redessiner les deux vues à partir du même Game
                globalView.onExternalMove();
                if (localView != null) localView.redraw();
            }
        }
    }
}


