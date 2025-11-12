package labyrinthe.modele;

public class Maze implements MoveValidator {
    private final int width;
    private final int height;
    private final boolean[][] free; // free[y][x] == true -> case franchissable
    private final Position entry;
    private final Position exit;
    private Position enfantPosition;

    public Maze(int width, int height, boolean[][] free, Position entry, Position exit) {
        this.width = width;
        this.height = height;
        this.free = free;
        this.entry = entry;
        this.exit = exit;
    }

    public boolean canMove(Position from, Position to) {
        return isInside(to.getX(), to.getY()) && isFree(to.getX(), to.getY());
    }
    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public Position getEntry() { return entry; }
    public Position getExit() { return exit; }

    public boolean isInside(int x, int y) { return x >= 0 && y >= 0 && x < width && y < height; }

    public boolean isFree(int x, int y) {
        if (!isInside(x, y)) return false;
        return free[y][x];
    }

    public void setFree(int x, int y, boolean value) {
        if (isInside(x, y)) free[y][x] = value;
    }
    // Position de l'enfant (peut être null si non placée)
    public Position getEnfantPosition() { return enfantPosition; }
    public void setEnfantPosition(Position enfantPosition) { this.enfantPosition = enfantPosition; }
}
