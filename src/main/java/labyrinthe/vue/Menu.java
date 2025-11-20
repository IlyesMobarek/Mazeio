package labyrinthe.vue;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;

public class Menu extends StackPane {

    private int currentIndex = 0;
    private StackPane[] cards;
    private Item[] items;
    private Label selectionLabel;
    private HBox carousel;

    public Menu(Stage stage) {
        this(stage, false);
    }

    public Menu(Stage stage, boolean showLoading) {
        // 1. LE FOND D'ÉCRAN (Doit être ajouté en premier pour être tout au fond)
        ImageView bgView = new ImageView(loadImg("/images/fullground.png", 1920, 1080));
        bgView.setPreserveRatio(false);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());

        // 2. HEADER (Logo + Titre)
        ImageView logo = new ImageView(loadImg("/images/logo.png", 300, 120));
        logo.setPreserveRatio(true);
        logo.setFitWidth(300);

        Text headerTitle = new Text("MAZEIO - SAUVEZ LE BÉBÉ !");
        headerTitle.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-weight: bold; -fx-fill: white; -fx-font-size: 24px;");
        // Ombre portée pour rendre le texte lisible sur n'importe quel fond
        headerTitle.setEffect(new DropShadow(10, Color.BLACK));

        VBox header = new VBox(10, logo, headerTitle);
        header.setAlignment(Pos.TOP_CENTER);
        header.setPadding(new Insets(40, 0, 0, 0));
        StackPane.setAlignment(header, Pos.TOP_CENTER);

        // 3. CAROUSEL (Les cartes jaunes)
        carousel = new HBox(30); 
        carousel.setAlignment(Pos.CENTER);
        // On remonte légèrement le carousel pour bien séparer du texte en bas
        carousel.setTranslateY(-30); 
        StackPane.setAlignment(carousel, Pos.CENTER);

        // 4. TEXTE DE SÉLECTION (En bas)
        selectionLabel = new Label("");
        selectionLabel.setTextFill(Color.WHITE);
        // Style gros + Ombre très marquée (Spread élevé) pour faire un contour noir
        selectionLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold;");
        
        // Création de l'effet "Contour Noir" pour lisibilité parfaite
        DropShadow textShadow = new DropShadow();
        textShadow.setColor(Color.BLACK);
        textShadow.setRadius(5.0);
        textShadow.setSpread(0.8); // Rend l'ombre dure et opaque
        selectionLabel.setEffect(textShadow);
        
        VBox bottomBar = new VBox(selectionLabel);
        bottomBar.setAlignment(Pos.BOTTOM_CENTER);
        bottomBar.setPadding(new Insets(0, 0, 60, 0));
        StackPane.setAlignment(bottomBar, Pos.BOTTOM_CENTER);

        // 5. OVERLAY DE CHARGEMENT (Créé à la fin pour être au dessus)
        StackPane overlay = createLoadingOverlay(showLoading);

        // Ajout de tout dans l'ordre : Fond -> Contenu -> Overlay
        getChildren().addAll(bgView, header, carousel, bottomBar);
        if (overlay != null) {
            getChildren().add(overlay);
        }

        try {
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("");
        } catch (Exception e) { /* Ignorer */ }

        // Construction logique
        buildCarousel(stage);

