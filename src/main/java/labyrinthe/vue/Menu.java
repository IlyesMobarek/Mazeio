package labyrinthe.vue;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.net.URL;

public class Menu extends StackPane {

    // Variables de gestion
    private int currentIndex = 0;
    private StackPane[] cards;
    private Item[] items;
    private Label selectionLabel;
    private HBox carousel;
    private labyrinthe.controlleur.MenuController menuController;

    public Menu(Stage stage) {
        this(stage, false);
    }

    public Menu(Stage stage, boolean showLoading) {
        // 1. Fond d'écran (Image simple, sans effets d'ombre)
        ImageView bgView = new ImageView(loadImg("/images/fullground.png", 1920, 1080));
        bgView.setPreserveRatio(false);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());

        // 2. Header (Logo en haut)
        ImageView logo = new ImageView(loadImg("/images/logo.png", 300, 120));
        logo.setPreserveRatio(true);
        logo.setFitWidth(300);

        Text headerTitle = new Text("MAZEIO - SAUVEZ LE BÉBÉ !");
        headerTitle.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold; -fx-fill: white; -fx-font-size: 18px;");

        VBox header = new VBox(10, logo, headerTitle);
        header.setAlignment(Pos.TOP_CENTER);
        header.setPadding(new Insets(40, 0, 0, 0));
        StackPane.setAlignment(header, Pos.TOP_CENTER);

        // 3. Carousel (Les cartes)
        carousel = new HBox(30); // Espace entre les cartes
        carousel.setAlignment(Pos.CENTER);
        // On remonte le carousel pour laisser de la place au texte en bas
        carousel.setTranslateY(-20);
        StackPane.setAlignment(carousel, Pos.CENTER);

