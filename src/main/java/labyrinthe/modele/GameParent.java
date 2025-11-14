package labyrinthe.modele;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Mode de jeu où :
 * - le joueur se déplace manuellement,
 * - l'enfant se déplace automatiquement dans le labyrinthe.
 */
public class GameParent implements Game {

    private final MazeFather maze;
    private final Player player;
    private Position enfantPosition;
    private boolean modeChercheEnfant = false;
    private Timeline enfantTimer;
    private boolean isMotherMode = false;
    /**
     * Constructeur du mode père/enfant.
     *
     * @param maze   le labyrinthe du jeu
     * @param player le joueur contrôlé
     */
    public GameParent(MazeFather maze, Player player) {
        this.maze = maze;
        this.player = player;
        this.player.setGameFather(this);
    }

    public GameParent(Player player, MazeFather maze, boolean isMotherMode) {
        this.player = player;
        this.maze = maze;
        this.isMotherMode = isMotherMode;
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
        if (!modeChercheEnfant || maze == null || enfantPosition == null) return;

        Position pPos = player.getPosition();
        int ex = enfantPosition.getX();
        int ey = enfantPosition.getY();

        // Directions possibles
        int[][] dirs = {
                {1, 0},   // droite
                {-1, 0},  // gauche
                {0, 1},   // bas
                {0, -1}   // haut
        };

        // Calcule la distance pour chaque direction
        List<int[]> options = ArrayList<>();

        for (int[] d : dirs) {
            int nx = ex + d[0];
            int ny = ey + d[1];
            int dist = Math.abs(pPos.getX() - nx) + Math.abs(pPos.getY() - ny);
            options.add(new int[]{d[0], d[1], dist});
        }

        // Tri selon mother/père
        if (isMotherMode) {
            options.sort(java.util.Comparator.comparingInt(o -> o[2])); // rapprochement
        } else {
            options.sort((a, b) -> Integer.compare(b[2], a[2])); // éloignement
        }

        // On essaye dans l’ordre trié
        for (int[] opt : options) {
            int beforeX = enfantPosition.getX();
            int beforeY = enfantPosition.getY();

            tryMoveEnfant(opt[0], opt[1]);

            // Si déplacement réussi → break
            if (enfantPosition.getX() != beforeX || enfantPosition.getY() != beforeY) {
                break;
            }
        }

        // Collision ?
        if (enfantPosition.equals(pPos)) {
            stopEnfantTimer();
            onGameWon();
        }
    }


    private void tryMoveEnfant(int mx, int my) {
        Position newPos = new Position(
                enfantPosition.getX() + mx,
                enfantPosition.getY() + my
        );

        if (maze.isFree(newPos)) {
            enfantPosition = newPos;
            maze.setEnfantPosition(enfantPosition);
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

    public boolean isMotherMode() {
        return isMotherMode;
    }

    public void setMotherMode(boolean motherMode) {
        isMotherMode = motherMode;
    }

    public void setEnfantPosition(Position pos) {
        this.enfantPosition = pos;
        if (maze != null) maze.setEnfantPosition(pos);
    }
}
