package labyrinthe.vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import labyrinthe.modele.SceneUtils;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import labyrinthe.modele.Save;
import labyrinthe.modele.SaveManager;

import java.net.URL;
import java.util.Optional;

public class SaveSlotView extends BorderPane {

    private final SaveManager saveManager = new SaveManager();
    private int selectedIndex = 0; // 0..4
    private final VBox slotsBox = new VBox(20);
    private final Label hint = new Label("↑/↓ sélectionner  •  Entrée confirmer  •  Suppr effacer");

    public SaveSlotView() {
        setPadding(new Insets(10));

        Image bg = new Image(must("/images/fullground.png").toExternalForm(), false);
        ImageView bgView = new ImageView(bg);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(true);
        bgView.fitWidthProperty().bind(widthProperty());
        bgView.fitHeightProperty().bind(heightProperty());
        getChildren().add(0, bgView);

        Image logoImg = new Image(must("/images/logo.png").toExternalForm(), 300, 120, true, true);
        ImageView logoTop = new ImageView(logoImg);
        logoTop.setPreserveRatio(true);
        HBox logoBar = new HBox(logoTop);
        logoBar.setAlignment(Pos.TOP_CENTER);
        logoBar.setPadding(new Insets(20, 20, 0, 20));

        slotsBox.setAlignment(Pos.CENTER);
        BorderPane.setMargin(slotsBox, new Insets(20, 40, 40, 40));

        hint.setStyle("-fx-opacity: 0.85;");

        VBox top = new VBox(10, logoBar, hint);
        top.setPadding(new Insets(10, 10, 0, 10));
        setTop(top);

        VBox wrapper = new VBox(slotsBox);
        wrapper.setAlignment(Pos.TOP_CENTER);
        setCenter(wrapper);

        getStylesheets().add(must("/styles/game.css").toExternalForm());

        refreshSlots();

        // Delegate input events to controller
        setFocusTraversable(true);
        labyrinthe.controlleur.SaveSlotController controller = new labyrinthe.controlleur.SaveSlotController(this);
        setOnMouseClicked(e -> controller.onMouseClicked());
        setOnKeyPressed(controller::onKeyPressed);
        // Keep a stable handler reference so we can remove it when the view is detached
        final javafx.event.EventHandler<KeyEvent> sceneKeyHandler = controller::onKeyPressed;
        sceneProperty().addListener((obs, oldS, newS) -> {
            if (oldS != null) oldS.removeEventFilter(KeyEvent.KEY_PRESSED, sceneKeyHandler);
            if (newS != null) {
                newS.addEventFilter(KeyEvent.KEY_PRESSED, sceneKeyHandler);
                javafx.application.Platform.runLater(this::requestFocus);
            }
        });
    }

    public void handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE) { backToMenu(); e.consume(); return; }
        if (e.getCode() == KeyCode.UP) { moveSelection(-1); e.consume(); return; }
        if (e.getCode() == KeyCode.DOWN) { moveSelection(1); e.consume(); return; }
        if (e.getCode() == KeyCode.DELETE) { deleteSelected(); e.consume(); return; }
        if (e.getCode() == KeyCode.ENTER) { activateSelected(); e.consume(); return; }
    }

    public void refreshSlots() {
        slotsBox.getChildren().clear();
        for (int i = 0; i < saveManager.getSlotCount(); i++) {
            int slotIdx = i;
            Optional<Save> saveOpt = saveManager.loadSlot(i + 1);
            HBox row = new HBox(16);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("save-slot");
            row.setMaxWidth(720);
            row.setPrefHeight(96);
            row.setPadding(new Insets(20, 24, 20, 24));

            Label cursor = new Label(selectedIndex == i ? "➤" : "  ");
            cursor.setMinWidth(28);
            cursor.setStyle("-fx-font-size: 26px;");
            Label label = new Label();
            label.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
            if (saveOpt.isEmpty()) label.setText("[Slot " + (i + 1) + "] Nouvelle sauvegarde");
            else label.setText("[Slot " + (i + 1) + "] " + saveOpt.get().getName());

            row.getChildren().addAll(cursor, label);
            slotsBox.getChildren().add(row);
        }
    }

    public void moveSelection(int dir) {
        selectedIndex = Math.max(0, Math.min(saveManager.getSlotCount() - 1, selectedIndex + dir));
        refreshSlots();
    }

    public void deleteSelected() {
        Optional<Save> s = saveManager.loadSlot(selectedIndex + 1);
        if (s.isEmpty()) return;
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer la sauvegarde?", ButtonType.YES, ButtonType.NO);
        a.setHeaderText("Supprimer");
        a.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                try { saveManager.deleteSlot(selectedIndex + 1); } catch (Exception ignored) {}
                refreshSlots();
            }
        });
    }

    public void activateSelected() {
        Optional<Save> s = saveManager.loadSlot(selectedIndex + 1);
        if (s.isEmpty()) {
            String name = promptName();
            if (name == null || name.isBlank()) return;
            Save created = saveManager.createNewSave(name.trim());
            try { saveManager.saveSlot(selectedIndex + 1, created); } catch (Exception ignored) {}
            goWorldSelect(created);
        } else {
            goWorldSelect(s.get());
        }
    }

    public void goWorldSelect(Save save) {
        Stage s = (Stage) getScene().getWindow();
        labyrinthe.modele.SaveSession.set(save, selectedIndex + 1);
        WorldSelectView w = new WorldSelectView(save);
        SceneUtils.replaceRoot(s, w, getWidth(), getHeight());
    }

    public String promptName() {
        Dialog<String> d = new Dialog<>();
        d.setTitle("Nom de sauvegarde");
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        TextField tf = new TextField();
        tf.setPromptText("Nom");
        d.getDialogPane().setContent(new VBox(10, new Label("Entrez un nom"), tf));
        d.setResultConverter(bt -> bt == ButtonType.OK ? tf.getText() : null);
        return d.showAndWait().orElse(null);
    }

    public void backToMenu() {
        Stage s = (Stage) getScene().getWindow();
        Menu menu = new Menu(s, false);
        SceneUtils.replaceRoot(s, menu, getWidth(), getHeight());
    }

    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
}


