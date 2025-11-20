package labyrinthe.vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import labyrinthe.controlleur.GameController;
import labyrinthe.controlleur.GameObserver;
import labyrinthe.controlleur.MazeCanvas;
import labyrinthe.modele.*;
import javafx.scene.input.KeyEvent;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.net.URL;

public class LocalMazeView extends BorderPane implements GameObserver {

    private final boolean estLibre;
    private final GameController controller;
    private StandardGame game;
    private final MazeCanvas canvas = new MazeCanvas();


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


        VBox top = new VBox(10, logoBar);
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

        getStylesheets().add(must("/styles/game.css").toExternalForm());

        // Sprites / Textures
        Image playerSprite = new Image(must("/images/pers1.png").toExternalForm());
        Image exitSprite = new Image(must("/images/bebe.png").toExternalForm());
        Image wall = new Image(must("/images/case.png").toExternalForm());
        Image ground = new Image(must("/images/terre.png").toExternalForm());
        try {
            Image cloud = new Image(must("/images/nuage.png").toExternalForm());
            canvas.setCloudSprite(cloud);
        } catch (Exception e) {
            System.out.println("Image nuage.png manquante !");
        }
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



    public void switchToGlobal() {
        Stage s = (Stage) getScene().getWindow();
        MazeView global = new MazeView(controller, estLibre);
        SceneUtils.replaceRoot(s, global, getWidth(), getHeight());
    }

    public void askBackToMenu() {
        Stage s = (Stage) getScene().getWindow();
        PopupOverlay.showConfirm(s, "Retour au menu", "Voulez-vous revenir au menu principal ?", () -> {
            Menu menu = new Menu(s, false);
            SceneUtils.replaceRoot(s, menu, getWidth(), getHeight());
        }, () -> {});
    }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
    // ——— GameObserver ———
    @Override
    public void onGameCreated(Object game) {
        if(!(game instanceof StandardGame)) return;
        this.game = (StandardGame) game;
        canvas.resetMemory(this.game.getMaze());
        canvas.setStageStep(this.game.getStep());
        labyrinthe.modele.PlayConfig cfg = labyrinthe.modele.SaveSession.getConfig();
        if (cfg != null && cfg.visionRadius != null) {
            canvas.setVisionRadius(Math.max(1, cfg.visionRadius));
        }
        canvas.draw(this.game.getMaze(), this.game.getPlayer());

    }
    @Override
    public void onPlayerMoved(Object gameObj) {
        if (!(gameObj instanceof StandardGame g)) return;
        this.game = g;
        canvas.draw(g.getMaze(), g.getPlayer());
    }


    @Override
    public void onGameWon(Object game) {
        if(!(game instanceof StandardGame) || game==null) return;
        this.game = (StandardGame) game;

        if (getScene() == null || getScene().getWindow() == null) return;
        Stage s = (Stage) getScene().getWindow();
        String msg;
        if (this.game instanceof MemoryGame) {
            int seconds = this.game.getElapsedSeconds();
            int minutes = seconds / 60;
            int secs = seconds % 60;
            String timeStr = String.format("%02d:%02d", minutes, secs);
            msg = "Bébé retrouvé en " + timeStr;
        } else {
            msg = "Sortie atteinte en " + (this.game != null ? this.game.getFormattedTime() : "");
        }
        PopupOverlay.showInfo(s, "Victoire", msg, () -> {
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

            // Progression mode: go back to world select, unless endless difficulty was used
            if (!estLibre) {
                PlayConfig cfg = SaveSession.getConfig();
                // Vérifier si on vient du endless (difficulté "endless" ou "memory" avec worldIndex 0)
                if (cfg != null && ("endless".equalsIgnoreCase(cfg.difficulty) || 
                    ("memory".equalsIgnoreCase(cfg.difficulty) && cfg.worldIndex == 0))) {
                    SaveSession.incrementLabyrinthFinished();
                    EndlessSelectView endless = new EndlessSelectView();
                    SceneUtils.replaceRoot(s, endless, getWidth(), getHeight());
                    return;
                } else {
                    // Memory depuis le menu : retour au menu
                    if (cfg != null && "memory".equalsIgnoreCase(cfg.difficulty)) {
                        Menu menu = new Menu(s, false);
                        SceneUtils.replaceRoot(s, menu, getWidth(), getHeight());
                        return;
                    }
                    Save active = SaveSession.get();
                    WorldSelectView w = new WorldSelectView(active != null ? active : new Save("temp", "temp", 3));
                    SceneUtils.replaceRoot(s, w, getWidth(), getHeight());
                    return;
                }
            }

            // Fallback: switch to global view
            switchToGlobal();
        });
    }
}


