package labyrinthe.vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import labyrinthe.modele.SceneUtils;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import labyrinthe.modele.GameProgressMode;
import labyrinthe.modele.Save;
import labyrinthe.modele.SaveManager;

import java.net.URL;
import java.util.Optional;

public class SaveSlotView extends BorderPane {

    private final SaveManager saveManager;
    private final GameProgressMode mode;
    private final boolean motherMode;
    private int selectedIndex = 0; // 0..4
    private final VBox slotsBox = new VBox(20);
    private final Label hint;

    public SaveSlotView() {
        this(GameProgressMode.PROGRESSION, false);
    }

    public SaveSlotView(GameProgressMode mode) {
        this(mode, false);
    }

    public SaveSlotView(GameProgressMode mode, boolean motherMode) {
        this.mode = mode == null ? GameProgressMode.PROGRESSION : mode;
        this.motherMode = motherMode;
        boolean parentMode = this.mode == GameProgressMode.PARENT;
        String folder;
        if (parentMode) {
            folder = motherMode ? ".maze_sae_mother_saves" : ".maze_sae_parent_saves";
        } else {
            folder = ".maze_sae_saves";
        }
        int worldCount = parentMode ? 3 : 6;
        this.saveManager = new SaveManager(folder, worldCount, 5);
        this.hint = new Label("↑/↓ sélectionner  •  Entrée confirmer  •  Suppr effacer");
        setPadding(new Insets(10));

        getChildren().add(0, ViewUtils.makeBackground(this, "/images/fullground.png"));

        HBox logoBar = ViewUtils.createLogoBar("/images/logo.png");

        slotsBox.setAlignment(Pos.CENTER);
        BorderPane.setMargin(slotsBox, new Insets(20, 40, 40, 40));

        hint.setStyle("-fx-opacity: 0.85;");

        VBox top = new VBox(10, logoBar, hint);
        top.setPadding(new Insets(10, 10, 0, 10));
        setTop(top);

        VBox wrapper = new VBox(slotsBox);
        wrapper.setAlignment(Pos.TOP_CENTER);
        setCenter(wrapper);

        ViewUtils.addStylesheets(this, "/styles/game.css");

        refreshSlots();

        // Delegate input events to controller
        labyrinthe.controlleur.SaveSlotController controller = new labyrinthe.controlleur.SaveSlotController(this);
        setOnMouseClicked(e -> controller.onMouseClicked());
        setOnKeyPressed(controller::onKeyPressed);
        final javafx.event.EventHandler<KeyEvent> sceneKeyHandler = controller::onKeyPressed;
        KeyEventUtils.bindSceneKeyHandler(this, sceneKeyHandler);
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
        Stage stage = (Stage) getScene().getWindow();
        PopupOverlay.showConfirm(stage, "Supprimer", "Supprimer la sauvegarde ?", () -> {
            try { saveManager.deleteSlot(selectedIndex + 1); } catch (Exception ignored) {}
            refreshSlots();
        }, () -> {});
    }

    public void activateSelected() {
        Optional<Save> s = saveManager.loadSlot(selectedIndex + 1);
        if (s.isEmpty()) {
            Stage stage = (Stage) getScene().getWindow();
            PopupOverlay.showPrompt(stage, "Nom de sauvegarde", "Entrez un nom", "", name -> {
                if (name == null || name.isBlank()) return;
                Save created = saveManager.createNewSave(name.trim());
                try { saveManager.saveSlot(selectedIndex + 1, created); } catch (Exception ignored) {}
                goWorldSelect(created);
            }, () -> {});
        } else {
            goWorldSelect(s.get());
        }
    }

    public void goWorldSelect(Save save) {
        Stage s = (Stage) getScene().getWindow();
        labyrinthe.modele.SaveSession.set(save, selectedIndex + 1, saveManager, mode);
        labyrinthe.modele.SaveSession.setParentMotherMode(motherMode);
        WorldSelectView w = new WorldSelectView(save, mode, saveManager, motherMode);
        SceneUtils.replaceRoot(s, w, getWidth(), getHeight());
    }

    public String promptName() { return null; }

    public void backToMenu() {
        Stage s = (Stage) getScene().getWindow();
        Menu menu = new Menu(s, false);
        SceneUtils.replaceRoot(s, menu, getWidth(), getHeight());
    }

    private URL must(String path) { return labyrinthe.modele.ResourceUtils.must(path); }
}
