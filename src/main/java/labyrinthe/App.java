package labyrinthe;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import labyrinthe.vue.MazeView;

public class App extends Application {
    @Override
    public void start(Stage stage) {
        MazeView root = new MazeView();
        Scene scene = new Scene(root, 900, 700);
        stage.setTitle("SAÉ Labyrinthe Libre - Jalon 1");
        stage.setScene(scene);
        stage.show();
        root.requestFocus();
    }
    public static void main(String[] args) { launch(args); }
}
