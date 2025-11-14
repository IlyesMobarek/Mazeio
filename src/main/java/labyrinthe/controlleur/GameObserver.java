package labyrinthe.controlleur;

import labyrinthe.modele.StandardGame;

public interface GameObserver {
    default void onGameCreated(StandardGame game) {}
    default void onPlayerMoved(StandardGame game) {}
    default void onGameWon(StandardGame game) {}
}


