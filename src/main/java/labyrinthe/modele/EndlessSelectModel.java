package labyrinthe.modele;

import java.util.Random;

/**
 * Modèle métier pour l'écran Endless.
 * Génère les configurations proposées et maintient l'état de sélection.
 */
public class EndlessSelectModel {

    private final Random rng;
    private final PlayConfig[] options = new PlayConfig[3];
    private int selected = 0;

    public EndlessSelectModel() {
        this(new Random());
    }

    EndlessSelectModel(Random rng) {
        this.rng = rng;
        regenerateOptions();
    }

    public void regenerateOptions() {
        int[] modes = new int[]{0, 1, 2, 3, 4}; // 4 = memory mode
        for (int i = modes.length - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int tmp = modes[i];
            modes[i] = modes[j];
            modes[j] = tmp;
        }
        for (int i = 0; i < 3; i++) {
            options[i] = randomConfigForStage(modes[i]);
        }
        selected = 0;
    }

    public void moveSelection(int delta) {
        selected = Math.max(0, Math.min(2, selected + delta));
    }

    public PlayConfig[] getOptions() {
        return options.clone();
    }

    public int getSelectedIndex() {
        return selected;
    }

    public PlayConfig getSelectedConfig() {
        return options[selected];
    }

    public int getFinishedCount() {
        return SaveSession.getLabyrinthFinished();
    }

    private PlayConfig randomConfigForStage(int stage) {
        // Stage 4 = Memory Game mode
        // Dans endless, le mode memory n'a pas de brouillard (visionRadius null)
        if (stage == 4) {
            int size = randBetween(19, 25);
            return new PlayConfig(0, "memory", size, size,
                    PlayConfig.MazeType.PERFECT, 0, 15,
                    3, null); // visionRadius null = pas de brouillard dans endless
        }
        
        int w = randBetween(15, 60);
        int h = randBetween(10, 50);
        boolean choosePerfect = rng.nextBoolean();

        Integer vision = null;
        if (stage == 2 || stage == 3) {
            vision = randBetween(1, 4);
        }

        if (choosePerfect) {
            int minDist = randBetween(8, 48);
            return new PlayConfig(0, "endless", w, h, PlayConfig.MazeType.PERFECT,
                    null, minDist, stage + 3, vision);
        } else {
            int walls = randBetween(10, 60);
            return new PlayConfig(0, "endless", w, h, walls, stage + 3);
        }
    }

    private int randBetween(int minInclusive, int maxInclusive) {
        if (minInclusive > maxInclusive) {
            int temp = minInclusive;
            minInclusive = maxInclusive;
            maxInclusive = temp;
        }
        return minInclusive + rng.nextInt((maxInclusive - minInclusive) + 1);
    }
}

