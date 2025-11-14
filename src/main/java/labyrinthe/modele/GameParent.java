package labyrinthe.modele;

public class GameParent extends GameBase {

    private final MazeFather mazeFather;
    private Position enfantPosition;
    private boolean isMotherMode = false;

    public GameParent(MazeFather maze, Player player) {
        super(player, maze);
        this.mazeFather = maze;
        player.setGameFather(this);
    }

    public GameParent(Player player, MazeFather maze, boolean motherMode) {
        super(player, maze);
        this.mazeFather = maze;
        this.isMotherMode = motherMode;
        player.setGameFather(this);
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
        mazeFather.setEnfantPosition(pos);
    }

    public void moveEnfant() {
        // ton algorithme actuel, inchangé
        // (distance, tri, mouvement)
    }
}
