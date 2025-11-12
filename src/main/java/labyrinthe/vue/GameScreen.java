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
import labyrinthe.modele.Game;
import labyrinthe.modele.Maze;
import labyrinthe.modele.MazeGenerator;
import labyrinthe.modele.Player;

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
    private final TextField nameField = new TextField("Player1");
    private final Button generateBtn = new Button("Générer");

    public GameScreen(boolean estLibre) {
        this.estLibre = estLibre;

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
        if(estLibre) {
            widthField.setPrefColumnCount(4);
            heightField.setPrefColumnCount(4);
            wallPctField.setPrefColumnCount(3);
            nameField.setPrefColumnCount(8);

            HBox paramsRow = new HBox(10,
                    createParamSlot("Largeur", widthField),
                    createParamSlot("Hauteur", heightField),
                    createParamSlot("% murs", wallPctField),
                    createParamSlot("Nom", nameField)
            );
            paramsRow.setAlignment(Pos.CENTER_LEFT);

            controls.getChildren().addAll(paramsRow, generateBtn);
            // wire a thin view controller
            labyrinthe.controlleur.GameScreenController viewController = new labyrinthe.controlleur.GameScreenController(this, controller);
            generateBtn.setOnAction(e -> viewController.onGenerate());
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
        controller.addObserver(new labyrinthe.controlleur.GameObserver() {
            @Override public void onGameCreated(labyrinthe.modele.Game game) { attachGame(game); }
        });

        // Clavier (redirigé vers un controller de la vue)
        labyrinthe.controlleur.GameScreenController viewController = new labyrinthe.controlleur.GameScreenController(this, controller);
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

    private VBox createParamSlot(String labelText, TextField field) {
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

        // Créer la vue locale uniquement si autorisée par le mode/étape
        labyrinthe.modele.PlayConfig cfg = labyrinthe.modele.SaveSession.getConfig();
        int stageStep = (!estLibre && cfg != null) ? cfg.stageStep : 1;
        boolean shouldShowLocal = estLibre || stageStep == 3; // Étapes 1 & 2: global seule, Étape 3: global + locale
        if (shouldShowLocal) {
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

        HBox box = (HBox) center;
        if (localView != null) box.getChildren().add(localView);

        // Initialiser immédiatement la vue locale avec la partie courante (si présente)
        if (game != null && localView != null) localView.onGameCreated(game);

        // Étape 3: garder global + locale côte à côte (pas de suppression de la globale)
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
        // Initialisation des variables du labyrinthe
        int w = 0;       // largeur
        int h = 0;       // hauteur
        int pct = 0;     // pourcentage de murs
        String name = ""; // nom du joueur

        // Si le mode libre est activé, on récupère les valeurs depuis les champs de saisie
        labyrinthe.modele.PlayConfig cfg = labyrinthe.modele.SaveSession.getConfig();
        if (estLibre) {
            w = parseOrDefault(widthField.getText(), 15);
            h = parseOrDefault(heightField.getText(), 15);
            pct = clamp(parseOrDefault(wallPctField.getText(), 30), 0, 80);
            // pas de pseudo transmis à la génération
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

    public String getCurrentPlayerName() { return null; }

    /**
     * Affiche une boîte de dialogue demandant si l'utilisateur veut retourner au menu.
     * Si oui, retourne au menu principal.
     */
    private void askBackToMenu() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Retour au menu");
        alert.setHeaderText("Quitter la partie");
        alert.setContentText("Voulez-vous revenir au menu principal ?");
        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                Stage s = (Stage) getScene().getWindow();
                Menu menu = new Menu(s, false);
                labyrinthe.modele.SceneUtils.replaceRoot(s, menu, getScene().getWidth(), getScene().getHeight());
            }
        });
    }

    /**
     * Démarre le mode "père cherche enfant" : génère une partie si besoin puis demande au contrôleur d'initialiser le mode.
     */
    public void startFatherMode() {
        if (!(controller instanceof DefaultGameController)) return;
        // If there's no game yet, generate one with current params
        if (controller.getGame() == null) {
            generateMaze();
        }
        ((DefaultGameController) controller).initModeChercheEnfant();
    }
}

