package labyrinthe.vue;

import java.net.URL;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;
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
    private final TextField widthField = new TextField("15");
    private final TextField heightField = new TextField("15");
    private final TextField wallPctField = new TextField("30");
    private final TextField minDistField = new TextField("10");
    private final ComboBox<String> typeBox = new ComboBox<>();
    private final TextField nameField = new TextField("Player1");
    private final Button generateBtn = new Button("Générer");
    private final Button muteBtn = new Button("Mute/Song");

    public GameScreen(boolean estLibre) {
        this.estLibre = estLibre;
        AudioPlayer.playTheme();

        // Background full-screen image like other views
        Image bg = new Image(must("/images/fullground.png").toExternalForm(), false);
        ImageView bgView = new ImageView(bg);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(true);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());
        getChildren().add(0, bgView);

        // Use game stylesheet so HUD/buttons/labels match the design
        getStylesheets().add(must("/styles/game.css").toExternalForm());

        Image logoImg = new Image(must("/images/logo.png").toExternalForm(), 300, 120, true, true);
        ImageView logoTop = new ImageView(logoImg);
        logoTop.setPreserveRatio(true);
        HBox logoBar = new HBox(logoTop);
        logoBar.setAlignment(Pos.TOP_CENTER);
        logoBar.setPadding(new Insets(20, 20, 0, 20));

        FlowPane controls = new FlowPane();
        controls.setHgap(10);
        controls.setVgap(8);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.getStyleClass().add("hud");

        muteBtn.setOnAction(e -> AudioPlayer.toggleMute());
        muteBtn.getStyleClass().add("menu-btn");

        if(estLibre) {
            typeBox.getItems().addAll("Aléatoire", "Parfait");
            typeBox.getSelectionModel().select(0);
            widthField.setPrefColumnCount(4);
            heightField.setPrefColumnCount(4);
            wallPctField.setPrefColumnCount(3);
            minDistField.setPrefColumnCount(3);
            nameField.setPrefColumnCount(8);

            HBox paramsRow = new HBox(10,
                    createParamSlot("Type", typeBox),
                    createParamSlot("Largeur", widthField),
                    createParamSlot("Hauteur", heightField),
                    createParamSlot("% murs", wallPctField),
                    createParamSlot("Distance", minDistField),
                    createParamSlot("Nom", nameField)
            );
            paramsRow.setAlignment(Pos.CENTER_LEFT);

            controls.getChildren().addAll(paramsRow, generateBtn);
            // wire a thin view controller
            labyrinthe.controlleur.GameScreenController viewController = new labyrinthe.controlleur.GameScreenController(this, controller);
            generateBtn.setOnAction(e -> viewController.onGenerate());
            // enable/disable fields based on type
            typeBox.getSelectionModel().selectedIndexProperty().addListener((obs, o, n) -> {
                boolean isPerfect = n != null && n.intValue() == 1;
                wallPctField.setDisable(isPerfect);
                minDistField.setDisable(!isPerfect);
            });
            wallPctField.setDisable(false);
            minDistField.setDisable(true);
        }else {
            // In progression mode, show instructions instead of parameters; they are driven by selection
            controls.getChildren().addAll(
                    new Label("Progression: utilisez les écrans de sélection pour choisir monde et difficulté."),
                    new Label("Appuyez sur L pour la Vue Locale, G pour la Vue Globale.")
            );
        }

        VBox top = new VBox(10, logoBar, controls);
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

        // Local sera instanciée après génération
        setCenter(content);

        // Observer: attach local view when a game is created
        controller.addObserver(new GameObserver() {
            @Override
            public void onGameCreated(Object game) {
                if (game instanceof Game g)
                    attachGame(g);
            }
        });

        // Clavier (redirigé vers un controller de la vue)
        GameScreenController viewController = new GameScreenController(this, controller);
        setOnKeyPressed(viewController::onKeyPressed);
        final javafx.event.EventHandler<KeyEvent> sceneKeyHandler = viewController::onKeyPressed;
        sceneProperty().addListener((o, oldS, newS) -> {
            if (oldS != null) oldS.removeEventFilter(KeyEvent.KEY_PRESSED, sceneKeyHandler);
            if (newS != null) {
                newS.addEventFilter(KeyEvent.KEY_PRESSED, sceneKeyHandler);
                javafx.application.Platform.runLater(this::requestFocus);
            }
        });

        // En mode progression, générer automatiquement à partir de la configuration active
        if (!estLibre) generateMaze();
        else {
            // Auto-génération par défaut au lancement du mode libre pour éviter l'écran vide
            generateMaze();
        }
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

    // Doit être appelée une fois la partie prête dans MazeView
    public void attachGame(Game game) {
        controller.setGame(game);

        // Supprimer l'ancienne vue locale si elle existe
        if (localView != null) {
            Node center = getCenter();
            if (center instanceof HBox) {
                HBox box = (HBox) center;
                box.getChildren().remove(localView);
                // Also detach the old local view from controller observers to avoid duplicate notifications
                controller.removeObserver(localView);
            }
        }

        // Créer une nouvelle vue locale selon l'étape
        labyrinthe.modele.PlayConfig cfg = labyrinthe.modele.SaveSession.getConfig();
        int stage = (cfg != null ? cfg.stageStep : (estLibre ? 3 : 1));
        boolean enableLocal = estLibre || stage == 3 || stage == 6;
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

        // Ajouter la nouvelle vue locale
        HBox box = (HBox) center;
        if (localView != null) box.getChildren().add(localView);

        // Initialiser immédiatement la vue locale avec la partie courante (ou sinon ça reste vide ici)
        if (game != null && localView != null) {
            localView.onGameCreated(game);
        }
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

    public void generateMaze() {
        if (labyrinthe.modele.SaveSession.getProgressMode() == labyrinthe.modele.GameProgressMode.MEMORY) {
            if (controller instanceof DefaultGameController dgc) {
                dgc.generateMemoryGame();
            }
            return; // Important : on s'arrête ici !
        }
        // Initialisation des variables du labyrinthe
        int w = 0;       // largeur
        int h = 0;       // hauteur
        int pct = 0;     // pourcentage de murs
        String name = ""; // nom du joueur (non utilisé à la génération)

        // Si le mode libre est activé, on récupère les valeurs depuis les champs de saisie
        labyrinthe.modele.PlayConfig cfg = labyrinthe.modele.SaveSession.getConfig();
        if (estLibre) {
            w = parseOrDefault(widthField.getText(), 15);
            h = parseOrDefault(heightField.getText(), 15);
            // Type de labyrinthe en mode libre
            int typeIdx = typeBox.getSelectionModel().getSelectedIndex();
            boolean isPerfect = (typeIdx == 1);
            if (isPerfect) {
                int minDist = clamp(parseOrDefault(minDistField.getText(), 10), 1, w * h);
                // Enregistrer une config temporaire pour indiquer le type PERFECT et la distance
                labyrinthe.modele.PlayConfig freeCfg = new labyrinthe.modele.PlayConfig(
                        0, "free", w, h,
                        labyrinthe.modele.PlayConfig.MazeType.PERFECT, null, minDist,
                        3, null
                );
                labyrinthe.modele.SaveSession.setConfig(freeCfg);
                pct = 0; // ignoré en PERFECT
            } else {
                pct = clamp(parseOrDefault(wallPctField.getText(), 30), 0, 80);
                labyrinthe.modele.PlayConfig freeCfg = new labyrinthe.modele.PlayConfig(0, "free", w, h, pct, 3);
                labyrinthe.modele.SaveSession.setConfig(freeCfg);
            }
        } else if (cfg != null) {
            w = cfg.width;
            h = cfg.height;
            pct = cfg.wallPercent;
            // pas de pseudo transmis à la génération
        } else {
            w = 15; h = 15; pct = 30;
        }

        // Delegate actual generation to the controller.
        controller.generateGame(w, h, pct);

        // La vue locale sera créée via onGameCreated -> attachGame
    }

    private int parseOrDefault(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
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
    /*public void startFatherMode() {
        if (!(controller instanceof DefaultGameController)) return;

        if (controller.getGame() == null) {
            generateMaze();
        } else {
            controller.getGame().stopEnfantTimer();
        }

        globalView.getCanvas().setFatherMode(true);
    }*/

    public String getCurrentPlayerName() { return null; }

    /**
     * Affiche une boîte de dialogue demandant si l'utilisateur veut retourner au menu.
     * Si oui, retourne au menu principal.
     */
    private void askBackToMenu() {
        Stage s = (Stage) getScene().getWindow();
        PopupOverlay.showConfirm(s, "Retour au menu", "Voulez-vous revenir au menu principal ?", () -> {
            AudioPlayer.stop();
            Menu menu = new Menu(s, false);
            labyrinthe.modele.SceneUtils.replaceRoot(s, menu, getScene().getWidth(), getScene().getHeight());
        }, () -> {});
    }
}


