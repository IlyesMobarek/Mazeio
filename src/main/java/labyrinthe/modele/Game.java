package labyrinthe.modele;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

public class Game {
    private final Player player;
    private final Maze maze;
    private int step = 1;

    private int elapsedSeconds = 0;   // temps écoulé en secondes
    private Timeline timer;           // chronomètre JavaFX
    private boolean finished = false;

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
    }

    public boolean isFinished() { return finished; }

    public String getFormattedTime() {
        int minutes = elapsedSeconds / 60;
        int seconds = elapsedSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    // Simule un timer sans JavaFX
    public void initTimerForTest() {
        this.elapsedSeconds = 0;
    }

    // Simule le passage du temps
    public void simulateTimeForTest(int seconds) {
        this.elapsedSeconds = seconds;
    }

}
