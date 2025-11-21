package labyrinthe.vue;

import java.net.URL;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import labyrinthe.controlleur.DefaultGameController;
import labyrinthe.controlleur.GameController;
import labyrinthe.controlleur.GameObserver;
import labyrinthe.controlleur.GameScreenController;
import labyrinthe.modele.*;

/**
 * Affiche deux vues : globale (grande) et locale (petite) côte à côte.
 */
public class GameScreen extends BorderPane {
    private final boolean estLibre;
    private final GameController controller = new DefaultGameController();
    private final MazeView globalView;
    private LocalMazeView localView;
    private final GameScreenController viewController;
    private final TextField widthField = new TextField("15");
    private final TextField heightField = new TextField("15");
    private final TextField wallPctField = new TextField("30");
    private final TextField minDistField = new TextField("10");
    private final ComboBox<String> typeBox = new ComboBox<>();
    private final Button generateBtn = new Button("Générer");
    private final Button muteBtn = new Button("Mute/Song");

    // Memory mode helpers
    private Timeline memoryCheck;
    private boolean memoryLocalActivated = false;

    public GameScreen(boolean estLibre) {
        this.estLibre = estLibre;
        AudioPlayer.playTheme();

        getChildren().add(0, ViewUtils.makeBackground(this, "/images/fullground.png"));

        ViewUtils.addStylesheets(this, "/styles/game.css");

        HBox logoBar = ViewUtils.createLogoBar("/images/logo.png");

        this.viewController = new labyrinthe.controlleur.GameScreenController(this, controller);

        muteBtn.setOnAction(e -> AudioPlayer.toggleMute());
        muteBtn.getStyleClass().add("menu-btn");
        VBox top ;
        if(estLibre) {
            // Barre compacte en une seule ligne, alignée en haut-gauche
            typeBox.getItems().addAll("Aléatoire", "Parfait");
            typeBox.getSelectionModel().select(0);
            widthField.setPrefColumnCount(4);
            heightField.setPrefColumnCount(4);
            wallPctField.setPrefColumnCount(3);
            minDistField.setPrefColumnCount(3);

            HBox controlsBar = new HBox(10,
                    createCompactParamSlot("Type", typeBox),
                    createCompactParamSlot("Largeur", widthField),
                    createCompactParamSlot("Hauteur", heightField),
                    createCompactParamSlot("% murs", wallPctField),
                    createCompactParamSlot("Distance", minDistField),
                    generateBtn,
                    muteBtn
            );
            controlsBar.setAlignment(Pos.CENTER_LEFT);
            controlsBar.getStyleClass().add("hud");
            controlsBar.setPadding(new Insets(8, 10, 8, 10));
            controlsBar.setMaxWidth(Region.USE_PREF_SIZE);

            generateBtn.getStyleClass().add("menu-btn");

            generateBtn.setOnAction(e -> this.viewController.onGenerate());
            typeBox.getSelectionModel().selectedIndexProperty().addListener((obs, o, n) -> {
                boolean isPerfect = n != null && n.intValue() == 1;
                wallPctField.setDisable(isPerfect);
                minDistField.setDisable(!isPerfect);
            });
            wallPctField.setDisable(false);
            minDistField.setDisable(true);

            top = new VBox(8, logoBar, controlsBar);
            top.setFillWidth(false); // ne pas étirer la barre sur toute la largeur
        }else{
            top = new VBox(10, logoBar);
        }

        top.setPadding(new Insets(10, 10, 0, 10));
        setTop(top);

        setPadding(new Insets(10));

        // Vue globale (principale)
        controller.setModeLibre(estLibre);
        globalView = new MazeView(controller, estLibre);
        globalView.setExternalControl(true);

        // Conteneur principal : global à gauche, local à droite
        HBox content = new HBox(10);
        content.setAlignment(Pos.CENTER);
        HBox.setHgrow(globalView, Priority.ALWAYS);
        content.getChildren().add(globalView);
        setCenter(content);

        controller.addObserver(new GameObserver() {
            @Override
            public void onGameCreated(Object game) {
                if (game instanceof Game g)
                    attachGame(g);
            }
        });

        // Clavier (redirigé vers un controller de la vue)
        setOnKeyPressed(this.viewController::onKeyPressed);
        final javafx.event.EventHandler<KeyEvent> sceneKeyHandler = this.viewController::onKeyPressed;
        KeyEventUtils.bindSceneKeyHandler(this, sceneKeyHandler);

        // Auto-génération par défaut au lancement
        this.viewController.onGenerate();
    }

