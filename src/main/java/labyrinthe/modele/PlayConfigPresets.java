package labyrinthe.modele;

/**
 * Centralized presets for building PlayConfig from world and difficulty,
 * consolidating stage sizes, types, and entry-exit distances.
 */
public final class PlayConfigPresets {
    private PlayConfigPresets() {}

    /**
     * Build a preset PlayConfig for the given world index (1..6) and difficulty.
     * Difficulty must be one of "easy" | "medium" | "hard".
     */
    public static PlayConfig forWorld(int worldIndex, String difficulty) {
        int stageStep = Math.max(1, Math.min(6, worldIndex));
        String d = (difficulty == null ? "easy" : difficulty.toLowerCase());
        int diffIdx = "easy".equals(d) ? 0 : "medium".equals(d) ? 1 : 2;

        if (worldIndex <= 3) {
            int[] pct = {20, 30, 50};
            int walls = pct[diffIdx];
            int size = worldIndex == 1 ? 15 : worldIndex == 2 ? 21 : 25;
            return new PlayConfig(worldIndex, d, size, size, walls, stageStep);
        }

        if (worldIndex == 4) {
            int[] w4 = {21, 27, 33};
            int[] h4 = {15, 19, 23};
            int w = w4[diffIdx], h = h4[diffIdx];
            double[] factors4 = {0.30, 0.40, 0.50}; // near
            int minDist = Math.max(6, (int) Math.round((w + h) * factors4[diffIdx]));
            return new PlayConfig(worldIndex, d, w, h, PlayConfig.MazeType.PERFECT, null, minDist, 4, null);
        }

        if (worldIndex == 5) {
            int w = 25, h = 17;
            double[] factors5 = {0.50, 0.65, 0.80}; // medium
            int minDist = Math.max(8, (int) Math.round((w + h) * factors5[diffIdx]));
            int vision = diffIdx == 0 ? 5 : diffIdx == 1 ? 3 : 2;
            return new PlayConfig(worldIndex, d, w, h, PlayConfig.MazeType.PERFECT, null, minDist, 5, vision);
        }

        // world 6
        int w = 21, h = 15;
        double[] factors6 = {0.75, 0.90, 0.95}; // far
        int minDist = Math.max(10, (int) Math.round((w + h) * factors6[diffIdx]));
        int vision = diffIdx == 0 ? 3 : diffIdx == 1 ? 2 : 1;
        return new PlayConfig(worldIndex, d, w, h, PlayConfig.MazeType.PERFECT, null, minDist, 6, vision);
    }
}


