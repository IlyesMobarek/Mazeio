package labyrinthe.modele;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

public abstract class GameBase implements Game {

    protected final Player player;
    protected final Maze maze;

    protected int step = 1;

    protected int elapsedSeconds = 0;
    protected Timeline timer;
    protected boolean finished = false;

    public GameBase(Player player, Maze maze) {
        this.player = player;
        this.maze = maze;
    }

    @Override
    public Player getPlayer() {
        return player;
    }

    @Override
    public Maze getMaze() {
        return maze;
    }

    @Override
    public int getStep() {
        return step;
    }

    @Override
    public void setStep(int step) {
        this.step = step;
    }

    @Override
    public int getElapsedSeconds() {
        return elapsedSeconds;
    }

    @Override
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

    @Override
    public void stopTimer() {
        finished = true;
        if (timer != null) timer.stop();
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    public String getFormattedTime() {
        int minutes = elapsedSeconds / 60;
        int seconds = elapsedSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}
