package labyrinthe.controlleur;

import labyrinthe.modele.Game;
import labyrinthe.modele.Player;

public class DefaultGameController implements GameController {
    private Game game;

    @Override
    public void setGame(Game game) { this.game = game; }

    @Override
    public Game getGame() { return game; }

    @Override
    public boolean moveUp() { return move(0, -1); }

    @Override
    public boolean moveDown() { return move(0, 1); }

    @Override
    public boolean moveLeft() { return move(-1, 0); }

    @Override
    public boolean moveRight() { return move(1, 0); }

    private boolean move(int dx, int dy) {
        if (game == null) return false;
        Player p = game.getPlayer();
        return p.move(dx, dy, game.getMaze());
    }
}


