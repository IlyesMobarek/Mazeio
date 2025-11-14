package labyrinthe.controlleur;

import labyrinthe.modele.StandardGame;

public interface GameController {
    void setGame(StandardGame game);
    StandardGame getGame();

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


