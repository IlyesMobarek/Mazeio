package labyrinthe.vue;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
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

        Text title = new Text("SAE S3.02 Labyrinthe");
        title.getStyleClass().add("title");

        Button libreBtn = new Button("Mode Libre");
        Button progressionBtn = new Button("Mode Progressif");
        Button quitBtn = new Button("Quitter");
        libreBtn.getStyleClass().add("menu-btn");
        progressionBtn.getStyleClass().add("menu-btn");
        quitBtn.getStyleClass().add("menu-btn");

        libreBtn.setOnAction(e -> {
            MazeView mazeView = new MazeView(true);
            Scene mazeScene = new Scene(mazeView, 900, 700);
            stage.setScene(mazeScene);
            stage.setTitle("Mode Libre");
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("");
        });

        progressionBtn.setOnAction(e -> {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            MazeView mazeView = new MazeView(false);
            Scene mazeScene = new Scene(mazeView, 900, 700);
            stage.setScene(mazeScene);
            stage.setTitle("Mode Libre");
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("");
        });

        quitBtn.setOnAction(e -> stage.close());

        VBox buttons = new VBox(14, title, libreBtn, progressionBtn, quitBtn);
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
    }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
}
