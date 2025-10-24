package labyrinthe.modele;

import java.util.*;

/**
 * Sauvegarde d'un joueur.<br>
 * On garde le nom, la progression dans chaque monde et difficulté,<br>
 * et les dates de création/modification. La vue s'en sert pour<br>
 * afficher quels mondes sont ouverts et les meilleurs temps.
 */
public class Save {

    /**
     * Petites infos pour une difficulté.<br>
     * - {@code completed} : vrai si on a fini.<br>
     * - {@code bestTime} : meilleur temps en secondes (peut être {@code null}).<br>
     * - {@code bestPathLen} : plus petit chemin (peut être {@code null}).<br>
     * - {@code tries} : combien d'essais (peut être {@code null}).
     */
    public static class DifficultyStats {
        /** vrai si cette difficulté a été terminée au moins une fois */
        public boolean completed;
        /** meilleur temps en secondes, ou {@code null} si aucun */
        public Integer bestTime;
        /** plus petite longueur de chemin, ou {@code null} si inconnu */
        public Integer bestPathLen;
        /** nombre d'essais, ou {@code null} si jamais joué */
        public Integer tries;
    }

    /**
     * Progression pour un monde.<br>
     * - {@code unlocked} : monde ouvert ou non.<br>
     * - {@code difficulties} : stats pour {@code "easy"}, {@code "medium"}, {@code "hard"}.
     */
    public static class WorldProgress {
        /** vrai si le monde est débloqué */
        public boolean unlocked;
        /** stats par difficulté. Clés attendues : {@code "easy"}, {@code "medium"}, {@code "hard"} */
        public Map<String, DifficultyStats> difficulties = new HashMap<>();

        /**
         * Crée les trois difficultés vides : {@code easy}, {@code medium}, {@code hard}.
         */
        public WorldProgress() {
            difficulties.put("easy", new DifficultyStats());
            difficulties.put("medium", new DifficultyStats());
            difficulties.put("hard", new DifficultyStats());
        }
    }

    /**
     * Infos sur la sauvegarde.<br>
     * - {@code createdAt} : date de création en texte.<br>
     * - {@code updatedAt} : date de dernière modification en texte.<br>
     * - {@code lastWorld} : dernier monde joué (peut être {@code null}).<br>
     * - {@code lastDifficulty} : dernière difficulté jouée (peut être {@code null}).
     */
    public static class Meta {
        public String createdAt;
        public String updatedAt;
        public Integer lastWorld;
        public String lastDifficulty; // "easy", "medium" ou "hard"
    }

    /** identifiant unique de la sauvegarde */
    private String id;
    /** nom affiché pour cette sauvegarde (ex: le nom du joueur) */
    private String name;
    /** progression par monde : clé {@code 1}, {@code 2}, ... */
    private Map<Integer, WorldProgress> progress = new HashMap<>();
    /** dates et derniers choix */
    private Meta meta = new Meta();

    /**
     * Crée une sauvegarde avec un certain nombre de mondes.<br>
     * Le monde {@code 1} est ouvert. Les autres sont fermés.<br>
     * Les dates sont mises à maintenant.
     *
     * @param id identifiant unique
     * @param name nom de la sauvegarde
     * @param worldCount nombre total de mondes (par ex. {@code 3})
     */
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

    /**
     * Donne la date/heure actuelle en texte (format ISO).
     *
     * @return date/heure en texte, par ex. {@code 2025-10-24T12:34:56+01:00[Europe/Paris]}
     */
    private String isoNow() {
        return java.time.ZonedDateTime.now().toString();
    }

    /**
     * Donne l'identifiant unique.
     *
     * @return id de la sauvegarde
     */
    public String getId() { return id; }

    /**
     * Donne le nom affiché.
     *
     * @return nom de la sauvegarde
     */
    public String getName() { return name; }

    /**
     * Change le nom et met la date à jour.
     *
     * @param n nouveau nom (ex: {@code "Aubin"})
     */
    public void setName(String n) { name = n; touch(); }

    /**
     * Donne toute la progression par monde.
     *
     * @return map monde -> progression
     */
    public Map<Integer, WorldProgress> getProgress() { return progress; }

    /**
     * Donne les infos de date et derniers choix.
     *
     * @return objet meta avec {@code createdAt}, {@code updatedAt}, {@code lastWorld}, {@code lastDifficulty}
     */
    public Meta getMeta() { return meta; }

    /**
     * Met {@code updatedAt} à maintenant.
     */
    public void touch() { meta.updatedAt = isoNow(); }

    /**
     * Note qu'un niveau est fini pour un monde et une difficulté.<br>
     * Effets :<br>
     * - met {@code completed = true}<br>
     * - ajoute 1 à {@code tries} (ou passe à {@code 1} si c'était {@code null})<br>
     * - met à jour {@code bestTime} si on a fait mieux<br>
     * - met à jour {@code bestPathLen} si fourni et plus petit<br>
     * - ouvre le monde suivant s'il existe<br>
     * - met {@code lastWorld} et {@code lastDifficulty} et actualise la date
     *
     * @param worldIndex numéro du monde (ex: {@code 1})
     * @param difficulty difficulté jouée ({@code "easy"}, {@code "medium"} ou {@code "hard"})
     * @param timeSeconds temps réalisé en secondes (ex: {@code 73})
     * @param pathLen longueur du chemin utilisé, ou {@code null} si on ne sait pas
     */
    public void recordCompletion(int worldIndex, String difficulty, int timeSeconds, Integer pathLen) {
        WorldProgress wp = progress.get(worldIndex);
        if (wp == null) return;
        DifficultyStats ds = wp.difficulties.get(difficulty);
        if (ds == null) return;

        ds.completed = true;
        ds.tries = (ds.tries == null ? 1 : ds.tries + 1);
        if (ds.bestTime == null || timeSeconds < ds.bestTime) ds.bestTime = timeSeconds;
        if (pathLen != null && (ds.bestPathLen == null || pathLen < ds.bestPathLen)) ds.bestPathLen = pathLen;

        // débloque le monde suivant si présent, ex: après monde 1 -> monde 2
        WorldProgress next = progress.get(worldIndex + 1);
        if (next != null) next.unlocked = true;

        meta.lastWorld = worldIndex;
        meta.lastDifficulty = difficulty;
        touch();
    }
}
