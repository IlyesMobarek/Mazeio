package labyrinthe.modele;

/**
 * Fabrique de stratégies de génération selon la configuration.
 * Ferme aux modifications (code inchangé) mais ouverte à l'extension en ajoutant d'autres stratégies.
 */
public final class MazeGeneratorFactory {
    private MazeGeneratorFactory() {}

    public static MazeGeneratorStrategy forConfig(PlayConfig cfg) {
        PlayConfig.MazeType type = (cfg != null ? cfg.mazeType : PlayConfig.MazeType.RANDOM);
        if (type == PlayConfig.MazeType.PERFECT) {
            return new PerfectMazeGeneratorStrategy();
        }
        return new RandomMazeGeneratorStrategy();
    }
}


