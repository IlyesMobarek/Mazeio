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

public class Menu extends StackPane {

    private final Stage stage;

    public Menu(Stage stage) {
        this.stage = stage;

        Image bg = new Image(getClass().getResource("/images/fullground.png").toExternalForm(), false);
        ImageView bgView = new ImageView(bg);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(true);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());

        Image logoImg = new Image(getClass().getResource("/images/logo.png").toExternalForm(), 300, 120, true, true);
        ImageView logo = new ImageView(logoImg);
        logo.setFitWidth(300);
        logo.setPreserveRatio(true);

        HBox topLogo = new HBox(logo);
        topLogo.setAlignment(Pos.TOP_CENTER);
        topLogo.setPadding(new Insets(30, 20, 0, 20));

        Text title = new Text("🏁 SAE S3.02 — Labyrinthe");
        title.getStyleClass().add("title");


        Button libreBtn = new Button("Mode Libre");
        Button progressionBtn = new Button("Mode Progressif");
        Button quitBtn = new Button("Quitter");

        libreBtn.getStyleClass().add("menu-btn");
        progressionBtn.getStyleClass().add("menu-btn");
        quitBtn.getStyleClass().add("menu-btn");

        libreBtn.setOnAction(e -> {
            MazeView mazeView = new MazeView();
            Scene mazeScene = new Scene(mazeView, 900, 700);
            stage.setScene(mazeScene);
            stage.setTitle("Mode Libre");
        });

        progressionBtn.setOnAction(e -> {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setHeaderText("Mode Progressif");
            a.setContentText("🚧 Ce mode n’est pas encore implémenté.\nRevenez après le Jalon 2 !");
            a.showAndWait();
        });

        quitBtn.setOnAction(e -> stage.close());

        VBox buttons = new VBox(14, title, libreBtn, progressionBtn, quitBtn);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(20));
        buttons.setMaxWidth(420);
        buttons.setOpacity(0);
        buttons.setTranslateY(30);


        ImageView splashLogo = new ImageView(logoImg);
        ProgressBar bar = new ProgressBar(0);
        bar.setPrefWidth(300);
        bar.getStyleClass().add("progress");

        VBox loadingBox = new VBox(18, splashLogo, bar);
        loadingBox.setAlignment(Pos.CENTER);
        loadingBox.getStyleClass().add("loading");
        StackPane overlay = new StackPane(loadingBox);
        overlay.getStyleClass().add("overlay");


        getChildren().addAll(bgView, topLogo, buttons, overlay);
        getStylesheets().add(getClass().getResource("/styles/style_menu.css").toExternalForm());

        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");

        playLoadingThenReveal(overlay, bar, buttons, topLogo);
    }

    private void playLoadingThenReveal(StackPane overlay, ProgressBar bar, VBox buttons, HBox topLogo) {

        Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO,     new KeyValue(bar.progressProperty(), 0)),
                new KeyFrame(Duration.seconds(1), new KeyValue(bar.progressProperty(), 0.35)),
                new KeyFrame(Duration.seconds(2), new KeyValue(bar.progressProperty(), 0.7)),
                new KeyFrame(Duration.seconds(2.6), new KeyValue(bar.progressProperty(), 1.0))
        );


        FadeTransition fadeOut = new FadeTransition(Duration.millis(450), overlay);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);


        ScaleTransition logoPop = new ScaleTransition(Duration.millis(350), topLogo);
        logoPop.setFromX(0.95); logoPop.setFromY(0.95);
        logoPop.setToX(1.0);    logoPop.setToY(1.0);

        FadeTransition btnFade = new FadeTransition(Duration.millis(400), buttons);
        btnFade.setFromValue(0);
        btnFade.setToValue(1);

        TranslateTransition btnSlide = new TranslateTransition(Duration.millis(400), buttons);
        btnSlide.setFromY(30);
        btnSlide.setToY(0);

        tl.setOnFinished(ev -> {
            overlay.setMouseTransparent(true);
            fadeOut.play();
            SequentialTransition showMenu = new SequentialTransition(
                    new PauseTransition(Duration.millis(120)),
                    new ParallelTransition(btnFade, btnSlide, logoPop)
            );
            showMenu.play();
        });

        tl.play();
    }
}
