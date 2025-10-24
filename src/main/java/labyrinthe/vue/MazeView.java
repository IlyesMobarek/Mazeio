package labyrinthe.vue;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.Node;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import labyrinthe.controlleur.MazeCanvas;
import labyrinthe.controlleur.MazeCanvas.ViewMode;
import labyrinthe.modele.*;

import java.net.URL;

/**
 * Grande vue du jeu qui affiche le labyrinthe complet et le joueur sur un {@link MazeCanvas}.<br>
 * Elle montre aussi le temps qui passe et un message d'état. Les flèches du clavier peuvent être gérées ici
 * ou par un autre écran quand on affiche deux vues côte à côte.
 */
public class MazeView extends BorderPane {
    /** vrai si on est en mode libre (paramètres par défaut) */
    private boolean estLibre;
    /** petit profil utilisé en mode libre pour le nom du joueur */
    private Profil profil;

    /** texte d'état (ex: position, victoire) */
    private final Text statusText = new Text("Prêt.");
    /** étiquette du temps au format mm:ss */
    private final Label timeLabel = new Label("00:00");
    /** surface de dessin pour le labyrinthe */
    private final MazeCanvas canvas = new MazeCanvas();
    /** la partie en cours (joueur + labyrinthe) */
    private Game game;
    /** timer UI pour mettre à jour l'horloge chaque seconde */
    private Timeline uiTimer;

    /**
     * Crée la grande vue du labyrinthe.<br>
     * Prépare le fond, place le {@link MazeCanvas}, la barre du bas, charge les images,
     * et branche les touches pour bouger le joueur si besoin.
     *
     * @param estLibre {@code true} pour le mode libre, {@code false} pour le mode progression
     */
    public MazeView(boolean estLibre) {
        this.estLibre = estLibre;
        if(!estLibre) {
            this.profil = new Profil("aubin");
        }
        setPadding(new Insets(10));

        Image bg = new Image(must("/images/fullground.png").toExternalForm(), false);
        ImageView bgView = new ImageView(bg);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(true);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());
        getChildren().add(0, bgView);

        StackPane canvasContainer = new StackPane();
        canvas.setManaged(false);
        canvas.getStyleClass().add("maze-canvas");
        StackPane.setAlignment(canvas, Pos.CENTER);
        canvasContainer.getChildren().add(canvas);
        canvas.setWidth(canvasContainer.getWidth());
        canvas.setHeight(canvasContainer.getHeight());

        canvasContainer.widthProperty().addListener((obs, oldW, newW) -> {
            canvas.setWidth(newW.doubleValue());
        });
        canvasContainer.heightProperty().addListener((obs, oldH, newH) -> {
            canvas.setHeight(newH.doubleValue());
        });

        VBox.setVgrow(canvasContainer, Priority.ALWAYS);
        BorderPane.setAlignment(canvasContainer, Pos.CENTER);
        setCenter(canvasContainer);
        BorderPane.setMargin(canvasContainer, new Insets(10));

        HBox bottom = new HBox(20);
        bottom.setAlignment(Pos.CENTER_LEFT);
        bottom.getStyleClass().add("footer");
        bottom.getChildren().addAll(new Label("Temps:"), timeLabel, statusText);
        setBottom(bottom);

        getStylesheets().add(must("/styles/game.css").toExternalForm());

        Image playerSprite = new Image(must("/images/pers1.png").toExternalForm());
        Image exitSprite = new Image(must("/images/bebe.png").toExternalForm());
        Image wall = new Image(must("/images/case.png").toExternalForm());
        Image ground = new Image(must("/images/terre.png").toExternalForm());
        Image mosa = new Image(must("/images/mosa.png").toExternalForm());
        canvas.setSprites(playerSprite, exitSprite);
        canvas.setTextures(wall, ground);
        canvas.setBackgroundTile(mosa);

        // Note: le bouton de génération est dans GameScreen (affichage combiné).
        // MazeView expose generateMaze(...) pour être pilotée de l'extérieur.

