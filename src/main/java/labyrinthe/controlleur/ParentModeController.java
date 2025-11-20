package labyrinthe.controlleur;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;

/**
 * Ancien contrôleur expérimental pour un mode parent basé sur FXML.
 * Conservé comme référence ; le gameplay parent réel est désormais géré par {@link DefaultGameController}.
 */
@Deprecated
public class ParentModeController {
/*
    @FXML
    private Pane rootPane; // racine FXML (fx:id="rootPane")

    @FXML
    private Node playerNode; // remplacer par l'élément FXML du joueur (ImageView, Circle, etc.)

    private double vx = 0, vy = 0;
    private final double SPEED = 200; // pixels / seconde

    private AnimationTimer timer;
    private long last = 0;

    @FXML
    public void initialize() {
        Platform.runLater(() -> {
            Scene scene = rootPane.getScene();
            if (scene == null) return;
            attachKeyHandlers(scene);
            startGameLoop();
            scene.requestFocus(); // forcer le focus sur la scene pour recevoir les touches
        });
    }

    private void attachKeyHandlers(Scene scene) {
        scene.addEventHandler(KeyEvent.KEY_PRESSED, e -> {
            KeyCode c = e.getCode();
            switch (c) {
                case UP, W -> vy = -1;
                case DOWN, S -> vy = 1;
                case LEFT, A -> vx = -1;
                case RIGHT, D -> vx = 1;
                case ESCAPE -> pauseGame();
                default -> { }
            }
            e.consume();
        });

        scene.addEventHandler(KeyEvent.KEY_RELEASED, e -> {
            KeyCode c = e.getCode();
            switch (c) {
                case UP, W, DOWN, S -> vy = 0;
                case LEFT, A, RIGHT, D -> vx = 0;
                default -> { }
            }
            e.consume();
        });
    }

    private void startGameLoop() {
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (last == 0) { last = now; return; }
                double dt = (now - last) / 1_000_000_000.0;
                last = now;
                update(dt);
            }
        };
        timer.start();
    }

    private void update(double dt) {
        // normaliser pour éviter la vitesse plus élevée en diagonale
        double len = Math.hypot(vx, vy);
        double nx = len > 0 ? vx / len : 0;
        double ny = len > 0 ? vy / len : 0;

        double dx = nx * SPEED * dt;
        double dy = ny * SPEED * dt;

        if (playerNode != null) {
            // utiliser translate pour déplacer l'affichage ; si vous avez une classe Player, adaptez ici
            playerNode.setTranslateX(playerNode.getTranslateX() + dx);
            playerNode.setTranslateY(playerNode.getTranslateY() + dy);
        }
    }

    private void pauseGame() {
        // implémenter pause si nécessaire
        if (timer != null) timer.stop();
    }

    public void resumeGame() {
        if (timer != null) {
            last = 0;
            timer.start();
        }
    }

    public void stop() {
        if (timer != null) timer.stop();
    }*/
}
