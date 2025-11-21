package labyrinthe.vue;

import javafx.animation.KeyFrame;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.application.Platform;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import labyrinthe.controlleur.ParentModeSelectController;

import java.net.URL;

/**
 * Sélecteur de sous-mode Parent (Parent / Mère) avec un carrousel style PS4.
 */
public class ParentModeSelectView extends StackPane {

    private final ParentModeSelectController controller;
    private final HBox carousel;
    private final Label footer;
    private Card[] cards;
    private int currentIndex = 0;

    public ParentModeSelectView(Stage stage) {
        Image bg = new Image(must("/images/fullground.png").toExternalForm(), false);
        ImageView bgView = new ImageView(bg);
        bgView.setPreserveRatio(false);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());

        ImageView logo = new ImageView(new Image(must("/images/logo.png").toExternalForm(), 280, 120, true, true));
        logo.setPreserveRatio(true);
        Label title = new Label("CHOISIR LE MODE PARENT");
        title.getStyleClass().add("title");
        Label subtitle = new Label("Parent: le parent poursuit le bébé • Mère: le bébé vient vers vous");
        subtitle.setStyle("-fx-text-fill:#f4f4f4;-fx-font-size:16px;-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.75),6,0,0,1);");

        VBox header = new VBox(8, logo, title, subtitle);
        header.setAlignment(Pos.TOP_CENTER);
        header.setPadding(new Insets(40, 0, 10, 0));

        this.carousel = new HBox(30);
        carousel.setAlignment(Pos.CENTER);
        carousel.setTranslateY(-10);

        this.footer = new Label("");
        footer.setTextFill(Color.WHITE);
        footer.setStyle("-fx-font-size: 24px; -fx-font-weight:bold; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 5,0,0,1);")
        ;
        VBox bottom = new VBox(footer);
        bottom.setAlignment(Pos.BOTTOM_CENTER);
        bottom.setPadding(new Insets(0,0,40,0));

        getChildren().addAll(bgView, header, carousel, bottom);
        getStylesheets().add(must("/styles/menu.css").toExternalForm());

        this.controller = new ParentModeSelectController(stage, this);

        // Build three cards: Parent, Mère, Retour
        cards = new Card[] {
            new Card("Mode Père", "/images/buttonsimgs/bouton-3.png", () -> controller.onFather()),
            // Utiliser la même image que pour le mode Père
            new Card("Mode Mère", "/images/buttonsimgs/bouton-3.png", () -> controller.onMother()),
            new Card("Retour", "/images/buttonsimgs/bouton-6.png", () -> controller.onBack())
        };

        for (int i = 0; i < cards.length; i++) {
            final int idx = i;
            StackPane node = cards[i].node;
            node.setOnMouseEntered(e -> { if (currentIndex != idx) { currentIndex = idx; updateSelection(true); } });
            node.setOnMouseClicked(e -> cards[currentIndex].fire());
            carousel.getChildren().add(node);
        }

        updateSelection(false);

        setFocusTraversable(true);
        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.LEFT) { currentIndex = (currentIndex + cards.length - 1) % cards.length; updateSelection(true); }
            else if (e.getCode() == KeyCode.RIGHT) { currentIndex = (currentIndex + 1) % cards.length; updateSelection(true); }
            else if (e.getCode() == KeyCode.ENTER) { cards[currentIndex].fire(); }
        });
        // Assurer que la vue prend le focus quand elle est affichée
        Platform.runLater(this::requestFocus);
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(this::requestFocus);
            }
        });
    }

    private void updateSelection(boolean animate) {
        for (int i = 0; i < cards.length; i++) {
            boolean sel = (i == currentIndex);
            cards[i].setSelected(sel, animate);
        }
        footer.setText(cards[currentIndex].label.getText());
    }

    private static class Card {
        final StackPane node;
        final Rectangle tile;
        final ImageView image;
        final Label label;
        final Runnable onActivate;

        Card(String text, String imgPath, Runnable onActivate) {
            this.onActivate = onActivate;
            this.node = new StackPane();
            node.setPrefSize(160, 160);
            node.setMaxSize(160, 160);
            this.tile = new Rectangle(160, 160);
            tile.setArcWidth(14);
            tile.setArcHeight(14);
            tile.setFill(Color.web("#ffd000"));
            tile.setStroke(Color.TRANSPARENT);
            tile.setStrokeWidth(3);

            URL u = ParentModeSelectView.class.getResource(imgPath);
            if (u == null) {
                u = ParentModeSelectView.class.getResource("/images/fulllogo.png");
            }
            this.image = new ImageView(new Image(u.toExternalForm(), 130, 130, true, true));
            this.image.setOpacity(0.6);

            this.label = new Label(text);
            this.label.setStyle("-fx-text-fill:white;-fx-font-weight:bold;-fx-font-size:16px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8),5,0,0,1);");
            StackPane.setAlignment(label, Pos.BOTTOM_CENTER);
            StackPane.setMargin(label, new Insets(0,0,6,0));

            node.getChildren().addAll(tile, image, label);
        }

        void setSelected(boolean selected, boolean animate) {
            double targetScale = selected ? 1.15 : 0.95;
            double targetOpacity = selected ? 1.0 : 0.6;
            if (animate) {
                ScaleTransition st = new ScaleTransition(Duration.millis(150), node);
                st.setToX(targetScale);
                st.setToY(targetScale);
                st.play();
            } else {
                node.setScaleX(targetScale);
                node.setScaleY(targetScale);
            }
            image.setOpacity(targetOpacity);
            tile.setStroke(selected ? Color.WHITE : Color.TRANSPARENT);
            tile.setFill(Color.web(selected ? "#ffdd00" : "#cca700"));
        }

        void fire() { if (onActivate != null) onActivate.run(); }
    }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
}