        // Animation d'entrée
        if (showLoading && overlay != null) {
            animateIntro(header, carousel, bottomBar, overlay);
        } else {
            header.setOpacity(1);
            carousel.setOpacity(1);
        }
    }

    private void buildCarousel(Stage stage) {
        labyrinthe.controlleur.MenuController menuController = new labyrinthe.controlleur.MenuController(stage, this);

        items = new Item[] {
            new Item("Mode Libre", "/images/buttonsimgs/bouton-1.png", menuController::onLibre),
            new Item("Mode Progressif", "/images/buttonsimgs/bouton-2.png", menuController::onProgression),
            new Item("Mode Père", "/images/buttonsimgs/bouton-3.png", menuController::onParent),
            new Item("Memory Game", "/images/buttonsimgs/bouton-4.png", menuController::onMemory),
            new Item("Mode Endless", "/images/buttonsimgs/bouton-5.png", menuController::onEndless),
            new Item("Quitter", "/images/buttonsimgs/bouton-6.png", menuController::onQuit)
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
            else if (e.getCode() == KeyCode.ENTER) items[currentIndex].action.run();
        });
        
        javafx.application.Platform.runLater(this::requestFocus);
    }

    private StackPane createCard(Item item, int index) {
        StackPane card = new StackPane();
        card.setPrefSize(160, 160);
        card.setMaxSize(160, 160);

        // Fond carré jaune
        Rectangle tile = new Rectangle(160, 160);
        tile.setArcWidth(20);
        tile.setArcHeight(20);
        tile.setFill(Color.web("#ffd000")); 
        tile.setStroke(Color.WHITE);
        tile.setStrokeWidth(0); // Invisible par défaut

        // Ombre légère sous la carte pour la détacher du fond
        tile.setEffect(new DropShadow(10, Color.rgb(0,0,0,0.5)));

        // Image
        ImageView iv = new ImageView(loadImg(item.imgPath, 130, 130));
        iv.setFitWidth(130);
        iv.setFitHeight(130);
        iv.setPreserveRatio(true);

        // Note : Je ne mets PAS de texte DANS la carte pour éviter le "blanc sur jaune"
        card.getChildren().addAll(tile, iv);

        card.setOnMouseEntered(e -> {
            if (currentIndex != index) {
                currentIndex = index;
                updateSelection();
            }
        });
        card.setOnMouseClicked(e -> items[currentIndex].action.run());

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
            
            // Animation fluide
            double targetScale = isSelected ? 1.15 : 0.9;
            double targetOpacity = isSelected ? 1.0 : 0.6;

            ScaleTransition st = new ScaleTransition(Duration.millis(200), card);
            st.setToX(targetScale);
            st.setToY(targetScale);
            st.play();
            
            card.setOpacity(targetOpacity);

            if (isSelected) {
                // Sélectionné : Bordure blanche propre
                tile.setStrokeWidth(4);
                tile.setStroke(Color.WHITE);
            } else {
                // Non sélectionné
                tile.setStrokeWidth(0);
            }
        }
        
        if (items != null && items.length > 0) {
            selectionLabel.setText(items[currentIndex].label);
        }
    }

    // --- LOADING FIXÉ ---
    private StackPane createLoadingOverlay(boolean show) {
        if (!show) return null;
        
        ImageView splashLogo = new ImageView(loadImg("/images/fulllogo.png", 260, 260));
        ProgressBar bar = new ProgressBar(0);
        bar.setPrefWidth(320);
        bar.setStyle("-fx-accent: #ffd000; -fx-control-inner-background: rgba(0,0,0,0.5);"); 

        VBox box = new VBox(20, splashLogo, bar);
        box.setAlignment(Pos.CENTER);
        
        StackPane overlay = new StackPane(box);
        // ICI : Le fond est semi-transparent (Noir à 50%), ce qui laisse voir le background derrière
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.6);");
        
        Timeline tl = new Timeline(new KeyFrame(Duration.seconds(2), new KeyValue(bar.progressProperty(), 1.0)));
        tl.play();
        return overlay;
    }

    private void animateIntro(VBox header, HBox carousel, VBox bottom, StackPane overlay) {
        header.setOpacity(0);
        carousel.setOpacity(0);
        bottom.setOpacity(0);
        
        // Disparition de l'overlay de chargement
        FadeTransition fadeOut = new FadeTransition(Duration.millis(500), overlay);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setDelay(Duration.seconds(2.1)); // Attendre fin barre de chargement
        fadeOut.setOnFinished(e -> overlay.setVisible(false));

        // Apparition du menu
        FadeTransition headerFade = new FadeTransition(Duration.millis(500), header);
        headerFade.setToValue(1);
        
        FadeTransition carouselFade = new FadeTransition(Duration.millis(500), carousel);
        carouselFade.setToValue(1);
        
        FadeTransition bottomFade = new FadeTransition(Duration.millis(500), bottom);
        bottomFade.setToValue(1);

        SequentialTransition seq = new SequentialTransition(
            fadeOut, 
            new ParallelTransition(headerFade, carouselFade, bottomFade)
        );
        seq.play();
    }

    private Image loadImg(String path, double w, double h) {
        try {
            URL url = getClass().getResource(path);
            if (url == null) return new Image(new java.io.ByteArrayInputStream(new byte[0]), w, h, true, true);
            return new Image(url.toExternalForm(), w, h, true, true);
        } catch (Exception e) { return null; }
    }

    private static class Item {
        String label;
        String imgPath;
        Runnable action;
        Item(String label, String imgPath, Runnable action) {
            this.label = label;
            this.imgPath = imgPath;
            this.action = action;
        }
    }
}