package labyrinthe.vue;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;

/**
 * FXML controller for WorldSelectView.fxml (kept separate from the non-FXML controller in controlleur package).
 */
public class WorldSelectFXMLController {

    @FXML
    private void onLeft(ActionEvent event) {
        System.out.println("Flèche gauche cliquée !");
    }

    @FXML
    private void onRight(ActionEvent event) {
        System.out.println("Flèche droite cliquée !");
    }
}


