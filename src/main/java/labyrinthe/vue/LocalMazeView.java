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

/**
 * Petite vue qui montre seulement ce qu'il y a autour du joueur.<br>
 * Elle dessine une fenêtre centrée sur le joueur, avec le brouillard (fog) et la vision.
 */
public class LocalMazeView extends BorderPane {

    /** dit si on est en mode libre (paramètres manuels) */
    private final boolean estLibre;
    /** la partie à afficher (joueur + labyrinthe) */
    private final Game game;
    /** canvas qui dessine les cases autour du joueur */
    private final MazeCanvas canvas = new MazeCanvas();
    /** message d'état (position, victoire, etc.) */
    private final Text statusText = new Text("Vue Locale prête.");
    /** affichage du temps mm:ss */
    private final Label timeLabel = new Label("00:00");

    /** petit timer UI qui met à jour l'horloge chaque seconde */
    private Timeline uiTimer;
    /** si vrai, le clavier est géré ailleurs (ex: par GameScreen) */
    private boolean externalControl = false; // si vrai, clavier géré ailleurs

    /**
     * Crée la vue locale pour une partie donnée.<br>
     * Prépare le fond, le logo, le canvas, les images, le brouillard et le clavier.
     *
     * @param game la partie à afficher
     * @param estLibre {@code true} si on est en mode libre, sinon {@code false}
     */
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
        canvas.setBackgroundTile(mosa);
        canvas.setViewMode(MazeCanvas.ViewMode.LOCAL);
        canvas.setFogOfWarEnabled(true);
        canvas.setVisibilityMode(MazeCanvas.VisibilityMode.RADIUS);
        canvas.setVisionRadius(1); // 1-case radius around the player (3x3 window)
        canvas.resetMemory(game.getMaze());

        // Gestion du clavier avec focus fiable
        setFocusTraversable(true);
        setOnMouseClicked(e -> requestFocus());
        sceneProperty().addListener((obs, oldS, newS) -> {
            if (newS != null) {
                newS.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKey);
                javafx.application.Platform.runLater(this::requestFocus);
            }
        });

        // Dessin initial et démarrage de l'horloge UI
        canvas.draw(game.getMaze(), game.getPlayer());
        startUITimer();
        requestFocus();
    }

    /**
     * Gère les touches de cette vue locale.<br>
     * Échap = demande retour menu, G = bascule vers vue globale, flèches = bouger.
     *
     * @param e événement clavier
     */
    private void handleKey(KeyEvent e) {
        if (externalControl) return; // clavier désactivé en mode intégré
        if (e.getCode() == KeyCode.ESCAPE) { askBackToMenu(); e.consume(); return; }
        if (e.getCode() == KeyCode.G) { switchToGlobal(); e.consume(); return; }
        // Zoom
