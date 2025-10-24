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
            controls.getChildren().addAll(
                    new Label("Largeur:"), widthField,
                    new Label("Hauteur:"), heightField,
                    new Label("% murs:"), wallPctField,
                    new Label("Nom:"), nameField,
                    generateBtn
            );
            generateBtn.setOnAction(e -> generateMaze());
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
        globalView = new MazeView(estLibre);
        globalView.setExternalControl(true);

        // Conteneur principal : global à gauche, local à droite
        HBox content = new HBox(10);
        content.setAlignment(Pos.CENTER);
        HBox.setHgrow(globalView, Priority.ALWAYS);
        content.getChildren().add(globalView);

        // Local sera instanciée après génération
        setCenter(content);

        // Callback après que le centre soit en place
        globalView.setOnGameCreated(this::attachGame);

        // Clavier (redirigé vers le contrôleur)
        setOnKeyPressed(this::onKey);
        sceneProperty().addListener((o, a, b) -> {
            if (b != null) {
                b.addEventFilter(KeyEvent.KEY_PRESSED, this::onKey);
                javafx.application.Platform.runLater(this::requestFocus);
            }
        });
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
            }
        }
        
        // Créer une nouvelle vue locale
        localView = new LocalMazeView(game, estLibre);
        localView.setMaxWidth(360);
        localView.setExternalControl(true);
        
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
        box.getChildren().add(localView);
    }

    private void onKey(KeyEvent e) {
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

    private void generateMaze() {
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
            name = nameField.getText().isBlank() ? "Player1" : nameField.getText();
        } else if (cfg != null) {
            w = cfg.width;
            h = cfg.height;
            pct = cfg.wallPercent;
            name = "Joueur";
        } else {
            w = 15; h = 15; pct = 30; name = "Joueur";
        }

        // Delegate actual generation to the global view which owns the canvas and timer.
        globalView.generateMaze(w, h, pct, name);
        
        // Recréer et rattacher la vue locale après génération
        if (controller.getGame() != null) {
            // Supprimer l'ancienne vue locale si elle existe
            if (localView != null) {
                Node center = getCenter();
                if (center instanceof HBox) {
                    HBox box = (HBox) center;
                    if (box.getChildren().size() > 1) {
                        box.getChildren().remove(1);
                    }
                }
            }
            // Créer et attacher une nouvelle vue locale
            localView = new LocalMazeView(controller.getGame(), estLibre);
            localView.setMaxWidth(360);
            localView.setExternalControl(true);
            
            Node center = getCenter();
            if (center instanceof HBox) {
                HBox box = (HBox) center;
                box.getChildren().add(localView);
            }
        }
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

    public String getCurrentPlayerName() {
        if (!estLibre) return null;
        return nameField.getText().isBlank() ? "Player1" : nameField.getText();
    }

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
                Menu menu = new Menu(s);
                Scene menuScene = new Scene(menu, getScene().getWidth(), getScene().getHeight());
                s.setScene(menuScene);
                s.setFullScreen(true);
                s.setFullScreenExitHint("");
            }
        });
    }
}