    private VBox createParamSlot(String labelText, javafx.scene.Node field) {
        Label l = new Label(labelText);
        l.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        VBox box = new VBox(6, l, field);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("difficulty-slot");
        box.setPadding(new Insets(12));
        box.setPrefHeight(96);
        box.setMaxWidth(220);
        return box;
    }

    // Variante compacte pour la barre libre (réduit la hauteur/padding et largeur)
    private VBox createCompactParamSlot(String labelText, javafx.scene.Node field) {
        Label l = new Label(labelText);
        l.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        VBox box = new VBox(4, l, field);
        box.setAlignment(Pos.CENTER_LEFT);
        box.getStyleClass().add("difficulty-slot");
        box.setPadding(new Insets(8));
        box.setPrefHeight(64);
        box.setMaxWidth(Region.USE_PREF_SIZE);
        return box;
    }

    // Doit être appelée une fois la partie prête dans MazeView
    public void attachGame(Game game) {
        controller.setGame(game);

        // Supprimer l'ancienne vue locale si elle existe
        if (localView != null) {
            Node center = getCenter();
            if (center instanceof HBox) {
                HBox box = (HBox) center;
                box.getChildren().remove(localView);
                controller.removeObserver(localView);
            }
        }

        // Créer une nouvelle vue locale selon l'étape / mode
        PlayConfig cfg = SaveSession.getConfig();
        int stage = (cfg != null ? cfg.stageStep : (estLibre ? 3 : 1));
        boolean isMemory = (game instanceof MemoryGame) || (cfg != null && "memory".equalsIgnoreCase(cfg.difficulty)) || SaveSession.getProgressMode() == GameProgressMode.MEMORY;
        boolean enableLocal;
        if (isMemory && game instanceof MemoryGame mg) {
            // Ne pas créer la vue locale pendant la phase de mémorisation
            enableLocal = !mg.isMemorizing();
            if (memoryCheck != null) memoryCheck.stop();
            memoryLocalActivated = enableLocal;
            memoryCheck = new Timeline(new KeyFrame(Duration.millis(150), e -> checkMemorySwitch()));
            memoryCheck.setCycleCount(Timeline.INDEFINITE);
            memoryCheck.play();
        } else {
            enableLocal = estLibre || stage == 3 || stage == 6;
        }

        if (enableLocal) {
            localView = new LocalMazeView(controller, estLibre);
            localView.setMaxWidth(360);
            localView.setExternalControl(true);
        } else {
            localView = null;
        }

        // S'assurer que le conteneur est correct
        Node center = getCenter();
        if (!(center instanceof HBox)) {
            HBox newContent = new HBox(10);
            newContent.setAlignment(Pos.CENTER);
            HBox.setHgrow(globalView, Priority.ALWAYS);
            newContent.getChildren().add(globalView);
            setCenter(newContent);
            center = newContent;
        }

        // Ajouter la nouvelle vue locale si autorisée
        HBox box = (HBox) center;
        if (localView != null && !box.getChildren().contains(localView)) box.getChildren().add(localView);

        // Initialiser immédiatement la vue locale avec la partie courante
        if (game != null && localView != null) {
            localView.onGameCreated(game);
        }
    }

