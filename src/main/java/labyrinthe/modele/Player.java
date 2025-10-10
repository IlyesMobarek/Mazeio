package labyrinthe.modele;

public class Player {
    private final String name;
    private Position position;

    public Player(String name, Position start) {
        this.name = name;
        this.position = start;
    }

    public String getName() { return name; }
    public Position getPosition() { return position; }

    public boolean move(int dx, int dy, Maze maze) {
        Position n = position.translate(dx, dy);
        if (maze.isInside(n.getX(), n.getY()) && maze.isFree(n.getX(), n.getY())) {
            position = n;
            return true;
        }
        return false;
    }
}
