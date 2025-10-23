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
    private final TextField widthField = new TextField("15");
    private final TextField heightField = new TextField("15");
    private final TextField wallPctField = new TextField("30");
    private final TextField nameField = new TextField("Player1");
    private final Button generateBtn = new Button("Générer");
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

        StackPane canvasContainer = new StackPane();
        canvas.getStyleClass().add("maze-canvas");
        StackPane.setAlignment(canvas, Pos.CENTER);
        canvasContainer.getChildren().add(canvas);
        canvas.widthProperty().bind(canvasContainer.widthProperty());
        canvas.heightProperty().bind(canvasContainer.heightProperty());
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

        generateBtn.setOnAction(e -> generateMaze());

        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                askBackToMenu();
                return;
            }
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
        });

        sceneProperty().addListener((obs, oldS, newS) -> {
            if (newS != null && newS.getWindow() instanceof Stage s) {
                s.setFullScreen(true);
                s.setFullScreenExitHint("");
            }
        });

        widthProperty().addListener((o, a, b) -> requestLayout());
        heightProperty().addListener((o, a, b) -> requestLayout());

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
        } else {
            statusText.setText("Position " + game.getPlayer().getPosition());
        }
    }

    public void redraw() {
        if (game != null) canvas.draw(game.getMaze(), game.getPlayer());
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

        // Génération du labyrinthe avec les paramètres obtenus
        MazeGenerator gen = new MazeGenerator();
        Maze maze = gen.build(w, h, pct);

        // Création du joueur à la position d'entrée du labyrinthe
        Player player = new Player(name, maze.getEntry());
        this.game = new Game(player, maze);

        // Affichage du labyrinthe sur le canvas
        canvas.resetMemory(maze);
        // If PlayConfig is present, enforce stage step
        if (cfg != null) canvas.setStageStep(cfg.stageStep);
        else canvas.setStageStep(game.getStep());
        canvas.draw(maze, player);

        if (onGameCreated != null) onGameCreated.onGameCreated(this.game);

        // Mise à jour du texte de statut
        statusText.setText("Labyrinthe " + w + "x" + h + " murs " + pct + "%");

        // Démarrage du chronomètre de jeu
        game.startTimer();
        startUITimer();

        // Focus sur la vue pour capter les événements clavier
        requestFocus();
    }

    private void startUITimer() {
        if (uiTimer != null) uiTimer.stop();
        uiTimer = new Timeline(new KeyFrame(Duration.seconds(1), e ->
                timeLabel.setText(game.getFormattedTime())));
        uiTimer.setCycleCount(Timeline.INDEFINITE);
        uiTimer.play();
    }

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
                Scene menuScene = new Scene(menu, getWidth(), getHeight());
                s.setScene(menuScene);
                s.setFullScreen(true);
                s.setFullScreenExitHint("");
            }
        });
    }

    private int parseOrDefault(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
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
