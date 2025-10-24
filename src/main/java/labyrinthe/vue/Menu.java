package labyrinthe.vue;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;

/**
 * Écran d'accueil du jeu.<br>
 * Il affiche un fond, un logo, une petite animation de chargement, puis trois boutons :
 * Mode Libre, Mode Progressif et Quitter.
 */
public class Menu extends StackPane {

    /**
     * Crée le menu principal et branche les boutons.<br>
     * Mode Libre ouvre un écran de jeu libre.<br>
     * Mode Progressif ouvre le choix des sauvegardes.<br>
     * Quitter ferme le jeu.
     *
     * @param stage la fenêtre dans laquelle afficher le menu
     */
    public Menu(Stage stage) {
        Image bg = new Image(must("/images/fullground.png").toExternalForm(), false);
        ImageView bgView = new ImageView(bg);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(true);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());

        Image logoImg = new Image(must("/images/logo.png").toExternalForm(), 300, 120, true, true);
        ImageView logo = new ImageView(logoImg);
        logo.setFitWidth(300);
        logo.setPreserveRatio(true);

        HBox topLogo = new HBox(logo);
        topLogo.setAlignment(Pos.TOP_CENTER);
        topLogo.setPadding(new Insets(30, 20, 0, 20));
        topLogo.setOpacity(0);

        Text title = new Text("MAZEIO BETA");
        title.getStyleClass().add("title");

        Button libreBtn = new Button("Mode Libre");
        Button progressionBtn = new Button("Mode Progressif");
        Button quitBtn = new Button("Quitter");
        libreBtn.getStyleClass().add("menu-btn");
        progressionBtn.getStyleClass().add("menu-btn");
        quitBtn.getStyleClass().add("menu-btn");

        // actions des boutons
        libreBtn.setOnAction(e -> {
            GameScreen screen = new GameScreen(true);
            Scene sc = new Scene(screen, 900, 700);
            stage.setScene(sc);
            stage.setTitle("Mode Libre");
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("");
        });

        progressionBtn.se
