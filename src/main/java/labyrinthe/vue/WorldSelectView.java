package labyrinthe.vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import labyrinthe.modele.GameProgressMode;
import labyrinthe.modele.PlayConfig;
import labyrinthe.modele.SceneUtils;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import labyrinthe.modele.Save;
import labyrinthe.modele.SaveManager;

import java.net.URL;

public class WorldSelectView extends BorderPane {

    private final Save save;
    private final GameProgressMode mode;
    private final SaveManager saveManager;
    private final boolean motherMode;
    private int selectedWorld = 1; // 1..N
    private final HBox row = new HBox(20);
    private final Label hint = new Label("←/→ pour sélectionner un monde, Entrée pour confirmer, Échap pour retour");
    private final labyrinthe.controlleur.WorldSelectController controller;

    public WorldSelectView(Save save) {
        this(save, GameProgressMode.PROGRESSION, new labyrinthe.modele.SaveManager(), false);
    }

    public WorldSelectView(Save save, GameProgressMode mode, SaveManager manager) {
        this(save, mode, manager, false);
    }

    public WorldSelectView(Save save, GameProgressMode mode, SaveManager manager, boolean motherMode) {
        this.save = save;
        this.mode = mode == null ? GameProgressMode.PROGRESSION : mode;
        this.saveManager = manager == null ? new labyrinthe.modele.SaveManager() : manager;
        this.motherMode = motherMode;
        // s'assurer que la sauvegarde a 6 mondes apres le jalon 2
        try {
            save.ensureWorldCount(this.saveManager.getWorldCount());
        } catch (Exception ignored) {}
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

        hint.setStyle("-fx-opacity: 0.85;");
        VBox top = new VBox(10, logoBar, hint);
        top.setPadding(new Insets(10, 10, 0, 10));
        setTop(top);

        setCenter(row);
        getStylesheets().add(must("/styles/game.css").toExternalForm());

        refresh();

        // wire a controller to handle input
        setFocusTraversable(true);
        this.controller = new labyrinthe.controlleur.WorldSelectController(this);
        setOnMouseClicked(e -> this.controller.onMouseClicked());
        setOnKeyPressed(this.controller::onKeyPressed);
        final javafx.event.EventHandler<KeyEvent> sceneKeyHandler = this.controller::onKeyPressed;
        sceneProperty().addListener((obs, oldS, newS) -> {
            if (oldS != null) oldS.removeEventFilter(KeyEvent.KEY_PRESSED, sceneKeyHandler);
            if (newS != null) {
                newS.addEventFilter(KeyEvent.KEY_PRESSED, sceneKeyHandler);
                javafx.application.Platform.runLater(this::requestFocus);
            }
        });
    }

