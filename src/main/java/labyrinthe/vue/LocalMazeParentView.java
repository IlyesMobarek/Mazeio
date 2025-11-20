package labyrinthe.vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import labyrinthe.controlleur.GameController;
import labyrinthe.controlleur.GameObserver;
import labyrinthe.controlleur.MazeCanvas;
import labyrinthe.modele.GameParent;
import labyrinthe.modele.GameProgressMode;
import labyrinthe.modele.SaveSession;
import labyrinthe.modele.SceneUtils;

import java.net.URL;

public class LocalMazeParentView extends BorderPane implements GameObserver {

    private final GameController controller;
    private GameParent game;
    private final MazeCanvas canvas = new MazeCanvas();

    public LocalMazeParentView(GameController controller) {
        this.controller = controller;

        setPadding(new Insets(10));

        // --- Background ---
        Image bg = new Image(must("/images/fullground.png").toExternalForm(), false);
        ImageView bgView = new ImageView(bg);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(true);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());
        getChildren().add(0, bgView);

        // --- Logo ---
        Image logoImg = new Image(must("/images/logo.png").toExternalForm(), 260, 100, true, true);
        ImageView logoTop = new ImageView(logoImg);
        logoTop.setPreserveRatio(true);
        HBox logoBar = new HBox(logoTop);
        logoBar.setAlignment(Pos.TOP_CENTER);
        logoBar.setPadding(new Insets(10, 20, 0, 20));
        setTop(logoBar);

        // --- Canvas container ---
        StackPane canvasContainer = new StackPane();
        canvas.getStyleClass().add("maze-canvas");
        canvas.setManaged(false);
        canvasContainer.getChildren().add(canvas);
        StackPane.setAlignment(canvas, Pos.CENTER);

        canvas.widthProperty().bind(canvasContainer.widthProperty());
        canvas.heightProperty().bind(canvasContainer.heightProperty());

        VBox.setVgrow(canvasContainer, Priority.ALWAYS);
        setCenter(canvasContainer);
        BorderPane.setMargin(canvasContainer, new Insets(10));

        // --- Footer ---
        HBox bottom = new HBox(20);
        bottom.setAlignment(Pos.CENTER_LEFT);
        bottom.getStyleClass().add("footer");
        bottom.getChildren().add(new Label("Mode Parent"));
        setBottom(bottom);

        getStylesheets().add(must("/styles/game.css").toExternalForm());

        // --- Sprites ---
        Image parentSprite = new Image(must("/images/pers1.png").toExternalForm());
        Image childSprite = new Image(must("/images/bebe.png").toExternalForm());
        Image wall = new Image(must("/images/case.png").toExternalForm());
        Image ground = new Image(must("/images/terre.png").toExternalForm());

        canvas.setSprites(parentSprite, childSprite);
        canvas.setTextures(wall, ground);
        canvas.setViewMode(MazeCanvas.ViewMode.LOCAL);

        // --- Clavier via LocalMazeParentViewController ---
        setFocusTraversable(true);

        labyrinthe.controlleur.LocalMazeParentViewController viewController =
                new labyrinthe.controlleur.LocalMazeParentViewController(this, controller);

        setOnMouseClicked(e -> viewController.onMouseClicked());

        final javafx.event.EventHandler<javafx.scene.input.KeyEvent> sceneKeyHandler =
                viewController::onKeyPressed;

        sceneProperty().addListener((obs, oldS, newS) -> {
            if (oldS != null) {
                oldS.removeEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, sceneKeyHandler);
            }
            if (newS != null) {
                newS.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, sceneKeyHandler);
                javafx.application.Platform.runLater(this::requestFocus);
            }
        });

        controller.addObserver(this);
        requestFocus();

    }

    public void askBackToMenu() {
        Stage s = (Stage) getScene().getWindow();
        PopupOverlay.showConfirm(s, "Retour", "Retour au menu ?", () -> {
            Menu menu = new Menu(s, false);
            SceneUtils.replaceRoot(s, menu, getWidth(), getHeight());
        }, () -> {});
    }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable : " + path);
        return url;
    }


    @Override
    public void onGameCreated(Object gameObj) {
        if (gameObj instanceof GameParent gp) {
            this.game = gp;
            canvas.draw(gp.getMaze(), gp.getPlayer());
        }
    }

    @Override
    public void onPlayerMoved(Object gameObj) {
        if (gameObj instanceof GameParent gp) {
            this.game = gp;
            canvas.draw(gp.getMaze(), gp.getPlayer());
        }
    }

    public void onGameWon(Object gameObj) {
        if (gameObj instanceof GameParent gp) {
            this.game = gp;
            Stage s = (Stage) getScene().getWindow();
            PopupOverlay.showInfo(s, "Victoire", "Le parent a retrouvé l'enfant !", () -> {
                if (SaveSession.get() != null && SaveSession.getProgressMode() == GameProgressMode.PARENT) {
                    WorldSelectView w = new WorldSelectView(
                            SaveSession.get(),
                            GameProgressMode.PARENT,
                            SaveSession.getManager(),
                            SaveSession.isParentMotherMode()
                    );
                    SceneUtils.replaceRoot(s, w, getWidth(), getHeight());
                } else {
                    Menu menu = new Menu(s, false);
                    SceneUtils.replaceRoot(s, menu, getWidth(), getHeight());
                }
            });
        }
    }
}
