package labyrinthe.modele;

public class Player {
    private final String name;
    private Position position;
    private GameParent gameFather;
    public Player(String name, Position start) {
        this.name = name;
        this.position = start;
    }

    public GameParent getGameFather() {
        return gameFather;
    }

    public void setGameFather(GameParent gameFather) {
        this.gameFather = gameFather;
    }

    public String getName() { return name; }
    public Position getPosition() { return position; }

    public boolean move(int dx, int dy, MoveValidator validator) {
        Position n = position.translate(dx, dy);
        if (validator.canMove(position,n )) {
            position = n;
            if(gameFather != null && gameFather.isModeChercheEnfant()) {
                gameFather.moveEnfant();
            }
            return true;
        }
        return false;
    }

}
