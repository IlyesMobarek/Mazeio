package labyrinthe.test;

import labyrinthe.modele.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests pour le système de sauvegarde et chargement.
 */
public class SaveManagerTest {

    @TempDir
    Path tempDir;

    private SaveManager saveManager;

    @BeforeEach
    void setup() {
        // Utiliser un dossier temporaire pour les tests
        saveManager = new SaveManager();
    }

    @Test
    @DisplayName("SaveManager doit créer un nouveau save")
    void save_manager_should_create_new_save() {
        Save save = saveManager.createNewSave("TestPlayer");
        
        assertNotNull(save);
        assertEquals("TestPlayer", save.getName());
        assertNotNull(save.getId());
        assertFalse(save.getId().isEmpty());
    }

    @Test
    @DisplayName("SaveManager doit sauvegarder et charger un slot")
    void save_manager_should_save_and_load_slot() throws IOException {
        Save originalSave = saveManager.createNewSave("TestPlayer");
        
        // Sauvegarder
        saveManager.saveSlot(1, originalSave);
        
        // Charger
        Optional<Save> loadedSave = saveManager.loadSlot(1);
        
        assertTrue(loadedSave.isPresent());
        assertEquals("TestPlayer", loadedSave.get().getName());
        assertEquals(originalSave.getId(), loadedSave.get().getId());
    }

    @Test
    @DisplayName("SaveManager doit retourner empty pour slot inexistant")
    void save_manager_should_return_empty_for_nonexistent_slot() {
        Optional<Save> loadedSave = saveManager.loadSlot(999);
        assertFalse(loadedSave.isPresent());
    }

    @Test
    @DisplayName("SaveManager doit supprimer un slot")
    void save_manager_should_delete_slot() throws IOException {
        Save save = saveManager.createNewSave("TestPlayer");
        saveManager.saveSlot(1, save);
        
        // Vérifier que le slot existe
        assertTrue(saveManager.loadSlot(1).isPresent());
        
        // Supprimer
        saveManager.deleteSlot(1);
        
        // Vérifier que le slot n'existe plus
        assertFalse(saveManager.loadSlot(1).isPresent());
    }

    @Test
    @DisplayName("SaveManager doit avoir les bonnes constantes")
    void save_manager_should_have_correct_constants() {
        assertEquals(3, saveManager.getWorldCount());
        assertEquals(5, saveManager.getSlotCount());
    }

    @Test
    @DisplayName("Sauvegarde doit être persistante entre instances")
    void save_should_be_persistent_between_instances() throws IOException {
        Save originalSave = saveManager.createNewSave("PersistentPlayer");
        saveManager.saveSlot(1, originalSave);
        
        // Créer une nouvelle instance de SaveManager
        SaveManager newSaveManager = new SaveManager();
        
        // Charger depuis la nouvelle instance
        Optional<Save> loadedSave = newSaveManager.loadSlot(1);
        
        assertTrue(loadedSave.isPresent());
        assertEquals("PersistentPlayer", loadedSave.get().getName());
    }

    @Test
    @DisplayName("Gestion des erreurs lors du chargement")
    void save_manager_should_handle_load_errors_gracefully() {
        // Test avec un slot qui pourrait avoir des données corrompues
        Optional<Save> result = saveManager.loadSlot(-1);
        assertFalse(result.isPresent());
        
        result = saveManager.loadSlot(1000);
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("Sauvegarde de plusieurs slots simultanément")
    void save_manager_should_handle_multiple_slots() throws IOException {
        Save save1 = saveManager.createNewSave("Player1");
        Save save2 = saveManager.createNewSave("Player2");
        Save save3 = saveManager.createNewSave("Player3");
        
        saveManager.saveSlot(1, save1);
        saveManager.saveSlot(2, save2);
        saveManager.saveSlot(3, save3);
        
        Optional<Save> loaded1 = saveManager.loadSlot(1);
        Optional<Save> loaded2 = saveManager.loadSlot(2);
        Optional<Save> loaded3 = saveManager.loadSlot(3);
        
        assertTrue(loaded1.isPresent());
        assertTrue(loaded2.isPresent());
        assertTrue(loaded3.isPresent());
        
        assertEquals("Player1", loaded1.get().getName());
        assertEquals("Player2", loaded2.get().getName());
        assertEquals("Player3", loaded3.get().getName());
    }
}