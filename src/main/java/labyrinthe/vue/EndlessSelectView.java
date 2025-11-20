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

        Function<String, URL> must = labyrinthe.modele.ResourceUtils::must;

        getChildren().add(0, ViewUtils.makeBackground(this, "/images/fullground.png"));

        HBox logoBar = ViewUtils.createLogoBar("/images/logo.png");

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
        ViewUtils.addStylesheets(this, "/styles/game.css", "/styles/menu.css");

        EndlessSelectModel model = new EndlessSelectModel();
        EndlessSelectController controller = new EndlessSelectController(this, model);
        controller.initialize();

        setOnMouseClicked(e -> controller.onMouseClicked());
        setOnKeyPressed(controller::onKeyPressed);
        final javafx.event.EventHandler<KeyEvent> sceneKeyHandler = controller::onKeyPressed;
        KeyEventUtils.bindSceneKeyHandler(this, sceneKeyHandler);
    }
}