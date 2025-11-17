package labyrinthe.controlleur;

import labyrinthe.modele.Maze;
import labyrinthe.modele.MazeGeneratorFactory;
import labyrinthe.modele.MazeGeneratorStrategy;
import labyrinthe.modele.PlayConfig;

/**
 * Implémentation par défaut du {@link MazeBuilder} basée sur les stratégies de génération existantes.
 */
public class DefaultMazeBuilder implements MazeBuilder {

    @Override
    public Maze build(PlayConfig config) {
        PlayConfig effective = config != null
                ? config
                : new PlayConfig(0, "free", 15, 15, 30, 3);

        MazeGeneratorStrategy strategy = MazeGeneratorFactory.forConfig(effective);
        return strategy.generate(effective);
    }
}
