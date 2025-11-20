package labyrinthe.modele;

public class Player {
    private final String name;
    private Position position;
    private ParentGame gameFather;
    public Player(String name, Position start) {
        this.name = name;
        this.position = start;
    }

    public ParentGame getGameFather() {
        return gameFather;
    }

    public void setGameFather(ParentGame gameFather) {
        this.gameFather = gameFather;
    }

    public String getName() { return name; }
    public Position getPosition() { return position; }

    public boolean move(int dx, int dy, MoveValidator validator) {
        Position n = position.translate(dx, dy);
        if (validator.canMove(position, n)) {
            position = n;
            return true;
        }
        return false;
    }

}
