package labyrinthe.modele;

/**
 * Stratégie utilisant la génération aléatoire (% de murs).
 */
public class RandomMazeGeneratorStrategy implements MazeGeneratorStrategy {
    @Override
    public Maze generate(PlayConfig cfg) {
        int w = cfg.width;
        int h = cfg.height;
        int pct = cfg.wallPercent;
        MazeGenerator gen = new MazeGenerator();
        return gen.generate(w, h, pct);
    }
}


