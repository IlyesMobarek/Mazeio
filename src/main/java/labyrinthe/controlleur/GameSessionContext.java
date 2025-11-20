package labyrinthe.controlleur;

import labyrinthe.modele.GameProgressMode;
import labyrinthe.modele.PlayConfig;
import labyrinthe.modele.Save;
import labyrinthe.modele.SaveManager;

/**
 * Abstraction représentant le contexte de session (sauvegarde active, configuration, etc.).
 * Permet d'appliquer le principe DIP en évitant de dépendre directement des singletons statiques.
 */
public interface GameSessionContext {

    /**
     * @return la configuration de partie en cours (peut être {@code null})
     */
    PlayConfig getConfig();

    /**
     * @return la sauvegarde active (peut être {@code null})
     */
    Save getActiveSave();

    /**
     * @return l'indice du slot actuellement utilisé, ou -1
     */
    int getSlotIndex();

    /**
     * @return le gestionnaire de sauvegardes associé au contexte (jamais {@code null})
     */
    SaveManager getSaveManager();

    /**
     * @return le mode de progression actuellement actif (libre, parent, mère, etc.)
     */
    GameProgressMode getProgressMode();

    /**
     * @return {@code true} si le mode parent sélectionné est la variante "mère".
     */
    boolean isParentMotherMode();
}
