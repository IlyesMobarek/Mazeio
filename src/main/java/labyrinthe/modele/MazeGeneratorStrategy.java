package labyrinthe.modele;

/**
 * Abstraction de génération d'un labyrinthe en fonction d'une configuration de jeu.
 * Permet d'étendre de nouveaux générateurs (OCP) et d'inverser les dépendances (DIP).
 */
public interface MazeGeneratorStrategy {
    Maze generate(PlayConfig cfg);
}