    private void checkMemorySwitch() {
        Game g = controller.getGame();
        if (!(g instanceof MemoryGame)) return;
        MemoryGame mg = (MemoryGame) g;
        // Cas Game Over: couper la vue locale et afficher un écran de fin
        if (mg.isLost()) {
            memoryLocalActivated = true;
            showMemoryGameOver();
            if (memoryCheck != null) memoryCheck.stop();
            return;
        }
        if (!mg.isMemorizing() && !memoryLocalActivated) {
            memoryLocalActivated = true;
            // Créer localView si besoin, et n'afficher que la vue locale au centre
            if (localView == null) {
                localView = new LocalMazeView(controller, estLibre);
                localView.setMaxWidth(360);
                localView.setExternalControl(true);
                localView.onGameCreated(g);
            }
            setCenter(localView); // seule la vue locale au centre
            memoryCheck.stop();
        }
    }

    private void showMemoryGameOver() {
        // Supprimer la vue locale et afficher un écran "GAME OVER"
        VBox over = new VBox(18);
        over.setAlignment(Pos.CENTER);
        Label title = new Label("GAME OVER");
        title.setStyle("-fx-font-size: 54px; -fx-text-fill: white; -fx-font-weight: bold; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.85), 12, 0, 0, 2);");
        Label subtitle = new Label("Le temps est écoulé...");
        subtitle.setStyle("-fx-font-size: 22px; -fx-text-fill: #dddddd; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.85), 10, 0, 0, 1);");
        over.getChildren().addAll(title, subtitle);
        setCenter(over);
        // Afficher aussi une popup et retourner au menu principal à la validation
        Stage s = (Stage) getScene().getWindow();
        PopupOverlay.showInfo(s, "Perdu", "Le temps est écoulé... Retour au menu.", () -> {
            AudioPlayer.stop();
            Menu menu = new Menu(s, false);
            labyrinthe.modele.SceneUtils.replaceRoot(s, menu, getScene().getWidth(), getScene().getHeight());
        });
    }

    public void onKey(KeyEvent e) {
        // Gérer la touche Escape pour retour au menu
        if (e.getCode() == KeyCode.ESCAPE) {
            askBackToMenu();
            e.consume();
            return;
        }

        boolean moved = false;
        if (controller.getGame() != null) {
            if (e.getCode() == KeyCode.UP) { moved = controller.moveUp(); e.consume(); }
            if (e.getCode() == KeyCode.DOWN) { moved = controller.moveDown(); e.consume(); }
            if (e.getCode() == KeyCode.LEFT) { moved = controller.moveLeft(); e.consume(); }
            if (e.getCode() == KeyCode.RIGHT) { moved = controller.moveRight(); e.consume(); }
            if (moved) {
                // Redessiner les deux vues à partir du même Game
                globalView.onExternalMove();
                if (localView != null) localView.redraw();
            }
        }
    }

    public boolean isFreeModeView() { return estLibre; }
    public String getWidthText() { return widthField.getText(); }
    public String getHeightText() { return heightField.getText(); }
    public String getWallPctText() { return wallPctField.getText(); }
    public String getMinDistText() { return minDistField.getText(); }
    public int getTypeIndex() { return typeBox.getSelectionModel().getSelectedIndex(); }

    private URL must(String path) { return labyrinthe.modele.ResourceUtils.must(path); }

    // Local helpers for current param read (used by getCurrentMazeParams)
    private int parseOrDefault(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }
    private int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    /**
     * Récupère les paramètres actuels du labyrinthe depuis les champs de saisie.
     */
    public int[] getCurrentMazeParams() {
        if (!estLibre) return null;
        int w = parseOrDefault(widthField.getText(), 15);
        int h = parseOrDefault(heightField.getText(), 15);
        int pct = clamp(parseOrDefault(wallPctField.getText(), 30), 0, 80);
        return new int[]{w, h, pct};
    }

    public String getCurrentPlayerName() { return null; }

    private void askBackToMenu() {
        Stage s = (Stage) getScene().getWindow();
        PopupOverlay.showConfirm(s, "Retour au menu", "Voulez-vous revenir au menu principal ?", () -> {
            AudioPlayer.stop();
            Menu menu = new Menu(s, false);
            labyrinthe.modele.SceneUtils.replaceRoot(s, menu, getScene().getWidth(), getScene().getHeight());
        }, () -> {});
    }
}


