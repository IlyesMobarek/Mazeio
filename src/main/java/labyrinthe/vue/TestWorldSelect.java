package labyrinthe.vue;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Parent;

import java.util.Objects;

/**
 * Petit lanceur pour tester l'écran FXML de sélection de monde.<br>
 * Il charge le fichier {@code WorldSelectView.fxml} et l'affiche dans une fenêtre simple.
 */
public class TestWorldSelect extends Application {

    /**
     * Démarre l'appli de test et montre l'écran FXML de sélection de monde.<br>
     * On charge la vue via {@link FXMLLoader} et on pose la scène sur le stage.
     *
     * @param stage la fenêtre principale fournie par JavaFX
     * @throws Exception si le FXML est introuvable ou si le chargement échoue
     */
    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(Objects.requireNonNull(
                getClass().getResource("/labyrinthe/vue/WorldSelectView.fxml")));
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Sélection du Monde");
        stage.show();
    }

    /**
     * Point d'entrée standard pour lancer ce petit test JavaFX.
     *
     * @param args arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        launch();
    }
}
