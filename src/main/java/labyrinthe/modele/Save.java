package labyrinthe.modele;

import java.util.*;

public class Save {
    public static class DifficultyStats {
        //Les statistique pour une diffuculté donnée
        public boolean completed;
        public Integer bestTime; // seconds
        public Integer bestPathLen;//utilisation des Integer pour mettre null
        public Integer tries;
    }

    public static class WorldProgress {
        //progression pour un monde specifique
        public boolean unlocked;
        public Map<String, DifficultyStats> difficulties = new HashMap<>();
        public WorldProgress() {
            difficulties.put("easy", new DifficultyStats());
            difficulties.put("medium", new DifficultyStats());
            difficulties.put("hard", new DifficultyStats());
        }
    }

    public static class Meta {
        //Les données pour la sauvegarde
        public String createdAt;
        public String updatedAt;
        public Integer lastWorld;
        public String lastDifficulty; // "easy", "medium" ou "hard"
    }

    private String id;
    private String name;
    private Map<Integer, WorldProgress> progress = new HashMap<>();
    private Meta meta = new Meta();

    public Save(String id, String name, int worldCount) {
        this.id = id;
        this.name = name;
        for (int i = 1; i <= worldCount; i++) {
            WorldProgress wp = new WorldProgress();
            wp.unlocked = (i == 1);
            progress.put(i, wp);
        }
        String now = isoNow();
        meta.createdAt = now;
        meta.updatedAt = now;
    }

    private String isoNow() {
        //date et heure actuelle format Iso
        return java.time.ZonedDateTime.now().toString();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String n) { name = n; touch(); }
    public Map<Integer, WorldProgress> getProgress() { return progress; }
    public Meta getMeta() { return meta; }

    public void touch() { meta.updatedAt = isoNow(); }

    public void recordCompletion(int worldIndex, String difficulty, int timeSeconds, Integer pathLen) {
        // mise a jour de la sauvegarde
        WorldProgress wp = progress.get(worldIndex);
        if (wp == null) return;
        DifficultyStats ds = wp.difficulties.get(difficulty);
        if (ds == null) return;
        ds.completed = true;

        ds.tries = (ds.tries == null ? 1 : ds.tries + 1);
        if (ds.bestTime == null || timeSeconds < ds.bestTime) ds.bestTime = timeSeconds;
        if (pathLen != null && (ds.bestPathLen == null || pathLen < ds.bestPathLen)) ds.bestPathLen = pathLen;

        // Unlock next world
        WorldProgress next = progress.get(worldIndex + 1);
        if (next != null) next.unlocked = true;
        meta.lastWorld = worldIndex;
        meta.lastDifficulty = difficulty;
        touch();
    }

    /**
     * Ensure the save has progress entries for worlds up to worldCount.
     * Newly added worlds are locked by default (only world 1 unlocked if missing).
     */
    public void ensureWorldCount(int worldCount) {
        if (worldCount <= 0) return;
        for (int i = 1; i <= worldCount; i++) {
            if (!progress.containsKey(i)) {
                WorldProgress wp = new WorldProgress();
                wp.unlocked = (i == 1);
                progress.put(i, wp);
            }
        }
        touch();
    }
}


