package labyrinthe.vue;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import labyrinthe.controlleur.GameController;
import labyrinthe.controlleur.GameObserver;
import labyrinthe.controlleur.MazeCanvas;
import labyrinthe.modele.Game;
import javafx.scene.input.KeyEvent;
import labyrinthe.modele.Save;
import labyrinthe.modele.SaveSession;
import labyrinthe.util.SceneUtils;

import java.net.URL;

public class LocalMazeView extends BorderPane implements GameObserver {

    private final boolean estLibre;
    private final GameController controller;
    private Game game;
    private final MazeCanvas canvas = new MazeCanvas();
    private final Text statusText = new Text("Vue Locale prête.");
    private final Label timeLabel = new Label("00:00");

    private Timeline uiTimer;
    private boolean externalControl = false; // si vrai, clavier géré ailleurs

    public LocalMazeView(GameController controller, boolean estLibre) {
        this.controller = controller;
        this.estLibre = estLibre;

        setPadding(new Insets(10));

        Image bg = new Image(must("/images/fullground.png").toExternalForm(), false);
        ImageView bgView = new ImageView(bg);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(true);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());
        getChildren().add(0, bgView);

        Image logoImg = new Image(must("/images/logo.png").toExternalForm(), 260, 100, true, true);
        ImageView logoTop = new ImageView(logoImg);
        logoTop.setPreserveRatio(true);
        HBox logoBar = new HBox(logoTop);
        logoBar.setAlignment(Pos.TOP_CENTER);
        logoBar.setPadding(new Insets(10, 20, 0, 20));

        Label hint = new Label("Raccourcis: G = Globale, +/- = Zoom, Échap = Menu");
        hint.setStyle("-fx-opacity: 0.85;");

        VBox top = new VBox(10, logoBar, hint);
        top.setPadding(new Insets(10, 10, 0, 10));
        setTop(top);

        StackPane canvasContainer = new StackPane();
        canvas.getStyleClass().add("maze-canvas");
        canvas.setManaged(false);
        canvasContainer.getChildren().add(canvas);
        StackPane.setAlignment(canvas, Pos.CENTER);
        canvas.widthProperty().bind(canvasContainer.widthProperty());
        canvas.heightProperty().bind(canvasContainer.heightProperty());
        VBox.setVgrow(canvasContainer, Priority.ALWAYS);
        BorderPane.setAlignment(canvasContainer, Pos.CENTER);
        setCenter(canvasContainer);
        BorderPane.setMargin(canvasContainer, new Insets(10));

        HBox bottom = new HBox(20);
        bottom.setAlignment(Pos.CENTER_LEFT);
        bottom.getStyleClass().add("footer");
        bottom.getChildren().addAll(new Label("Temps:"), timeLabel, statusText);
        setBottom(bottom);

        getStylesheets().add(must("/styles/game.css").toExternalForm());

        // Sprites / Textures
        Image playerSprite = new Image(must("/images/pers1.png").toExternalForm());
        Image exitSprite = new Image(must("/images/bebe.png").toExternalForm());
        Image wall = new Image(must("/images/case.png").toExternalForm());
        Image ground = new Image(must("/images/terre.png").toExternalForm());
    Image mosa = new Image(must("/images/mosa.png").toExternalForm());
    canvas.setSprites(playerSprite, exitSprite);
    canvas.setTextures(wall, ground);
    // The parent view already paints a full-window background ImageView; avoid
    // setting the canvas background tile as it would duplicate the mosaic.
        canvas.setViewMode(MazeCanvas.ViewMode.LOCAL);
        canvas.setFogOfWarEnabled(true);
        canvas.setVisibilityMode(MazeCanvas.VisibilityMode.RADIUS);
        canvas.setVisionRadius(1); // 1-case radius around the player (3x3 window)
        // memory is set on game creation

        // Keyboard handling with reliable focus: use a thin controller
        setFocusTraversable(true);
        labyrinthe.controlleur.LocalMazeController viewController = new labyrinthe.controlleur.LocalMazeController(this, this.controller);
        setOnMouseClicked(e -> viewController.onMouseClicked());
        final javafx.event.EventHandler<KeyEvent> sceneKeyHandler = viewController::onKeyPressed;
        sceneProperty().addListener((obs, oldS, newS) -> {
            if (oldS != null) oldS.removeEventFilter(KeyEvent.KEY_PRESSED, sceneKeyHandler);
            if (newS != null) {
                newS.addEventFilter(KeyEvent.KEY_PRESSED, sceneKeyHandler);
                javafx.application.Platform.runLater(this::requestFocus);
            }
        });

