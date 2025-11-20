package labyrinthe.vue;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import labyrinthe.controlleur.GameController;
import labyrinthe.controlleur.GameObserver;
import labyrinthe.controlleur.MazeCanvas;
import labyrinthe.modele.*;

import java.net.URL;

public class MazeView extends BorderPane implements GameObserver {
    private final boolean estLibre;
    private final GameController controller;

    private final Text statusText = new Text("Prêt.");
    private final Label timeLabel = new Label("00:00");
    private final MazeCanvas canvas = new MazeCanvas();
    // Contrôles de bascule retirés : affichage simultané dans GameScreen
    private Timeline uiTimer;
    private Game game;

    public MazeView(GameController controller, boolean estLibre) {
        this.estLibre = estLibre;
        this.controller = controller;
        setPadding(new Insets(10));

        Image bg = new Image(must("/images/fullground.png").toExternalForm(), false);
        ImageView bgView = new ImageView(bg);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(true);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());
        getChildren().add(0, bgView);



        StackPane canvasContainer = new StackPane();
        canvas.setManaged(false);
        canvas.getStyleClass().add("maze-canvas");
        StackPane.setAlignment(canvas, Pos.CENTER);
        canvasContainer.getChildren().add(canvas);


        canvas.setWidth(canvasContainer.getWidth());
        canvas.setHeight(canvasContainer.getHeight());

        canvasContainer.widthProperty().addListener((obs, oldW, newW) -> {
            canvas.setWidth(newW.doubleValue());
        });
        canvasContainer.heightProperty().addListener((obs, oldH, newH) -> {
            canvas.setHeight(newH.doubleValue());
        });

        VBox.setVgrow(canvasContainer, Priority.ALWAYS);
        BorderPane.setAlignment(canvasContainer, Pos.CENTER);
        setCenter(canvasContainer);
        BorderPane.setMargin(canvasContainer, new Insets(10));

        timeLabel.setStyle("-fx-font-size: 32px; -fx-text-fill: #ff4444; -fx-font-weight: bold; -fx-effect: dropshadow(three-pass-box, black, 10, 0, 0, 0);");
        VBox topBox = new VBox(5);
        topBox.setAlignment(Pos.CENTER);
        topBox.setPadding(new Insets(10));
        topBox.getChildren().addAll(timeLabel);
        setTop(topBox);


        HBox bottom = new HBox(20);
        bottom.setAlignment(Pos.CENTER_LEFT);
        bottom.getStyleClass().add("footer");
        bottom.getChildren().addAll(new Label("Temps:"), timeLabel, statusText);
        setBottom(bottom);

        getStylesheets().add(must("/styles/game.css").toExternalForm());

        Image playerSprite = new Image(must("/images/pers1.png").toExternalForm());
        Image exitSprite = new Image(must("/images/bebe.png").toExternalForm());
        Image wall = new Image(must("/images/case.png").toExternalForm());
        Image ground = new Image(must("/images/terre.png").toExternalForm());
        Image mosa = new Image(must("/images/mosa.png").toExternalForm());
        try {
            Image cloud = new Image(must("/images/nuage.png").toExternalForm());
            canvas.setCloudSprite(cloud);
        } catch (Exception e) {
            System.out.println("Image nuage.png manquante !");
        }
        canvas.setSprites(playerSprite, exitSprite);
        canvas.setTextures(wall, ground);

        canvas.setBackgroundTile(mosa);

        canvas.setBackgroundStretch(true);



        labyrinthe.controlleur.MazeViewController mvController = new labyrinthe.controlleur.MazeViewController(this, this.controller);
        setOnKeyPressed(mvController::onKeyPressed);


