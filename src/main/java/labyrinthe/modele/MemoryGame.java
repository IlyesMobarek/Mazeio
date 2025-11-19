package labyrinthe.modele;

public class MemoryGame extends StandardGame {

    private static final int MEMO_TIME = 15;
    private static final int PLAY_TIME = 30;

    private boolean isMemorizing = true;
    private boolean lost = false;

    public MemoryGame(Player player, Maze maze) {
        super(player, maze);
    }

    @Override
    public void startTimer() {
        super.startTimer();
    }

    @Override
    public String getFormattedTime() {
        int current = getElapsedSeconds();

        if (current < MEMO_TIME) {
            isMemorizing = true;
            int rest = MEMO_TIME - current;
            return "MÉMORISEZ ! " + rest + "s";
        }
        else if (current < MEMO_TIME + PLAY_TIME) {
            isMemorizing = false;
            int rest = (MEMO_TIME + PLAY_TIME) - current;
            return "TROUVEZ LE BÉBÉ : " + rest + "s";
        }
        else {
            lost = true;
            stopTimer();
            return "PERDUUU !";
        }
    }

    public boolean isMemorizing() { return isMemorizing; }
    public boolean isLost() { return lost; }
}