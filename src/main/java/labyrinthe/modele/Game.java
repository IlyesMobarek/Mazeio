package labyrinthe.modele;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class Game {
    private final Player player;
    private final Maze maze;
    private int step = 1;

    private int elapsedSeconds = 0;   // temps écoulé en secondes
    private Timeline timer;           // chronomètre JavaFX
    private boolean finished = false;

    private Timeline enfantTimer; // timer pour déplacement auto de l'enfant

    private boolean modeChercheEnfant = false;

    public Game(Player player, Maze maze) {
        this.player = player;
        this.maze = maze;
    }

    public Player getPlayer() { return player; }
    public Maze getMaze() { return maze; }
    public int getStep() { return step; }
    public void setStep(int step) { this.step = step; }

    public int getElapsedSeconds() { return elapsedSeconds; }

    public void startTimer() {
        elapsedSeconds = 0;
        finished = false;
        if (timer != null) timer.stop();

        timer = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> elapsedSeconds++)
        );
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    public void stopTimer() {
        finished = true;
        if (timer != null) timer.stop();
        stopEnfantTimer(); // stoppe aussi le timer de l'enfant
    }

    public boolean isFinished() { return finished; }

    public String getFormattedTime() {
        int minutes = elapsedSeconds / 60;
        int seconds = elapsedSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    /**
     * Lance le timer qui déplace l'enfant automatiquement chaque seconde
     */
    public void startEnfantTimer(Runnable onMove) {
        if (!modeChercheEnfant) return;
        stopEnfantTimer();
        enfantTimer = new Timeline(
            new KeyFrame(Duration.seconds(1), e -> {
                moveEnfantAleatoire();
                if (onMove != null) onMove.run();
            })
        );
        enfantTimer.setCycleCount(Timeline.INDEFINITE);
        enfantTimer.play();
    }

    //stoppe le timer de déplacement automatique de l'enfant
    public void stopEnfantTimer() {
        if (enfantTimer != null) enfantTimer.stop();
        enfantTimer = null;
    }

    public boolean isModeChercheEnfant() {
        return modeChercheEnfant;
    }

    public void setModeChercheEnfant(boolean modeChercheEnfant) {
        this.modeChercheEnfant = modeChercheEnfant;
    }

    // Déplace l'enfant à une position aléatoire adjacente libre
    public void moveEnfantAleatoire() {
        if (!modeChercheEnfant || maze.getEnfantPosition() == null) return;
        Position enfant = maze.getEnfantPosition();
        List<Position> possibles = new ArrayList<>();
        int[][] dirs = { {1,0}, {-1,0}, {0,1}, {0,-1} };
        for (int[] d : dirs) {
            int nx = enfant.getX() + d[0];
            int ny = enfant.getY() + d[1];
            if (maze.isFree(nx, ny) && !(nx == player.getPosition().getX() && ny == player.getPosition().getY())) {
                possibles.add(new Position(nx, ny));
            }
        }
        if (!possibles.isEmpty()) {
            java.util.Random rand = new java.util.Random();
            Position dest = possibles.get(rand.nextInt(possibles.size()));
            maze.setEnfantPosition(dest);
        }
    }
}
