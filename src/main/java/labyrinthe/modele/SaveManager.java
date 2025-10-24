package labyrinthe.modele;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class SaveManager {
    private static final int WORLD_COUNT = 3;
    private static final int SLOT_COUNT = 5;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path saveDir;

    public SaveManager() {
        String base = System.getProperty("user.home");
        this.saveDir = Path.of(base, ".maze_sae_saves");
        try { Files.createDirectories(saveDir); } catch (IOException ignored) {}
    }

    public int getWorldCount() { return WORLD_COUNT; }
    public int getSlotCount() { return SLOT_COUNT; }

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

    public void saveSlot(int slot, Save save) throws IOException {
        Path f = saveDir.resolve("slot" + slot + ".json");
        String json = GSON.toJson(save);
        Files.writeString(f, json, StandardCharsets.UTF_8);
    }

    public void deleteSlot(int slot) throws IOException {
        Path f = saveDir.resolve("slot" + slot + ".json");
        if (Files.exists(f)) Files.delete(f);
    }

    public Save createNewSave(String name) {
        String id = UUID.randomUUID().toString();
        return new Save(id, name, WORLD_COUNT);
    }
}


