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
import javafx.scene.Node;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import labyrinthe.controlleur.GameController;
import labyrinthe.controlleur.GameObserver;
import labyrinthe.controlleur.MazeCanvas;
import labyrinthe.modele.Game;

import java.net.URL;

public class MazeView extends BorderPane implements GameObserver {
    private final boolean estLibre;
    private final GameController controller;
    
    private final Text statusText = new Text("Prêt.");
    private final Label timeLabel = new Label("00:00");
    private final MazeCanvas canvas = new MazeCanvas();
    // Contrôles de bascule retirés : affichage simultané dans GameScreen
    private Game game;
    private Timeline uiTimer;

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
        canvas.setSprites(playerSprite, exitSprite);
        canvas.setTextures(wall, ground);
    // restore mosaic background for the global MazeView only (LocalMazeView avoids this to prevent duplication)
    canvas.setBackgroundTile(mosa);
    // draw the mosaic as a single stretched background so it fills the canvas
    canvas.setBackgroundStretch(true);


        // wire a thin controller to handle key events
        labyrinthe.controlleur.MazeViewController mvController = new labyrinthe.controlleur.MazeViewController(this, this.controller);
        setOnKeyPressed(mvController::onKeyPressed);

        // (stabilité Linux) pas de forçage plein écran ici, ni de relayout sur changement taille

        // generation is driven by GameScreen via controller

        javafx.application.Platform.runLater(this::requestFocus);
        if (controller != null) controller.addObserver(this);
    }

    private boolean externalControl = false; // si true, les flèches sont gérées ailleurs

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

    // generation handled by controller

    

    private void startUITimer() {
        if (uiTimer != null) uiTimer.stop();
        uiTimer = new Timeline(new KeyFrame(Duration.seconds(1), e ->
                timeLabel.setText(game.getFormattedTime())));
        uiTimer.setCycleCount(Timeline.INDEFINITE);
        uiTimer.play();
    }


    public MazeCanvas getCanvas() { return canvas; }

    private int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
    // Observer callbacks
    public void onGameCreated(Game game) {
        this.game = game;
        if (game == null) return;
        canvas.resetMemory(game.getMaze());
        canvas.setStageStep(game.getStep());
        canvas.draw(game.getMaze(), game.getPlayer());
        statusText.setText("Labyrinthe " + game.getMaze().getWidth() + "x" + game.getMaze().getHeight());
        startUITimer();
        requestFocus();
    }

    public void onPlayerMoved(Game game) {
        if (game == null) return;
        this.game = game;
        canvas.draw(game.getMaze(), game.getPlayer());
        statusText.setText("Position " + game.getPlayer().getPosition());
    }

    public void onGameWon(Game game) {
        this.game = game;
        this.game = game;
        // If this MazeView is embedded inside a GameScreen that also displays a LocalMazeView,
        // let the local view show the victory dialog and handle navigation to avoid duplicate alerts.
        javafx.scene.Node parent = getParent();
        while (parent != null && !(parent instanceof GameScreen)) parent = parent.getParent();
        boolean insideGameScreen = parent instanceof GameScreen;
        if (insideGameScreen) {
            // Do nothing here; LocalMazeView will handle the win UI.
            return;
        }

        Alert a = new Alert(Alert.AlertType.INFORMATION, "Sortie atteinte en " + (game != null ? game.getFormattedTime() : ""));
        a.setHeaderText("Victoire");
        a.showAndWait();

        if (estLibre) {
            if (parent instanceof GameScreen) {
                GameScreen gs = (GameScreen) parent;
                int[] params = gs.getCurrentMazeParams();
                if (params != null) controller.generateGame(params[0], params[1], params[2]);
            }
        } else {
            Stage s = (Stage) getScene().getWindow();
            labyrinthe.modele.Save active = labyrinthe.modele.SaveSession.get();
            WorldSelectView w = new WorldSelectView(active != null ? active : new labyrinthe.modele.Save("temp","temp",3));
            labyrinthe.util.SceneUtils.replaceRoot(s, w, getWidth(), getHeight());
        }
    }
}
