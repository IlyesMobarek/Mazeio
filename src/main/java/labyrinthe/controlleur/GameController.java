package labyrinthe.controlleur;

import labyrinthe.modele.Game;

public interface GameController {
    void setGame(Game game);
    Game getGame();

    boolean moveUp();
    boolean moveDown();
    boolean moveLeft();
    boolean moveRight();
}


