package labyrinthe.modele;

public class PlayConfig {
    public enum MazeType { RANDOM, PERFECT }

    public final int worldIndex;
    public final String difficulty; // "easy"|"medium"|"hard"
    public final int width;
    public final int height;

    // RANDOM params
    public final int wallPercent;

    // PERFECT params
    public final Integer minDistance; // nullable

    // Rendering/UX
    public final int stageStep; // 1..6
    public final Integer visionRadius; // nullable; used for stages 5/6

    public final MazeType mazeType;

    public PlayConfig(int worldIndex, String difficulty, int width, int height, int wallPercent, int stageStep) {
        this(worldIndex, difficulty, width, height, MazeType.RANDOM, wallPercent, null, stageStep, null);
    }

    public PlayConfig(int worldIndex, String difficulty, int width, int height, MazeType type, Integer wallPercent, Integer minDistance, int stageStep, Integer visionRadius) {
        this.worldIndex = worldIndex;
        this.difficulty = difficulty;
        this.width = width;
        this.height = height;
        this.mazeType = (type == null ? MazeType.RANDOM : type);
        this.wallPercent = wallPercent == null ? 30 : wallPercent;
        this.minDistance = minDistance;
        this.stageStep = stageStep;
        this.visionRadius = visionRadius;
    }
}


