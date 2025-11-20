package labyrinthe.vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.text.Text;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import labyrinthe.modele.PlayConfig;
import labyrinthe.modele.PlayConfig.MazeType;
import labyrinthe.modele.SaveSession;
import labyrinthe.modele.SceneUtils;

import java.net.URL;
import java.util.Random;

/**
 * EndlessSelectView displays three randomly generated labyrinth configurations.
 * The user can select one with ←/→ and press Enter to start. ESC goes back to the menu.
 */
public class EndlessSelectView extends BorderPane {

    private final Random rng = new Random();
    private final PlayConfig[] options = new PlayConfig[3];
    private int selected = 0;
    private final HBox row = new HBox(30);
    private final Label hint = new Label();
    private final Text scoreLbl = new Text();

    public EndlessSelectView() {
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
        row.setSpacing(16);
        BorderPane.setMargin(row, new Insets(12));

        VBox top = new VBox(10, logoBar, hint);
        top.setPadding(new Insets(10, 10, 0, 10));
        setTop(top);
        
        scoreLbl.getStyleClass().add("title");
        
        VBox centerBox = new VBox(10, scoreLbl, row);
        centerBox.setAlignment(Pos.CENTER);
        setCenter(centerBox);
        getStylesheets().add(must("/styles/game.css").toExternalForm());
        // Use the same title styles as the main menu for the score label
        getStylesheets().add(must("/styles/menu.css").toExternalForm());

        // build three preset/randomized configs and render
        regenerateOptions();
        updateHint();
        updateScore();
        refresh();

        // controller wiring
        setFocusTraversable(true);
        labyrinthe.controlleur.EndlessSelectController controller = new labyrinthe.controlleur.EndlessSelectController(this);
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

    private void regenerateOptions() {
        
        int[] modes = new int[]{0,1,2,3};

        for (int i = modes.length - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int tmp = modes[i]; modes[i] = modes[j]; modes[j] = tmp;
        }
        for (int i = 0; i < 3; i++) {
            options[i] = randomConfigForStage(modes[i]);
        }
        selected = 0;
    }


    private PlayConfig randomConfigForStage(int stage) {
        // Independent random values per parameter
        int w = randBetween(15, 60);
        int h = randBetween(10, 50);
        boolean choosePerfect = rng.nextBoolean();

        Integer vision = null;
        if (stage == 2 || stage == 3) {
            vision = randBetween(1, 4);
        }

        if (choosePerfect) {
            int minDist = randBetween(8, 48);
            return new PlayConfig(0, "endless", w, h, MazeType.PERFECT, null, minDist, stage+3, vision);
        } else {
            int walls = randBetween(10, 60);
            return new PlayConfig(0, "endless", w, h, walls, stage+3);
        }
    }

    private void updateHint() {
        hint.setText("←/→ pour sélectionner, Entrée pour lancer, R pour recharger, Échap pour menu");
    }
    private void updateScore() {
        int count = labyrinthe.modele.SaveSession.getLabyrinthFinished();
        scoreLbl.setText("Terminés: " + count);
        
    }

    private int randBetween(int minInclusive, int maxInclusive) {
        if (minInclusive > maxInclusive) {
            int temp = minInclusive;
            minInclusive = maxInclusive;
            maxInclusive = temp;
        }
        return minInclusive + rng.nextInt((maxInclusive - minInclusive) + 1);
    }

    public void handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE) { backToMenu(); e.consume(); return; }
        if (e.getCode() == KeyCode.LEFT) { move(-1); e.consume(); return; }
        if (e.getCode() == KeyCode.RIGHT) { move(1); e.consume(); return; }
        if (e.getCode() == KeyCode.ENTER) { startGame(); e.consume(); return; }
        if (e.getCode() == KeyCode.R) { regenerateOptions(); updateHint(); updateScore(); refresh(); e.consume(); return; }
    }

    public void move(int dir) {
        selected = Math.max(0, Math.min(2, selected + dir));
        refresh();
    }

    public void refresh() {
        row.getChildren().clear();
        for (int i = 0; i < 3; i++) {
            row.getChildren().add(createOptionNode(options[i], selected == i));
        }
    }

    private VBox createOptionNode(PlayConfig cfg, boolean isSelected) {
        VBox node = new VBox(8);
        node.setAlignment(Pos.CENTER);
        node.getStyleClass().add("difficulty-slot");
        node.setPadding(new Insets(18));
        node.setMaxWidth(300);   // large like the first version
        node.setPrefHeight(750); // large height

        Label cursor = new Label(isSelected ? "▼" : " ");
        cursor.setStyle("-fx-font-size: 26px;");

        String modeLabel;
        if (cfg.stageStep == 6) modeLabel = "Vue gérérale avec brouillard";
        else if (cfg.stageStep == 5) modeLabel = "Vue local";
        else if (cfg.stageStep == 4) modeLabel = "Vue global";
        else modeLabel = "Vue générale";

        StringBuilder sb = new StringBuilder();
        sb.append(modeLabel).append("\n");
        sb.append("Taille: ").append(cfg.width).append("x").append(cfg.height).append("\n");
        if (cfg.mazeType == MazeType.PERFECT) {
            sb.append("Distance: ").append(cfg.minDistance == null ? "?" : cfg.minDistance).append("\n");
        } else {
            sb.append("Murs: ").append(cfg.wallPercent).append("%").append("\n");
        }
        if ((cfg.stageStep == 5 || cfg.stageStep == 6) && cfg.visionRadius != null) {
            sb.append("Vision: ").append(cfg.visionRadius).append("\n");
        }
        String title = sb.toString().trim();

        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        titleLbl.setWrapText(true);
        titleLbl.setMaxWidth(280);

        Label subtitle = new Label("R: recharger");
        subtitle.setStyle("-fx-font-size: 11px;");

        node.getChildren().addAll(cursor, titleLbl, subtitle);
        return node;
    }

    public void startGame() {
        PlayConfig chosen = options[selected];
        SaveSession.setConfig(chosen);
        Stage s = (Stage) getScene().getWindow();
        GameScreen screen = new GameScreen(false);
        SceneUtils.replaceRoot(s, screen, getWidth(), getHeight());
    }

    public void backToMenu() {
        Stage s = (Stage) getScene().getWindow();
        Menu menu = new Menu(s, false);
        SceneUtils.replaceRoot(s, menu, getWidth(), getHeight());
    }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
}


