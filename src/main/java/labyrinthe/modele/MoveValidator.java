package labyrinthe.modele;

public interface MoveValidator {
    boolean canMove(Position from, Position to);
}
