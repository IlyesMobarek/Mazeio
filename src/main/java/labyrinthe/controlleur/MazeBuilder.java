package labyrinthe.controlleur;

import labyrinthe.modele.Maze;

public interface MazeBuilder {
    public Maze build(int width, int height, int wallPercent);
}
