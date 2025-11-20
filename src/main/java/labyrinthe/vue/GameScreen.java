package labyrinthe.vue;

import java.net.URL;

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
			// Panneau de sélection (centré, épuré)
			typeBox.getItems().addAll("Aléatoire", "Parfait");
			typeBox.getSelectionModel().select(0);
			widthField.setPrefColumnCount(4);
			heightField.setPrefColumnCount(4);
			wallPctField.setPrefColumnCount(3);
			minDistField.setPrefColumnCount(3);

			HBox row1 = new HBox(10,
					createParamSlot("Type", typeBox),
					createParamSlot("Largeur", widthField),
					createParamSlot("Hauteur", heightField)
			);
			row1.setAlignment(Pos.CENTER);

			HBox row2 = new HBox(10,
					createParamSlot("% murs", wallPctField),
					createParamSlot("Distance", minDistField)
			);
			row2.setAlignment(Pos.CENTER);

			generateBtn.getStyleClass().add("menu-btn");
			HBox actions = new HBox(12, generateBtn, muteBtn);
			actions.setAlignment(Pos.CENTER);

			VBox controlCard = new VBox(12, row1, row2, actions);
			controlCard.setAlignment(Pos.CENTER);
			controlCard.getStyleClass().add("hud");
			controlCard.setPadding(new Insets(14));
			controlCard.setMaxWidth(740);

			HBox controlsWrapper = new HBox(controlCard);
			controlsWrapper.setAlignment(Pos.CENTER);

			generateBtn.setOnAction(e -> this.viewController.onGenerate());
			typeBox.getSelectionModel().selectedIndexProperty().addListener((obs, o, n) -> {
				boolean isPerfect = n != null && n.intValue() == 1;
				wallPctField.setDisable(isPerfect);
				minDistField.setDisable(!isPerfect);
			});
			wallPctField.setDisable(false);
			minDistField.setDisable(true);

			top = new VBox(10, logoBar, controlsWrapper);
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

        // En mode progression, générer automatiquement à partir de la configuration active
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