        javafx.application.Platform.runLater(this::requestFocus);
        if (controller != null) controller.addObserver(this);
    }

    private boolean externalControl = false;

    public void setExternalControl(boolean enabled) { this.externalControl = enabled; }
    public Game getGame() { return game; }

    // Exposed for the view controller
    public boolean isExternalControl() { return externalControl; }

    public void onExternalMove() {
        if (game == null) return;
        canvas.draw(game.getMaze(), game.getPlayer());
        statusText.setText("Position " + game.getPlayer().getPosition());
    }

    public void redraw() {
        if (game != null) canvas.draw(game.getMaze(), game.getPlayer());
    }





    private void startUITimer() {
        if (uiTimer != null) uiTimer.stop();

        uiTimer = new Timeline(new KeyFrame(Duration.seconds(0.1), e -> {
            if (game != null) {
                timeLabel.setText(game.getFormattedTime());

                if (game instanceof MemoryGame mg) {
                    if (mg.isLost()) {
                        statusText.setText("PERDUUUUU ! Trop lent...");
                        // Effet visuel de défaite (écran grisé)
                        canvas.setEffect(new javafx.scene.effect.ColorAdjust(0, -1, -0.5, 0));
                        uiTimer.stop();

                        Stage s = (Stage) getScene().getWindow();
                        PopupOverlay.showInfo(s, "Perdu !", "Le temps est écoulé... Le bébé est perdu.", () -> {
                            AudioPlayer.stop(); // Coupe la musique
                            Menu menu = new Menu(s, false);
                            SceneUtils.replaceRoot(s, menu, getScene().getWidth(), getScene().getHeight());
                        });
                    }
                    else if (mg.isMemorizing()) {
                        if (canvas.getViewMode() != MazeCanvas.ViewMode.GLOBAL) {
                            canvas.setViewMode(MazeCanvas.ViewMode.GLOBAL);
                            canvas.setFogOfWarEnabled(false); // Tout est visible
                            statusText.setText("Mémorisez le chemin !");
                        }
                    } else {
                        if (canvas.getViewMode() != MazeCanvas.ViewMode.LOCAL) {
                            canvas.setViewMode(MazeCanvas.ViewMode.LOCAL);
                            canvas.setFogOfWarEnabled(true); // Brouillard activé
                            statusText.setText("Trouvez la sortie !");
                        }
                    }
                }
            }
        }));
        uiTimer.setCycleCount(Timeline.INDEFINITE);
        uiTimer.play();
    }


    public MazeCanvas getCanvas() { return canvas; }


    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
    // Observer callbacks
    @Override
    public void onGameCreated(Object obj) {
        if (!(obj instanceof Game g)) return;
        this.game = g;
        if (game == null) return;
        canvas.setEffect(null);
        canvas.resetMemory(game.getMaze());
        canvas.setStageStep(game.getStep());

        PlayConfig cfg = SaveSession.getConfig();
        if (cfg != null) {
            if (cfg.stageStep == 5) {
                canvas.setViewMode(MazeCanvas.ViewMode.LOCAL);
                int vr = (cfg.visionRadius != null ? cfg.visionRadius : 3);
                canvas.setVisionRadius(vr);
                canvas.setFogOfWarEnabled(true);
            } else {
                canvas.setViewMode(MazeCanvas.ViewMode.GLOBAL);
            }

            if (cfg.stageStep == 6) {
                canvas.setGlobalMapMode(true);
                Position p = game.getPlayer().getPosition();
                int vr = (cfg.visionRadius != null ? cfg.visionRadius : 2);
                canvas.markVisibleRadius(game.getMaze(), p.getX(), p.getY(), vr);
            } else {
                canvas.setGlobalMapMode(false);
            }
        }

        canvas.draw(game.getMaze(), game.getPlayer());
        statusText.setText("Labyrinthe " + game.getMaze().getWidth() + "x" + game.getMaze().getHeight());
        startUITimer();
        requestFocus();
    }
    @Override
    public void onPlayerMoved(Object obj) {
        if (!(obj instanceof Game g)) return;
        this.game = g;
        if (game == null) return;

        PlayConfig cfg = SaveSession.getConfig();
        if (cfg != null && cfg.stageStep == 6) {
            Position p = game.getPlayer().getPosition();
            int vr = (cfg.visionRadius != null ? cfg.visionRadius : 2);
            canvas.markVisibleRadius(game.getMaze(), p.getX(), p.getY(), vr);
        }

        canvas.draw(game.getMaze(), game.getPlayer());
        statusText.setText("Position " + game.getPlayer().getPosition());
    }
    @Override
    public void onGameWon(Object obj) {
        if (!(obj instanceof Game g)) return;
        this.game = g;

        // Si un LocalMazeView est présent à côté (étape 3/6), laisser la vue locale gérer l'UI de victoire
        javafx.scene.Node container = getParent();
        boolean hasLocalSibling = false;
        if (container instanceof HBox) {
            for (javafx.scene.Node n : ((HBox) container).getChildren()) {
                if (n instanceof LocalMazeView) { hasLocalSibling = true; break; }
            }
        }
        if (hasLocalSibling) return;

        Stage s = (Stage) getScene().getWindow();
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
        PopupOverlay.showInfo(s, "Victoire", msg, () -> {
            if (estLibre) {
                javafx.scene.Node parent = getParent();
                while (parent != null && !(parent instanceof GameScreen)) parent = parent.getParent();
                if (parent instanceof GameScreen) {
                    GameScreen gs = (GameScreen) parent;
                    int[] params = gs.getCurrentMazeParams();
                    if (params != null) controller.generateGame(params[0], params[1], params[2]);
                }
            } else {
                // If difficulty is "endless" or "memory" from endless, record and return to Endless selection
                PlayConfig cfg = SaveSession.getConfig();
                // Vérifier si on vient du endless (difficulté "endless" ou "memory" avec worldIndex 0)
                if (cfg != null && ("endless".equalsIgnoreCase(cfg.difficulty) || 
                    ("memory".equalsIgnoreCase(cfg.difficulty) && cfg.worldIndex == 0))) {
                    labyrinthe.modele.SaveSession.incrementLabyrinthFinished();
                    EndlessSelectView endless = new EndlessSelectView();
                    labyrinthe.modele.SceneUtils.replaceRoot(s, endless, getWidth(), getHeight());
                } else if (cfg != null && "memory".equalsIgnoreCase(cfg.difficulty)) {
                    // Memory depuis le menu : retour au menu
                    Menu menu = new Menu(s, false);
                    labyrinthe.modele.SceneUtils.replaceRoot(s, menu, getWidth(), getHeight());
                } else {
                    labyrinthe.modele.Save active = labyrinthe.modele.SaveSession.get();
                    WorldSelectView w = new WorldSelectView(active != null ? active : new labyrinthe.modele.Save("temp","temp",3));
                    labyrinthe.modele.SceneUtils.replaceRoot(s, w, getWidth(), getHeight());
                }
            }
        });
    }
}
