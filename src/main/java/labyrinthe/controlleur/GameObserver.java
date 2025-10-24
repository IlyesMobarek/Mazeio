package labyrinthe.controlleur;

import labyrinthe.modele.Game;

public interface GameObserver {
    default void onGameCreated(Game game) {}
    default void onPlayerMoved(Game game) {}
    default void onGameWon(Game game) {}
}


