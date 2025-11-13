package labyrinthe.vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

/**
 * Popup personnalisé qui permet de ne plus avoir de bug en plein ecran
 */
public final class PopupOverlay {

    private PopupOverlay() {}

    public static void showInfo(Stage stage, String title, String message, Runnable onClose) {
        StackPane wrapper = makeWrapper(stage);
        StackPane overlay = makeOverlay();
        BorderPane card = makeContent(title, message);
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        Button ok = new Button("OK");
        styleButton(ok);
        ok.setDefaultButton(true);
        ok.setOnAction(e -> {
            restore(stage, wrapper);
            if (onClose != null) onClose.run();
        });
        actions.getChildren().add(ok);
        actions.setPadding(new Insets(0, 18, 18, 18));
        card.setBottom(actions);
        overlay.getChildren().add(card);
        wrapper.getChildren().add(overlay);
        apply(stage, wrapper);
        ok.requestFocus();
    }

    public static void showConfirm(Stage stage, String title, String message, Runnable onYes, Runnable onNo) {
        StackPane wrapper = makeWrapper(stage);
        StackPane overlay = makeOverlay();
        BorderPane card = makeContent(title, message);
        HBox actions = new HBox(12);
        actions.setAlignment(Pos.CENTER_RIGHT);
        Button yes = new Button("Oui");
        Button no = new Button("Non");
        styleButton(yes);
        yes.setDefaultButton(true);
        styleButton(no);
        yes.setOnAction(e -> {
            restore(stage, wrapper);
            if (onYes != null) onYes.run();
        });
        no.setOnAction(e -> {
            restore(stage, wrapper);
            if (onNo != null) onNo.run();
        });
        actions.getChildren().addAll(no, yes);
        actions.setPadding(new Insets(0, 18, 18, 18));
        card.setBottom(actions);
        overlay.getChildren().add(card);
        wrapper.getChildren().add(overlay);
        apply(stage, wrapper);
    }

    public static void showPrompt(Stage stage, String title, String prompt, String defaultText, java.util.function.Consumer<String> onOk, Runnable onCancel) {
        StackPane wrapper = makeWrapper(stage);
        StackPane overlay = makeOverlay();
        BorderPane card = makeContent(title, prompt);
        TextField tf = new TextField(defaultText == null ? "" : defaultText);
        tf.setMaxWidth(360);
        VBox center = new VBox(12, tf);
        center.setPadding(new Insets(18, 18, 0, 18));
        card.setCenter(center);
        HBox actions = new HBox(12);
        actions.setAlignment(Pos.CENTER_RIGHT);
        Button cancel = new Button("Annuler");
        Button ok = new Button("Valider");
        styleButton(cancel);
        styleButton(ok);
        ok.setDefaultButton(true);
        cancel.setOnAction(e -> {
            restore(stage, wrapper);
            if (onCancel != null) onCancel.run();
        });
        ok.setOnAction(e -> {
            String v = tf.getText();
            restore(stage, wrapper);
            if (onOk != null) onOk.accept(v);
        });
        actions.getChildren().addAll(cancel, ok);
        actions.setPadding(new Insets(0, 18, 18, 18));
        card.setBottom(actions);
        overlay.getChildren().add(card);
        wrapper.getChildren().add(overlay);
        apply(stage, wrapper);
        tf.requestFocus();
    }

    private static BorderPane makeContent(String title, String message) {
        Image logoImg = new Image(PopupOverlay.class.getResource("/images/logo.png").toExternalForm(), 220, 100, true, true);
        ImageView logo = new ImageView(logoImg);
        logo.setPreserveRatio(true);
        Label t = new Label(title == null ? "" : title);
        t.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1e1e1e; -fx-effect: null;");
        Label msg = new Label(message == null ? "" : message);
        msg.setWrapText(true);
        msg.setStyle("-fx-text-fill: #1e1e1e; -fx-effect: null;");
        VBox content = new VBox(12, logo, t, msg);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(18));
        BorderPane card = new BorderPane();
        card.setCenter(content);
        BorderPane.setAlignment(content, Pos.CENTER);
        // Fond jaune rectangulaire (inline style, robuste sans CSS)
        card.setStyle(
                "-fx-background-color:#ffd400;" +
                "-fx-background-radius:0;" +
                "-fx-border-color:black;" +
                "-fx-border-width:3;"
        );
        // Dimensions horizontales (plus large que haut) et non stretch en hauteur
        card.setPrefWidth(720);
        card.setMinWidth(520);
        card.setMaxWidth(860);
        card.setPrefHeight(220);
        card.setMinHeight(180);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        return card;
    }

    private static StackPane makeOverlay() {
        StackPane overlay = new StackPane();
        overlay.setPickOnBounds(true);
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.45);");
        overlay.setAlignment(Pos.CENTER);
        overlay.setPadding(new Insets(20));
        return overlay;
    }

    private static StackPane makeWrapper(Stage stage) {
        Scene sc = stage.getScene();
        Node root = sc.getRoot();
        StackPane wrapper = new StackPane(root);
        // Le fond de scène s'adapte
        wrapper.prefWidthProperty().bind(stage.widthProperty());
        wrapper.prefHeightProperty().bind(stage.heightProperty());
        try {
            String css = PopupOverlay.class.getResource("/styles/game.css").toExternalForm();
            wrapper.getStylesheets().add(css);
        } catch (Exception ignored) {}
        return wrapper;
    }

    private static void apply(Stage stage, StackPane wrapper) {
        Scene sc = stage.getScene();
        labyrinthe.modele.SceneUtils.replaceRoot(stage, wrapper, sc.getWidth(), sc.getHeight());
        // garder plein écran sans toggling
    }

    private static void restore(Stage stage, StackPane wrapper) {
        if (wrapper.getChildren().isEmpty()) return;
        Parent original = (Parent) wrapper.getChildren().get(0);
        // Détacher l'original du wrapper AVANT de le remettre comme root
        wrapper.getChildren().remove(original);
        Scene sc = stage.getScene();
        labyrinthe.modele.SceneUtils.replaceRoot(stage, original, sc.getWidth(), sc.getHeight());
        // on attend un Parent souvent : original est un Parent (a tester)
    }

    private static void styleButton(Button b) {
        b.setDefaultButton(false);
        b.setCancelButton(false);
        b.setStyle(
                "-fx-background-color: #ffd400;" +
                "-fx-text-fill: #1e1e1e;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 0;" +
                "-fx-border-color: black;" +
                "-fx-border-width: 2;" +
                "-fx-padding: 8 14;"
        );
    }
}


