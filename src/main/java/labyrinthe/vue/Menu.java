package labyrinthe.vue;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;

public class Menu extends StackPane {

    public Menu(Stage stage) {
        this(stage, false);
    }

    /**
     * @param stage owning stage
     * @param showLoading if true, display the loading overlay animation; otherwise show menu immediately
     */
    public Menu(Stage stage, boolean showLoading) {
        Image bg = new Image(must("/images/fullground.png").toExternalForm(), false);
        ImageView bgView = new ImageView(bg);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(true);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());

        Image logoImg = new Image(must("/images/logo.png").toExternalForm(), 300, 120, true, true);
        ImageView logo = new ImageView(logoImg);
        logo.setFitWidth(300);
        logo.setPreserveRatio(true);

        HBox topLogo = new HBox(logo);
        topLogo.setAlignment(Pos.TOP_CENTER);
        topLogo.setPadding(new Insets(30, 20, 0, 20));
        topLogo.setOpacity(0);

        Text title = new Text("MAZEIO BETA");
        title.getStyleClass().add("title");

        Button libreBtn = new Button("Mode Libre");
        Button progressionBtn = new Button("Mode Progressif");
        Button customModeBtnFather = new Button("Mode Pere");
        Button memoryBtn = new Button("Memory Game");
        Button endlessBtn = new Button("Mode Endless");
        Button quitBtn = new Button("Quitter");
        libreBtn.getStyleClass().add("menu-btn");
        progressionBtn.getStyleClass().add("menu-btn");
        customModeBtnFather.getStyleClass().add("menu-btn");
        memoryBtn.getStyleClass().add("menu-btn");
        endlessBtn.getStyleClass().add("menu-btn");
        quitBtn.getStyleClass().add("menu-btn");

        // Delegate actions to MenuController so that views only dispatch events.
        labyrinthe.controlleur.MenuController menuController = new labyrinthe.controlleur.MenuController(stage, this);
        libreBtn.setOnAction(e -> menuController.onLibre());
        progressionBtn.setOnAction(e -> menuController.onProgression());
        customModeBtnFather.setOnAction(e -> menuController.onFather());
        memoryBtn.setOnAction(e -> menuController.onMemory());
        endlessBtn.setOnAction(e -> menuController.onEndless());
        quitBtn.setOnAction(e -> menuController.onQuit());

        VBox buttons = new VBox(14, title, libreBtn, progressionBtn, customModeBtnFather, memoryBtn, endlessBtn, quitBtn);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(20));
        buttons.setMaxWidth(420);
        buttons.setOpacity(0);
        buttons.setTranslateY(30);

        Image fullLogoImg = new Image(must("/images/fulllogo.png").toExternalForm(), 260, 260, true, true);
        ImageView splashLogo = new ImageView(fullLogoImg);
        splashLogo.setPreserveRatio(true);

        ProgressBar bar = new ProgressBar(0);
        bar.setPrefWidth(320);
        bar.getStyleClass().add("progress");

        VBox loadingBox = new VBox(18, splashLogo, bar);
        loadingBox.setAlignment(Pos.CENTER);
        loadingBox.getStyleClass().add("loading");
        StackPane overlay = new StackPane(loadingBox);
        overlay.getStyleClass().add("overlay");

        getChildren().addAll(bgView, topLogo, buttons, overlay);
        getStylesheets().add(must("/styles/menu.css").toExternalForm());

        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");

        Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(bar.progressProperty(), 0)),
                new KeyFrame(Duration.seconds(1), new KeyValue(bar.progressProperty(), 0.35)),
                new KeyFrame(Duration.seconds(2), new KeyValue(bar.progressProperty(), 0.7)),
                new KeyFrame(Duration.seconds(2.6), new KeyValue(bar.progressProperty(), 1.0))
        );

        FadeTransition fadeOut = new FadeTransition(Duration.millis(450), overlay);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        FadeTransition btnFade = new FadeTransition(Duration.millis(400), buttons);
        btnFade.setFromValue(0);
        btnFade.setToValue(1);

        TranslateTransition btnSlide = new TranslateTransition(Duration.millis(400), buttons);
        btnSlide.setFromY(30);
        btnSlide.setToY(0);

        topLogo.setScaleX(0.95);
        topLogo.setScaleY(0.95);
        FadeTransition logoFade = new FadeTransition(Duration.millis(300), topLogo);
        logoFade.setFromValue(0);
        logoFade.setToValue(1);
        ScaleTransition logoPop = new ScaleTransition(Duration.millis(300), topLogo);
        logoPop.setFromX(0.95);
        logoPop.setFromY(0.95);
        logoPop.setToX(1.0);
        logoPop.setToY(1.0);

        if (showLoading) {
            tl.setOnFinished(ev -> {
                overlay.setMouseTransparent(true);
                fadeOut.play();
                SequentialTransition seq = new SequentialTransition(
                        new PauseTransition(Duration.millis(120)),
                        new ParallelTransition(btnFade, btnSlide, new ParallelTransition(logoFade, logoPop))
                );
                seq.play();
            });

            tl.play();
        } else {
            // No loading: hide overlay and show UI immediately
            overlay.setVisible(false);
            overlay.setMouseTransparent(true);
            topLogo.setOpacity(1);
            buttons.setOpacity(1);
            buttons.setTranslateY(0);
        }
    }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
}
