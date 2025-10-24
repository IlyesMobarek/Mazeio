package labyrinthe.vue;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;

public class WorldSelectController {

    // Bouton gauche
    @FXML
    private void onLeft(ActionEvent event) {
        System.out.println("Flèche gauche cliquée !");
    }

    // Bouton droit (tu feras pareil quand tu l’auras ajouté)
    @FXML
    private void onRight(ActionEvent event) {
        System.out.println("Flèche droite cliquée !");
    }
}
