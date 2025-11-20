package labyrinthe.vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import labyrinthe.modele.GameProgressMode;
import labyrinthe.modele.SceneUtils;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import labyrinthe.modele.Save;
import labyrinthe.modele.SaveManager;
import labyrinthe.modele.PlayConfig;
import labyrinthe.modele.PlayConfigPresets;

import java.net.URL;

public class DifficultySelectView extends BorderPane {

    // Utilisé par WorldSelectView pour construire rapidement une PlayConfig parent/mère
    public static PlayConfig createConfigFor(int worldIndex, int difficultyIndex) {
        int idx = Math.max(0, Math.min(2, difficultyIndex));
        String difficulty = (idx == 0 ? "easy" : idx == 1 ? "medium" : "hard");
        return PlayConfigPresets.forWorld(worldIndex, difficulty);
    }

    private final Save save;
    private final GameProgressMode mode;
    private final SaveManager saveManager;
    private final int worldIndex;
    private int selected = 0; // 0 E, 1 M, 2 H
    private final HBox row = new HBox(30);
    private final Label hint = new Label("←/→ pour sélectionner, Entrée pour lancer, Échap pour retour");

    public DifficultySelectView(Save save, int worldIndex) {
        this(save, worldIndex, GameProgressMode.PROGRESSION, new labyrinthe.modele.SaveManager());
    }

    public DifficultySelectView(Save save, int worldIndex, GameProgressMode mode, SaveManager manager) {
        this.save = save;
        this.worldIndex = worldIndex;
        this.mode = mode == null ? GameProgressMode.PROGRESSION : mode;
        this.saveManager = manager == null ? new labyrinthe.modele.SaveManager() : manager;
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
        String difficulty = selected == 0 ? "easy" : selected == 1 ? "medium" : "hard";
        int stageStep = Math.max(1, Math.min(6, worldIndex));

        labyrinthe.modele.PlayConfig cfg;
        if (worldIndex <= 3) {
            int[] pct = {20, 30, 50};
            int walls = pct[selected];
            int size = worldIndex == 1 ? 15 : worldIndex == 2 ? 21 : 25;
            cfg = new labyrinthe.modele.PlayConfig(worldIndex, difficulty, size, size, walls, stageStep);
        } else if (worldIndex == 4) {
            // monde 4 : Perfect, plus grand et plus difficile dès EASY+ vue globale complète
            int[] w4 = {21, 27, 33};
            int[] h4 = {15, 19, 23};
            int w = w4[selected], h = h4[selected];
            int[] dist4 = {18, 32, 48};
            int minDist = dist4[selected];
            cfg = new labyrinthe.modele.PlayConfig(
                    worldIndex, difficulty, w, h,
                    labyrinthe.modele.PlayConfig.MazeType.PERFECT, null, minDist,
                    4, null
            );
        } else if (worldIndex == 5) {
            //monde 5 (etape 5 : parfait, vue globale avec vision limitée (fenêtre locale))
            int w = 25, h = 17;
            int minDist = selected == 0 ? 16 : selected == 1 ? 24 : 32;
            int vision = selected == 0 ? 5 : selected == 1 ? 3 : 2;
            cfg = new labyrinthe.modele.PlayConfig(
                    worldIndex, difficulty, w, h,
                    labyrinthe.modele.PlayConfig.MazeType.PERFECT, null, minDist,
                    5, vision
            );
        } else {
            //monde 6 (etape 6 : parfait, vue locale + carte globale progressive (murs/exit masqués, dévoilement au fil de l'exploration))
            int w = 21, h = 15;
            int minDist = selected == 0 ? 18 : selected == 1 ? 28 : 36;
            int vision = selected == 0 ? 3 : selected == 1 ? 2 : 1;
            cfg = new labyrinthe.modele.PlayConfig(
                    worldIndex, difficulty, w, h,
                    labyrinthe.modele.PlayConfig.MazeType.PERFECT, null, minDist,
                    6, vision
            );
        }

        labyrinthe.modele.SaveSession.setConfig(cfg);

        Stage s = (Stage) getScene().getWindow();
        if (mode == GameProgressMode.PARENT) {
            ParentGameScreen screen = new ParentGameScreen();
            SceneUtils.replaceRoot(s, screen, getWidth(), getHeight());
        } else {
            GameScreen screen = new GameScreen(false);
            SceneUtils.replaceRoot(s, screen, getWidth(), getHeight());
        }
    }
    public void backToWorlds() {
        Stage s = (Stage) getScene().getWindow();
        WorldSelectView w = new WorldSelectView(save, mode, saveManager);
        SceneUtils.replaceRoot(s, w, getWidth(), getHeight());
    }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
}

