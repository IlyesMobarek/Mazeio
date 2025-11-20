package labyrinthe.modele;

public class MazeParent extends Maze implements MoveValidator {

    private Position enfantPosition;

    public MazeParent(Maze base) {
        super(
                base.getWidth(),
                base.getHeight(),
                base.getFreeGrid(),
                base.getEntry(),
                base.getExit()
        );
    }

    public Position getEnfantPosition() {
        return enfantPosition;
    }

    public void setEnfantPosition(Position pos) {
        this.enfantPosition = pos;
    }
    @Override
    public Position getExit() {
        // Pour l’affichage, la \"sortie\" EST l’enfant
        return (enfantPosition != null ? enfantPosition : super.getExit());
    }
}


