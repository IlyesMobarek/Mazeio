package labyrinthe.vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import labyrinthe.controlleur.DefaultGameController;
import labyrinthe.modele.PlayConfig;
import labyrinthe.modele.SaveSession;

import java.net.URL;

public class ParentGameScreen extends BorderPane {

    private final DefaultGameController controller;
    private final MazeView globalView;
    private final LocalMazeParentView localView;

    public ParentGameScreen() {
        this(null);
    }

    public ParentGameScreen(PlayConfig forcedConfig) {
        this.controller = new DefaultGameController();
        this.controller.setModeLibre(false);

        setPadding(new Insets(10));

        // --- fond comme les autres vues ---
        Image bg = new Image(must("/images/fullground.png").toExternalForm(), false);
        ImageView bgView = new ImageView(bg);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(true);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());
        getChildren().add(0, bgView);

        getStylesheets().add(must("/styles/game.css").toExternalForm());

        globalView = new MazeView(controller, false);
        globalView.setExternalControl(true);
        // --- petite vue parent locale (enfant / parent) ---
        localView = new LocalMazeParentView(controller);
        localView.setMaxWidth(360);

        // Layout : grande vue + petite vue à droite
        HBox content = new HBox(10);
        content.setAlignment(Pos.CENTER);
        HBox.setHgrow(globalView, Priority.ALWAYS);
        content.getChildren().addAll(globalView, localView);

        setCenter(content);

        // Générer la partie en mode parent
        PlayConfig cfg = forcedConfig != null ? forcedConfig : SaveSession.getConfig();
        if (cfg != null) {
            controller.generateParentGame(cfg);
        } else {
            controller.generateParentGame(15, 15, 30);
        }
    }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
}
