package labyrinthe.modele;

public interface Game {

        Player getPlayer();
        Maze getMaze();

        int getStep();
        void setStep(int step);

        int getElapsedSeconds();

        void startTimer();
        void stopTimer();

        boolean isFinished();
        public boolean isModeStandard();
        public boolean isModeParent();
        public boolean isMotherMode();
        default boolean isFatherMode() { return isModeParent() && !isMotherMode(); }
        String getFormattedTime();

}
