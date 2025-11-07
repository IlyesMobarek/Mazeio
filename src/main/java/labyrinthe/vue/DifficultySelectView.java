package labyrinthe.vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import labyrinthe.modele.SceneUtils;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import labyrinthe.modele.Save;

import java.net.URL;

public class DifficultySelectView extends BorderPane {

    private final Save save;
    private final int worldIndex;
    private int selected = 0; // 0 E, 1 M, 2 H
    private final HBox row = new HBox(30);
    private final Label hint = new Label("←/→ pour sélectionner, Entrée pour lancer, Échap pour retour");

    public DifficultySelectView(Save save, int worldIndex) {
        this.save = save;
        this.worldIndex = worldIndex;
        setPadding(new Insets(10));

        Image bg = new Image(must("/images/fullground.png").toExternalForm(), false);
        ImageView bgView = new ImageView(bg);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(true);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());
        getChildren().add(0, bgView);

        Image logoImg = new Image(must("/images/logo.png").toExternalForm(), 300, 120, true, true);
        ImageView logoTop = new ImageView(logoImg);
        logoTop.setPreserveRatio(true);
        HBox logoBar = new HBox(logoTop);
        logoBar.setAlignment(Pos.TOP_CENTER);
        logoBar.setPadding(new Insets(20, 20, 0, 20));

        row.setAlignment(Pos.CENTER);
        BorderPane.setMargin(row, new Insets(20));

        VBox top = new VBox(10, logoBar, hint);
        top.setPadding(new Insets(10, 10, 0, 10));
        setTop(top);
        setCenter(row);
        getStylesheets().add(must("/styles/game.css").toExternalForm());

        refresh();

        // wire a thin controller
        setFocusTraversable(true);
        labyrinthe.controlleur.DifficultySelectController controller = new labyrinthe.controlleur.DifficultySelectController(this);
        setOnMouseClicked(e -> controller.onMouseClicked());
        setOnKeyPressed(controller::onKeyPressed);
        final javafx.event.EventHandler<KeyEvent> sceneKeyHandler = controller::onKeyPressed;
        sceneProperty().addListener((obs, oldS, newS) -> {
            if (oldS != null) oldS.removeEventFilter(KeyEvent.KEY_PRESSED, sceneKeyHandler);
            if (newS != null) {
                newS.addEventFilter(KeyEvent.KEY_PRESSED, sceneKeyHandler);
                javafx.application.Platform.runLater(this::requestFocus);
            }
        });
    }

    public void handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE) { backToWorlds(); e.consume(); return; }
        if (e.getCode() == KeyCode.LEFT) { move(-1); e.consume(); return; }
        if (e.getCode() == KeyCode.RIGHT) { move(1); e.consume(); return; }
        if (e.getCode() == KeyCode.ENTER) { startGame(); e.consume(); return; }
    }

    public void refresh() {
        row.getChildren().clear();
        String[] names = {"EASY", "MEDIUM", "HARD"};
        int[] pct = {20, 30, 50};
        for (int i = 0; i < 3; i++) {
            VBox node = new VBox(8);
            node.setAlignment(Pos.CENTER);
            node.getStyleClass().add("difficulty-slot");
            node.setPadding(new Insets(18));
            node.setMaxWidth(260);
            node.setPrefHeight(160);
            Label cursor = new Label(selected == i ? "▼" : " ");
            cursor.setStyle("-fx-font-size: 26px;");
            Label title = new Label(names[i] + " (" + pct[i] + "% MURS)");
            title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
            Save.WorldProgress wp = save.getProgress().get(worldIndex);
            boolean completed = false;
            if (wp != null) {
                String key = i == 0 ? "easy" : i == 1 ? "medium" : "hard";
                completed = wp.difficulties.get(key).completed;
            }
            Label badge = new Label(completed ? names[i] + " ✔" : names[i]);
            if (completed) badge.setStyle("-fx-text-fill: #3ba55d; -fx-font-weight: bold;");
            node.getChildren().addAll(cursor, title, badge);
            row.getChildren().add(node);
        }
    }

    public void move(int dir) {
        selected = Math.max(0, Math.min(2, selected + dir));
        refresh();
    }
    public void startGame() {
        int[] pct = {20, 30, 50};
        String difficulty = selected == 0 ? "easy" : selected == 1 ? "medium" : "hard";
        int walls = pct[selected];
        int size = worldIndex == 1 ? 15 : worldIndex == 2 ? 21 : 25;
        int stageStep = Math.max(1, Math.min(3, worldIndex));

        labyrinthe.modele.PlayConfig cfg = new labyrinthe.modele.PlayConfig(worldIndex, difficulty, size, size, walls, stageStep);
        labyrinthe.modele.SaveSession.setConfig(cfg);

        Stage s = (Stage) getScene().getWindow();
        GameScreen screen = new GameScreen(false);
        // Quand la partie est prête, attacher la vue locale
        // (GameScreen écoute via callback MazeView)
        SceneUtils.replaceRoot(s, screen, getWidth(), getHeight());
    }
    public void backToWorlds() {
        Stage s = (Stage) getScene().getWindow();
        WorldSelectView w = new WorldSelectView(save);
        SceneUtils.replaceRoot(s, w, getWidth(), getHeight());
    }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
}


