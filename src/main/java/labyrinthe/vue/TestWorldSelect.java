package labyrinthe.vue;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Parent;

import java.util.Objects;

public class TestWorldSelect extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/labyrinthe/vue/WorldSelectView.fxml")));
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Sélection du Monde");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
