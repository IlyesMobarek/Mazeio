package labyrinthe.modele;

public class Game {
    private final Player player;
    private final Maze maze;
    private int step = 1;

    public Game(Player player, Maze maze) {
        this.player = player;
        this.maze = maze;
    }

    public Player getPlayer() { return player; }
    public Maze getMaze() { return maze; }
    public int getStep() { return step; }
    public void setStep(int step) { this.step = step; }
}
