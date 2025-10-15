package labyrinthe.vue;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.util.Duration;
import labyrinthe.controlleur.MazeCanvas;
import labyrinthe.modele.*;

public class MazeView extends BorderPane {

    private final TextField widthField = new TextField("15");
    private final TextField heightField = new TextField("15");
    private final TextField wallPctField = new TextField("30");
    private final TextField nameField = new TextField("Player1");

    private final Button generateBtn = new Button("Générer");
    private final Text statusText = new Text("Prêt.");
    private final Label timeLabel = new Label("⏱ 00:00");

    private final MazeCanvas canvas = new MazeCanvas();
    private Game game;
    private Timeline uiTimer; // pour rafraîchir l'affichage du temps

    public MazeView() {
        setPadding(new Insets(10));

        // Barre du haut
        HBox controls = new HBox(10);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.getChildren().addAll(
                new Label("Largeur:"), widthField,
                new Label("Hauteur:"), heightField,
                new Label("% murs:"), wallPctField,
                new Label("Nom:"), nameField,
                generateBtn
        );
        setTop(controls);

        // Canvas redimensionnable
        StackPane canvasContainer = new StackPane(canvas);
        canvas.widthProperty().bind(canvasContainer.widthProperty());
        canvas.heightProperty().bind(canvasContainer.heightProperty());
        setCenter(canvasContainer);
        BorderPane.setMargin(canvasContainer, new Insets(10));

        // Bas : temps + statut
        HBox bottom = new HBox(20);
        bottom.setAlignment(Pos.CENTER_LEFT);
        bottom.getChildren().addAll(timeLabel, statusText);
        setBottom(bottom);

        generateBtn.setOnAction(e -> generateMaze());

        setOnKeyPressed(e -> {
            if (game == null) return;
            Player p = game.getPlayer();
            Maze m = game.getMaze();
            boolean moved = false;

            if (e.getCode() == KeyCode.UP)    moved = p.move(0, -1, m);
            if (e.getCode() == KeyCode.DOWN)  moved = p.move(0,  1, m);
            if (e.getCode() == KeyCode.LEFT)  moved = p.move(-1, 0,  m);
            if (e.getCode() == KeyCode.RIGHT) moved = p.move(1,  0,  m);

            if (moved) {
                canvas.draw(m, p);
                if (p.getPosition().equals(m.getExit())) {
                    game.stopTimer();
                    statusText.setText("🎉 Sortie atteinte !");
                    Alert a = new Alert(Alert.AlertType.INFORMATION,
                            "Bravo, sortie atteinte en " + game.getFormattedTime());
                    a.setHeaderText("Victoire !");
                    a.showAndWait();
                    generateMaze();

                } else {
                    statusText.setText("Position : " + p.getPosition());
                }
            }
        });

        generateMaze();
        javafx.application.Platform.runLater(this::requestFocus);
    }

    private void generateMaze() {
        int w = parseOrDefault(widthField.getText(), 15);
        int h = parseOrDefault(heightField.getText(), 15);
        int pct = clamp(parseOrDefault(wallPctField.getText(), 30), 0, 80);
        String name = nameField.getText().isBlank() ? "Player1" : nameField.getText();

        MazeGenerator gen = new MazeGenerator();
        Maze maze = gen.generate(w, h, pct);
        Player player = new Player(name, maze.getEntry());
        this.game = new Game(player, maze);

        canvas.draw(maze, player);
        statusText.setText("Labyrinthe " + w + "x" + h + " — murs " + pct + "%");

        // Démarre le chrono
        game.startTimer();
        startUITimer();

        this.requestFocus();
    }

    private void startUITimer() {
        if (uiTimer != null) uiTimer.stop();
        uiTimer = new Timeline(new KeyFrame(Duration.seconds(1), e ->
                timeLabel.setText("⏱ " + game.getFormattedTime())));
        uiTimer.setCycleCount(Timeline.INDEFINITE);
        uiTimer.play();
    }

    private int parseOrDefault(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }
    private int clamp(int v, int min, int max) { return Math.max(min, Math.min(max, v)); }
}
