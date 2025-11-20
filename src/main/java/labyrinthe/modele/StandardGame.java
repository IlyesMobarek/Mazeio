package labyrinthe.modele;

public class StandardGame extends GameBase {

    public StandardGame(Player player, Maze maze) {
        super(player, maze);
    }

    @Override
    public boolean isModeStandard() {
        return true;
    }

    @Override
    public boolean isModeParent() {
        return false;
    }

    @Override
    public boolean isMotherMode() {
        return false;
    }

    @Override
    public Maze getMaze() {
        return super.getMaze();
    }

    @Override
    public Player getPlayer() {
        return super.getPlayer();
    }

    @Override
    public int getStep() {
        return super.getStep();
    }

    @Override
    public void setStep(int step) {
        super.setStep(step);
    }

    @Override
    public int getElapsedSeconds() {
        return super.getElapsedSeconds();
    }

    @Override
    public void startTimer() {
        super.startTimer();
    }

    @Override
    public void stopTimer() {
        super.stopTimer();
    }

    @Override
    public boolean isFinished() {
        return super.isFinished();
    }

    @Override
    public String getFormattedTime() {
        return super.getFormattedTime();
    }
}
