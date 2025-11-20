package labyrinthe.controlleur;

import javafx.scene.input.KeyEvent;

/**
 * Interface pour les petits contrôleurs recevant les raccourcis clavier d'une vue.
 */
public interface KeyController {

    /** Traite l'événement clavier fourni. */
    void onKeyPressed(KeyEvent e);
}


