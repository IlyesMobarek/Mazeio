package labyrinthe.controlleur;

import labyrinthe.modele.Game;
import labyrinthe.modele.StandardGame;

public interface GameObserver {
    default void onGameCreated(Object game) {}
    default void onPlayerMoved(Object game) {}
    default void onGameWon(Object game) {}
}


