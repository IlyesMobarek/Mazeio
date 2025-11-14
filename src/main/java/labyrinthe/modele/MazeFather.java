package labyrinthe.modele;

public class MazeFather extends Maze implements MoveValidator {

    private Position enfantPosition;

    public MazeFather(Maze base) {
        super(
                base.getWidth(),
                base.getHeight(),
                base.getFreeGrid(),  // réutilise la même grille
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
        // Pour l’affichage, la "sortie" EST l’enfant
        return (enfantPosition != null ? enfantPosition : super.getExit());
    }
}
