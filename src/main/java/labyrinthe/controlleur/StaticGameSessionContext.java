package labyrinthe.controlleur;

import labyrinthe.modele.GameProgressMode;
import labyrinthe.modele.PlayConfig;
import labyrinthe.modele.Save;
import labyrinthe.modele.SaveManager;
import labyrinthe.modele.SaveSession;

/**
 * Implémentation utilisant directement {@link SaveSession}.
 */
public class StaticGameSessionContext implements GameSessionContext {
    @Override
    public PlayConfig getConfig() {
        return SaveSession.getConfig();
    }

    @Override
    public Save getActiveSave() {
        return SaveSession.get();
    }

    @Override
    public int getSlotIndex() {
        return SaveSession.getSlotIndex();
    }

    @Override
    public SaveManager getSaveManager() {
        SaveManager manager = SaveSession.getManager();
        return manager != null ? manager : new SaveManager();
    }

    @Override
    public GameProgressMode getProgressMode() {
        return SaveSession.getProgressMode();
    }

    @Override
    public boolean isParentMotherMode() {
        return SaveSession.isParentMotherMode();
    }
}
