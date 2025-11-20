package labyrinthe.vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import labyrinthe.controlleur.ParentModeSelectController;

import java.net.URL;

/**
 * Vue simple inspirée du menu principal pour sélectionner la variante du mode parent.
 */
public class ParentModeSelectView extends StackPane {

    private final ParentModeSelectController controller;

    public ParentModeSelectView(Stage stage) {
        Image bg = new Image(must("/images/fullground.png").toExternalForm(), false);
        ImageView bgView = new ImageView(bg);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(true);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());

        Image logoImg = new Image(must("/images/logo.png").toExternalForm(), 280, 120, true, true);
        ImageView logo = new ImageView(logoImg);
        logo.setPreserveRatio(true);

        Label title = new Label("CHOISISSEZ VOTRE MODE");
        title.getStyleClass().add("title");
        Label subtitle = new Label("Le mode Père poursuit l'enfant, le mode Mère ramène le bébé vers vous.");
        subtitle.setStyle("-fx-text-fill: #f4f4f4; -fx-font-size: 18px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.75), 6, 0, 0, 1); -fx-wrap-text: true;");
        subtitle.setWrapText(true);

        Button fatherBtn = new Button("Mode Père");
        Button motherBtn = new Button("Mode Mère");
        Button backBtn = new Button("Retour");

        fatherBtn.getStyleClass().add("menu-btn");
        motherBtn.getStyleClass().add("menu-btn");
        backBtn.getStyleClass().add("menu-btn");

        this.controller = new ParentModeSelectController(stage, this);
        fatherBtn.setOnAction(e -> controller.onFather());
        motherBtn.setOnAction(e -> controller.onMother());
        backBtn.setOnAction(e -> controller.onBack());

        VBox box = new VBox(16, logo, title, subtitle, fatherBtn, motherBtn, backBtn);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));
        box.setMaxWidth(560);

        getChildren().addAll(bgView, box);
        getStylesheets().add(must("/styles/menu.css").toExternalForm());
    }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
}