        // 4. Texte de sélection (Tout en bas)
        selectionLabel = new Label("");
        selectionLabel.setTextFill(Color.WHITE);
        // Style propre et lisible
        selectionLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 5, 0, 0, 1);");
        
        VBox bottomBar = new VBox(selectionLabel);
        bottomBar.setAlignment(Pos.BOTTOM_CENTER);
        // Marge importante en bas pour éviter le chevauchement
        bottomBar.setPadding(new Insets(0, 0, 50, 0));
        StackPane.setAlignment(bottomBar, Pos.BOTTOM_CENTER);

        // 5. Overlay de chargement
        StackPane overlay = createLoadingOverlay(showLoading);

        // Ajout des éléments (sans la vignette sombre)
        getChildren().addAll(bgView, header, carousel, bottomBar);
        if (overlay != null) getChildren().add(overlay);

        try {
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("");
        } catch (Exception e) { /* Ignorer */ }

        // Construction du menu
        buildCarousel(stage);

        // Animation d'entrée simple
        if (showLoading && overlay != null) {
            animateIntro(header, carousel, overlay);
        } else {
            header.setOpacity(1);
            carousel.setOpacity(1);
        }
    }

    private void buildCarousel(Stage stage) {
        this.menuController = new labyrinthe.controlleur.MenuController(stage, this);

        items = new Item[] {
            new Item("Mode Libre", "/images/buttonsimgs/bouton-1.png", 0),
            new Item("Mode Progressif", "/images/buttonsimgs/bouton-2.png", 1),
            new Item("Mode Père", "/images/buttonsimgs/bouton-3.png", 2),
            new Item("Memory Game", "/images/buttonsimgs/bouton-4.png", 3),
            new Item("Mode Endless", "/images/buttonsimgs/bouton-5.png", 4),
            new Item("Quitter", "/images/buttonsimgs/bouton-6.png", 5)
        };

        cards = new StackPane[items.length];

        for (int i = 0; i < items.length; i++) {
            StackPane card = createCard(items[i], i);
            cards[i] = card;
            carousel.getChildren().add(card);
        }

        updateSelection();

        this.setFocusTraversable(true);
        this.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.LEFT) navigate(-1);
            else if (e.getCode() == KeyCode.RIGHT) navigate(1);
            else if (e.getCode() == KeyCode.ENTER) performAction(items[currentIndex].actionCode);
        });
        
        javafx.application.Platform.runLater(this::requestFocus);
    }

    private StackPane createCard(Item item, int index) {
        StackPane card = new StackPane();
        card.setPrefSize(160, 160);
        card.setMaxSize(160, 160);

        // Fond carré jaune/orange
        Rectangle tile = new Rectangle(160, 160);
        tile.setArcWidth(15);
        tile.setArcHeight(15);
        tile.setFill(Color.web("#ffd000")); // Jaune de base
        tile.setStroke(Color.TRANSPARENT);
        tile.setStrokeWidth(3);

        // Image par dessus
        ImageView iv = new ImageView(loadImg(item.imgPath, 130, 130));
        iv.setFitWidth(130);
        iv.setFitHeight(130);
        iv.setPreserveRatio(true);

        card.getChildren().addAll(tile, iv);

        card.setOnMouseEntered(e -> {
            if (currentIndex != index) {
                currentIndex = index;
                updateSelection();
            }
        });
        card.setOnMouseClicked(e -> performAction(items[currentIndex].actionCode));

        return card;
    }

    private void navigate(int direction) {
        currentIndex = (currentIndex + direction + items.length) % items.length;
        updateSelection();
    }

    private void updateSelection() {
        for (int i = 0; i < cards.length; i++) {
            StackPane card = cards[i];
            boolean isSelected = (i == currentIndex);
            Rectangle tile = (Rectangle) card.getChildren().get(0);
            ImageView iv = (ImageView) card.getChildren().get(1);

            // Animation fluide de taille (Zoom)
            double targetScale = isSelected ? 1.15 : 0.95;
            double targetOpacity = isSelected ? 1.0 : 0.6;

            // Transition simple
            ScaleTransition st = new ScaleTransition(Duration.millis(150), card);
            st.setToX(targetScale);
            st.setToY(targetScale);
            st.play();
            
            card.setOpacity(targetOpacity);

            // Surlignage par bordure sans glow
            if (isSelected) {
                tile.setStroke(Color.WHITE);
                tile.setFill(Color.web("#ffdd00"));
            } else {
                tile.setStroke(Color.TRANSPARENT);
                tile.setFill(Color.web("#cca700"));
            }
        }
        
        // Mise à jour du texte en bas
        if (items != null && items.length > 0) {
            selectionLabel.setText(items[currentIndex].label);
        }
    }

    private void performAction(int actionCode) {
        switch (actionCode) {
            case 0 -> menuController.onLibre();
            case 1 -> menuController.onProgression();
            case 2 -> menuController.onParent();
            case 3 -> menuController.onMemory();
            case 4 -> menuController.onEndless();
            case 5 -> menuController.onQuit();
            default -> { }
        }
    }

    // --- Utilitaires ---

    private Image loadImg(String path, double w, double h) {
        try {
            URL url = getClass().getResource(path);
            if (url == null) return new Image(new java.io.ByteArrayInputStream(new byte[0]), w, h, true, true);
            return new Image(url.toExternalForm(), w, h, true, true);
        } catch (Exception e) { return null; }
    }
    
    private StackPane createLoadingOverlay(boolean show) {
        if (!show) return null;
        ImageView splashLogo = new ImageView(loadImg("/images/fulllogo.png", 260, 260));
        ProgressBar bar = new ProgressBar(0);
        bar.setPrefWidth(300);
        
        VBox box = new VBox(20, splashLogo, bar);
        box.setAlignment(Pos.CENTER);
        StackPane overlay = new StackPane(box);
        overlay.setStyle("-fx-background-color: black;");
        
        Timeline tl = new Timeline(new KeyFrame(Duration.seconds(2), new KeyValue(bar.progressProperty(), 1.0)));
        tl.play();
        return overlay;
    }

    private void animateIntro(VBox header, HBox carousel, StackPane overlay) {
        header.setOpacity(0);
        carousel.setOpacity(0);
        FadeTransition fadeOut = new FadeTransition(Duration.millis(500), overlay);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setDelay(Duration.seconds(2));
        fadeOut.setOnFinished(e -> overlay.setVisible(false));

        FadeTransition headerFade = new FadeTransition(Duration.millis(500), header);
        headerFade.setToValue(1);
        
        FadeTransition carouselFade = new FadeTransition(Duration.millis(500), carousel);
        carouselFade.setToValue(1);

        SequentialTransition seq = new SequentialTransition(fadeOut, new ParallelTransition(headerFade, carouselFade));
        seq.play();
    }

    private static class Item {
        String label;
        String imgPath;
        int actionCode;
        Item(String label, String imgPath, int actionCode) {
            this.label = label;
            this.imgPath = imgPath;
            this.actionCode = actionCode;
        }
    }
}