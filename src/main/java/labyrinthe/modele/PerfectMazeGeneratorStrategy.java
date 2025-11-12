package labyrinthe.modele;

/**
 * Stratégie utilisant la génération parfaite (distance minimale).
 */
public class PerfectMazeGeneratorStrategy implements MazeGeneratorStrategy {
    @Override
    public Maze generate(PlayConfig cfg) {
        int w = cfg.width;
        int h = cfg.height;
        int dist = (cfg.minDistance != null ? cfg.minDistance : Math.max(5, Math.min(w + h, 20)));
        PerfectMazeGenerator gen = new PerfectMazeGenerator();
        return gen.generate(w, h, dist);
    }
}


