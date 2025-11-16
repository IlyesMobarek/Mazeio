package labyrinthe.modele;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class SaveManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path saveDir;
    private final int worldCount;
    private final int slotCount;

    public SaveManager() {
        this(".maze_sae_saves", 6, 5);
    }

    public SaveManager(String directoryName, int worldCount, int slotCount) {
        String base = System.getProperty("user.home");
        this.saveDir = Path.of(base, directoryName);
        this.worldCount = worldCount;
        this.slotCount = slotCount;
        try { Files.createDirectories(saveDir); } catch (IOException ignored) {}
    }

    public int getWorldCount() { return worldCount; }
    public int getSlotCount() { return slotCount; }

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
        return new Save(id, name, worldCount);
    }
}

