package labyrinthe.vue;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;


public class Menu extends VBox {

    public Menu(Stage stage) {
        setSpacing(20);
        setAlignment(Pos.CENTER);

        Text title = new Text("🏁 SAE S3.02 — Labyrinthe");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Button libreBtn = new Button("Mode Libre");
        Button progressionBtn = new Button("Mode Progressif");
        Button quitBtn = new Button("Quitter");

        libreBtn.setPrefWidth(200);
        progressionBtn.setPrefWidth(200);
        quitBtn.setPrefWidth(200);

        libreBtn.setOnAction(e -> {
            MazeView mazeView = new MazeView();
            Scene mazeScene = new Scene(mazeView, 900, 700);
            stage.setScene(mazeScene);
            stage.setTitle("Mode Libre");
        });

        progressionBtn.setOnAction(e -> {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setHeaderText("Mode Progressif");
            a.setContentText("🚧 Ce mode n’est pas encore implémenté.\nRevenez après le Jalon 2 !");
            a.showAndWait();
        });

        quitBtn.setOnAction(e -> stage.close());

        getChildren().addAll(title, libreBtn, progressionBtn, quitBtn);
    }
}
