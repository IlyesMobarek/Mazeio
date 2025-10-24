package labyrinthe.vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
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

/**
 * Écran pour choisir une sauvegarde (un "slot").<br>
 * Tu peux monter/descendre pour sélectionner, Entrée pour ouvrir, Suppr pour effacer.
 */
public class SaveSlotView extends BorderPane {

    /** gère la lecture/écriture des sauvegardes sur le disque */
    private final SaveManager saveManager = new SaveManager();
    /** index de la ligne sélectionnée (0..4) */
    private int selectedIndex = 0; // 0..4
    /** zone qui contient les lignes visuelles des slots */
    private final VBox slotsBox = new VBox(20);
    /** petit texte d'aide pour les touches */
    private final Label hint = new Label("↑/↓ sélectionner  •  Entrée confirmer  •  Suppr effacer");

    /**
     * Construit l'écran de choix des sauvegardes.<br>
     * Met le fond, le logo, charge les styles, et affiche la liste des slots.
     */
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

        setFocusTraversable(true);
        setOnMouseClicked(e -> requestFocus());
        setOnKeyPressed(this::handleKey);
        sceneProperty().addListener((obs, o, n) -> {
            if (n != null) {
                n.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKey);
                javafx.application.Platform.runLater(this::requestFocus);
            }
        });
    }

    /**
     * Gère les touches du clavier pour cet écran.<br>
     * Échap = retour menu • Haut/Bas = changer de slot • Entrée = ouvrir • Suppr = effacer.
     *
     * @param e l'événement clavier
     */
    private void handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE) { backToMenu(); e.consume(); return; }
        if (e.getCode() == KeyCode.UP) { moveSelection(-1); e.consume(); return; }
        if (e.getCode() == KeyCode.DOWN) { moveSelection(1); e.consume(); return; }
        if (e.getCode() == KeyCode.DELETE) { deleteSelected(); e.consume(); return; }
        if (e.getCode() == KeyCode.ENTER) { activateSelected(); e.consume(); return; }
    }

    /**
     * Recharge la liste visuelle des slots à partir des fichiers de sauvegarde.
     */
    private void refreshSlots() {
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

    /**
     * Change l'index sélectionné (monter/descendre) et met à jour l'affichage.
     *
     * @param dir {@code -1} pour haut, {@code +1} pour bas
     */
    private void moveSelection(int dir) {
        selectedIndex = Math.max(0, Math.min(saveManager.getSlotCount() - 1, selectedIndex + dir));
        refreshSlots();
    }

    /**
     * Demande si on veut effacer le slot courant et le supprime si oui.
     */
    private void deleteSelected() {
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

    /**
     * Ouvre le slot sélectionné.<br>
     * Si le slot est vide, on demande un nom et on crée une nouvelle sauvegarde.
     */
    private void activateSelected() {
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

    /**
     * Passe à l'écran de choix des mondes avec la sauvegarde choisie.
     *
     * @param save la sauvegarde à utiliser
     */
    private void goWorldSelect(Save save) {
        Stage s = (Stage) getScene().getWindow();
        labyrinthe.modele.SaveSession.set(save, selectedIndex + 1);
        WorldSelectView w = new WorldSelectView(save);
        Scene sc = new Scene(w, getWidth(), getHeight());
        s.setScene(sc);
        s.setFullScreen(true);
        s.setFullScreenExitHint("");
    }

    /**
     * Demande à l'utilisateur un nom pour une nouvelle sauvegarde.
     *
     * @return le nom saisi, ou {@code null} si annulé
     */
    private String promptName() {
        Dialog<String> d = new Dialog<>();
        d.setTitle("Nom de sauvegarde");
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        TextField tf = new TextField();
        tf.setPromptText("Nom");
        d.getDialogPane().setContent(new VBox(10, new Label("Entrez un nom"), tf));
        d.setResultConverter(bt -> bt == ButtonType.OK ? tf.getText() : null);
        return d.showAndWait().orElse(null);
    }

    /**
     * Retour au menu principal (écran d'accueil).
     */
    private void backToMenu() {
        Stage s = (Stage) getScene().getWindow();
        Menu menu = new Menu(s);
        Scene sc = new Scene(menu, getWidth(), getHeight());
        s.setScene(sc);
        s.setFullScreen(true);
        s.setFullScreenExitHint("");
    }

    /**
     * Charge une ressource intégrée et lève une erreur claire si elle manque.
     *
     * @param path chemin de la ressource (ex: {@code "/images/logo.png"})
     * @return l'URL de la ressource
     * @throws IllegalStateException si la ressource n'existe pas
     */
    private URL must(String path) {
        URL url = getClass().getResource(path);
        if (url == null) throw new IllegalStateException("Ressource introuvable: " + path);
        return url;
    }
}
