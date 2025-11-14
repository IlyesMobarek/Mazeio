package labyrinthe.controlleur;

import labyrinthe.modele.Game;
import labyrinthe.modele.StandardGame;

public interface GameController {
    void setGame(Game game);
    Game getGame();

    boolean moveUp();
    boolean moveDown();
    boolean moveLeft();
    boolean moveRight();

    void addObserver(GameObserver observer);
    void removeObserver(GameObserver observer);

    void setModeLibre(boolean estLibre);

    void generateGame(int width, int height, int wallPercent);

    void shutdown();
}


