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

public class MazeView extends BorderPane {
    private boolean estLibre;
    private Profil profil;
    
    private final Text statusText = new Text("Prêt.");
    private final Label timeLabel = new Label("00:00");
    private final MazeCanvas canvas = new MazeCanvas();
    // Contrôles de bascule retirés : affichage simultané dans GameScreen
    private Game game;
    private Timeline uiTimer;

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

    // Note: generation button lives in the parent view (GameScreen).
    // MazeView exposes generateMaze(...) public methods to be called externally.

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
                    // Record completion if in progression via SaveSession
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
                        // En mode libre, récupérer les paramètres depuis GameScreen si disponible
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
                                // S'assurer que le Game est réattaché à la vue locale
                                gameScreen.attachGame(game);
                                return;
                            }
                        }else{
                            // Si on ne trouve pas GameScreen ou ses paramètres, utiliser les valeurs par défaut
                            generateMaze();
                        }
                    } else {
                        // Back to World select after completion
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

        // (stabilité Linux) pas de forçage plein écran ici, ni de relayout sur changement taille

        generateMaze();
        
        
        javafx.application.Platform.runLater(this::requestFocus);
    }

    // ——— API externe (contrôleur/vues combinées) ———
    public interface GameCreatedListener { void onGameCreated(Game game); }
    private GameCreatedListener onGameCreated;
    private boolean externalControl = false; // si true, les flèches sont gérées ailleurs

    public void setOnGameCreated(GameCreatedListener l) {
        this.onGameCreated = l;
        if (l != null && game != null) l.onGameCreated(game);
    }

    public void setExternalControl(boolean enabled) { this.externalControl = enabled; }
    public Game getGame() { return game; }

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
                // En mode libre, récupérer les paramètres depuis GameScreen si disponible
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
                        // S'assurer que le Game est réattaché à la vue locale
                        gameScreen.attachGame(game);
                        return;
                    }
                }
                // Si on ne trouve pas GameScreen ou ses paramètres, utiliser les valeurs par défaut
                generateMaze();
                
            } else {
                // Back to World select after completion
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

    public void redraw() {
        if (game != null) canvas.draw(game.getMaze(), game.getPlayer());
    }

    /**
     * Génère un labyrinthe avec des paramètres fournis (appelé depuis GameScreen).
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
     * Génère un labyrinthe en utilisant la configuration ou des valeurs par défaut.
     */
    public void generateMaze() {
        labyrinthe.modele.PlayConfig cfg = labyrinthe.modele.SaveSession.getConfig();
        if (estLibre) {
            // mode libre : valeurs par défaut si aucune config
            generateMaze(15, 15, 30, profil != null ? profil.getNom() : "Player1");
        } else if (cfg != null) {
            generateMaze(cfg.width, cfg.height, cfg.wallPercent, "Joueur");
        } else {
            generateMaze(15, 15, 30, "Joueur");
        }
    }

    

    private void startUITimer() {
        if (uiTimer != null) uiTimer.stop();
        uiTimer = new Timeline(new KeyFrame(Duration.seconds(1), e ->
                timeLabel.setText(game.getFormattedTime())));
        uiTimer.setCycleCount(Timeline.INDEFINITE);
        uiTimer.play();
    }


    public MazeCanvas getCanvas() {
        return canvas;
    }

    private int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
}