    public void handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE) { backToSaves(); e.consume(); return; }
        if (e.getCode() == KeyCode.LEFT) { move(-1); e.consume(); return; }
        if (e.getCode() == KeyCode.RIGHT) { move(1); e.consume(); return; }
        if (e.getCode() == KeyCode.ENTER) { confirm(); e.consume(); return; }
    }
    public void refresh() {
        row.getChildren().clear();
        int maxWorld = save.getProgress().size();
        if (mode == GameProgressMode.PARENT) {
            maxWorld = Math.min(3, maxWorld);
        }
        for (int i = 1; i <= maxWorld; i++) {
            final int idx = i;
            Save.WorldProgress wp = save.getProgress().get(i);
            boolean unlocked = wp != null && wp.unlocked;
            if (motherMode && mode == GameProgressMode.PARENT) {
                unlocked = true;
            }
            VBox node = new VBox(10);
            node.setAlignment(Pos.CENTER);
            node.getStyleClass().add("world-slot");
            node.setPadding(new Insets(18));
            node.setMaxWidth(360);
            node.setPrefHeight(220);

            Label cursor = new Label(selectedWorld == i ? "▼" : " ");
            cursor.setStyle("-fx-font-size: 26px;");
            Label title = new Label(("Monde " + i).toUpperCase());
            title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
            ImageView icon = new ImageView(new Image(must("/images/fulllogo.png").toExternalForm(), 80, 80, true, true));
            icon.setPreserveRatio(true);
            HBox badges = new HBox(6);
            badges.setAlignment(Pos.CENTER);
            if (mode == GameProgressMode.PARENT) {
                if (motherMode) {
                    badges.getChildren().add(motherBadge(i));
                } else {
                    badges.getChildren().addAll(
                            parentBadge(i, "EASY"),
                            parentBadge(i, "MEDIUM"),
                            parentBadge(i, "HARD")
                    );
                }
            } else {
                badges.getChildren().addAll(
                        styledBadge("EASY", wp != null && wp.difficulties.get("easy").completed),
                        styledBadge("MEDIUM", wp != null && wp.difficulties.get("medium").completed),
                        styledBadge("HARD", wp != null && wp.difficulties.get("hard").completed)
                );
            }
            badges.setAlignment(Pos.CENTER);
            if (!unlocked) {
                node.setOpacity(0.4);
                title.setText(title.getText() + " 🔒");
            }
            node.getChildren().addAll(cursor, title, icon, badges);
            node.setOnMouseClicked(ev -> { controller.onSelectWorld(idx); });
            row.getChildren().add(node);
        }
    }

    private Label styledBadge(String name, boolean completed) {
        Label l = new Label(name);
        l.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;" + (completed ? "-fx-text-fill: #3ba55d;" : "-fx-text-fill: white;"));
        return l;
    }
    private VBox parentBadge(int worldIndex, String name) {
        Label title = new Label(name);
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label time = new Label(parentTimeText(worldIndex, name));
        time.setStyle("-fx-font-size: 14px;");
        time.setWrapText(true);
        VBox box = new VBox(4, title, time);
        box.setAlignment(Pos.CENTER);
        return box;
    }
    private String parentTimeText(int worldIndex, String difficultyName) {
        if (save == null) return "—";
        String key = difficultyName.toLowerCase();
        Integer best = save.getParentBestTime(worldIndex, key);
        if (best == null) return "—";
        int minutes = best / 60;
        int seconds = best % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    private VBox motherBadge(int worldIndex) {
        Label title = new Label("BÉBÉS SAUVÉS");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        int rescued = (save == null) ? 0 : save.getMotherRescues(worldIndex);
        Label counter = new Label(Integer.toString(rescued));
        counter.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #ffd966;");
        VBox box = new VBox(6, title, counter);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    public void move(int dir) {
        int maxWorld = save.getProgress().size();
        selectedWorld = Math.max(1, Math.min(maxWorld, selectedWorld + dir));
        refresh();
    }
    public void confirm() {
        Save.WorldProgress wp = save.getProgress().get(selectedWorld);
        if (!motherMode) {
            if (wp == null || !wp.unlocked) {
                Stage s = (Stage) getScene().getWindow();
                PopupOverlay.showInfo(s, "Monde verrouillé", "Terminez un niveau du monde précédent pour débloquer.", () -> {});
                return;
            }
        }
        if (mode == GameProgressMode.PARENT && motherMode) {
            PlayConfig cfg = DifficultySelectView.createConfigFor(selectedWorld, 1);
            labyrinthe.modele.SaveSession.setConfig(cfg);
            Stage s = (Stage) getScene().getWindow();
            ParentGameScreen screen = new ParentGameScreen();
            SceneUtils.replaceRoot(s, screen, getWidth(), getHeight());
            return;
        }
        Stage s = (Stage) getScene().getWindow();
        DifficultySelectView d = new DifficultySelectView(save, selectedWorld, mode, saveManager);
        SceneUtils.replaceRoot(s, d, getWidth(), getHeight());
    }
    public void backToSaves() {
        Stage s = (Stage) getScene().getWindow();
        SaveSlotView v = new SaveSlotView(mode, motherMode);
        SceneUtils.replaceRoot(s, v, getWidth(), getHeight());
    }

    // Called by controller
    public void setSelectedWorld(int idx) { this.selectedWorld = idx; refresh(); }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
}