        setOnKeyPressed(e -> {
            // flèches gérées dans GameScreen si affichage combiné
            if (externalControl) return;
            if (game == null) return;
            boolean moved = false;
            if (e.getCode() == KeyCode.UP) moved = game.getPlayer().move(0, -1, game.getMaze());
            if (e.getCode() == KeyCode.DOWN) moved = game.getPlayer().move(0, 1, game.getMaze());
            if (e.getCode() == KeyCode.LEFT) moved = game.getPlayer().move(-1, 0, game.getMaze());
            if (e.getCode() == KeyCode.RIGHT) moved = game.getPlayer().move(1, 0, game.getMaze());
            if (moved) {
                canvas.draw(game.getMaze(), game.getPlayer());
                if (game.getPlayer().getPosition().equals(game.getMaze().getExit())) {
                    game.stopTimer();
                    statusText.setText("Sortie atteinte.");
                    // En mode progression, on enregistre la victoire
                    labyrinthe.modele.PlayConfig cfgDone = labyrinthe.modele.SaveSession.getConfig();
                    labyrinthe.modele.Save active = labyrinthe.modele.SaveSession.get();
                    if (!estLibre && cfgDone != null && active != null) {
                        active.recordCompletion(cfgDone.worldIndex, cfgDone.difficulty, game.getElapsedSeconds(), null);
                        try {
                            new labyrinthe.modele.SaveManager().saveSlot(labyrinthe.modele.SaveSession.getSlotIndex(), active);
                        } catch (Exception ignored) {}
                    }
                    Alert a = new Alert(Alert.AlertType.INFORMATION, "Sortie atteinte en " + game.getFormattedTime());
                    a.setHeaderText("Victoire");
                    a.showAndWait();
                    if(estLibre) {
                        // Mode libre : relance immédiate avec mêmes réglages si dispos
                        Node parent = getParent();
                        while (parent != null && !(parent instanceof GameScreen)) {
                            parent = parent.getParent();
                        }
                        if (parent instanceof GameScreen) {
                            GameScreen gameScreen = (GameScreen) parent;
                            int[] params = gameScreen.getCurrentMazeParams();
                            String playerName = gameScreen.getCurrentPlayerName();
                            if (params != null) {
                                generateMaze(params[0], params[1], params[2], playerName);
                                // rattache la partie à la vue locale
                                gameScreen.attachGame(game);
                                return;
                            }
                        } else {
                            generateMaze();
                        }
                    } else {
                        // Mode progression : retour au choix de monde
                        Stage s = (Stage) getScene().getWindow();
                        WorldSelectView w = new WorldSelectView(active != null ? active : new labyrinthe.modele.Save("temp","temp",3));
                        Scene sc = new Scene(w, getWidth(), getHeight());
                        s.setScene(sc);
                        s.setFullScreen(true);
                        s.setFullScreenExitHint("");
                    }
                } else {
                    statusText.setText("Position " + game.getPlayer().getPosition());
                }
            }
        });

        // pas de forçage plein écran ici

