package labyrinthe;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import labyrinthe.vue.Menu;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        Menu menu = new Menu(stage);
        Scene menuScene = new Scene(menu, 600, 400);

        stage.setTitle("Menu — SAE Labyrinthe");
        stage.setScene(menuScene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
