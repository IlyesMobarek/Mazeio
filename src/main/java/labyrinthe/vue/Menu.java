package labyrinthe.vue;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.effect.BlendMode;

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
        Image bg = new Image(labyrinthe.modele.ResourceUtils.must("/images/fullground.png").toExternalForm(), false);
        ImageView bgView = new ImageView(bg);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(true);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());

        Image logoImg = new Image(labyrinthe.modele.ResourceUtils.must("/images/logo.png").toExternalForm(), 300, 120, true, true);
        ImageView logo = new ImageView(logoImg);
        logo.setFitWidth(300);
        logo.setPreserveRatio(true);

        HBox topLogo = new HBox(logo);
        topLogo.setAlignment(Pos.TOP_CENTER);
        topLogo.setPadding(new Insets(30, 20, 0, 20));

        Text headerTitle = new Text("mazeio - sauvez le bébé !");
        headerTitle.getStyleClass().add("title");
        VBox header = new VBox(6, topLogo, headerTitle);
        header.setAlignment(Pos.TOP_CENTER);
        header.setOpacity(0);
        StackPane.setAlignment(header, Pos.TOP_CENTER);

        // Horizontal carousel (PS4-like)
        HBox carousel = new HBox(20);
        carousel.setAlignment(Pos.CENTER);
        carousel.setPadding(new Insets(20));
        carousel.setOpacity(0);
        StackPane.setAlignment(carousel, Pos.CENTER);

        // Bottom bar showing current selection
        Label selectionLabel = new Label("");
        selectionLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 8, 0, 0, 0);");
        HBox bottomBar = new HBox(selectionLabel);
        bottomBar.setAlignment(Pos.CENTER);
        bottomBar.setPadding(new Insets(12, 20, 20, 20));
        StackPane.setAlignment(bottomBar, Pos.BOTTOM_CENTER);

        // Loading overlay (unchanged)
        Image fullLogoImg = new Image(labyrinthe.modele.ResourceUtils.must("/images/fulllogo.png").toExternalForm(), 260, 260, true, true);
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

        getChildren().addAll(bgView, header, carousel, bottomBar, overlay);
        ViewUtils.addStylesheets(this, "/styles/menu.css");

        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");

        // Build carousel content
        buildCarousel(stage, carousel, selectionLabel);

        // Loading animation timeline
        Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(bar.progressProperty(), 0)),
                new KeyFrame(Duration.seconds(1), new KeyValue(bar.progressProperty(), 0.35)),
                new KeyFrame(Duration.seconds(2), new KeyValue(bar.progressProperty(), 0.7)),
                new KeyFrame(Duration.seconds(2.6), new KeyValue(bar.progressProperty(), 1.0))
        );

        FadeTransition fadeOut = new FadeTransition(Duration.millis(450), overlay);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        FadeTransition headerFade = new FadeTransition(Duration.millis(300), header);
        headerFade.setFromValue(0);
        headerFade.setToValue(1);

        FadeTransition carouselFade = new FadeTransition(Duration.millis(380), carousel);
        carouselFade.setFromValue(0);
        carouselFade.setToValue(1);

        if (showLoading) {
            tl.setOnFinished(ev -> {
                overlay.setMouseTransparent(true);
                fadeOut.play();
                SequentialTransition seq = new SequentialTransition(
                        new PauseTransition(Duration.millis(120)),
                        new ParallelTransition(carouselFade, headerFade)
                );
                seq.play();
            });
            tl.play();
        } else {
            overlay.setVisible(false);
            overlay.setMouseTransparent(true);
            header.setOpacity(1);
            carousel.setOpacity(1);
        }
    }

    private void buildCarousel(Stage stage, HBox carousel, Label selectionLabel) {
        // Delegate actions to MenuController so that views only dispatch events.
        labyrinthe.controlleur.MenuController menuController = new labyrinthe.controlleur.MenuController(stage, this);

        // Items: label, image, action
        class Item {
            final String label;
            final String imgPath;
            final Runnable action;
            Item(String label, String imgPath, Runnable action) { this.label = label; this.imgPath = imgPath; this.action = action; }
        }

        Item[] items = new Item[] {
            new Item("Mode Libre", "/images/buttonsimgs/bouton-1.png", menuController::onLibre),
            new Item("Mode Progressif", "/images/buttonsimgs/bouton-2.png", menuController::onProgression),
            new Item("Mode Père", "/images/buttonsimgs/bouton-3.png", menuController::onParent),
            new Item("Memory Game", "/images/buttonsimgs/bouton-4.png", menuController::onMemory),
            new Item("Mode Endless", "/images/buttonsimgs/bouton-5.png", menuController::onEndless),
            new Item("Quitter", "/images/buttonsimgs/bouton-6.png", menuController::onQuit)
        };

        // Build cards
        StackPane[] cards = new StackPane[items.length];
        ImageView[] overlays = new ImageView[items.length];
        Region[] tiles = new Region[items.length];
        Text[] captions = new Text[items.length];
        for (int i = 0; i < items.length; i++) {
            StackPane card = new StackPane();
            card.getStyleClass().add("menu-card");
            card.setPadding(new Insets(12));
            card.setPrefSize(160, 160);
            card.setMaxSize(160, 160);

            // Base yellow tile (square button behind)
            Region tile = new Region();
            tile.getStyleClass().add("menu-card-tile");
            tile.setPrefSize(136, 136);
            tile.setMinSize(136, 136);
            tile.setMaxSize(136, 136);
            tile.setStyle("-fx-background-color: linear-gradient(#ffd000, #ffb800); -fx-background-radius: 10; -fx-border-color: rgba(0,0,0,0.25); -fx-border-radius: 10; -fx-border-width: 2;");

            // Overlay image (faint at rest, additive blend so it's a plus over the yellow button)
            ImageView iv = new ImageView(new Image(labyrinthe.modele.ResourceUtils.must(items[i].imgPath).toExternalForm(), 136, 136, true, true));
            iv.setOpacity(0.05);
            iv.setBlendMode(BlendMode.ADD);

            // Title over the image
            Text caption = new Text(items[i].label);
            caption.getStyleClass().add("menu-card-title");

            StackPane.setAlignment(tile, Pos.CENTER);
            StackPane.setAlignment(iv, Pos.CENTER);
            StackPane.setAlignment(caption, Pos.BOTTOM_CENTER);
            StackPane.setMargin(caption, new Insets(0, 0, 8, 0));

            card.getChildren().addAll(tile, iv, caption);

            // Mouse interactions
            final int idx = i;
            card.setOnMouseEntered(e -> {
                renderSelection(cards, overlays, tiles, captions, idx, true, items, selectionLabel);
            });
            card.setOnMouseClicked(e -> {
                renderSelection(cards, overlays, tiles, captions, idx, true, items, selectionLabel);
                items[idx].action.run();
            });

            cards[i] = card;
            overlays[i] = iv;
            tiles[i] = tile;
            captions[i] = caption;
            carousel.getChildren().add(card);
        }

        // Selection and keyboard navigation
        final int[] selected = {0};
        renderSelection(cards, overlays, tiles, captions, selected[0], false, items, selectionLabel);

        setFocusTraversable(true);
        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.LEFT) {
                selected[0] = (selected[0] - 1 + cards.length) % cards.length;
                renderSelection(cards, overlays, tiles, captions, selected[0], true, items, selectionLabel);
                e.consume();
            } else if (e.getCode() == KeyCode.RIGHT) {
                selected[0] = (selected[0] + 1) % cards.length;
                renderSelection(cards, overlays, tiles, captions, selected[0], true, items, selectionLabel);
                e.consume();
            } else if (e.getCode() == KeyCode.ENTER) {
                items[selected[0]].action.run();
                e.consume();
            }
        });
        // Ensure focus for key navigation
        javafx.application.Platform.runLater(this::requestFocus);
    }

    private void renderSelection(StackPane[] cards, ImageView[] overlays, Region[] tiles, Text[] captions, int index, boolean animate, Object itemsObj, Label footer) {
        @SuppressWarnings("unchecked")
        Menu.Item[] items = (Menu.Item[]) itemsObj;
        for (int i = 0; i < cards.length; i++) {
            boolean isSelected = (i == index);
            StackPane card = cards[i];
            ImageView iv = overlays[i];
            Region tile = tiles[i];
            Text caption = captions[i];

            // Target values (make image more visible on selection, faster animations)
            double targetImgOpacity = isSelected ? 0.65 : (Math.abs(i - index) == 1 ? 0.16 : 0.06);
            double targetScale = isSelected ? 1.10 : (Math.abs(i - index) == 1 ? 1.0 : 0.94);

            // Tile emphasis: keep yellow base, more subtle glow/border
            tile.setStyle("-fx-background-color: linear-gradient(#ffd000, #ffb800); -fx-background-radius: 10; -fx-border-color: " + (isSelected ? "rgba(255,255,255,0.38)" : "rgba(0,0,0,0.25)") + "; -fx-border-radius: 10; -fx-border-width: 2;");
            DropShadow ds = new DropShadow();
            ds.setColor(Color.rgb(0, 0, 0, isSelected ? 0.35 : 0.18));
            ds.setRadius(isSelected ? 12 : 6);
            ds.setSpread(isSelected ? 0.10 : 0.06);
            tile.setEffect(ds);

            // Caption emphasis
            caption.setStyle(isSelected ? "-fx-fill: white; -fx-font-weight: bold;" : "-fx-fill: #f2f2f2;");

            if (animate) {
                // Overlay fade only (faster)
                FadeTransition ft = new FadeTransition(Duration.millis(140), iv);
                ft.setToValue(targetImgOpacity);

                // Slight scale on the card when selected (faster)
                ScaleTransition st = new ScaleTransition(Duration.millis(140), card);
                st.setToX(targetScale);
                st.setToY(targetScale);

                ParallelTransition pt = new ParallelTransition(ft, st);
                pt.play();
            } else {
                iv.setOpacity(targetImgOpacity);
                card.setScaleX(targetScale);
                card.setScaleY(targetScale);
            }
        }
        if (footer != null && items != null && index >= 0 && index < items.length) {
            footer.setText(items[index].label);
        }
    }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }

    // Inner class access for renderSelection casting
    private static final class Item {
        final String label;
        final String imgPath;
        final Runnable action;
        Item(String label, String imgPath, Runnable action) { this.label = label; this.imgPath = imgPath; this.action = action; }
    }
}