        generateMaze();
        javafx.application.Platform.runLater(this::requestFocus);
    }

    // ——— API externe (contrôleur/vues combinées) ———

    /**
     * Écouteur appelé quand une nouvelle partie est prête.
     */
    public interface GameCreatedListener { void onGameCreated(Game game); }

    /** callback pour prévenir le parent qu'un {@link Game} est prêt */
    private GameCreatedListener onGameCreated;
    /** si {@code true}, les flèches sont gérées ailleurs (ex: par GameScreen) */
    private boolean externalControl = false; // si true, les flèches sont gérées ailleurs

    /**
     * Définit le callback appelé quand une partie est créée.<br>
     * Si une partie existe déjà, on appelle le callback tout de suite.
     *
     * @param l écouteur à enregistrer
     */
    public void setOnGameCreated(GameCreatedListener l) {
        this.onGameCreated = l;
        if (l != null && game != null) l.onGameCreated(game);
    }

    /**
     * Active ou désactive le contrôle externe des flèches.
     *
     * @param enabled {@code true} pour laisser un autre écran gérer les flèches
     */
    public void setExternalControl(boolean enabled) { this.externalControl = enabled; }

    /**
     * Donne la partie en cours.
     *
     * @return le {@link Game} courant, ou {@code null} si rien n'est créé
     */
    public Game getGame() { return game; }

    /**
     * À appeler quand le joueur a bougé depuis l'extérieur (ex: via GameScreen).<br>
     * Redessine, vérifie la sortie et gère la victoire selon le mode.
     */
    public void onExternalMove() {
        if (game == null) return;
        canvas.draw(game.getMaze(), game.getPlayer());
        if (game.getPlayer().getPosition().equals(game.getMaze().getExit())) {
            game.stopTimer();
            statusText.setText("Sortie atteinte.");
            labyrinthe.modele.PlayConfig cfgDone = labyrinthe.modele.SaveSession.getConfig();
            labyrinthe.modele.Save active = labyrinthe.modele.SaveSession.get();
            if (!estLibre && cfgDone != null && active != null) {
                active.recordCompletion(cfgDone.worldIndex, cfgDone.difficulty, game.getElapsedSeconds(), null);
                try { new labyrinthe.modele.SaveManager().saveSlot(labyrinthe.modele.SaveSession.getSlotIndex(), active); } catch (Exception ignored) {}
            }
            Alert a = new Alert(Alert.AlertType.INFORMATION, "Sortie atteinte en " + game.getFormattedTime());
            a.setHeaderText("Victoire");
            a.showAndWait();

            if(estLibre) {
                // relance en mode libre si possible
                Node parent = getParent();
                while (parent != null && !(parent instanceof GameScreen)) {
                    parent = parent.getParent();
                }
                if (parent instanceof GameScreen) {
                    GameScreen gameScreen = (GameScreen) parent;
                    int[] params = gameScreen.getCurrentMazeParams();
                    String playerName = gameScreen.getCurrentPlayerName();
                    if (params != null) {
                        generateMaze(params[0], params[1], params[2], playerName);
                        gameScreen.attachGame(game);
                        return;
                    }
                }
                generateMaze();

            } else {
                // retour au menu des mondes
                Stage s = (Stage) getScene().getWindow();
                WorldSelectView w = new WorldSelectView(active != null ? active : new labyrinthe.modele.Save("temp","temp",3));
                Scene sc = new Scene(w, getWidth(), getHeight());
                s.setScene(sc);
                s.setFullScreen(true);
                s.setFullScreenExitHint("");
            }
        } else {
            statusText.setText("Position " + game.getPlayer().getPosition());
        }
    }

    /**
     * Redessine le labyrinthe si une partie existe.
     */
    public void redraw() {
        if (game != null) canvas.draw(game.getMaze(), game.getPlayer());
    }

    /**
     * Génère un nouveau labyrinthe avec des paramètres précis et crée une partie.<br>
     * Réinitialise la mémoire d'exploration, règle l'étape d'affichage, lance le timer et notifie l'écouteur.
     *
     * @param w largeur du labyrinthe
     * @param h hauteur du labyrinthe
     * @param pct pourcentage de murs (0..100)
     * @param name nom du joueur (si vide, {@code "Player1"})
     */
    public void generateMaze(int w, int h, int pct, String name) {
        labyrinthe.modele.PlayConfig cfg = labyrinthe.modele.SaveSession.getConfig();
        // génération
        MazeGenerator gen = new MazeGenerator();
        Maze maze = gen.build(w, h, pct);
        Player player = new Player(name == null || name.isBlank() ? "Player1" : name, maze.getEntry());
        this.game = new Game(player, maze);

        // affichage
        canvas.resetMemory(maze);
        if (cfg != null) canvas.setStageStep(cfg.stageStep);
        else canvas.setStageStep(game.getStep());
        canvas.draw(maze, player);

        if (onGameCreated != null) onGameCreated.onGameCreated(game);

        statusText.setText("Labyrinthe " + w + "x" + h + " murs " + pct + "%");

        game.startTimer();
        startUITimer();

        requestFocus();
    }

    /**
     * Génère un labyrinthe en utilisant la configuration active (progression) ou des valeurs par défaut (libre).
     */
    public void generateMaze() {
        labyrinthe.modele.PlayConfig cfg = labyrinthe.modele.SaveSession.getConfig();
        if (estLibre) {
            generateMaze(15, 15, 30, profil != null ? profil.getNom() : "Player1");
        } else if (cfg != null) {
            generateMaze(cfg.width, cfg.height, cfg.wallPercent, "Joueur");
        } else {
            generateMaze(15, 15, 30, "Joueur");
        }
    }

    /**
     * Démarre le timer d'interface qui met à jour l'affichage du temps chaque seconde.
     */
    private void startUITimer() {
        if (uiTimer != null) uiTimer.stop();
        uiTimer = new Timeline(new KeyFrame(Duration.seconds(1), e ->
                timeLabel.setText(game.getFormattedTime())));
        uiTimer.setCycleCount(Timeline.INDEFINITE);
        uiTimer.play();
    }

    /**
     * Donne le canvas qui dessine la carte.
     *
     * @return le {@link MazeCanvas}
     */
    public MazeCanvas getCanvas() {
        return canvas;
    }

    /**
     * Force une valeur à rester entre un minimum et un maximum.
     *
     * @param v valeur
     * @param min minimum
     * @param max maximum
     * @return la valeur bornée dans [{@code min}, {@code max}]
     */
    private int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    /**
     * Charge une ressource intégrée et lève une erreur claire si elle est introuvable.
     *
     * @param path chemin de ressource (ex: {@code "/images/pers1.png"})
     * @return l'URL de la ressource
     * @throws IllegalStateException si la ressource n'existe pas
     */
    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
}
