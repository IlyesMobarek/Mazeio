package labyrinthe.controlleur;

import javafx.scene.input.KeyEvent;

/**
 * Interface marqueur pour les petits contrôleurs recevant les raccourcis clavier d'une vue.
 */
public interface KeyControlleur {

    /** Traite l'événement clavier fourni. */
    void onKeyPressed(KeyEvent e);
}
