package labyrinthe.vue;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;

/**
 * Contrôleur FXML pour l'écran de sélection de monde.<br>
 * Il réagit quand on clique sur les boutons gauche/droite.
 */
public class WorldSelectController {

    /**
     * Appelé quand on clique sur le bouton flèche gauche dans la vue.<br>
     * Pour l’instant, ça écrit juste un message dans la console.
     *
     * @param event l’événement déclenché par le clic sur le bouton
     */
    @FXML
    private void onLeft(ActionEvent event) {
        System.out.println("Flèche gauche cliquée !");
    }

    /**
     * Appelé quand on clique sur le bouton flèche droite dans la vue.<br>
     * Pour l’instant, ça écrit juste un message dans la console.
     *
     * @param event l’événement déclenché par le clic sur le bouton
     */
    @FXML
    private void onRight(ActionEvent event) {
        System.out.println("Flèche droite cliquée !");
    }
}
