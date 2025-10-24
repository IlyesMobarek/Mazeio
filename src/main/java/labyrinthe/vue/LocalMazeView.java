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
import labyrinthe.controlleur.MazeCanvas;
import labyrinthe.modele.Game;
import javafx.scene.input.KeyEvent;

import java.net.URL;

public class LocalMazeView extends BorderPane {

    private final boolean estLibre;
    private final Game game;
    private final MazeCanvas canvas = new MazeCanvas();
    private final Text statusText = new Text("Vue Locale prête.");
    private final Label timeLabel = new Label("00:00");

    private Timeline uiTimer;
    private boolean externalControl = false; // si vrai, clavier géré ailleurs

    public LocalMazeView(Game game, boolean estLibre) {
        this.game = game;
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
        canvas.setBackgroundTile(mosa);
        canvas.setViewMode(MazeCanvas.ViewMode.LOCAL);
        canvas.setFogOfWarEnabled(true);
        canvas.setVisibilityMode(MazeCanvas.VisibilityMode.RADIUS);
        canvas.setVisionRadius(1); // 1-case radius around the player (3x3 window)
        canvas.resetMemory(game.getMaze());

        // Keyboard handling with reliable focus
        setFocusTraversable(true);
        setOnMouseClicked(e -> requestFocus());
        sceneProperty().addListener((obs, oldS, newS) -> {
            if (newS != null) {
                newS.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKey);
                javafx.application.Platform.runLater(this::requestFocus);
            }
        });

        // Fullscreen when attached
        sceneProperty().addListener((obs, oldS, newS) -> {
            if (newS != null && newS.getWindow() instanceof Stage s) {
                s.setFullScreen(true);
                s.setFullScreenExitHint("");
            }
        });

        widthProperty().addListener((o, a, b) -> requestLayout());
        heightProperty().addListener((o, a, b) -> requestLayout());

        // Initialize drawing and timers
        canvas.draw(game.getMaze(), game.getPlayer());
        startUITimer();
        requestFocus();
    }

    private void handleKey(KeyEvent e) {
        if (externalControl) return; // clavier désactivé en mode intégré
        if (e.getCode() == KeyCode.ESCAPE) { askBackToMenu(); e.consume(); return; }
        if (e.getCode() == KeyCode.G) { switchToGlobal(); e.consume(); return; }
        if (e.getCode() == KeyCode.ADD || e.getCode() == KeyCode.EQUALS) { canvas.adjustLocalZoom(0.1); canvas.redraw(); e.consume(); return; }
        if (e.getCode() == KeyCode.SUBTRACT || e.getCode() == KeyCode.MINUS) { canvas.adjustLocalZoom(-0.1); canvas.redraw(); e.consume(); return; }
        boolean moved = false;
        if (e.getCode() == KeyCode.UP) { moved = game.getPlayer().move(0, -1, game.getMaze()); e.consume(); }
        if (e.getCode() == KeyCode.DOWN) { moved = game.getPlayer().move(0, 1, game.getMaze()); e.consume(); }
        if (e.getCode() == KeyCode.LEFT) { moved = game.getPlayer().move(-1, 0, game.getMaze()); e.consume(); }
        if (e.getCode() == KeyCode.RIGHT) { moved = game.getPlayer().move(1, 0, game.getMaze()); e.consume(); }
        if (moved) {
            canvas.draw(game.getMaze(), game.getPlayer());
            statusText.setText("Position " + game.getPlayer().getPosition());
            if (game.getPlayer().getPosition().equals(game.getMaze().getExit())) {
                game.stopTimer();
                statusText.setText("Sortie atteinte.");
                Alert a = new Alert(Alert.AlertType.INFORMATION, "Sortie atteinte en " + game.getFormattedTime());
                a.setHeaderText("Victoire");
                a.showAndWait();
                switchToGlobal();
            }
        }
    }

    public void setExternalControl(boolean enabled) { this.externalControl = enabled; }
    public void redraw() { canvas.draw(game.getMaze(), game.getPlayer()); }

    private void startUITimer() {
        if (uiTimer != null) uiTimer.stop();
        uiTimer = new Timeline(new KeyFrame(Duration.seconds(1), e -> timeLabel.setText(game.getFormattedTime())));
        uiTimer.setCycleCount(Timeline.INDEFINITE);
        uiTimer.play();
    }

    private void switchToGlobal() {
        Stage s = (Stage) getScene().getWindow();
        MazeView global = new MazeView(estLibre);
        Scene sc = new Scene(global, getWidth(), getHeight());
        s.setScene(sc);
        s.setFullScreen(true);
        s.setFullScreenExitHint("");
    }

    private void askBackToMenu() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Retour au menu");
        alert.setHeaderText("Quitter la partie");
        alert.setContentText("Voulez-vous revenir au menu principal ?");
        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                Stage s = (Stage) getScene().getWindow();
                Menu menu = new Menu(s);
                Scene menuScene = new Scene(menu, getWidth(), getHeight());
                s.setScene(menuScene);
                s.setFullScreen(true);
                s.setFullScreenExitHint("");
            }
        });
    }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
}


