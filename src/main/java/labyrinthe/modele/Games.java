package labyrinthe.modele;

public interface Games {
    public interface IGame {

        Player getPlayer();
        Maze getMaze();

        int getStep();
        void setStep(int step);

        int getElapsedSeconds();

        void startTimer();
        void stopTimer();

        boolean isFinished();

        String getFormattedTime();
    }

}
