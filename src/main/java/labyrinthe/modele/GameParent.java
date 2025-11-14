package labyrinthe.modele;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

/**
 * Mode de jeu où :
 * - le joueur se déplace manuellement,
 * - l'enfant se déplace automatiquement dans le labyrinthe.
 */
public class GameFather implements Game {

    private final MazeFather maze;
    private final Player player;
    private Position enfantPosition;
    private boolean modeChercheEnfant = false;
    private Timeline enfantTimer;

    /**
     * Constructeur du mode père/enfant.
     *
     * @param maze   le labyrinthe du jeu
     * @param player le joueur contrôlé
     */
    public GameFather(MazeFather maze, Player player) {
        this.maze = maze;
        this.player = player;
        this.player.setGameFather(this);
    }

    /**
     * Initialise le mode "cherche enfant" en plaçant l'enfant
     * sur la sortie et en lançant son déplacement automatique.
     */
    public void initModeChercheEnfant() {
        if (maze == null || player == null) return;

        enfantPosition = maze.getExit();
        maze.setEnfantPosition(enfantPosition);
        modeChercheEnfant = true;

        if (player.getPosition().equals(enfantPosition)) {
            stopEnfantTimer();
            onGameWon();
            return;
        }

        startEnfantTimer();
    }

    /**
     * Lance le timer qui déplace automatiquement l'enfant.
     */
    private void startEnfantTimer() {
        enfantTimer = new Timeline(new KeyFrame(Duration.seconds(0.5), e -> moveEnfant()));
        enfantTimer.setCycleCount(Timeline.INDEFINITE);
        enfantTimer.play();
    }

    /**
     * Arrête le déplacement automatique de l'enfant.
     */
    public void stopEnfantTimer() {
        if (enfantTimer != null) enfantTimer.stop();
    }

    /**
     * Déplace l'enfant aléatoirement dans le labyrinthe.
     */
    public void moveEnfant() {
        if (!modeChercheEnfant || maze == null) return;

        int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        java.util.Random rand = new java.util.Random();

        for (int i = 0; i < directions.length; i++) {
            int[] dir = directions[rand.nextInt(directions.length)];
            Position newPos = new Position(
                    enfantPosition.getX() + dir[0],
                    enfantPosition.getY() + dir[1]
            );

            if (maze.isFree(newPos)) {
                enfantPosition = newPos;
                maze.setEnfantPosition(enfantPosition);
                break;
            }
        }

        if (player.getPosition().equals(enfantPosition)) {
            stopEnfantTimer();
            onGameWon();
        }
    }

    /**
     * Appelé lorsque le joueur atteint l'enfant.
     */
    private void onGameWon() {
        System.out.println("Le père a retrouvé l'enfant.");
    }

    public boolean isModeChercheEnfant() {
        return modeChercheEnfant;
    }

    public Position getEnfantPosition() {
        return enfantPosition;
    }

    public void setEnfantPosition(Position pos) {
        this.enfantPosition = pos;
        if (maze != null) maze.setEnfantPosition(pos);
    }
}
