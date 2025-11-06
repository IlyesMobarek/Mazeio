package labyrinthe;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.input.KeyCombination;
import labyrinthe.vue.Menu;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        Menu menu = new Menu(stage, true);
        Scene menuScene = new Scene(menu, 600, 400);

        stage.setTitle("Menu — SAE Labyrinthe");
        stage.setScene(menuScene);

        stage.setFullScreen(true);

        stage.setFullScreenExitKeyCombination(KeyCombination.keyCombination("F11"));
        stage.setFullScreenExitHint("");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }


}
