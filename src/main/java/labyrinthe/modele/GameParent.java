package labyrinthe.modele;

public class GameParent extends GameBase {

    private final MazeFather mazeFather;
    private Position enfantPosition;
    private boolean isMotherMode = false;

    // Constructeur principal
    public GameParent(MazeFather maze, Player player, boolean motherMode) {
        super(player, maze);
        this.mazeFather = maze;
        this.isMotherMode = motherMode;

        // position de départ de l'enfant : la sortie du labyrinthe
        setEnfantPosition(maze.getExit());

        player.setGameFather(this);
    }
    //supercharge qui ne gere pas le mode mere
    public GameParent(MazeFather maze, Player player) {
        this(maze, player, false);
    }

    @Override
    public boolean isModeStandard() {
        return false;
    }

    @Override
    public boolean isModeParent() {
        return true;
    }

    @Override
    public boolean isMotherMode() {
        return isMotherMode;
    }

    public void setMotherMode(boolean mode) {
        this.isMotherMode = mode;
    }

    public Position getEnfantPosition() {
        return enfantPosition;
    }

    public void setEnfantPosition(Position pos) {
        this.enfantPosition = pos;
        if (getMaze() instanceof MazeFather mf) {
            mf.setEnfantPosition(pos);
        }
    }

    public void moveEnfant() {
        if (enfantPosition == null) return;
        if (!(getMaze() instanceof MazeFather maze)) return;

        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
        java.util.Collections.shuffle(java.util.Arrays.asList(dirs));
        for (int[] d : dirs) {
            Position next = enfantPosition.translate(d[0], d[1]);
            if (maze.canMove(enfantPosition, next)) {
                setEnfantPosition(next);
                break;
            }
        }
    }
}
