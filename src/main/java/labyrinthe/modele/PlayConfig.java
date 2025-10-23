package labyrinthe.modele;

public class PlayConfig {
    public final int worldIndex;
    public final String difficulty; // "easy"|"medium"|"hard"
    public final int width;
    public final int height;
    public final int wallPercent;
    public final int stageStep; // 1..3

    public PlayConfig(int worldIndex, String difficulty, int width, int height, int wallPercent, int stageStep) {
        this.worldIndex = worldIndex;
        this.difficulty = difficulty;
        this.width = width;
        this.height = height;
        this.wallPercent = wallPercent;
        this.stageStep = stageStep;
    }
}