        controller.addObserver(this);
        requestFocus();
    }

    public void handleKey(KeyEvent e) {
        if (externalControl) return; // clavier désactivé en mode intégré
        if (e.getCode() == KeyCode.ESCAPE) { askBackToMenu(); e.consume(); return; }
        if (e.getCode() == KeyCode.G) { switchToGlobal(); e.consume(); return; }
        boolean moved = false;
        if (e.getCode() == KeyCode.UP) { moved = controller.moveUp(); e.consume(); }
        if (e.getCode() == KeyCode.DOWN) { moved = controller.moveDown(); e.consume(); }
        if (e.getCode() == KeyCode.LEFT) { moved = controller.moveLeft(); e.consume(); }
        if (e.getCode() == KeyCode.RIGHT) { moved = controller.moveRight(); e.consume(); }
        if (moved) {
            // updates via observer
        }
    }

    public void setExternalControl(boolean enabled) { this.externalControl = enabled; }
    public void redraw() { if (game != null) canvas.draw(game.getMaze(), game.getPlayer()); }

    private void startUITimer() {
        if (uiTimer != null) uiTimer.stop();
        uiTimer = new Timeline(new KeyFrame(Duration.seconds(1), e -> timeLabel.setText(game.getFormattedTime())));
        uiTimer.setCycleCount(Timeline.INDEFINITE);
        uiTimer.play();
    }

    public void switchToGlobal() {
        Stage s = (Stage) getScene().getWindow();
        MazeView global = new MazeView(controller, estLibre);
        labyrinthe.util.SceneUtils.replaceRoot(s, global, getWidth(), getHeight());
    }

    public void askBackToMenu() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Retour au menu");
        alert.setHeaderText("Quitter la partie");
        alert.setContentText("Voulez-vous revenir au menu principal ?");
        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                    Stage s = (Stage) getScene().getWindow();
                    Menu menu = new Menu(s, false);
                    labyrinthe.util.SceneUtils.replaceRoot(s, menu, getWidth(), getHeight());
                }
        });
    }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
    // ——— GameObserver ———
    @Override
    public void onGameCreated(Game game) {
        this.game = game;
        if (game == null) return;
        canvas.resetMemory(game.getMaze());
        canvas.setStageStep(game.getStep());
        canvas.draw(game.getMaze(), game.getPlayer());
        startUITimer();
    }

    @Override
    public void onPlayerMoved(Game game) {
        this.game = game;
        if (game != null) {
            canvas.draw(game.getMaze(), game.getPlayer());
            statusText.setText("Position " + game.getPlayer().getPosition());
        }
    }

    @Override
    public void onGameWon(Game game) {
        this.game = game;
        statusText.setText("Sortie atteinte.");
        Alert a = new Alert(Alert.AlertType.INFORMATION, "Sortie atteinte en " + (game != null ? game.getFormattedTime() : ""));
        a.setHeaderText("Victoire");
        a.showAndWait();

        // If this LocalMazeView is inside a GameScreen and we're in free mode,
        // regenerate a new maze via the controller so the GameScreen remains active.
        if (estLibre) {
            javafx.scene.Node parent = getParent();
            while (parent != null && !(parent instanceof GameScreen)) parent = parent.getParent();
            if (parent instanceof GameScreen) {
                GameScreen gs = (GameScreen) parent;
                int[] params = gs.getCurrentMazeParams();
                if (params != null) controller.generateGame(params[0], params[1], params[2]);
                return;
            }
        }

        // Progression mode: go back to world select (the Save was already updated by the controller)
        if (!estLibre) {
            if (getScene() == null || getScene().getWindow() == null) return;
            Stage s = (Stage) getScene().getWindow();
            Save active = SaveSession.get();
            WorldSelectView w = new WorldSelectView(active != null ? active : new Save("temp", "temp", 3));
            SceneUtils.replaceRoot(s, w, getWidth(), getHeight());
            return;
        }

        // Guard against being detached from a scene (notify may fire after view removed).
        if (getScene() == null || getScene().getWindow() == null) return;
        // Fallback: switch to global view (shouldn't happen in progression but keep behavior for safety)
        switchToGlobal();
    }
}


