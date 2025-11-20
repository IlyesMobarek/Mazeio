package labyrinthe.vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import labyrinthe.controlleur.EndlessSelectController;
import labyrinthe.modele.EndlessSelectModel;

import java.net.URL;
import java.util.function.Function;

/**
 * EndlessSelectView construit la view pour la sélection des options en mode infini.
 */
public class EndlessSelectView extends BorderPane {

    public final HBox optionRow = new HBox(30);
    public final Label hintLabel = new Label();
    public final Text scoreLabel = new Text();
    public final Label rerollLabel = new Label();

    public EndlessSelectView() {
        setPadding(new Insets(10));

        Function<String, URL> must = path -> {
            URL url = getClass().getResource(path);
            if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
            return url;
        };

        Image bg = new Image(must.apply("/images/fullground.png").toExternalForm(), false);
        ImageView bgView = new ImageView(bg);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(true);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());
        getChildren().add(0, bgView);

        Image logoImg = new Image(must.apply("/images/logo.png").toExternalForm(), 300, 120, true, true);
        ImageView logoTop = new ImageView(logoImg);
        logoTop.setPreserveRatio(true);
        HBox logoBar = new HBox(logoTop);
        logoBar.setAlignment(Pos.TOP_CENTER);
        logoBar.setPadding(new Insets(20, 20, 0, 20));

        optionRow.setAlignment(Pos.CENTER);
        optionRow.setSpacing(16);
        BorderPane.setMargin(optionRow, new Insets(12));

        rerollLabel.setStyle("-fx-font-size: 12px;");
        VBox top = new VBox(10, logoBar, hintLabel, rerollLabel);
        top.setPadding(new Insets(10, 10, 0, 10));
        setTop(top);

        scoreLabel.getStyleClass().add("title");
        rerollLabel.getStyleClass().add("title");

        VBox centerBox = new VBox(10, scoreLabel, optionRow);
        centerBox.setAlignment(Pos.CENTER);
        setCenter(centerBox);
        getStylesheets().add(must.apply("/styles/game.css").toExternalForm());
        getStylesheets().add(must.apply("/styles/menu.css").toExternalForm());

        EndlessSelectModel model = new EndlessSelectModel();
        EndlessSelectController controller = new EndlessSelectController(this, model);
        controller.initialize();

        setFocusTraversable(true);
        setOnMouseClicked(e -> controller.onMouseClicked());
        setOnKeyPressed(controller::onKeyPressed);
        final javafx.event.EventHandler<KeyEvent> sceneKeyHandler = controller::onKeyPressed;
        sceneProperty().addListener((obs, oldS, newS) -> {
            if (oldS != null) oldS.removeEventFilter(KeyEvent.KEY_PRESSED, sceneKeyHandler);
            if (newS != null) {
                newS.addEventFilter(KeyEvent.KEY_PRESSED, sceneKeyHandler);
                javafx.application.Platform.runLater(this::requestFocus);
            }
        });
    }
}