package labyrinthe.modele;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Gère les fichiers de sauvegarde sur le disque.<br>
 * Dossier: {@code ~/.maze_sae_saves}<br>
 * Chaque slot est un fichier JSON: {@code slot1.json}, {@code slot2.json}, ...
 */
public class SaveManager {
    /** nombre total de mondes dans le jeu */
    private static final int WORLD_COUNT = 3;
    /** nombre d'emplacements de sauvegarde */
    private static final int SLOT_COUNT = 5;
    /** outil JSON joliment indenté */
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** dossier où l'on écrit les sauvegardes */
    private final Path saveDir;

    /**
     * Prépare le gestionnaire.<br>
     * Crée le dossier {@code ~/.maze_sae_saves} si besoin.
     */
    public SaveManager() {
        String base = System.getProperty("user.home");
        this.saveDir = Path.of(base, ".maze_sae_saves");
        try { Files.createDirectories(saveDir); } catch (IOException ignored) {}
    }

    /**
     * Donne combien il y a de mondes dans le jeu.
     *
     * @return nombre de mondes (ex: {@code 3})
     */
    public int getWorldCount() { return WORLD_COUNT; }

    /**
     * Donne combien il y a de slots de sauvegarde.
     *
     * @return nombre de slots (ex: {@code 5})
     */
    public int getSlotCount() { return SLOT_COUNT; }

    /**
     * Charge une sauvegarde depuis un slot.<br>
     * Si le fichier n'existe pas ou s'il y a une erreur, on renvoie {@code Optional.empty()}.
     *
     * @param slot numéro du slot à lire (ex: {@code 1})
     * @return {@code Optional.of(save)} si trouvé, sinon {@code Optional.empty()}
     */
    public Optional<Save> loadSlot(int slot) {
        try {
            Path f = saveDir.resolve("slot" + slot + ".json");
            if (!Files.exists(f)) return Optional.empty();
            String json = Files.readString(f, StandardCharsets.UTF_8);
            Save s = GSON.fromJson(json, Save.class);
            return Optional.ofNullable(s);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    /**
     * Écrit une sauvegarde dans un slot.<br>
     * Écrase le fichier s'il existe déjà.
     *
     * @param slot numéro du slot (ex: {@code 1})
     * @param save objet sauvegarde à écrire
     * @throws IOException si l'écriture échoue
     */
    public void saveSlot(int slot, Save save) throws IOException {
        Path f = saveDir.resolve("slot" + slot + ".json");
        String json = GSON.toJson(save);
        Files.writeString(f, json, StandardCharsets.UTF_8);
    }

    /**
     * Supprime le fichier d'un slot s'il existe.
     *
     * @param slot numéro du slot (ex: {@code 1})
     * @throws IOException si la suppression échoue
     */
    public void deleteSlot(int slot) throws IOException {
        Path f = saveDir.resolve("slot" + slot + ".json");
        if (Files.exists(f)) Files.delete(f);
    }

    /**
     * Crée une nouvelle sauvegarde vide prête à être stockée dans un slot.<br>
     * Le monde {@code 1} est débloqué, les autres non.
     *
     * @param name nom affiché pour la sauvegarde (ex: {@code "Aubin"})
     * @return une instance de {@link Save} avec un id unique et {@code WORLD_COUNT} mondes
     */
    public Save createNewSave(String name) {
        String id = UUID.randomUUID().toString();
        return new Save(id, name, WORLD_COUNT);
    }
}
