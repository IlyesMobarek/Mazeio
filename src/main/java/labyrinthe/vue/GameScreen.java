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
 * Écran de jeu principal.<br>
 * Affiche deux vues côte à côte : une grande vue globale et une petite vue locale.<br>
 * La vue globale montre toute la carte. La vue locale montre autour du joueur.
 */
public class GameScreen extends BorderPane {
    /** vrai si on est en mode libre (paramètres saisis à la main) */
    private final boolean estLibre;
    /** contrôleur qui fait bouger le joueur dans le jeu */
    private final GameController controller = new DefaultGameController();
    /** vue globale (grand labyrinthe) */
    private final MazeView globalView;
    /** vue locale (petite fenêtre autour du joueur) */
    private LocalMazeView localView;
    /** champs de saisie pour largeur, hauteur, % murs et nom quand mode libre */
    private final TextField widthField = new TextField("15");
    private final TextField heightField = new TextField("15");
    private final TextField wallPctField = new TextField("30");
    private final TextField nameField = new TextField("Player1");
    /** bouton pour générer un labyrinthe en mode libre */
    private final Button generateBtn = new Button("Générer");

    /**
     * Crée l'écran de jeu.<br>
     * Construit l'UI du haut (logo + contrôles), la vue globale et branche le clavier.
     *
     * @param estLibre {@code true} pour le mode libre (paramètres visibles), {@code false} pour le mode progression
     */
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
        } else {
            // Mode progression : on affiche juste des infos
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

        // Quand la partie est prête dans MazeView, on attache la vue locale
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

    /**
     * Attache une nouvelle {@link LocalMazeView} à partir du {@link Game} donné.<br>
     * Retire l'ancienne vue locale si elle existe, puis ajoute la nouvelle à droite.
     *
     * @param game la partie prête (contient joueur + labyrinthe)
     */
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

    /**
     * Gère le clavier pour déplacer le joueur et pour le retour menu.<br>
     * Échap ouvre la demande de retour menu. Flèches déplacent le joueur.
     *
     * @param e l'événement clavier
     */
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

    /**
     * Génère un labyrinthe et lance la partie selon le mode actuel.<br>
     * En mode libre, lit les champs; sinon, lit la config active.
     */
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

        // Déléguer la génération à la vue globale qui gère le canvas et le timer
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

    /**
     * Lit un entier depuis un texte sinon renvoie une valeur par défaut.
     *
     * @param s texte saisi
     * @param def valeur par défaut si le texte n'est pas un nombre
     * @return l'entier parsé ou {@code def}
     */
    private int parseOrDefault(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }

    /**
     * Charge une ressource de l'application.<br>
     * Lève une erreur si elle n'existe pas.
     *
     * @param path chemin vers la ressource (ex: {@code "/images/logo.png"})
     * @return l'URL de la ressource
     * @throws IllegalStateException si la ressource est introuvable
     */
    private URL must(String path) {
        URL url = getClass().
